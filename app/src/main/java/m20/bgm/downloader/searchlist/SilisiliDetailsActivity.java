package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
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
import org.jsoup.nodes.Document;
import org.jsoup.safety.Whitelist;
import org.xutils.common.util.DensityUtil;
import org.xutils.image.ImageOptions;
import org.xutils.x;

import java.io.IOException;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.MainActivity;
import m20.bgm.downloader.R;
import m20.bgm.downloader.activities.WaitingWatchActivity;
import m20.bgm.downloader.customsi.AddCustomSearchIndexActivity;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.ContentPlayerActivity;
import m20.bgm.downloader.utils.CustomSIUtils;
import m20.bgm.downloader.utils.FastBlur;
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

public class SilisiliDetailsActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_silisili_details);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 返回页面
            }
        });

        // 获取番剧信息传参
        String bgm_name = getIntent().getStringExtra("name"); // 番剧名称
        String bgm_image = getIntent().getStringExtra("image"); // 番剧图像
        String bgm_info = getIntent().getStringExtra("info"); // 番剧详细信息
        String bgm_url = getIntent().getStringExtra("url"); // 番剧链接
        String bgm_introduce = getIntent().getStringExtra("introduce"); // 番剧介绍

        ((TextView) findViewById(R.id.details_bgmtitle)).setText(bgm_name); // 设置名称
        ((TextView) findViewById(R.id.details_bgminfo)).setText(bgm_info); // 设置详细信息

        x.image().bind(((ImageView) findViewById(R.id.details_bgmimage)), bgm_image, new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5)).build()); // 设置番剧图像
        OkHttpClient imageHttpClient = new OkHttpClient();
        final Request imageRequest = new Request.Builder()
                .url(bgm_image)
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
                SilisiliDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(SilisiliDetailsActivity.this)) {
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
                .url(bgm_url)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                SilisiliDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据
                SilisiliDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏加载提示
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息

                        // 番剧介绍加载
                        try {
                            ((TextView) findViewById(R.id.details_introduce_content)).setText(bgm_introduce); // 设置文本
                            ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Log.e("silisili_introduce", e.toString());
                        }
                        // 分集剧情加载
                        try {
                            String[] channelList = data.split("<div class=\"play-pannel-box\">");
                            for (int chlist = 1; chlist < channelList.length; chlist++) {
                                String channelData = channelList[chlist];

                                String channelName = Jsoup.parse("<p id=\"name\">" + channelData.substring(channelData.indexOf("<span class=\"nore text-muted pull-right\">") + "<span class=\"nore text-muted pull-right\">".length(), channelData.indexOf("</span>")) + "</p>").getElementById("name").text();
                                TextView textView = new TextView(SilisiliDetailsActivity.this);
                                textView.setText(channelName);
                                textView.setPadding(0, 0, 20, 20);
                                if (UIUtils.isDarkMode(SilisiliDetailsActivity.this)) {
                                    textView.setTextColor(getResources().getColor(R.color.grey_400));
                                } else {
                                    textView.setTextColor(getResources().getColor(R.color.grey_800));
                                }
                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                                FlexboxLayout flexboxLayout = new FlexboxLayout(SilisiliDetailsActivity.this);
                                flexboxLayout.setPadding(0, 0, 0, 35);
                                flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                                String[] playList = channelData.split("<li ><a href=\"");
                                for (int plist = 1; plist < (playList.length - 3); plist++) {
                                    String playData = playList[plist];
                                    String playName = Jsoup.parse("<p id=\"name\">" + playData.substring(playData.indexOf("class=\"vo_al\">") + "class=\"vo_al\">".length(), playData.indexOf("</a></li>")) + "</p>").getElementById("name").text();
                                    String playLink = UrlUtils.pathConvert(playData.substring(0, playData.indexOf("\" class=\"vo_al\"")), "www.silisili.tv", "http");

                                    Button button = new Button(SilisiliDetailsActivity.this);
                                    if (UIUtils.isDarkMode(SilisiliDetailsActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setText(playName); // 设置文本
                                    button.setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {

                                            // 稍后再看功能适配
                                            final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                            AlertDialog.Builder items = new AlertDialog.Builder(SilisiliDetailsActivity.this);
                                            items.setTitle("选择操作");
                                            items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int which) {
                                                    if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                        IntentUtils.openUrl(playLink, SilisiliDetailsActivity.this); // 用浏览器打开
                                                    } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                        //添加到稍后再看
                                                        double id_random = Math.random();
                                                        String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "嘶哩嘶哩", bgm_name + " " + button.getText(), playLink);
                                                        new WaitingWatchUtils().insertKeyword(pkgdata, SilisiliDetailsActivity.this);
                                                        Toast.makeText(SilisiliDetailsActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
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
                                            startActivity(new Intent(SilisiliDetailsActivity.this, ContentPlayerActivity.class).putExtra("play_url", playLink).putExtra("module_name", "silisili").putExtra("module_type", "{PARAM_JS_CODE}" + "_bgd_function(function(){" +
                                                    "document.getElementsByClassName('conch-headwrap conch-hasconch hl-hide-sm')[0].style.display = 'none';" +
                                                    "document.getElementsByClassName('hl-player-notice hl-this-box hl-text-white')[0].style.display = 'none';" +
                                                    "document.getElementsByClassName('hl-setups-op')[0].style.display = 'none';" +
                                                    "document.getElementsByClassName('hl-col-xs-12 hl-playinfo-wrap')[0].style.display = 'none';" +
                                                    "document.getElementsByClassName('hl-col-xs-12 hl-col-md-30w hl-col-lg-3 hl-playside-wrap')[0].style.display = 'none';" +
                                                    "document.getElementsByClassName('conch-ctwrap hl-pa0')[0].style.display = 'none';" +
                                                    "document.getElementById('conch-footer').style.display = 'none';" +
                                                    "document.getElementById('conch-header').style.display = 'none';" +
                                                    "});")); // 打开剧集页面
                                        }
                                    });

                                    flexboxLayout.addView(button); // 添加剧集
                                }

                                if (chlist == 1) {
                                    ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表
                                }
                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout); // 添加剧集列表*/

                            }

                        } catch (Exception e) {
                            Log.e("silisili_playlist", e.toString());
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

    // 解析嘶哩嘶哩播放器数据，传参原始数据
    public static String parseSilisiliPlayerLink(String data) {
        return data.substring(data.indexOf("<iframe src=\"") + "<iframe src=\"".length(), data.lastIndexOf("\" frameborder=\"0\" border=\"0\" marginwidth=\"0\"")); // 视频页面链接
    }

}
