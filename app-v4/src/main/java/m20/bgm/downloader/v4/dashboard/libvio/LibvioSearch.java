package m20.bgm.downloader.v4.dashboard.libvio;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import m20.bgm.downloader.v4.AnthologyPageActivity;
import m20.bgm.downloader.v4.BrowserActivity;
import m20.bgm.downloader.v4.R;
import m20.bgm.downloader.v4.component.Search;
import m20.bgm.downloader.v4.manager.SettingsManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.xutils.common.util.DensityUtil;
import org.xutils.image.ImageOptions;
import org.xutils.x;

public class LibvioSearch {
    // 搜索域名；分集页播放地址拼接也依赖此字段（4.0.2.5 站点域名由 .me 换为 .vip）
    public static String domain = "https://www.libvio.vip";

    public static void search(final Activity activity, String keyword, final int page, final SettingsManager settingsManager) throws UnsupportedEncodingException {
        final String url = domain + "/search/" + URLEncoder.encode(keyword, "UTF-8") + "----------" + page + "---.html";
        final String finalKeyword = keyword;
        // 新版改用 WebView 渲染搜索页（站点对纯 HTTP 请求返回安全检测页），加载完成后注入 JS 取回 HTML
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
                                        Search.loadSearchEmpty(activity, String.valueOf(activity.getResources().getText(R.string.load_failed)) + error.getErrorCode());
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
                                    checkAndParse(activity, finishedWebView, settingsManager, page, finalKeyword);
                                }
                            });
                        }
                    })
                    .createAgentWeb()
                    .ready()
                    .go(url);
        } catch (Exception e) {
            Search.loadSearchEmpty(activity, String.valueOf(activity.getResources().getText(R.string.load_failed)) + e);
        }
    }

    // 根据页面标题区分：正常结果 / 搜索频率提示 / 安全验证页
    private static void checkAndParse(final Activity activity, WebView webView, final SettingsManager settingsManager, final int page, final String keyword) {
        try {
            String title = webView.getTitle();
            if (title != null && title.endsWith("LIBVIO")) {
                // 取渲染后的完整 HTML（JS 注入返回的是转义字符串，需反转义）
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
                                    parseAndDisplay(activity, data, settingsManager, page, keyword);
                                } catch (Exception ignored) {
                                }
                            }
                        });
                    }
                });
                return;
            }
            if (title != null && title.contains("系统提示")) {
                Search.loadSearchEmpty(activity, String.valueOf(activity.getResources().getText(R.string.search_interval_too_short)));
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

    private static void parseAndDisplay(Activity activity, String data, SettingsManager settingsManager, int page, String keyword) {
        LinearLayout linearLayout = (LinearLayout) activity.findViewById(R.id.search_linear);
        if (linearLayout == null) {
            return;
        }
        String[] strArrSplit = data.split("<div class=\"stui-vodlist__box\">");
        if (strArrSplit.length < 2) {
            Search.loadSearchEmpty(activity, String.valueOf(activity.getResources().getText(R.string.no_search_results)));
            return;
        }
        linearLayout.removeAllViews();
        for (int i = 1; i < strArrSplit.length; i++) {
            try {
                Document document = Jsoup.parse(strArrSplit[i]);
                String title = document.getElementsByClass("title text-overflow").get(0).text();
                String subtitle = document.getElementsByClass("pic-text text-right").get(0).text();
                String str = strArrSplit[i];
                int imageStart = str.indexOf("data-original=\"");
                int imageEnd = imageStart < 0 ? -1 : str.indexOf("\"", imageStart + 15);
                if (imageEnd < 0) {
                    continue;
                }
                final String imageUrl = str.substring(imageStart + 15, imageEnd);
                final String link = domain + document.getElementsByTag("a").get(0).attr("href");
                View view = LayoutInflater.from(activity).inflate(R.layout.dashboard_anime_item, null);
                ((TextView) view.findViewById(R.id.bigTitleTextView)).setText(title);
                ((TextView) view.findViewById(R.id.smallTitleTextView)).setText(subtitle);
                x.image().bind((ImageView) view.findViewById(R.id.imageView), imageUrl,
                        new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5.0f)).build());
                ((RelativeLayout) view.findViewById(R.id.relativeLayout)).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        activity.startActivity(new Intent(activity, AnthologyPageActivity.class)
                                .putExtra("use_dashboard", settingsManager.getValue("use_dashboard", ""))
                                .putExtra("url", link));
                    }
                });
                int dividerHeight = (int) ((1 * activity.getResources().getDisplayMetrics().density) + 0.5f);
                LinearLayout divider = new LinearLayout(activity);
                divider.setLayoutParams(new LinearLayout.LayoutParams(-1, dividerHeight));
                divider.setBackgroundColor(activity.getResources().getColor(R.color.dividing_line_deep_color));
                linearLayout.addView(view);
                linearLayout.addView(divider);
            } catch (Exception ignored) {
                // 单个卡片解析失败不影响其它结果
            }
        }
        // 末页页码从“尾页”链接的 URL 里取，保持与基线一致
        int marker = data.indexOf("---.html\">尾页</a></li>");
        if (marker >= 3) {
            try {
                String pageText = data.substring(marker - 3, marker).replaceAll("-", "");
                Search.showPageSpinner(activity, Integer.parseInt(pageText), page).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }

                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        try {
                            int selected = (Integer) parent.getItemAtPosition(position);
                            if (selected != page) {
                                Search.loadSearch(activity, keyword, settingsManager.getValue("use_dashboard", ""), settingsManager, selected);
                            }
                        } catch (Exception ignored) {
                        }
                    }
                });
            } catch (Exception ignored) {
            }
        }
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
