package m20.bgm.downloader.v4.dashboard.agefans;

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

public class AgeFansSearch {
    // 站点域名 agedm.org；搜索走 /search?query=&page=，关键词 UTF-8 编码
    private static String domain = "https://www.agedm.org";

    public static void search(Activity activity, String keyword, int page, SettingsManager settingsManager) throws UnsupportedEncodingException {
        new OkHttpClient().newCall(new Request.Builder().url(domain + "/search?query=" + URLEncoder.encode(keyword, "UTF-8") + "&page=" + page).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new AgeFansSearchCallback(activity, settingsManager, page, keyword));
    }

    static class AgeFansSearchCallback implements Callback {
        final Activity val$activity;
        final String val$keyword;
        final int val$page;
        final SettingsManager val$settingsManager;

        AgeFansSearchCallback(final Activity val$activity, final SettingsManager val$settingsManager, final int val$page, final String val$keyword) {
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
                    Search.loadSearchEmpty(AgeFansSearchCallback.this.val$activity, ((String) AgeFansSearchCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e);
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
                        LinearLayout linearLayout = (LinearLayout) AgeFansSearchCallback.this.val$activity.findViewById(R.id.search_linear);
                        // 以 card cata_video_item 作为结果卡片的分隔标记，不足两段即无结果
                        String[] strArrSplit = strString.split("<div class=\"card cata_video_item py-4\">");
                        if (strArrSplit.length < 2) {
                            Search.loadSearchEmpty(AgeFansSearchCallback.this.val$activity, (String) AgeFansSearchCallback.this.val$activity.getResources().getText(R.string.no_search_results));
                        } else {
                            linearLayout.removeAllViews();
                            for (int i = 1; i < strArrSplit.length; i++) {
                                Document document = Jsoup.parse(strArrSplit[i]);
                                String strText = document.getElementsByClass("card-title").get(0).text();
                                // 副标题去掉固定提示语（资源详情/在线播放）和标题本身，只留有效简介
                                String strReplace = document.getElementsByClass("card-body").get(0).text().replace("资源详情 ", "").replace("在线播放", "").replace(strText + " ", "");
                                String str = strArrSplit[i];
                                // 封面在 data-original 属性里（非 src），故手工截取到下一个引号
                                String strSubstring = str.substring(str.indexOf("data-original=\"") + 15);
                                String strSubstring2 = strSubstring.substring(0, strSubstring.indexOf("\""));
                                final String strAttr = document.getElementsByTag("a").get(0).attr("href");
                                View viewInflate = LayoutInflater.from(AgeFansSearchCallback.this.val$activity).inflate(R.layout.dashboard_anime_item, (ViewGroup) null);
                                ((TextView) viewInflate.findViewById(R.id.bigTitleTextView)).setText(strText);
                                ((TextView) viewInflate.findViewById(R.id.smallTitleTextView)).setText(strReplace);
                                x.image().bind((ImageView) viewInflate.findViewById(R.id.imageView), strSubstring2, new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5.0f)).build());
                                ((RelativeLayout) viewInflate.findViewById(R.id.relativeLayout)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        AgeFansSearchCallback.this.val$activity.startActivity(new Intent(AgeFansSearchCallback.this.val$activity, (Class<?>) AnthologyPageActivity.class).putExtra("use_dashboard", AgeFansSearchCallback.this.val$settingsManager.getValue("use_dashboard", "")).putExtra("url", strAttr));
                                    }
                                });
                                int i2 = (int) ((1 * AgeFansSearchCallback.this.val$activity.getResources().getDisplayMetrics().density) + 0.5f);
                                LinearLayout linearLayout2 = new LinearLayout(AgeFansSearchCallback.this.val$activity);
                                linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(-1, i2));
                                linearLayout2.setBackgroundColor(AgeFansSearchCallback.this.val$activity.getResources().getColor(R.color.dividing_line_deep_color));
                                linearLayout.addView(viewInflate);
                                linearLayout.addView(linearLayout2);
                            }
                        }
                        // 总数在 "共 <span class=text-danger>数字</span>" 中，每页 24 条；超过一页才给下拉框
                        String str2 = strString;
                        String strSubstring3 = str2.substring(str2.indexOf("共 <span class=\"text-danger\">") + 28);
                        int i3 = Integer.parseInt(strSubstring3.substring(0, strSubstring3.indexOf("</span>")));
                        if (i3 > 24) {
                            Search.showPageSpinner(AgeFansSearchCallback.this.val$activity, (int) Math.ceil(((double) i3) / 24.0d), AgeFansSearchCallback.this.val$page).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {
                                }

                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                    int iIntValue = ((Integer) parent.getItemAtPosition(position)).intValue();
                                    if (iIntValue != AgeFansSearchCallback.this.val$page) {
                                        Search.loadSearch(AgeFansSearchCallback.this.val$activity, AgeFansSearchCallback.this.val$keyword, AgeFansSearchCallback.this.val$settingsManager.getValue("use_dashboard", ""), AgeFansSearchCallback.this.val$settingsManager, iIntValue);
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
