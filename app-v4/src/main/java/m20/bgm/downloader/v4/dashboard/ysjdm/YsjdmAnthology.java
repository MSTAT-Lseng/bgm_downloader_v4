package m20.bgm.downloader.v4.dashboard.ysjdm;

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

public class YsjdmAnthology {
    // 分集页按 content_playlist 区块切分；每块内分别提取标题和 href，按下标对应
    public static void loadAnthology(Activity activity, String url) {
        // 4.0.2.5：url 为空时不再抛 NPE，直接跳过请求
        Request request = url != null ? new Request.Builder().url(url).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build() : null;
        if (request != null) {
            new OkHttpClient().newCall(request).enqueue(new YsjdmAnthologyCallback(activity));
        }
    }

    static class YsjdmAnthologyCallback implements Callback {
        final Activity val$activity;

        YsjdmAnthologyCallback(final Activity val$activity) {
            this.val$activity = val$activity;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(YsjdmAnthologyCallback.this.val$activity, ((String) YsjdmAnthologyCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e, 0).show();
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
                        YsjdmAnthologyCallback.this.val$activity.findViewById(R.id.progressBar).setVisibility(8);
                        ExpandableListView expandableListView = (ExpandableListView) YsjdmAnthologyCallback.this.val$activity.findViewById(R.id.expandableListView);
                        ArrayList arrayList = new ArrayList();
                        // 固定单一分组标题，不使用站点返回的线路名
                        arrayList.add("超清原画质播放+下载 文明弹幕 谢谢合作");
                        ArrayList arrayList2 = new ArrayList();
                        final ArrayList arrayList3 = new ArrayList();
                        String str = strString;
                        // 截到第一个 content_playlist 开始处，再按该标记切成多个播放列表
                        String strSubstring = str.substring(str.indexOf("<ul class=\"content_playlist list_scroll clearfix\">"));
                        String[] strArrSplit = strSubstring.substring(0, strSubstring.indexOf("</ul>")).split("<ul class=\"content_playlist list_scroll clearfix\">");
                        for (int i = 1; i < strArrSplit.length; i++) {
                            ArrayList arrayList4 = new ArrayList();
                            // 第一遍：<li><a...>标题</a></li> 取分集名
                            Matcher matcher = Pattern.compile("<li><a[^>]*>(.*?)</a></li>").matcher(strArrSplit[i]);
                            while (matcher.find()) {
                                arrayList4.add(matcher.group(1));
                            }
                            ArrayList arrayList5 = new ArrayList();
                            // 第二遍：href 取相对播放地址，与分集名按下标对应
                            Matcher matcher2 = Pattern.compile("href=\"(.*?)\"").matcher(strArrSplit[i]);
                            while (matcher2.find()) {
                                // 4.0.2.5：解析期就拼上域名，点击时直接使用完整地址
                                arrayList5.add(YsjdmSearch.domain + matcher2.group(1));
                            }
                            arrayList2.add(arrayList4);
                            arrayList3.add(arrayList5);
                        }
                        expandableListView.setAdapter(new MyExpandableListAdapter(YsjdmAnthologyCallback.this.val$activity, arrayList, arrayList2));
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
                                // 地址已在解析期拼好域名；4.0.2.5 不再设置 allow_new_page_loading=false
                                YsjdmAnthologyCallback.this.val$activity.startActivity(new Intent(YsjdmAnthologyCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", (String) ((List) arrayList3.get(groupPosition)).get(childPosition)).putExtra("title", YsjdmAnthologyCallback.this.val$activity.getResources().getString(R.string.play_online)));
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
