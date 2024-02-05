package m20.bgm.downloader.v4.dashboard.mikan;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.Html;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.snackbar.Snackbar;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import m20.bgm.downloader.v4.BrowserActivity;
import m20.bgm.downloader.v4.R;
import m20.bgm.downloader.v4.component.Download;
import m20.bgm.downloader.v4.component.Search;
import m20.bgm.downloader.v4.component.URL;
import m20.bgm.downloader.v4.manager.SettingsManager;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.xutils.x;

public class MikanSearch {
    // 搜索走 /Home/Search?searchstr=keyword，用 URL.commonUA 代替默认 UA
    private static String domain = "https://mikanani.me";

    public static void search(Activity activity, String keyword, int page, SettingsManager settingsManager) throws UnsupportedEncodingException {
        new OkHttpClient().newCall(new Request.Builder().url(domain + "/Home/Search?searchstr=" + URLEncoder.encode(keyword, "UTF-8")).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new MikanSearchCallback(activity));
    }

    static class MikanSearchCallback implements Callback {
        final Activity val$activity;

        MikanSearchCallback(final Activity val$activity) {
            this.val$activity = val$activity;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Search.loadSearchEmpty(MikanSearchCallback.this.val$activity, ((String) MikanSearchCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e);
                }
            });
        }

        @Override
        public void onResponse(Call call, Response response) throws IOException {
            try {
                final String data = response.body().string();
                this.val$activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 4.0.2.5 解析规则重写；整段包 try/catch 防止异常页面导致崩溃
                        try {
                            searchTask(MikanSearchCallback.this.val$activity, data);
                        } catch (Exception ignored) {
                        }
                    }
                });
            } catch (Exception ignored) {
            }
        }
    }

    // 4.0.2.5：用正则逐段提取，取代旧版按下标 substring 的易碎解析
    private static void searchTask(Activity activity, String data) {
        LinearLayout content = (LinearLayout) activity.findViewById(R.id.search_linear);
        // 站点以"找不到对应结果"文案表示空结果
        if (data.contains("找不到对应结果")) {
            Search.loadSearchEmpty(activity, (String) activity.getResources().getText(R.string.no_search_results));
            return;
        }
        content.removeAllViews();
        searchCard(activity, content, data);

        // 种子结果区：4.0.2.5 先按 <tr class=js-search-results-row 切行，再按 </td> 切单元格
        String[] rows = data.split("<tr class=\"js-search-results-row\"");
        for (int i = 1; i < rows.length; i++) {
            String row = rows[i];
            if (row.isEmpty()) {
                continue;
            }
            try {
                final String title = String.valueOf(Html.fromHtml(extract(row, "class=\"magnet-link-wrap\">(.*?)</a>")));
                final String itemLink = extract(row, "<a href=\"(.*?)\" target=\"_blank\" class=\"magnet-link-wrap\">");
                String[] cells = row.split("</td>");
                // 单元格已按 </td> 切开，取 <td> 之后的文本（新版用正则去掉 <td> 前缀）
                String subtitle1 = cells.length > 1 ? extract(cells[1], "<td>(.*)") : "";
                String subtitle2 = cells.length > 2 ? extract(cells[2], "<td>(.*)") : "";
                final String torrentLink = extract(row, "<td><a href=\"(.*?)\"><img src=\"");

                TextView titleView = new TextView(activity);
                titleView.setTextColor(activity.getResources().getColor(R.color.textcolor));
                titleView.setText(title);

                TextView subtitleView = new TextView(activity);
                subtitleView.setPadding(0, 15, 0, 0);
                subtitleView.setTextColor(activity.getResources().getColor(R.color.summary_textcolor));
                subtitleView.setText(subtitle1 + "    " + subtitle2);

                LinearLayout item = new LinearLayout(activity);
                float density = activity.getResources().getDisplayMetrics().density;
                int padV = (int) ((15 * density) + 0.5f);
                int padH = (int) ((20 * density) + 0.5f);
                int divider = (int) ((1 * density) + 0.5f);
                TypedValue typedValue = new TypedValue();
                activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true);
                item.setPadding(padH, padV, padH, padV);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setBackgroundResource(typedValue.resourceId);
                item.addView(titleView);
                item.addView(subtitleView);
                item.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                        builder.setTitle(activity.getResources().getText(R.string.select_action))
                                .setMessage(activity.getResources().getText(R.string.select_action_summary))
                                .setNegativeButton(activity.getResources().getText(R.string.view_info), new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        // 查看信息：详情链接去掉 .torrent 后缀交给浏览器
                                        activity.startActivity(new Intent(activity, BrowserActivity.class).putExtra("url", (domain + itemLink).replace(".torrent", "")).putExtra("title", activity.getResources().getString(R.string.mikan_project)));
                                        dialog.dismiss();
                                    }
                                })
                                .setPositiveButton(activity.getResources().getText(R.string.download_torrent), new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        // 下载种子：以磁力标题命名 .torrent 文件
                                        Download.downloadFile(activity, domain + torrentLink, title + ".torrent", domain + torrentLink);
                                        Snackbar.make(activity.getWindow().getDecorView(), activity.getResources().getString(R.string.torrent_download_is_starting), -1).show();
                                        dialog.dismiss();
                                    }
                                });
                        builder.create().show();
                    }
                });

                LinearLayout dividerView = new LinearLayout(activity);
                dividerView.setLayoutParams(new LinearLayout.LayoutParams(-1, divider));
                dividerView.setBackgroundColor(activity.getResources().getColor(R.color.dividing_line_deep_color));
                content.addView(item);
                content.addView(dividerView);
            } catch (Exception ignored) {
            }
        }
    }

    // 4.0.2.5：头部番剧卡片区，改用 an-ul / an-text title / data-src 新规则
    private static void searchCard(Activity activity, LinearLayout content, String data) {
        String marker = "<ul class=\"list-inline an-ul\" style=\"margin-top:20px;\">";
        if (!data.contains(marker)) {
            return;
        }
        String block = extract(data, Pattern.quote(marker) + "(.*?)</ul>");
        if (block.isEmpty()) {
            return;
        }
        FlexboxLayout flexboxLayout = new FlexboxLayout(activity);
        flexboxLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        flexboxLayout.setFlexDirection(0);
        flexboxLayout.setJustifyContent(0);
        flexboxLayout.setAlignItems(2);
        flexboxLayout.setFlexWrap(1);
        String[] items = block.split("<li>");
        for (int i = 1; i < items.length; i++) {
            String item = items[i];
            if (item.isEmpty()) {
                continue;
            }
            try {
                final String imageUrl = domain + extract(item, "(?s).*data-src=\"([^\"]*)\".*");
                final String link = domain + extract(item, "(?s).*href=\"([^\"]*)\".*");
                String title = String.valueOf(Html.fromHtml(extract(item, "(?s).*<div class=\"an-text\" title=\"([^\"]*)\".*")));
                View view = LayoutInflater.from(activity).inflate(R.layout.dashboard_anime_card, flexboxLayout, false);
                x.image().bind((ImageView) view.findViewById(R.id.imageView), imageUrl);
                ((TextView) view.findViewById(R.id.descriptionTextView)).setText(title);
                view.findViewById(R.id.relativeLayout).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        activity.startActivity(new Intent(activity, BrowserActivity.class).putExtra("url", link).putExtra("title", activity.getResources().getString(R.string.mikan_project)));
                    }
                });
                flexboxLayout.addView(view);
            } catch (Exception ignored) {
            }
        }
        content.addView(flexboxLayout);
    }

    // 取第一个正则捕获组；用 find() 避免贪婪前缀吞掉同段中的多个匹配
    private static String extract(String input, String regex) {
        if (input == null) {
            return "";
        }
        Matcher matcher = Pattern.compile(regex, Pattern.DOTALL).matcher(input);
        if (matcher.find() && matcher.group(1) != null) {
            return matcher.group(1);
        }
        return "";
    }
}
