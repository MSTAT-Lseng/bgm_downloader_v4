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
import m20.bgm.downloader.settings.MainSettingsActivity;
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

public class MandaoTVDetailsActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_mandaotv_details);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        // 调整长时间白屏设置
        ((LinearLayout) findViewById(R.id.preview_hint)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MandaoTVDetailsActivity.this, "打开“加载播放器时显示原网页”开关即可实时预览。", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MandaoTVDetailsActivity.this, MainSettingsActivity.class).putExtra("highlight", "show_webpage_player"));
            }
        });

        String name = getIntent().getStringExtra("name"); // 番剧名称
        String image = getIntent().getStringExtra("image"); // 番剧图像
        String url = getIntent().getStringExtra("url"); // 番剧 URL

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
                MandaoTVDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(MandaoTVDetailsActivity.this)) {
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
                MandaoTVDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据
                MandaoTVDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏加载提示
                        try {
                            String information = Jsoup.parse(data.replaceAll("</dd>", "</dd>bgmdown_brtag")).getElementsByClass("info").first().text().replaceAll("bgmdown_brtag", "\n");
                            information = information.substring(information.indexOf("类型"));
                            ((TextView) findViewById(R.id.details_bgminfo)).setText(information); // 设置详细信息
                        } catch (Exception e) {
                            Log.e("mandaotv_information", e.toString());
                        }
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息
                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表

                        ((LinearLayout) findViewById(R.id.preview_hint)).setVisibility(View.VISIBLE); // 显示提示
                        ((LinearLayout) findViewById(R.id.preview_hint_hr)).setVisibility(View.VISIBLE); // 显示提示分割线

                        try {
                            // 加载剧情
                            String bgm_info = Jsoup.parse(data.replaceAll("<div>", "<div>bgmdown_hiddentag")).getElementsByClass("des2").first().text().replaceFirst("剧情：", "");
                            bgm_info = bgm_info.substring(0, bgm_info.indexOf("bgmdown_hiddentag"));
                            ((TextView) findViewById(R.id.details_introduce_content)).setText(bgm_info); // 设置文本
                            ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Log.e("qimiqimi_bgminfo", e.toString());
                        }

                        try {
                            // 截取剧集范围
                            String epframe = data.substring(data.indexOf("<ul class=\"urlli\">"), data.indexOf("<div class=\"pfromxgdm\""));
                            String[] eplist = epframe.split("<li>");

                            TextView textView = new TextView(MandaoTVDetailsActivity.this);
                            textView.setText("在线观看");
                            if (UIUtils.isDarkMode(MandaoTVDetailsActivity.this)) {
                                textView.setTextColor(getResources().getColor(R.color.grey_400));
                            } else {
                                textView.setTextColor(getResources().getColor(R.color.grey_800));
                            }
                            textView.setTextSize(15);
                            textView.setPadding(0, 0, 0, 5);

                            ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                            TextView textView2 = new TextView(MandaoTVDetailsActivity.this);
                            textView2.setText("重复的集数分别代表不同的视频来源");
                            if (UIUtils.isDarkMode(MandaoTVDetailsActivity.this)) {
                                textView2.setTextColor(getResources().getColor(R.color.grey_600));
                            }
                            textView2.setPadding(0, 0, 0, 15);
                            ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView2);

                            FlexboxLayout flexboxLayout = new FlexboxLayout(MandaoTVDetailsActivity.this);
                            flexboxLayout.setPadding(0, 0, 0, 35);
                            flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                            for (int ep = 1; ep < eplist.length; ep++) {
                                String epdata = eplist[ep];
                                String epname = Jsoup.parse(epdata).getElementsByTag("a").first().text(); // 单集名称
                                String eplink = UrlUtils.pathConvert(epdata.substring(epdata.indexOf("href='") + "href='".length(), epdata.indexOf("' target=\"")), "www.mandao.tv", "https");

                                Button button = new Button(MandaoTVDetailsActivity.this);
                                button.setText(epname);
                                if (UIUtils.isDarkMode(MandaoTVDetailsActivity.this)) {
                                    button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                    button.setTextColor(getResources().getColor(R.color.grey_400));
                                }
                                button.setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        // 稍后再看功能适配
                                        final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                        AlertDialog.Builder items = new AlertDialog.Builder(MandaoTVDetailsActivity.this);
                                        items.setTitle("选择操作");
                                        items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {
                                                if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                    IntentUtils.openUrl(eplink, MandaoTVDetailsActivity.this); // 用浏览器打开
                                                } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                    //添加到稍后再看
                                                    double id_random = Math.random();
                                                    String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "漫岛TV", name + " " + button.getText(), eplink);
                                                    new WaitingWatchUtils().insertKeyword(pkgdata, MandaoTVDetailsActivity.this);
                                                    Toast.makeText(MandaoTVDetailsActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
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
                                        startActivity(new Intent(MandaoTVDetailsActivity.this, MandaoTViewActivity.class).putExtra("url", eplink)); // 打开剧集页面
                                    }
                                });

                                flexboxLayout.addView(button);
                            }

                            ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout);
                        } catch (Exception e) {
                            Log.e("mandaotv_epload", e.toString());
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

            ((ImageView) findViewById(R.id.preview_hint_img)).setImageDrawable(getResources().getDrawable(R.drawable.error_outline_light));
            ((TextView) findViewById(R.id.preview_hint_title)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.preview_hint_text)).setTextColor(getResources().getColor(R.color.grey_600));
            ((LinearLayout) findViewById(R.id.preview_hint_hr)).setBackgroundColor(getResources().getColor(R.color.grey_700));

        }
    }
}
