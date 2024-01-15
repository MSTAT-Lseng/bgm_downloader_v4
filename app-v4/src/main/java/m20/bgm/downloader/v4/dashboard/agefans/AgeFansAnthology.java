package m20.bgm.downloader.v4.dashboard.agefans;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ExpandableListView;
import android.widget.Toast;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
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
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class AgeFansAnthology {
    // 分集页按线路分 tab：标题取自 nav-pills，分集列表按 tab-pane 分段后分别提取
    public static void loadAnthology(Activity activity, String url) {
        new OkHttpClient().newCall(new Request.Builder().url(url).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new AgeFansAnthologyCallback(activity));
    }

    static class AgeFansAnthologyCallback implements Callback {
        final Activity val$activity;

        AgeFansAnthologyCallback(final Activity val$activity) {
            this.val$activity = val$activity;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(AgeFansAnthologyCallback.this.val$activity, ((String) AgeFansAnthologyCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e, 0).show();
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
                        AgeFansAnthologyCallback.this.val$activity.findViewById(R.id.progressBar).setVisibility(8);
                        ExpandableListView expandableListView = (ExpandableListView) AgeFansAnthologyCallback.this.val$activity.findViewById(R.id.expandableListView);
                        // 线路名：截取第一个 nav-pills 的 <li> 文本作为分组标题
                        String str = strString;
                        String strSubstring = str.substring(str.indexOf("<ul class=\"nav nav-pills\">"));
                        Elements elementsSelect = Jsoup.parse(strSubstring.substring(0, strSubstring.indexOf("</ul>") + 5)).select("ul.nav.nav-pills > li");
                        ArrayList arrayList = new ArrayList();
                        Iterator<Element> it = elementsSelect.iterator();
                        while (it.hasNext()) {
                            arrayList.add(it.next().text());
                        }
                        ArrayList arrayList2 = new ArrayList();
                        final ArrayList arrayList3 = new ArrayList();
                        String[] strArrSplit = strString.split("<div class=\"tab-pane fade");
                        for (int i = 1; i < strArrSplit.length; i++) {
                            ArrayList arrayList4 = new ArrayList();
                            // 每个 tab 内：第一遍取 >标题</a> 作为分集名
                            Matcher matcher = Pattern.compile(">([^<]+)</a></li>").matcher(strArrSplit[i]);
                            while (matcher.find()) {
                                arrayList4.add(matcher.group(1));
                            }
                            ArrayList arrayList5 = new ArrayList();
                            // 第二遍取 href 作为播放地址，两个列表按出现顺序一一对应
                            Matcher matcher2 = Pattern.compile("href=\"([^\"]+)\"").matcher(strArrSplit[i]);
                            while (matcher2.find()) {
                                arrayList5.add(matcher2.group(1));
                            }
                            arrayList2.add(arrayList4);
                            arrayList3.add(arrayList5);
                        }
                        expandableListView.setAdapter(new MyExpandableListAdapter(AgeFansAnthologyCallback.this.val$activity, arrayList, arrayList2));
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
                                // 点分集用线路索引+分集索引取出对应地址，交给浏览器播放
                                AgeFansAnthologyCallback.this.val$activity.startActivity(new Intent(AgeFansAnthologyCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", (String) ((List) arrayList3.get(groupPosition)).get(childPosition)).putExtra("title", AgeFansAnthologyCallback.this.val$activity.getResources().getString(R.string.play_online)));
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
