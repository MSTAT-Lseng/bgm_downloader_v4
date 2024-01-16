package m20.bgm.downloader.v4.dashboard.libvio;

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
import android.widget.Toast;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import m20.bgm.downloader.v4.AnthologyPageActivity;
import m20.bgm.downloader.v4.BrowserActivity;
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

public class LibvioSearch {
    // 搜索域名；分集页播放地址拼接也依赖此字段
    public static String domain = "https://www.libvio.me";

    public static void search(Activity activity, String keyword, int page, SettingsManager settingsManager) throws UnsupportedEncodingException {
        // 路径占位横线同 Dmxq 系；必须带用户保存的 libvio_cookie，且用 baseUrl 记住完整请求地址供校验回跳
        String str = domain + "/search/" + URLEncoder.encode(keyword, "UTF-8") + "----------" + page + "---.html";
        new OkHttpClient().newCall(new Request.Builder().url(str).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).addHeader("Cookie", settingsManager.getValue("libvio_cookie", "")).build()).enqueue(new LibvioSearchCallback(activity, str, settingsManager, page, keyword));
    }

    static class LibvioSearchCallback implements Callback {
        final Activity val$activity;
        final String val$baseUrl;
        final String val$keyword;
        final int val$page;
        final SettingsManager val$settingsManager;

        LibvioSearchCallback(final Activity val$activity, final String val$baseUrl, final SettingsManager val$settingsManager, final int val$page, final String val$keyword) {
            this.val$activity = val$activity;
            this.val$baseUrl = val$baseUrl;
            this.val$settingsManager = val$settingsManager;
            this.val$page = val$page;
            this.val$keyword = val$keyword;
        }

        @Override
        public void onFailure(Call call, final IOException e) {
            this.val$activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Search.loadSearchEmpty(LibvioSearchCallback.this.val$activity, ((String) LibvioSearchCallback.this.val$activity.getResources().getText(R.string.load_failed)) + e);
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
                        LinearLayout linearLayout = (LinearLayout) LibvioSearchCallback.this.val$activity.findViewById(R.id.search_linear);
                        // 反爬：命中安全检测页就跳浏览器过验证，再回跳本搜索地址
                        if (strString.contains("正在进行浏览器安全检测")) {
                            Toast.makeText(LibvioSearchCallback.this.val$activity, LibvioSearchCallback.this.val$activity.getResources().getText(R.string.request_security_check), 0).show();
                            LibvioSearchCallback.this.val$activity.startActivity(new Intent(LibvioSearchCallback.this.val$activity, (Class<?>) BrowserActivity.class).putExtra("url", LibvioSearchCallback.this.val$baseUrl).putExtra("title", "Check").putExtra("libvio_cookie_check", true));
                            LibvioSearchCallback.this.val$activity.finish();
                            return;
                        }
                        // 站点对搜索频率有限制，命中提示直接报错
                        if (strString.contains("请不要频繁操作，搜索时间")) {
                            Search.loadSearchEmpty(LibvioSearchCallback.this.val$activity, (String) LibvioSearchCallback.this.val$activity.getResources().getText(R.string.search_interval_too_short));
                            return;
                        }
                        // 结果卡片按 stui-vodlist__box 切分，不足两段即无结果
                        String[] strArrSplit = strString.split("<div class=\"stui-vodlist__box\">");
                        if (strArrSplit.length < 2) {
                            Search.loadSearchEmpty(LibvioSearchCallback.this.val$activity, (String) LibvioSearchCallback.this.val$activity.getResources().getText(R.string.no_search_results));
                        } else {
                            linearLayout.removeAllViews();
                            for (int i = 1; i < strArrSplit.length; i++) {
                                Document document = Jsoup.parse(strArrSplit[i]);
                                String strText = document.getElementsByClass("title text-overflow").get(0).text();
                                // 副标题用右上角角标（如"更新至第X集"）
                                String strText2 = document.getElementsByClass("pic-text text-right").get(0).text();
                                String str = strArrSplit[i];
                                // 封面取 data-original，而非 src
                                String strSubstring = str.substring(str.indexOf("data-original=\"") + 15);
                                String strSubstring2 = strSubstring.substring(0, strSubstring.indexOf("\""));
                                final String strAttr = document.getElementsByTag("a").get(0).attr("href");
                                View viewInflate = LayoutInflater.from(LibvioSearchCallback.this.val$activity).inflate(R.layout.dashboard_anime_item, (ViewGroup) null);
                                ((TextView) viewInflate.findViewById(R.id.bigTitleTextView)).setText(strText);
                                ((TextView) viewInflate.findViewById(R.id.smallTitleTextView)).setText(strText2);
                                x.image().bind((ImageView) viewInflate.findViewById(R.id.imageView), strSubstring2, new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5.0f)).build());
                                ((RelativeLayout) viewInflate.findViewById(R.id.relativeLayout)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        LibvioSearchCallback.this.val$activity.startActivity(new Intent(LibvioSearchCallback.this.val$activity, (Class<?>) AnthologyPageActivity.class).putExtra("use_dashboard", LibvioSearchCallback.this.val$settingsManager.getValue("use_dashboard", "")).putExtra("url", LibvioSearch.domain + strAttr));
                                    }
                                });
                                int i2 = (int) ((1 * LibvioSearchCallback.this.val$activity.getResources().getDisplayMetrics().density) + 0.5f);
                                LinearLayout linearLayout2 = new LinearLayout(LibvioSearchCallback.this.val$activity);
                                linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(-1, i2));
                                linearLayout2.setBackgroundColor(LibvioSearchCallback.this.val$activity.getResources().getColor(R.color.dividing_line_deep_color));
                                linearLayout.addView(viewInflate);
                                linearLayout.addView(linearLayout2);
                            }
                        }
                        // 末页页码从"尾页"链接的 URL 里取 ---.html 前的三位数字并去掉占位横线
                        if (strString.contains("\">尾页</a></li>")) {
                            String str2 = strString;
                            Search.showPageSpinner(LibvioSearchCallback.this.val$activity, Integer.parseInt(str2.substring(str2.indexOf("---.html\">尾页</a></li>") - 3, strString.indexOf("---.html\">尾页</a></li>")).replaceAll("-", "")), LibvioSearchCallback.this.val$page).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {
                                }

                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                    int iIntValue = ((Integer) parent.getItemAtPosition(position)).intValue();
                                    if (iIntValue != LibvioSearchCallback.this.val$page) {
                                        Search.loadSearch(LibvioSearchCallback.this.val$activity, LibvioSearchCallback.this.val$keyword, LibvioSearchCallback.this.val$settingsManager.getValue("use_dashboard", ""), LibvioSearchCallback.this.val$settingsManager, iIntValue);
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
