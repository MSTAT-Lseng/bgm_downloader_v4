package m20.bgm.downloader.v4.dashboard.qimiqmi;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ExpandableListView;
import android.widget.Toast;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import m20.bgm.downloader.v4.BrowserActivity;
import m20.bgm.downloader.v4.R;
import m20.bgm.downloader.v4.component.MyExpandableListAdapter;
import m20.bgm.downloader.v4.component.URL;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jsoup.Jsoup;
import org.jsoup.select.Elements;

public class QimiqimiAnthology {
    public static void loadAnthology(Activity activity, String url) {
        Request request = url != null ? new Request.Builder().url(url).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build() : null;
        if (request != null) {
            new OkHttpClient().newCall(request).enqueue(new QimiqimiAnthologyCallback(activity));
        }
    }

    static class QimiqimiAnthologyCallback implements Callback {
        final Activity val$activity;

        QimiqimiAnthologyCallback(final Activity val$activity) {
            this.val$activity = val$activity;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(QimiqimiAnthologyCallback.this.val$activity, ((String) QimiqimiAnthologyCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e, 0).show();
                }
            });
        }

        @Override
        public void onResponse(Call call, Response response) throws IOException {
            try {
                final String strString = response.body().string();
                this.val$activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        anthology(QimiqimiAnthologyCallback.this.val$activity, strString);
                    }
                });
            } catch (Exception unused) {
            }
        }
    }

    private static void anthology(Activity activity, String data) {
        activity.findViewById(R.id.progressBar).setVisibility(View.GONE);
        ExpandableListView expandableListView = (ExpandableListView) activity.findViewById(R.id.expandableListView);
        // 只保留"在线播放地址"到"迅雷下载地址"之间的区块，分集组名取其中的 <h2>
        String strReplace = Pattern.compile("(?s).*<!--在线播放地址-->(.*?)<!--迅雷下载地址-->.*").matcher(data).replaceAll("$1");
        Elements groupElements = Jsoup.parse(strReplace).select("h2");
        List<String> groupNames = new ArrayList<String>();
        for (int i = 0; i < groupElements.size(); i++) {
            groupNames.add(groupElements.get(i).text());
        }
        // 每个 video_list 区块对应一组；组名与区块按下标对齐。
        // children 存分集名用于展示，linkMap 存域名拼好的播放地址用于点击。
        String[] strArrSplit = strReplace.split("<div class=\"video_list fn-clear\">");
        LinkedHashMap<String, List<String>> linkMap = new LinkedHashMap<String, List<String>>();
        List<List<String>> children = new ArrayList<List<String>>();
        for (int i = 1; i < strArrSplit.length; i++) {
            if (strArrSplit[i].length() == 0) {
                continue;
            }
            List<String> episodeNames = new ArrayList<String>();
            Matcher nameMatcher = Pattern.compile(">([^<]+)</a>").matcher(strArrSplit[i]);
            while (nameMatcher.find()) {
                episodeNames.add(nameMatcher.group(1));
            }
            List<String> episodeLinks = new ArrayList<String>();
            Matcher linkMatcher = Pattern.compile("href=\"([^\"]+)\"").matcher(strArrSplit[i]);
            while (linkMatcher.find()) {
                episodeLinks.add(QimiqimiSearch.domain + linkMatcher.group(1));
            }
            String groupName = i - 1 < groupNames.size() ? groupNames.get(i - 1) : "";
            linkMap.put(groupName, episodeLinks);
            children.add(episodeNames);
        }
        final List<String> groups = new ArrayList<String>(linkMap.keySet());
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
                String groupName = groups.get(groupPosition);
                String link = linkMap.get(groupName).get(childPosition);
                activity.startActivity(new Intent(activity, (Class<?>) BrowserActivity.class).putExtra("url", link).putExtra("title", groupName));
                return true;
            }
        });
    }
}
