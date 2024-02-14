package m20.bgm.downloader.v4.dashboard.qimiqmi;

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
import java.util.ArrayList;
import java.util.List;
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
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.xutils.common.util.DensityUtil;
import org.xutils.image.ImageOptions;
import org.xutils.x;

public class QimiqimiSearch {
    // 搜索域名；播放地址与封面均为站内相对路径，分集页也依赖此字段拼接
    public static String domain = "http://www.qimiqimi.net";

    public static void search(Activity activity, String keyword, int page, SettingsManager settingsManager) throws UnsupportedEncodingException {
        new OkHttpClient().newCall(new Request.Builder().url(domain + "/vod/search/wd/" + URLEncoder.encode(keyword, "UTF-8") + "/page/" + page + ".html").removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new QimiqimiSearchCallback(activity, settingsManager, keyword, page));
    }

    static class QimiqimiSearchCallback implements Callback {
        final Activity val$activity;
        final String val$keyword;
        final int val$page;
        final SettingsManager val$settingsManager;

        QimiqimiSearchCallback(final Activity val$activity, final SettingsManager val$settingsManager, final String val$keyword, final int val$page) {
            this.val$activity = val$activity;
            this.val$settingsManager = val$settingsManager;
            this.val$keyword = val$keyword;
            this.val$page = val$page;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Search.loadSearchEmpty(QimiqimiSearchCallback.this.val$activity, ((String) QimiqimiSearchCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e);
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
                        QimiqimiSearch.search(QimiqimiSearchCallback.this.val$activity, QimiqimiSearchCallback.this.val$settingsManager, strString, QimiqimiSearchCallback.this.val$keyword, QimiqimiSearchCallback.this.val$page);
                    }
                });
            } catch (Exception unused) {
            }
        }
    }

    private static void search(Activity activity, SettingsManager settingsManager, String data, final String keyword, final int page) {
        LinearLayout linearLayout = (LinearLayout) activity.findViewById(R.id.search_linear);
        // 站点用固定文案区分"搜索过于频繁"（3 秒间隔）与"无结果"
        if (data.contains("<div class=\"text\">请不要频繁操作，搜索时间间隔为3秒</div>")) {
            Search.loadSearchEmpty(activity, (String) activity.getResources().getText(R.string.search_interval_too_short));
            return;
        }
        if (data.contains("<h1>没有找到匹配数据</h1>")) {
            Search.loadSearchEmpty(activity, (String) activity.getResources().getText(R.string.no_search_results));
            return;
        }
        linearLayout.removeAllViews();
        // 结果卡片按 play-txt 切分，首段是页面头部，需丢弃
        String[] strArrSplit = data.split("<div class=\"play-txt\">");
        List<String> blocks = new ArrayList<String>();
        for (String str : strArrSplit) {
            if (str.length() > 0) {
                blocks.add(str);
            }
        }
        int i = 0;
        for (int index = 1; index < blocks.size(); index++) {
            final int imgIndex = i;
            String block = blocks.get(index);
            Document document = Jsoup.parse(block);
            final String title = document.getElementsByTag("h2").get(0).text();
            String imgSrc = Jsoup.parse(data).getElementsByClass("play-img").get(imgIndex).getElementsByTag("img").get(0).attr("src");
            final String link = QimiqimiSearch.domain + document.getElementsByTag("a").get(0).attr("href");
            // 副标题取所有 <dl>，每条为 <dt>+<dd>，用换行拼接
            Elements dlElements = document.getElementsByTag("dl");
            StringBuilder subtitleBuilder = new StringBuilder();
            for (int dlIndex = 0; dlIndex < dlElements.size(); dlIndex++) {
                if (dlIndex > 0) {
                    subtitleBuilder.append("\n");
                }
                Element dl = dlElements.get(dlIndex);
                Elements dtElements = dl.getElementsByTag("dt");
                Elements ddElements = dl.getElementsByTag("dd");
                String dtText = dtElements.size() > 0 ? dtElements.get(0).text() : "";
                String ddText = ddElements.size() > 0 ? ddElements.get(0).text() : "";
                subtitleBuilder.append(dtText == null ? "" : dtText).append(ddText == null ? "" : ddText);
            }
            View viewInflate = LayoutInflater.from(activity).inflate(R.layout.dashboard_anime_item, (ViewGroup) null);
            ((TextView) viewInflate.findViewById(R.id.bigTitleTextView)).setText(title);
            ((TextView) viewInflate.findViewById(R.id.smallTitleTextView)).setText(subtitleBuilder.toString());
            x.image().bind((ImageView) viewInflate.findViewById(R.id.imageView), imgSrc, new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5.0f)).build());
            ((RelativeLayout) viewInflate.findViewById(R.id.relativeLayout)).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.startActivity(new Intent(activity, (Class<?>) AnthologyPageActivity.class).putExtra("use_dashboard", settingsManager.getValue("use_dashboard", "")).putExtra("url", link));
                }
            });
            int dividerHeight = (int) ((1 * activity.getResources().getDisplayMetrics().density) + 0.5f);
            LinearLayout divider = new LinearLayout(activity);
            divider.setLayoutParams(new LinearLayout.LayoutParams(-1, dividerHeight));
            divider.setBackgroundColor(activity.getResources().getColor(R.color.dividing_line_deep_color));
            linearLayout.addView(viewInflate);
            linearLayout.addView(divider);
            i = imgIndex + 1;
        }
        checkPage(data, page, activity, keyword, settingsManager);
    }

    private static void checkPage(String data, final int page, final Activity activity, final String keyword, final SettingsManager settingsManager) {
        // 总数藏在 JS 片段 $('.mac_total').html('数字') 中，每页 20 条
        String substring = data.substring(data.indexOf("$('.mac_total').html('") + 22);
        int pageNumber = (int) Math.ceil(Double.parseDouble(substring.substring(0, substring.indexOf("');"))) / 20.0d);
        if (pageNumber > 1) {
            Search.showPageSpinner(activity, pageNumber, page).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }

                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    int selected = ((Integer) parent.getItemAtPosition(position)).intValue();
                    if (selected != page) {
                        Search.loadSearch(activity, keyword, settingsManager.getValue("use_dashboard", ""), settingsManager, selected);
                    }
                }
            });
        }
    }
}
