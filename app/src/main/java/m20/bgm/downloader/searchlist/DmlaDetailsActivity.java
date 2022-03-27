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

public class DmlaDetailsActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dmla_details);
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
                DmlaDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(DmlaDetailsActivity.this)) {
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
                DmlaDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据

                DmlaDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏加载提示
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息
                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表

                        // 剧情简介
                        String BgmIntroduce = "";
                        try {
                            String BgmIntroduceFrame = data.substring(data.indexOf("<div class=\"stui-pannel stui-pannel-bg clearfix\" id=\"desc\">") + "<div class=\"stui-pannel stui-pannel-bg clearfix\" id=\"desc\">".length(), data.indexOf("<!-- 剧情简介-->"));
                            BgmIntroduce = Jsoup.parse(BgmIntroduceFrame.substring(BgmIntroduceFrame.indexOf("<div class=\"stui-pannel_bd\">") + "<div class=\"stui-pannel_bd\">".length(), BgmIntroduceFrame.indexOf("<span style=\"color:#AAAAAA;font-family:&quot;background-color:#FFFFFF;\">"))).getElementsByTag("p").first().text();
                        } catch (Exception e) {
                            BgmIntroduce = "加载剧集简介失败";
                        }
                        ((TextView) findViewById(R.id.details_introduce_content)).setText(BgmIntroduce); // 设置文本
                        ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE);

                        // 加载剧集
                        try {

                            // 线路解析
                            String playChannelFrame = data.substring(data.indexOf("<ul class=\"nav nav-tabs  pull-right\">"), data.indexOf("<div class=\"tab-content stui-pannel_bd col-pd clearfix\">"));
                            String[] playChannel = playChannelFrame.split("<li >");

                            String playAddressFrame = data.substring(data.indexOf("<div class=\"tab-content stui-pannel_bd col-pd clearfix\">"), data.indexOf("<!-- 播放地址-->"));
                            String[] playAddress = playAddressFrame.split("\" class=\"tab-pane fade in clearfix\">");

                            for (int playChan = 0; playChan < playChannel.length; playChan++) {
                                FlexboxLayout flexboxLayout = new FlexboxLayout(DmlaDetailsActivity.this);
                                flexboxLayout.setPadding(0, 0, 0, 35);
                                flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                                String currentPlayAddress = playAddress[playChan]; // 当前播放剧集列表
                                String currentPlay[] = currentPlayAddress.split("<li >");

                                String playChannelNameData = playChannel[playChan];
                                String playChannelName = Jsoup.parse(playChannelNameData).getElementsByTag("a").first().text(); // 播放渠道名称

                                // 播放列表标题
                                TextView textView = new TextView(DmlaDetailsActivity.this);
                                textView.setText(playChannelName);
                                if (UIUtils.isDarkMode(DmlaDetailsActivity.this)) {
                                    textView.setTextColor(getResources().getColor(R.color.grey_400));
                                } else {
                                    textView.setTextColor(getResources().getColor(R.color.grey_800));
                                }
                                textView.setTextSize(15);
                                textView.setPadding(0, 0, 0, 15);
                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                                // 解析播放剧集列表
                                for (int i = 1; i < currentPlay.length; i++) {
                                    String playDetails = currentPlay[i];

                                    String epname = Jsoup.parse(playDetails).getElementsByTag("a").first().text(); // 剧集名称
                                    String eplink = UrlUtils.pathConvert(playDetails.substring(playDetails.indexOf("<a href=\"") + "<a href=\"".length(), playDetails.indexOf("\">")), "www.dmla.cc", "http"); // 剧集链接

                                    Button button = new Button(DmlaDetailsActivity.this);
                                    button.setText(epname);
                                    if (UIUtils.isDarkMode(DmlaDetailsActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            IntentUtils.openUrl(eplink, DmlaDetailsActivity.this); // 用浏览器打开
                                            return true;
                                        }
                                    });

                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(DmlaDetailsActivity.this, DmlaViewActivity.class).putExtra("url", eplink)); // 打开剧集页面
                                        }
                                    });

                                    flexboxLayout.addView(button);

                                }

                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout);

                            }

                        } catch (Exception e) {
                            Toast.makeText(DmlaDetailsActivity.this, "加载剧集列表失败", Toast.LENGTH_SHORT).show();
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
