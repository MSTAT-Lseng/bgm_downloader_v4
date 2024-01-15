package m20.bgm.downloader.v4.dashboard.acgrip;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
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
import org.jsoup.Jsoup;

public class AcgRipSearch {
    // 搜索走 /page/N?term= 分页，关键词用 URLEncoder 按 UTF-8 编码后再拼接
    private static String domain = "https://acgrip.art";

    public static void search(Activity activity, String keyword, int page, SettingsManager settingsManager) throws UnsupportedEncodingException {
        new OkHttpClient().newCall(new Request.Builder().url(domain + "/page/" + page + "?term=" + URLEncoder.encode(keyword, "UTF-8")).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new AcgRipSearchCallback(activity, page, keyword, settingsManager));
    }

    static class AcgRipSearchCallback implements Callback {
        final Activity val$activity;
        final String val$keyword;
        final int val$page;
        final SettingsManager val$settingsManager;

        AcgRipSearchCallback(final Activity val$activity, final int val$page, final String val$keyword, final SettingsManager val$settingsManager) {
            this.val$activity = val$activity;
            this.val$page = val$page;
            this.val$keyword = val$keyword;
            this.val$settingsManager = val$settingsManager;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Search.loadSearchEmpty(AcgRipSearchCallback.this.val$activity, ((String) AcgRipSearchCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e);
                }
            });
        }

        @Override
        public void onResponse(Call call, Response response) throws IOException {
            try {
                this.val$activity.runOnUiThread(new AcgRipResultUiRunnable(response.body().string()));
            } catch (Exception unused) {
            }
        }

        class AcgRipResultUiRunnable implements Runnable {
            final String val$data;

            AcgRipResultUiRunnable(final String val$data) {
                this.val$data = val$data;
            }

            @Override
            public void run() {
                LinearLayout linearLayout = (LinearLayout) AcgRipSearchCallback.this.val$activity.findViewById(R.id.search_linear);
                // 以日期单元格作为每条记录的切分标记；不足两段视为无结果
                String[] strArrSplit = this.val$data.split("<td class=\"date hidden-xs hidden-sm\">");
                int i = 0;
                if (strArrSplit.length < 2) {
                    Search.loadSearchEmpty(AcgRipSearchCallback.this.val$activity, (String) AcgRipSearchCallback.this.val$activity.getResources().getText(R.string.no_search_results));
                } else {
                    linearLayout.removeAllViews();
                    int i2 = 1;
                    while (i2 < strArrSplit.length) {
                        // (?s) 让 . 跨行；各组依次取：上传者 / 发布时间 / 标题 / 文件大小 / 详情链接
                        String strReplaceAll = strArrSplit[i2].replaceAll("(?s).*<a href=\"/user/\\d+\">(.*?)</a>.*", "$1");
                        String strReplaceAll2 = strArrSplit[i2].replaceAll("(?s).*<time datetime=\".*?\">(.*?)</time>.*", "$1");
                        final String strReplaceAll3 = strArrSplit[i2].replaceAll("(?s).*<a href=\"/t/\\d+\">(.*?)</a>.*", "$1");
                        String strReplaceAll4 = strArrSplit[i2].replaceAll("(?s).*<td class=\"size\">(.*?)</td>.*", "$1");
                        final String strReplaceAll5 = strArrSplit[i2].replaceAll("(?s).*<a href=\"(.*?)\".*", "$1");
                        TextView textView = new TextView(AcgRipSearchCallback.this.val$activity);
                        textView.setTextColor(AcgRipSearchCallback.this.val$activity.getResources().getColor(R.color.textcolor));
                        textView.setText(strReplaceAll3);
                        TextView textView2 = new TextView(AcgRipSearchCallback.this.val$activity);
                        textView2.setPadding(i, 15, i, i);
                        textView2.setTextColor(AcgRipSearchCallback.this.val$activity.getResources().getColor(R.color.summary_textcolor));
                        textView2.setText(strReplaceAll + AcgRipSearchCallback.this.val$activity.getResources().getString(R.string.published_on_start) + strReplaceAll2 + AcgRipSearchCallback.this.val$activity.getResources().getString(R.string.published_on_end) + strReplaceAll4);
                        LinearLayout linearLayout2 = new LinearLayout(AcgRipSearchCallback.this.val$activity);
                        float f = AcgRipSearchCallback.this.val$activity.getResources().getDisplayMetrics().density;
                        int i3 = (int) ((15 * f) + 0.5f);
                        int i4 = (int) ((20 * f) + 0.5f);
                        TypedValue typedValue = new TypedValue();
                        AcgRipSearchCallback.this.val$activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true);
                        int i5 = typedValue.resourceId;
                        linearLayout2.setPadding(i4, i3, i4, i3);
                        linearLayout2.setOrientation(1);
                        linearLayout2.addView(textView);
                        linearLayout2.setBackgroundResource(i5);
                        linearLayout2.addView(textView2);
                        linearLayout2.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                AlertDialog.Builder builder = new AlertDialog.Builder(AcgRipSearchCallback.this.val$activity);
                                builder.setTitle(AcgRipSearchCallback.this.val$activity.getResources().getText(R.string.select_action)).setMessage(AcgRipSearchCallback.this.val$activity.getResources().getText(R.string.select_action_summary)).setNegativeButton(AcgRipSearchCallback.this.val$activity.getResources().getText(R.string.view_info), new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        // 查看详情：去掉 .torrent 后缀后交给浏览器打开
                                        AcgRipSearchCallback.this.val$activity.startActivity(new Intent(AcgRipSearchCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", (AcgRipSearch.domain + strReplaceAll5).replace(".torrent", "")).putExtra("title", AcgRipSearchCallback.this.val$activity.getResources().getString(R.string.acgrip)));
                                        dialog.dismiss();
                                    }
                                }).setPositiveButton(AcgRipSearchCallback.this.val$activity.getResources().getText(R.string.download_torrent), new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        Download.downloadFile(AcgRipSearchCallback.this.val$activity, AcgRipSearch.domain + strReplaceAll5, strReplaceAll3 + ".torrent", AcgRipSearch.domain + strReplaceAll5);
                                        Snackbar.make(AcgRipSearchCallback.this.val$activity.getWindow().getDecorView(), AcgRipSearchCallback.this.val$activity.getResources().getString(R.string.torrent_download_is_starting), -1).show();
                                        dialog.dismiss();
                                    }
                                });
                                builder.create().show();
                            }
                        });
                        LinearLayout linearLayout3 = new LinearLayout(AcgRipSearchCallback.this.val$activity);
                        linearLayout3.setLayoutParams(new LinearLayout.LayoutParams(-1, (int) ((1 * f) + 0.5f)));
                        linearLayout3.setBackgroundColor(AcgRipSearchCallback.this.val$activity.getResources().getColor(R.color.dividing_line_deep_color));
                        linearLayout.addView(linearLayout2);
                        linearLayout.addView(linearLayout3);
                        i2++;
                        i = 0;
                    }
                }
                // 存在"上一页"才显示翻页控件；末页页码从分页 <li> 中解析
                if (this.val$data.contains("上一页")) {
                    String str = this.val$data;
                    String strSubstring = str.substring(str.indexOf("<ul class=\"pagination pull-right\">"));
                    String[] strArrSplit2 = strSubstring.substring(0, strSubstring.indexOf("</li></ul>") + 10).split("<li");
                    Search.showPageSpinner(AcgRipSearchCallback.this.val$activity, Integer.parseInt(Jsoup.parse("<li" + strArrSplit2[strArrSplit2.length - 2]).text()), AcgRipSearchCallback.this.val$page).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                        }

                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            int iIntValue = ((Integer) parent.getItemAtPosition(position)).intValue();
                            if (iIntValue != AcgRipSearchCallback.this.val$page) {
                                Search.loadSearch(AcgRipSearchCallback.this.val$activity, AcgRipSearchCallback.this.val$keyword, AcgRipSearchCallback.this.val$settingsManager.getValue("use_dashboard", ""), AcgRipSearchCallback.this.val$settingsManager, iIntValue);
                            }
                        }
                    });
                }
            }
        }
    }
}
