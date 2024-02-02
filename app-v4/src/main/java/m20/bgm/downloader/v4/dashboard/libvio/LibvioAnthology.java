package m20.bgm.downloader.v4.dashboard.libvio;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.widget.ExpandableListView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import m20.bgm.downloader.v4.BrowserActivity;
import m20.bgm.downloader.v4.R;
import m20.bgm.downloader.v4.component.MyExpandableListAdapter;
import org.jsoup.Jsoup;

public class LibvioAnthology {
    // 分集页；新版改用 WebView 渲染后再取回 HTML 解析（站点对纯 HTTP 请求返回安全检测页）
    public static void loadAnthology(final Activity activity, String url) {
        if (url == null) {
            return;
        }
        try {
            AgentWeb.with(activity)
                    .setAgentWebParent(new LinearLayout(activity), new LinearLayout.LayoutParams(-1, -1))
                    .useDefaultIndicator()
                    .setWebViewClient(new WebViewClient() {
                        private boolean err = false;

                        @Override
                        public void onReceivedError(WebView webView, WebResourceRequest request, WebResourceError error) {
                            super.onReceivedError(webView, request, error);
                            err = true;
                            if (error != null) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(activity, String.valueOf(activity.getResources().getText(R.string.load_failed)) + error.getErrorCode(), 0).show();
                                    }
                                });
                            }
                        }

                        @Override
                        public void onPageFinished(WebView webView, String s) {
                            super.onPageFinished(webView, s);
                            if (err || webView == null) {
                                return;
                            }
                            final WebView finishedWebView = webView;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    checkAndParse(activity, finishedWebView);
                                }
                            });
                        }
                    })
                    .createAgentWeb()
                    .ready()
                    .go(url);
        } catch (Exception e) {
            Toast.makeText(activity, String.valueOf(activity.getResources().getText(R.string.load_failed)) + e, 0).show();
        }
    }

    private static void checkAndParse(final Activity activity, WebView webView) {
        try {
            String title = webView.getTitle();
            if (title != null && title.endsWith("LIBVIO")) {
                webView.evaluateJavascript("(function() {\n    var content = document.getElementsByTagName('html')[0].innerHTML;\n    return '<html>' + content + '</html>';\n})();", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        if (value == null) {
                            return;
                        }
                        final String data = unescapeEcmaScript(value);
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    parseAndDisplay(activity, data);
                                } catch (Exception ignored) {
                                }
                            }
                        });
                    }
                });
                return;
            }
            if (title != null && title.contains("系统提示")) {
                Toast.makeText(activity, activity.getResources().getText(R.string.search_interval_too_short), 0).show();
                return;
            }
            Toast.makeText(activity, activity.getResources().getText(R.string.request_security_check), 0).show();
            activity.startActivity(new Intent(activity, BrowserActivity.class)
                    .putExtra("url", webView.getUrl())
                    .putExtra("title", "Check")
                    .putExtra("libvio_cookie_check", true));
            activity.finish();
        } catch (Exception ignored) {
        }
    }

    private static void parseAndDisplay(Activity activity, String data) {
        View progress = activity.findViewById(R.id.progressBar);
        if (progress != null) {
            progress.setVisibility(View.GONE);
        }
        ExpandableListView expandableListView = (ExpandableListView) activity.findViewById(R.id.expandableListView);
        if (expandableListView == null) {
            return;
        }
        String[] strArrSplit = data.split("<span class=\"more text-muted pull-right\">");
        final ArrayList<String> groups = new ArrayList<String>();
        final ArrayList<List<String>> children = new ArrayList<List<String>>();
        final ArrayList<List<String>> links = new ArrayList<List<String>>();
        for (int i = 1; i < strArrSplit.length; i++) {
            try {
                groups.add(Jsoup.parse(strArrSplit[i]).getElementsByClass("iconfont icon-iconfontplay2").get(0).text());
            } catch (Exception ignored) {
                groups.add(String.valueOf(i));
            }
            ArrayList<String> names = new ArrayList<String>();
            Matcher nameMatcher = Pattern.compile(">([^<]+)</a></li>").matcher(strArrSplit[i]);
            while (nameMatcher.find()) {
                names.add(nameMatcher.group(1));
            }
            ArrayList<String> urls = new ArrayList<String>();
            Matcher linkMatcher = Pattern.compile("href=\"([^\"]+)\"").matcher(strArrSplit[i]);
            while (linkMatcher.find()) {
                // 相对地址在此拼上站点域名，点击时直接使用
                urls.add(LibvioSearch.domain + linkMatcher.group(1));
            }
            children.add(names);
            links.add(urls);
        }
        expandableListView.setAdapter(new MyExpandableListAdapter(activity, groups, children));
        expandableListView.expandGroup(0);
        expandableListView.setOnGroupClickListener(new ExpandableListView.OnGroupClickListener() {
            @Override
            public boolean onGroupClick(ExpandableListView parent, View v, int groupPosition, long id) {
                return false;
            }
        });
        expandableListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v, int groupPosition, int childPosition, long id) {
                try {
                    String url = links.get(groupPosition).get(childPosition);
                    activity.startActivity(new Intent(activity, BrowserActivity.class)
                            .putExtra("url", url)
                            .putExtra("title", activity.getResources().getString(R.string.play_online)));
                } catch (Exception ignored) {
                }
                return true;
            }
        });
    }

    // JS evaluateJavascript 返回的是 JSON 转义字符串（commons-text unescapeEcmaScript 的等价实现）
    private static final Map<Character, String> ECMA_UNESCAPE = buildEcmaUnescapeMap();

    private static Map<Character, String> buildEcmaUnescapeMap() {
        Map<Character, String> map = new HashMap<Character, String>();
        map.put('\'', "'");
        map.put('"', "\"");
        map.put('\\', "\\");
        return map;
    }

    private static String unescapeEcmaScript(String input) {
        if (input == null) {
            return null;
        }
        StringBuilder out = new StringBuilder(input.length());
        int i = 0;
        while (i < input.length()) {
            char c = input.charAt(i);
            if (c != '\\' || i + 1 >= input.length()) {
                out.append(c);
                i++;
                continue;
            }
            char n = input.charAt(i + 1);
            if (n == 'u' && i + 5 < input.length()) {
                String hex = input.substring(i + 2, i + 6);
                if (hex.matches("[0-9a-fA-F]{4}")) {
                    out.append((char) Integer.parseInt(hex, 16));
                    i += 6;
                    continue;
                }
            }
            if (n == 'x' && i + 3 < input.length()) {
                String hex = input.substring(i + 2, i + 4);
                if (hex.matches("[0-9a-fA-F]{2}")) {
                    out.append((char) Integer.parseInt(hex, 16));
                    i += 4;
                    continue;
                }
            }
            if (ECMA_UNESCAPE.containsKey(n)) {
                out.append(ECMA_UNESCAPE.get(n));
                i += 2;
                continue;
            }
            if (n >= '0' && n <= '7') {
                int j = i + 1;
                int oct = 0;
                int cnt = 0;
                while (j < input.length() && cnt < 3 && input.charAt(j) >= '0' && input.charAt(j) <= '7') {
                    oct = oct * 8 + (input.charAt(j) - '0');
                    j++;
                    cnt++;
                }
                out.append((char) oct);
                i = j;
                continue;
            }
            out.append(n);
            i += 2;
        }
        return out.toString();
    }
}
