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
                this.val$activity.runOnUiThread(new MikanResultUiRunnable(response.body().string()));
            } catch (Exception unused) {
            }
        }

        class MikanResultUiRunnable implements Runnable {
            final String val$data;

            MikanResultUiRunnable(final String val$data) {
                this.val$data = val$data;
            }

            @Override
            public void run() {
                LinearLayout linearLayout = (LinearLayout) MikanSearchCallback.this.val$activity.findViewById(R.id.search_linear);
                // 站点以"找不到对应结果"文案表示空结果
                if (this.val$data.contains("找不到对应结果")) {
                    Search.loadSearchEmpty(MikanSearchCallback.this.val$activity, (String) MikanSearchCallback.this.val$activity.getResources().getText(R.string.no_search_results));
                    return;
                }
                linearLayout.removeAllViews();
                String str = "<a href=\"";
                String str2 = "\"";
                int r9 = 0;
                // 第一段：番剧卡片区。按 <li> 切分，依次取 title 作标题、data-src 作封面、href 作详情链接
                if (this.val$data.contains("<ul class=\"list-inline an-ul\" style=\"margin-top:20px;\">")) {
                    String str3 = this.val$data;
                    String strSubstring = str3.substring(str3.indexOf("<ul class=\"list-inline an-ul\" style=\"margin-top:20px;\">"));
                    String strSubstring2 = strSubstring.substring(0, strSubstring.indexOf("</ul>"));
                    FlexboxLayout flexboxLayout = new FlexboxLayout(MikanSearchCallback.this.val$activity);
                    flexboxLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
                    flexboxLayout.setFlexDirection(0);
                    flexboxLayout.setJustifyContent(0);
                    flexboxLayout.setAlignItems(2);
                    flexboxLayout.setFlexWrap(1);
                    String[] strArrSplit = strSubstring2.split("<li>");
                    int i = 1;
                    while (i < strArrSplit.length) {
                        String str4 = strArrSplit[i];
                        String strSubstring3 = str4.substring(str4.indexOf(" title=\"") + 8);
                        String strValueOf = String.valueOf(Html.fromHtml(strSubstring3.substring(r9, strSubstring3.indexOf("\""))));
                        String str5 = strArrSplit[i];
                        String strSubstring4 = str5.substring(str5.indexOf("<span data-src=\"") + 16);
                        String strSubstring5 = strSubstring4.substring(r9, strSubstring4.indexOf("\""));
                        String str6 = strArrSplit[i];
                        String strSubstring6 = str6.substring(str6.indexOf("<a href=\"") + 9);
                        final String strSubstring7 = strSubstring6.substring(r9, strSubstring6.indexOf("\""));
                        View viewInflate = LayoutInflater.from(MikanSearchCallback.this.val$activity).inflate(R.layout.dashboard_anime_card, flexboxLayout, false);
                        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.imageView);
                        TextView textView = (TextView) viewInflate.findViewById(R.id.descriptionTextView);
                        x.image().bind(imageView, MikanSearch.domain + strSubstring5);
                        textView.setText(strValueOf);
                        viewInflate.findViewById(R.id.relativeLayout).setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                MikanSearchCallback.this.val$activity.startActivity(new Intent(MikanSearchCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", MikanSearch.domain + strSubstring7).putExtra("title", MikanSearchCallback.this.val$activity.getResources().getString(R.string.mikan_project)));
                            }
                        });
                        flexboxLayout.addView(viewInflate);
                        i++;
                        r9 = 0;
                    }
                    linearLayout.addView(flexboxLayout);
                }
                // 第二段：种子结果区。按 <tr class=js-search-results-row> 切分，取磁力标题、详情链接、td 元信息
                String[] strArrSplit2 = this.val$data.split("<tr class=\"js-search-results-row\"");
                int i2 = 1;
                while (i2 < strArrSplit2.length) {
                    String str7 = strArrSplit2[i2];
                    String strSubstring8 = str7.substring(str7.indexOf("class=\"magnet-link-wrap\">") + 25);
                    final String strValueOf2 = String.valueOf(Html.fromHtml(strSubstring8.substring(0, strSubstring8.indexOf("</a>"))));
                    String str8 = strArrSplit2[i2];
                    String strSubstring9 = str8.substring(str8.indexOf(str) + 9);
                    final String strSubstring10 = strSubstring9.substring(0, strSubstring9.indexOf(str2));
                    String str9 = strArrSplit2[i2].split("<td>")[2];
                    String strSubstring11 = str9.substring(0, str9.indexOf("</td>"));
                    String str10 = strArrSplit2[i2].split("<td>")[3];
                    String strSubstring12 = str10.substring(0, str10.indexOf("</td>"));
                    String str11 = strArrSplit2[i2].split("<td>")[4];
                    final String strSubstring13 = str11.substring(str11.indexOf(str) + 9, str11.indexOf("\">"));
                    TextView textView2 = new TextView(MikanSearchCallback.this.val$activity);
                    textView2.setTextColor(MikanSearchCallback.this.val$activity.getResources().getColor(R.color.textcolor));
                    textView2.setText(strValueOf2);
                    TextView textView3 = new TextView(MikanSearchCallback.this.val$activity);
                    textView3.setPadding(0, 15, 0, 0);
                    textView3.setTextColor(MikanSearchCallback.this.val$activity.getResources().getColor(R.color.summary_textcolor));
                    textView3.setText(strSubstring11 + "    " + strSubstring12);
                    LinearLayout linearLayout2 = new LinearLayout(MikanSearchCallback.this.val$activity);
                    float f = MikanSearchCallback.this.val$activity.getResources().getDisplayMetrics().density;
                    int i3 = (int) ((15 * f) + 0.5f);
                    int i4 = (int) ((20 * f) + 0.5f);
                    String[] strArr = strArrSplit2;
                    int i5 = (int) ((1 * f) + 0.5f);
                    TypedValue typedValue = new TypedValue();
                    String str12 = str;
                    MikanSearchCallback.this.val$activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true);
                    int i6 = typedValue.resourceId;
                    linearLayout2.setPadding(i4, i3, i4, i3);
                    linearLayout2.setOrientation(1);
                    linearLayout2.addView(textView2);
                    linearLayout2.setBackgroundResource(i6);
                    linearLayout2.addView(textView3);
                    linearLayout2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            AlertDialog.Builder builder = new AlertDialog.Builder(MikanSearchCallback.this.val$activity);
                            builder.setTitle(MikanSearchCallback.this.val$activity.getResources().getText(R.string.select_action)).setMessage(MikanSearchCallback.this.val$activity.getResources().getText(R.string.select_action_summary)).setNegativeButton(MikanSearchCallback.this.val$activity.getResources().getText(R.string.view_info), new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // 查看信息：详情链接去掉 .torrent 后缀交给浏览器
                                    MikanSearchCallback.this.val$activity.startActivity(new Intent(MikanSearchCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", (MikanSearch.domain + strSubstring10).replace(".torrent", "")).putExtra("title", MikanSearchCallback.this.val$activity.getResources().getString(R.string.mikan_project)));
                                    dialog.dismiss();
                                }
                            }).setPositiveButton(MikanSearchCallback.this.val$activity.getResources().getText(R.string.download_torrent), new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // 下载种子：以磁力标题命名 .torrent 文件
                                    Download.downloadFile(MikanSearchCallback.this.val$activity, MikanSearch.domain + strSubstring13, strValueOf2 + ".torrent", MikanSearch.domain + strSubstring13);
                                    Snackbar.make(MikanSearchCallback.this.val$activity.getWindow().getDecorView(), MikanSearchCallback.this.val$activity.getResources().getString(R.string.torrent_download_is_starting), -1).show();
                                    dialog.dismiss();
                                }
                            });
                            builder.create().show();
                        }
                    });
                    LinearLayout linearLayout3 = new LinearLayout(MikanSearchCallback.this.val$activity);
                    linearLayout3.setLayoutParams(new LinearLayout.LayoutParams(-1, i5));
                    linearLayout3.setBackgroundColor(MikanSearchCallback.this.val$activity.getResources().getColor(R.color.dividing_line_deep_color));
                    linearLayout.addView(linearLayout2);
                    linearLayout.addView(linearLayout3);
                    i2++;
                    strArrSplit2 = strArr;
                    str = str12;
                    str2 = str2;
                }
            }
        }
    }
}
