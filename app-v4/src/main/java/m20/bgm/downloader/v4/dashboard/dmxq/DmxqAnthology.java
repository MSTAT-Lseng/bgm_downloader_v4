package m20.bgm.downloader.v4.dashboard.dmxq;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ExpandableListView;
import android.widget.Toast;
import java.io.IOException;
import java.util.ArrayList;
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

public class DmxqAnthology {
    // 分集页按线路 tab 分组；线路名取 tab-item 的 <span>，分集列表按 play-list 区块分别提取
    public static void loadAnthology(Activity activity, String url) {
        // 4.0.2.5：url 为空时不再抛 NPE，直接跳过请求
        Request request = url != null ? new Request.Builder().url(url).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build() : null;
        if (request != null) {
            new OkHttpClient().newCall(request).enqueue(new DmxqAnthologyCallback(activity));
        }
    }

    static class DmxqAnthologyCallback implements Callback {
        final Activity val$activity;

        DmxqAnthologyCallback(final Activity val$activity) {
            this.val$activity = val$activity;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(DmxqAnthologyCallback.this.val$activity, ((String) DmxqAnthologyCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e, 0).show();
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
                        DmxqAnthologyCallback.this.val$activity.findViewById(R.id.progressBar).setVisibility(8);
                        ExpandableListView expandableListView = (ExpandableListView) DmxqAnthologyCallback.this.val$activity.findViewById(R.id.expandableListView);
                        // 线路名：从每个 tab-item 的 <span> 里取，作为可折叠分组标题
                        String[] strArrSplit = strString.split("<div class=\"module-tab-item tab-item\"");
                        ArrayList arrayList = new ArrayList();
                        for (int i = 1; i < strArrSplit.length; i++) {
                            String str = strArrSplit[i];
                            // 4.0.2.5 线路名：正则非贪婪截第一个 <span> 内容
                            arrayList.add(Pattern.compile("(?s).*<span>(.*?)</span>.*").matcher(str).replaceAll("$1"));
                        }
                        ArrayList arrayList2 = new ArrayList();
                        final ArrayList arrayList3 = new ArrayList();
                        // 分隔串里 class 之间是两个空格，少一个都切不开（站点原始 HTML 如此）
                        String[] strArrSplit2 = strString.split("<div class=\"module-play-list-content  module-play-list-base\">");
                        for (int i2 = 1; i2 < strArrSplit2.length; i2++) {
                            ArrayList arrayList4 = new ArrayList();
                            // 每个线路内：<span> 取分集名
                            Matcher matcher = Pattern.compile("<span>(.*?)</span>").matcher(strArrSplit2[i2]);
                            while (matcher.find()) {
                                arrayList4.add(matcher.group(1));
                            }
                            ArrayList arrayList5 = new ArrayList();
                            // href 取播放地址（相对路径），与分集名按下标对应
                            Matcher matcher2 = Pattern.compile("href=\"(.*?)\"").matcher(strArrSplit2[i2]);
                            while (matcher2.find()) {
                                // 4.0.2.5：解析期就拼上域名，点击时直接使用完整地址
                                arrayList5.add(DmxqSearch.domain + matcher2.group(1));
                            }
                            arrayList2.add(arrayList4);
                            arrayList3.add(arrayList5);
                        }
                        expandableListView.setAdapter(new MyExpandableListAdapter(DmxqAnthologyCallback.this.val$activity, arrayList, arrayList2));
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
                                // 地址已在解析期拼好域名，点击直接打开
                                DmxqAnthologyCallback.this.val$activity.startActivity(new Intent(DmxqAnthologyCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", (String) ((List) arrayList3.get(groupPosition)).get(childPosition)).putExtra("title", DmxqAnthologyCallback.this.val$activity.getResources().getString(R.string.play_online)));
                                return true;
                            }
                        });
                    }
                });
            } catch (Exception unused) {
            }
        }
    }
}
