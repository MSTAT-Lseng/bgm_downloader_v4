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

public class FengchedmDetailsActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_fengchedm_details);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String name = getIntent().getStringExtra("name");
        String image = getIntent().getStringExtra("image");
        String info = getIntent().getStringExtra("info");
        String url = getIntent().getStringExtra("url");

        ((TextView) findViewById(R.id.details_bgmtitle)).setText(name); // 设置名称
        ((TextView) findViewById(R.id.details_bgminfo)).setText(info); // 设置详细信息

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
                FengchedmDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(FengchedmDetailsActivity.this)) {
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
                FengchedmDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据
                FengchedmDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏加载提示
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息
                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表

                        try {
                            // 加载剧情
                            String bgm_info = Jsoup.parse(data.substring(data.indexOf("<span class=\"data\" style=\"display: none;\">"))).getElementsByClass("data").first().text();
                            ((TextView) findViewById(R.id.details_introduce_content)).setText(bgm_info); // 设置文本
                            ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Log.e("fengchedm_bgminfo", e.toString());
                        }

                        try {
                            // 加载剧集
                            String[] playlist = data.substring(data.indexOf("<a class=\"more sort-button pull-right\" href=\"javascript:;\"><i class=\"fa fa-sort-amount-asc\"></i>"), data.indexOf("<div class=\"tab-content myui-panel_bd\">")).split("<li>");
                            String[] playinfo = data.substring(data.indexOf("<!-- 剧情简介 -->"), data.indexOf("<!--播放列表 -->")).split("<div id=\"playlist");
                            for (int pl = 1; pl < playlist.length; pl++) {
                                String pl_info = playlist[pl];
                                String play_info = playinfo[pl];
                                FlexboxLayout flexboxLayout = new FlexboxLayout(FengchedmDetailsActivity.this);
                                flexboxLayout.setPadding(0, 0, 0, 35);
                                flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                                // 播放列表标题
                                TextView textView = new TextView(FengchedmDetailsActivity.this);
                                textView.setText(Jsoup.parse(pl_info).getElementsByTag("a").first().text());
                                if (UIUtils.isDarkMode(FengchedmDetailsActivity.this)) {
                                    textView.setTextColor(getResources().getColor(R.color.grey_400));
                                } else {
                                    textView.setTextColor(getResources().getColor(R.color.grey_800));
                                }
                                textView.setTextSize(15);
                                textView.setPadding(0, 0, 0, 15);
                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                                String[] epload = play_info.split("<li>");
                                for (int ep = 1; ep < epload.length; ep++) {
                                    String epname = Jsoup.parse(epload[ep]).getElementsByTag("a").first().text();
                                    String eplink = UrlUtils.pathConvert(epload[ep].substring(epload[ep].indexOf(" href='") + " href='".length(), epload[ep].indexOf("' target=\"")), "www.fengchedm.tv", "https");

                                    Button button = new Button(FengchedmDetailsActivity.this);
                                    button.setText(epname);
                                    if (UIUtils.isDarkMode(FengchedmDetailsActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            // 稍后再看功能适配
                                            final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                            AlertDialog.Builder items = new AlertDialog.Builder(FengchedmDetailsActivity.this);
                                            items.setTitle("选择操作");
                                            items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int which) {
                                                    if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                        IntentUtils.openUrl(eplink, FengchedmDetailsActivity.this); // 用浏览器打开
                                                    } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                        //添加到稍后再看
                                                        double id_random = Math.random();
                                                        String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "风车动漫", name + " " + button.getText(), eplink);
                                                        new WaitingWatchUtils().insertKeyword(pkgdata, FengchedmDetailsActivity.this);
                                                        Toast.makeText(FengchedmDetailsActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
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
                                            startActivity(new Intent(FengchedmDetailsActivity.this, FengchedmViewActivity.class).putExtra("url", eplink)); // 打开剧集页面
                                        }
                                    });

                                    flexboxLayout.addView(button);
                                }

                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout);
                            }

                            ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Log.e("fengchedm_loadep", e.toString());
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
