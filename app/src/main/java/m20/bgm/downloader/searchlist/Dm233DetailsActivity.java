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

public class Dm233DetailsActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dfys6_details);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String url = getIntent().getStringExtra("url"); // URL 传参
        String name = getIntent().getStringExtra("name"); // 番剧名称传参
        String image = getIntent().getStringExtra("image"); // 番剧图像传参

        String waitingName = name;

        ((TextView) findViewById(R.id.details_bgmtitle)).setText(name); // 设置名称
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
                Dm233DetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(Dm233DetailsActivity.this)) {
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
                Dm233DetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();

                Dm233DetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏正在加载提示
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息

                        String bgm_introduce = Jsoup.parse(data).getElementById("box").text().replace("简介：", ""); // 番剧介绍
                        ((TextView) findViewById(R.id.details_introduce_content)).setText(bgm_introduce); // 设置番剧介绍
                        ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE); // 显示番剧介绍

                        // 番剧信息
                        String info = Jsoup.parse(data).getElementsByClass("anime_info").first().text().replace("动画信息 ", "");
                        ((TextView) findViewById(R.id.details_bgminfo)).setText(info); // 设置详细信息

                        int pl_num = 1;

                        // 播放线路
                        String playframe = data.substring(data.indexOf("<div class=\"play-px\">"), data.indexOf("<script id=\"DEF_PLAYINDEX\">"));
                        String[] playline = playframe.split("<div class=\"ol-content ");
                        for (int pl = 1; pl < playline.length; pl++) {
                            String pl_data = playline[pl];
                            // 判断线路是否有内容
                            if (pl_data.contains("<li>")) {
                                // 线路有内容
                                TextView textView = new TextView(Dm233DetailsActivity.this);
                                textView.setText("播放线路 " + pl_num);
                                if (UIUtils.isDarkMode(Dm233DetailsActivity.this)) {
                                    textView.setTextColor(getResources().getColor(R.color.grey_400));
                                } else {
                                    textView.setTextColor(getResources().getColor(R.color.grey_800));
                                }
                                textView.setTextSize(15);
                                textView.setPadding(0,0,0,15);
                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                                String[] plist = pl_data.split("<li>");

                                FlexboxLayout flexboxLayout = new FlexboxLayout(Dm233DetailsActivity.this);
                                flexboxLayout.setPadding(0, 0, 0, 35);
                                flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                                for (int pli = 1; pli < plist.length; pli++) {
                                    String plist_info = plist[pli];
                                    // 剧集链接
                                    String link = UrlUtils.pathConvert(plist_info.substring(plist_info.indexOf("<a href=\"") + "<a href=\"".length(), plist_info.indexOf("\" title=\"")), "www.dm233.cc", "https");
                                    // 剧集名称
                                    String name = "";
                                    if (pl_data.contains("class=\"eplist-normal\"")) {
                                        name = Jsoup.parse("<p id=\"name\">" + plist_info.substring(plist_info.indexOf("<span>") + "<span>".length(), plist_info.indexOf("</span>")) + "</p>").getElementById("name").text();
                                    } else {
                                        name = Jsoup.parse("<p id=\"name\">" + plist_info.substring(plist_info.indexOf("<p>") + "<p>".length(), plist_info.indexOf("</p>")) + "</p>").getElementById("name").text();
                                    }

                                    Button button = new Button(Dm233DetailsActivity.this);
                                    button.setText(name);
                                    if (UIUtils.isDarkMode(Dm233DetailsActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            // 稍后再看功能适配
                                            final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                            AlertDialog.Builder items = new AlertDialog.Builder(Dm233DetailsActivity.this);
                                            items.setTitle("选择操作");
                                            items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int which) {
                                                    if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                        IntentUtils.openUrl(link, Dm233DetailsActivity.this); // 打开链接
                                                    } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                        //添加到稍后再看
                                                        double id_random = Math.random();
                                                        String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "233动漫网", waitingName + " " + button.getText(), link);
                                                        new WaitingWatchUtils().insertKeyword(pkgdata, Dm233DetailsActivity.this);
                                                        Toast.makeText(Dm233DetailsActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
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
                                            startActivity(new Intent(Dm233DetailsActivity.this, Dm233ViewActivity.class).putExtra("url", link));
                                        }
                                    });
                                    flexboxLayout.addView(button);
                                }
                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout);

                                pl_num = pl_num + 1;// 更新线路号
                            }
                        }

                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表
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
