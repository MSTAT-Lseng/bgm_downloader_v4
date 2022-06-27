package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayout;

import org.jsoup.Jsoup;
import org.xutils.common.util.DensityUtil;
import org.xutils.image.ImageOptions;
import org.xutils.x;

import java.io.IOException;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import m20.bgm.downloader.utils.WaitingWatchUtils;
import m20.bgm.downloader.utils.WidgetUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class Dmd55DetailsActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dmd55_details);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String name = getIntent().getStringExtra("name"); // 番剧名称
        String image = getIntent().getStringExtra("image"); // 番剧图像
        String introduce = getIntent().getStringExtra("introduce"); // 番剧介绍
        String url = getIntent().getStringExtra("url"); // 番剧 URL

        ((TextView) findViewById(R.id.details_bgmtitle)).setText(name); // 设置名称
        ((TextView) findViewById(R.id.details_bgminfo)).setText(introduce); // 设置详细信息

        x.image().bind(((ImageView) findViewById(R.id.details_bgmimage)), image, new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5)).build()); // 设置番剧图像
        OkHttpClient imageHttpClient = new OkHttpClient();
        final Request imageRequest = new Request.Builder()
                .url(image)
                .build();
        Call imageCall = imageHttpClient.newCall(imageRequest);
        imageCall.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("image_load", e.toString());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                byte[] imageData = response.body().bytes(); // 图像 byte
                Dmd55DetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(Dmd55DetailsActivity.this)) {
                            WidgetUtils.setBgmInfoBackgroundDark(imageData, (LinearLayout) findViewById(R.id.details_bgminfo_frame));
                        } else {
                            WidgetUtils.setBgmInfoBackground(imageData, (LinearLayout) findViewById(R.id.details_bgminfo_frame));
                        }
                    }
                });
            }
        });

        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(url)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Dmd55DetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据
                Dmd55DetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏加载提示
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息
                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表

                        try {
                            // 加载完整标题
                            ((TextView) findViewById(R.id.details_bgmtitle)).setText(Jsoup.parse(data).getElementsByClass("info-title").first().text());
                            // 加载剧情
                            String bgm_info = Jsoup.parse(data).getElementsByClass("des").first().text();
                            ((TextView) findViewById(R.id.details_introduce_content)).setText(bgm_info); // 设置文本
                            ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Log.e("dmd55_bgminfo", e.toString());
                        }

                        try {
                            // 加载剧集
                            // 加载播放线路
                            String epxl = data.substring(data.indexOf("<div class=\"tabs from-tabs\">"), data.indexOf("<div class=\"tabs-list current-tab\">"));
                            String[] epx = epxl.split("<label");

                            // 加载播放地址
                            String epxf = data.substring(data.indexOf("<div class=\"tabs-list current-tab\">"), data.indexOf("<div class=\"list0\"></div><div class=\"a960_index\"></div><div class=\"des_box\">"));
                            String[] epxs = epxf.split("<div class=\"tabs-list");

                             for (int xl = 1; xl < epx.length; xl++) {
                                 // 播放列表标题
                                 String title = "线路" + xl;
                                 TextView textView = new TextView(Dmd55DetailsActivity.this);
                                 textView.setText(title);
                                 if (UIUtils.isDarkMode(Dmd55DetailsActivity.this)) {
                                     textView.setTextColor(getResources().getColor(R.color.grey_400));
                                 } else {
                                     textView.setTextColor(getResources().getColor(R.color.grey_800));
                                 }
                                 textView.setTextSize(15);
                                 textView.setPadding(0, 0, 0, 15);

                                 ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                                 FlexboxLayout flexboxLayout = new FlexboxLayout(Dmd55DetailsActivity.this);
                                 flexboxLayout.setPadding(0, 0, 0, 35);
                                 flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                                 String[] epi = epxs[xl].split("<li>");
                                 for (int ep = 1; ep < epi.length; ep++) {
                                     String epdata = epi[ep];
                                     // 剧集链接
                                     String eplink = UrlUtils.pathConvert(epdata.substring(epdata.indexOf("<a href=\"") + "<a href=\"".length(), epdata.indexOf("\" target=\"_blank\">")), "www.dmd85.com", "http");
                                     // 剧集名称
                                     String epname = Jsoup.parse(epdata).getElementsByTag("a").first().text();

                                     Button button = new Button(Dmd55DetailsActivity.this);
                                     button.setText(epname);
                                     if (UIUtils.isDarkMode(Dmd55DetailsActivity.this)) {
                                         button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                         button.setTextColor(getResources().getColor(R.color.grey_400));
                                     }
                                     button.setOnLongClickListener(new View.OnLongClickListener() {
                                         @Override
                                         public boolean onLongClick(View v) {
                                             // 稍后再看功能适配
                                             final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                             AlertDialog.Builder items = new AlertDialog.Builder(Dmd55DetailsActivity.this);
                                             items.setTitle("选择操作");
                                             items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                                 @Override
                                                 public void onClick(DialogInterface dialog, int which) {
                                                     if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                         IntentUtils.openUrl(eplink, Dmd55DetailsActivity.this); // 用浏览器打开
                                                     } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                         //添加到稍后再看
                                                         double id_random = Math.random();
                                                         String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "动漫岛", name + " " + button.getText(), eplink);
                                                         new WaitingWatchUtils().insertKeyword(pkgdata, Dmd55DetailsActivity.this);
                                                         Toast.makeText(Dmd55DetailsActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
                                                     }
                                                 }
                                             });
                                             items.create().show();

                                             return true;
                                         }
                                     });
                                     button.setOnClickListener(new View.OnClickListener() {
                                         @Override
                                         public void onClick(View v) {
                                             startActivity(new Intent(Dmd55DetailsActivity.this, Dmd55ViewActivity.class).putExtra("url", eplink)); // 打开剧集页面
                                         }
                                     });

                                     flexboxLayout.addView(button);
                                 }

                                 ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout);
                             }

                        } catch (Exception e) {
                            Log.e("dmd55_loadep", e.toString());
                        }
                    }
                });
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏

            ((TextView) findViewById(R.id.details_loading)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.bgmintro)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.details_introduce_content)).setTextColor(getResources().getColor(R.color.grey_600));
            ((TextView) findViewById(R.id.details_bgmtitle)).setTextColor(getResources().getColor(R.color.grey_200));
            ((TextView) findViewById(R.id.details_bgminfo)).setTextColor(getResources().getColor(R.color.grey_300));

        }

    }
}
