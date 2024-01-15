package m20.bgm.downloader.v4.dashboard.dmxq;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import m20.bgm.downloader.v4.AnthologyPageActivity;
import m20.bgm.downloader.v4.R;
import m20.bgm.downloader.v4.component.Search;
import m20.bgm.downloader.v4.component.URL;
import m20.bgm.downloader.v4.manager.SettingsManager;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.xutils.common.util.DensityUtil;
import org.xutils.image.ImageOptions;
import org.xutils.x;

public class DmxqSearch {
    // 搜索域名；播放地址是相对路径，分集页也依赖此字段拼接
    public static String domain = "https://dmflm.com";

    public static void search(Activity activity, String keyword, int page, SettingsManager settingsManager) throws UnsupportedEncodingException {
        // 路径里关键词后面是一串占位横线，页码填在中间；Cookie searchneed=ok 用于绕过站内搜索开关校验
        new OkHttpClient().newCall(new Request.Builder().url(domain + "/vodsearch/" + URLEncoder.encode(keyword, "UTF-8") + "----------" + page + "---.html").addHeader("Cookie", "searchneed=ok").removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new DmxqSearchCallback(activity, settingsManager, page, keyword));
    }

    static class DmxqSearchCallback implements Callback {
        final Activity val$activity;
        final String val$keyword;
        final int val$page;
        final SettingsManager val$settingsManager;

        DmxqSearchCallback(final Activity val$activity, final SettingsManager val$settingsManager, final int val$page, final String val$keyword) {
            this.val$activity = val$activity;
            this.val$settingsManager = val$settingsManager;
            this.val$page = val$page;
            this.val$keyword = val$keyword;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Search.loadSearchEmpty(DmxqSearchCallback.this.val$activity, ((String) DmxqSearchCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e);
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
                        LinearLayout linearLayout = (LinearLayout) DmxqSearchCallback.this.val$activity.findViewById(R.id.search_linear);
                        // 站点用固定文案区分"无结果"和"搜索过于频繁"（3 秒间隔）
                        if (strString.contains("没有找到与")) {
                            Search.loadSearchEmpty(DmxqSearchCallback.this.val$activity, (String) DmxqSearchCallback.this.val$activity.getResources().getText(R.string.no_search_results));
                        } else if (strString.contains("请不要频繁操作，搜索时间间隔为3秒前")) {
                            Search.loadSearchEmpty(DmxqSearchCallback.this.val$activity, (String) DmxqSearchCallback.this.val$activity.getResources().getText(R.string.search_interval_too_short));
                        } else {
                            linearLayout.removeAllViews();
                            String[] strArrSplit = strString.split("<div class=\"module-card-item module-item\">");
                            for (int i = 1; i < strArrSplit.length; i++) {
                                Document document = Jsoup.parse(strArrSplit[i]);
                                // 标题在 <strong>，副标题取第一条 module-info-item-content
                                String strText = document.getElementsByTag("strong").get(0).text();
                                String strText2 = document.getElementsByClass("module-info-item-content").get(0).text();
                                // 部分条目有第二条简介，取不到就忽略（try/catch 做边界容错）
                                try {
                                    strText2 = strText2 + document.getElementsByClass("module-info-item-content").get(1).text();
                                } catch (Exception unused) {
                                }
                                String str = strArrSplit[i];
                                // 封面在 data-original 属性，手工截到下一个引号
                                String strSubstring = str.substring(str.indexOf("data-original=\"") + 15);
                                String strSubstring2 = strSubstring.substring(0, strSubstring.indexOf("\""));
                                final String strAttr = document.getElementsByTag("a").get(0).attr("href");
                                View viewInflate = LayoutInflater.from(DmxqSearchCallback.this.val$activity).inflate(R.layout.dashboard_anime_item, (ViewGroup) null);
                                ((TextView) viewInflate.findViewById(R.id.bigTitleTextView)).setText(strText);
                                ((TextView) viewInflate.findViewById(R.id.smallTitleTextView)).setText(strText2);
                                x.image().bind((ImageView) viewInflate.findViewById(R.id.imageView), strSubstring2, new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5.0f)).build());
                                ((RelativeLayout) viewInflate.findViewById(R.id.relativeLayout)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        DmxqSearchCallback.this.val$activity.startActivity(new Intent(DmxqSearchCallback.this.val$activity, (Class<?>) AnthologyPageActivity.class).putExtra("use_dashboard", DmxqSearchCallback.this.val$settingsManager.getValue("use_dashboard", "")).putExtra("url", DmxqSearch.domain + strAttr));
                                    }
                                });
                                int i2 = (int) ((1 * DmxqSearchCallback.this.val$activity.getResources().getDisplayMetrics().density) + 0.5f);
                                LinearLayout linearLayout2 = new LinearLayout(DmxqSearchCallback.this.val$activity);
                                linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(-1, i2));
                                linearLayout2.setBackgroundColor(DmxqSearchCallback.this.val$activity.getResources().getColor(R.color.dividing_line_deep_color));
                                linearLayout.addView(viewInflate);
                                linearLayout.addView(linearLayout2);
                            }
                        }
                        // 总数藏在 JS 片段 $('.mac_total').html('数字') 中，每页 16 条
                        String str2 = strString;
                        String strSubstring3 = str2.substring(str2.indexOf("$('.mac_total').html('") + 22);
                        int i3 = Integer.parseInt(strSubstring3.substring(0, strSubstring3.indexOf("'")));
                        if (i3 > 16) {
                            Search.showPageSpinner(DmxqSearchCallback.this.val$activity, (int) Math.ceil(((double) i3) / 16.0d), DmxqSearchCallback.this.val$page).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {
                                }

                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                    int iIntValue = ((Integer) parent.getItemAtPosition(position)).intValue();
                                    if (iIntValue != DmxqSearchCallback.this.val$page) {
                                        Search.loadSearch(DmxqSearchCallback.this.val$activity, DmxqSearchCallback.this.val$keyword, DmxqSearchCallback.this.val$settingsManager.getValue("use_dashboard", ""), DmxqSearchCallback.this.val$settingsManager, iIntValue);
                                    }
                                }
                            });
                        }
                    }
                });
            } catch (Exception unused) {
            }
        }
    }
}
