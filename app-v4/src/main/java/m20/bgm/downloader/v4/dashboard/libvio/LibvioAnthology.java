package m20.bgm.downloader.v4.dashboard.libvio;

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
import m20.bgm.downloader.v4.manager.SettingsManager;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jsoup.Jsoup;

public class LibvioAnthology {
    // 分集页；该站需带用户保存的 libvio_cookie，否则可能触发浏览器安全检测
    public static void loadAnthology(Activity activity, String url) {
        new OkHttpClient().newCall(new Request.Builder().url(url).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).addHeader("Cookie", new SettingsManager(activity).getValue("libvio_cookie", "")).build()).enqueue(new LibvioAnthologyCallback(activity, url));
    }

    static class LibvioAnthologyCallback implements Callback {
        final Activity val$activity;
        final String val$url;

        LibvioAnthologyCallback(final Activity val$activity, final String val$url) {
            this.val$activity = val$activity;
            this.val$url = val$url;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(LibvioAnthologyCallback.this.val$activity, ((String) LibvioAnthologyCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e, 0).show();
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
                        // 命中安全检测页：跳浏览器让用户过验证（带 libvio_cookie_check 标记）后关闭本页
                        if (strString.contains("正在进行浏览器安全检测")) {
                            Toast.makeText(LibvioAnthologyCallback.this.val$activity, LibvioAnthologyCallback.this.val$activity.getResources().getText(R.string.request_security_check), 0).show();
                            LibvioAnthologyCallback.this.val$activity.startActivity(new Intent(LibvioAnthologyCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", LibvioAnthologyCallback.this.val$url).putExtra("title", "Check").putExtra("libvio_cookie_check", true));
                            LibvioAnthologyCallback.this.val$activity.finish();
                            return;
                        }
                        LibvioAnthologyCallback.this.val$activity.findViewById(R.id.progressBar).setVisibility(8);
                        ExpandableListView expandableListView = (ExpandableListView) LibvioAnthologyCallback.this.val$activity.findViewById(R.id.expandableListView);
                        // 线路数/分集按 more text-muted 区块切分；组名取图标的播放数文本
                        String[] strArrSplit = strString.split("<span class=\"more text-muted pull-right\">");
                        ArrayList arrayList = new ArrayList();
                        for (int i = 1; i < strArrSplit.length; i++) {
                            arrayList.add(Jsoup.parse(strArrSplit[i]).getElementsByClass("iconfont icon-iconfontplay2").get(0).text());
                        }
                        ArrayList arrayList2 = new ArrayList();
                        final ArrayList arrayList3 = new ArrayList();
                        for (int i2 = 1; i2 < strArrSplit.length; i2++) {
                            ArrayList arrayList4 = new ArrayList();
                            // 每个线路内：>标题</a> 取分集名
                            Matcher matcher = Pattern.compile(">([^<]+)</a></li>").matcher(strArrSplit[i2]);
                            while (matcher.find()) {
                                arrayList4.add(matcher.group(1));
                            }
                            ArrayList arrayList5 = new ArrayList();
                            // href 取相对播放地址，与分集名按下标对应
                            Matcher matcher2 = Pattern.compile("href=\"([^\"]+)\"").matcher(strArrSplit[i2]);
                            while (matcher2.find()) {
                                arrayList5.add(matcher2.group(1));
                            }
                            arrayList2.add(arrayList4);
                            arrayList3.add(arrayList5);
                        }
                        expandableListView.setAdapter(new MyExpandableListAdapter(LibvioAnthologyCallback.this.val$activity, arrayList, arrayList2));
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
                                // 相对地址拼上站点域名再交给浏览器；libvio 播放页依赖前面校验过的 cookie
                                LibvioAnthologyCallback.this.val$activity.startActivity(new Intent(LibvioAnthologyCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", LibvioSearch.domain + ((String) ((List) arrayList3.get(groupPosition)).get(childPosition))).putExtra("title", LibvioAnthologyCallback.this.val$activity.getResources().getString(R.string.play_online)));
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
