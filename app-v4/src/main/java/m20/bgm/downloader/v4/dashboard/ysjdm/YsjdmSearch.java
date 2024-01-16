package m20.bgm.downloader.v4.dashboard.ysjdm;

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

public class YsjdmSearch {
    // 域名 lldm.net（YsjdmAnthology 播放地址也依赖此字段）；搜索走 /index.php/vod/search/page/N/wd/keyword.html
    public static String domain = "https://www.lldm.net";

    public static void search(Activity activity, String keyword, int page, SettingsManager settingsManager) throws UnsupportedEncodingException {
        new OkHttpClient().newCall(new Request.Builder().url(domain + "/index.php/vod/search/page/" + page + "/wd/" + URLEncoder.encode(keyword, "UTF-8") + ".html").removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new YsjdmSearchCallback(activity, settingsManager, page, keyword));
    }

    static class YsjdmSearchCallback implements Callback {
        final Activity val$activity;
        final String val$keyword;
        final int val$page;
        final SettingsManager val$settingsManager;

        YsjdmSearchCallback(final Activity val$activity, final SettingsManager val$settingsManager, final int val$page, final String val$keyword) {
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
                    Search.loadSearchEmpty(YsjdmSearchCallback.this.val$activity, ((String) YsjdmSearchCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e);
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
                        LinearLayout linearLayout = (LinearLayout) YsjdmSearchCallback.this.val$activity.findViewById(R.id.search_linear);
                        // 固定文案区分"无结果"与"搜索间隔过短"，命中即显示对应提示
                        if (strString.contains("很抱歉，暂无相关视频")) {
                            Search.loadSearchEmpty(YsjdmSearchCallback.this.val$activity, (String) YsjdmSearchCallback.this.val$activity.getResources().getText(R.string.no_search_results));
                        } else if (strString.contains("請不要頻繁操作，搜索時間間隔為")) {
                            Search.loadSearchEmpty(YsjdmSearchCallback.this.val$activity, (String) YsjdmSearchCallback.this.val$activity.getResources().getText(R.string.search_interval_too_short));
                        } else {
                            linearLayout.removeAllViews();
                            // 结果卡片按 searchlist_item 切分，用 Jsoup 提取各字段
                            String[] strArrSplit = strString.split("<li class=\"searchlist_item\">");
                            for (int i = 1; i < strArrSplit.length; i++) {
                                Document document = Jsoup.parse(strArrSplit[i]);
                                String strAttr = document.getElementsByTag("a").get(0).attr("title");
                                // 副标题去掉"查看详情"和标题本身，只留有效简介
                                String strReplace = document.getElementsByClass("searchlist_titbox").get(0).text().replace("查看详情", "").replace(strAttr + " ", "");
                                // 封面在 data-original 属性，href 是相对播放页地址
                                String strAttr2 = document.getElementsByTag("a").get(0).attr("data-original");
                                final String strAttr3 = document.getElementsByTag("a").get(0).attr("href");
                                View viewInflate = LayoutInflater.from(YsjdmSearchCallback.this.val$activity).inflate(R.layout.dashboard_anime_item, (ViewGroup) null);
                                ((TextView) viewInflate.findViewById(R.id.bigTitleTextView)).setText(strAttr);
                                ((TextView) viewInflate.findViewById(R.id.smallTitleTextView)).setText(strReplace);
                                x.image().bind((ImageView) viewInflate.findViewById(R.id.imageView), YsjdmSearch.domain + strAttr2, new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5.0f)).build());
                                ((RelativeLayout) viewInflate.findViewById(R.id.relativeLayout)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        YsjdmSearchCallback.this.val$activity.startActivity(new Intent(YsjdmSearchCallback.this.val$activity, (Class<?>) AnthologyPageActivity.class).putExtra("use_dashboard", YsjdmSearchCallback.this.val$settingsManager.getValue("use_dashboard", "")).putExtra("url", YsjdmSearch.domain + strAttr3));
                                    }
                                });
                                int i2 = (int) ((1 * YsjdmSearchCallback.this.val$activity.getResources().getDisplayMetrics().density) + 0.5f);
                                LinearLayout linearLayout2 = new LinearLayout(YsjdmSearchCallback.this.val$activity);
                                linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(-1, i2));
                                linearLayout2.setBackgroundColor(YsjdmSearchCallback.this.val$activity.getResources().getColor(R.color.dividing_line_deep_color));
                                linearLayout.addView(viewInflate);
                                linearLayout.addView(linearLayout2);
                            }
                        }
                        // 总数藏在 JS 片段 $('.mac_total').html('数字') 中，每页 36 条
                        String str = strString;
                        String strSubstring = str.substring(str.indexOf("$('.mac_total').html('") + 22);
                        int i3 = Integer.parseInt(strSubstring.substring(0, strSubstring.indexOf("'")));
                        if (i3 > 36) {
                            Search.showPageSpinner(YsjdmSearchCallback.this.val$activity, (int) Math.ceil(((double) i3) / 36.0d), YsjdmSearchCallback.this.val$page).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {
                                }

                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                    int iIntValue = ((Integer) parent.getItemAtPosition(position)).intValue();
                                    if (iIntValue != YsjdmSearchCallback.this.val$page) {
                                        Search.loadSearch(YsjdmSearchCallback.this.val$activity, YsjdmSearchCallback.this.val$keyword, YsjdmSearchCallback.this.val$settingsManager.getValue("use_dashboard", ""), YsjdmSearchCallback.this.val$settingsManager, iIntValue);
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
