package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.BitmapDrawable;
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

import m20.bgm.downloader.Config;
import m20.bgm.downloader.MainActivity;
import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.ContentPlayerActivity;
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

public class ImomoeDetailsActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imomoe_details);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String bgm_url = getIntent().getStringExtra("url"); // 获取 URL 传参
        String bgm_name = getIntent().getStringExtra("name"); // 番剧名称
        String bgm_image = getIntent().getStringExtra("image"); // 番剧图像
        String bgm_info = getIntent().getStringExtra("info"); // 详细信息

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
                ImomoeDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(ImomoeDetailsActivity.this)) {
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
                ImomoeDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string(); // 响应的数据
                ImomoeDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏正在加载提示
                        try {

                            // 番剧介绍解析
                            try {
                                String introduce_data = "<div id=\"intro_text\">" + data.substring(data.indexOf("<div class=\"col-pd text-collapse content\">") + "<div class=\"col-pd text-collapse content\">".length(), data.lastIndexOf("<!-- 剧情简介-->"));
                                // 番剧介绍
                                String introduce = Jsoup.parse(introduce_data).getElementsByClass("data").first().text();
                                ((TextView) findViewById(R.id.details_introduce_content)).setText(introduce);
                                ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE); // 显示番剧介绍
                            } catch (Exception e) {
                                Log.e("imomoe_bgmintroduce", e.toString());
                            }

                            // 番剧剧集解析
                            try {
                                String playlist_data = data.substring(data.indexOf("<a class=\"more sort-button pull-right\" href=\"javascript:;\"><i class=\"fa fa-sort-amount-asc\"></i>"), data.indexOf("<div id=\"playlist"));
                                String[] playlist = playlist_data.split("<li"); // 播放地址列表
                                for (int i = 1; i < playlist.length; i++) {
                                    String playlist_info = playlist[i];
                                    TextView textView = new TextView(ImomoeDetailsActivity.this);
                                    textView.setText(Jsoup.parse("<p id=\"playinfo\">" + playlist_info.substring(playlist_info.indexOf("data-toggle=\"tab\">") + "data-toggle=\"tab\">".length(), playlist_info.lastIndexOf("</li>")) + "</p>").getElementById("playinfo").text());
                                    textView.setPadding(0, 0, 20, 20);
                                    if (UIUtils.isDarkMode(ImomoeDetailsActivity.this)) {
                                        textView.setTextColor(getResources().getColor(R.color.grey_400));
                                    } else {
                                        textView.setTextColor(getResources().getColor(R.color.grey_800));
                                    }
                                    ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                                    FlexboxLayout flexboxLayout = new FlexboxLayout(ImomoeDetailsActivity.this);
                                    flexboxLayout.setPadding(0, 0, 0, 35);
                                    flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                                    if (i == 1) {
                                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表区域
                                    }

                                    String[] playlist_bgm = data.split("<div id=\"playlist");
                                    String list_bgm = playlist_bgm[i];
                                    String[] list_bgm_list = list_bgm.split("<li class=\"col-lg-10 col-md-8 col-sm-6 col-xs-4\">");
                                        for (int bgmi = 1; bgmi < list_bgm_list.length; bgmi++) {
                                            String indexBgmList = list_bgm_list[bgmi];
                                            // 剧集链接
                                            String list_link = UrlUtils.pathConvert(indexBgmList.substring(indexBgmList.indexOf("\" href=\"") + "\" href=\"".length(), indexBgmList.lastIndexOf("\">")), "www.dm88.me", "http");
                                            // 剧集名称
                                            String list_name = Jsoup.parse("<p id=\"name\">" + indexBgmList.substring(indexBgmList.indexOf("\">") + "\">".length(), indexBgmList.lastIndexOf("</a></li>")) + "</p>").getElementById("name").text();

                                            Button button = new Button(ImomoeDetailsActivity.this);
                                            button.setText(list_name);
                                            if (UIUtils.isDarkMode(ImomoeDetailsActivity.this)) {
                                                button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                                button.setTextColor(getResources().getColor(R.color.grey_400));
                                            }
                                            button.setOnLongClickListener(new View.OnLongClickListener() {
                                                @Override
                                                public boolean onLongClick(View v) {
                                                    // 稍后再看功能适配
                                                    final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                                    AlertDialog.Builder items = new AlertDialog.Builder(ImomoeDetailsActivity.this);
                                                    items.setTitle("选择操作");
                                                    items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {
                                                            if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                                IntentUtils.openUrl(list_link, ImomoeDetailsActivity.this); // 用浏览器打开
                                                            } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                                //添加到稍后再看
                                                                double id_random = Math.random();
                                                                String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "樱花动漫", bgm_name + " " + button.getText(), list_link);
                                                                new WaitingWatchUtils().insertKeyword(pkgdata, ImomoeDetailsActivity.this);
                                                                Toast.makeText(ImomoeDetailsActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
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
                                                    startActivity(new Intent(ImomoeDetailsActivity.this, ContentPlayerActivity.class).putExtra("play_url", list_link).putExtra("module_name", "imomoe").putExtra("module_type", "{PARAM_JS_CODE}" + "setInterval(function(){\n" +
                                                            "    if ((typeof MacPlayer.Parse === 'undefined') || (typeof MacPlayer.PlayUrl === 'undefined')) {\n" +
                                                            "    } else {\n" +
                                                            "        window.location.href = MacPlayer.Parse + MacPlayer.PlayUrl;\n" +
                                                            "    }\n" +
                                                            "}, 500);")); // 打开剧集页面
                                                }
                                            });

                                            flexboxLayout.addView(button);
                                        }

                                    ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout); // 添加剧集列表*/

                                    }
                                } catch (Exception e) {
                                Log.e("imomoe_bgmplaylist", e.toString());
                            }

                            ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧详细信息
                        } catch (Exception e) {
                           Log.e("imomoe_parse_error", e.toString());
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
