package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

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
import m20.bgm.downloader.utils.UrlUtils;
import m20.bgm.downloader.utils.WidgetUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class AgeFansDetailsActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agefans_details);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String url = getIntent().getStringExtra("url"); // URL 传参
        String name = getIntent().getStringExtra("name"); // 番剧名称传参
        String image = getIntent().getStringExtra("image"); // 番剧图像传参
        String info = getIntent().getStringExtra("info"); // 番剧信息传参
        String introduce = getIntent().getStringExtra("introduce"); // 番剧介绍传参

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
                AgeFansDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        BitmapDrawable bitmapDrawable = WidgetUtils.getBgmInfoBackground(imageData, AgeFansDetailsActivity.this);
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setBackground(bitmapDrawable);
                    }
                });
            }
        });

        ((TextView) findViewById(R.id.details_introduce_content)).setText(introduce);

        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(url)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                AgeFansDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();

                AgeFansDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String playlistf = data.substring(data.indexOf("<ul class=\"menu0\" id=\"menu0\">"), data.indexOf("<div class=\"main0\" id=\"main0\">"));
                        String[] playlist = playlistf.split("<li ");

                        String itemlistf = data.substring(data.indexOf("<div class=\"main0\" id=\"main0\">"), data.indexOf("__set_playtab_on_index("));
                        String[] itemlist = itemlistf.split("<div class=\"movurl\" style=\"");

                        for (int i = 1; i < playlist.length; i++) {
                            ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏加载提示
                            ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息
                            ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE); // 显示番剧介绍
                            String playlist_name = Jsoup.parse("<li " + playlist[i]).getElementsByTag("li").first().text(); // 获取播放地址框架

                            if (!itemlist[i].contains("<ul></ul>")) {
                                TextView textView = new TextView(AgeFansDetailsActivity.this);
                                textView.setText(playlist_name);
                                textView.setTextColor(getResources().getColor(R.color.black));
                                textView.setTextSize(15);
                                textView.setPadding(0, 0, 0, 15);

                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                                FlexboxLayout flexboxLayout = new FlexboxLayout(AgeFansDetailsActivity.this);
                                flexboxLayout.setPadding(0, 0, 0, 35);
                                flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                                String[] itemplaylist = itemlist[i].split("<li>");
                                for (int ipl = 1; ipl < itemplaylist.length; ipl++) {
                                    String ipl_data = itemplaylist[ipl];
                                    String ipl_name = Jsoup.parse("<li>" + ipl_data).getElementsByTag("li").first().text();
                                    String ipl_link = UrlUtils.pathConvert(ipl_data.substring(ipl_data.indexOf("<a href=\"") + "<a href=\"".length(), ipl_data.indexOf("\" target=\"_self\" ")), "www.agefans.cc", "https");

                                    Button button = new Button(AgeFansDetailsActivity.this);
                                    button.setText(ipl_name);
                                    button.setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            IntentUtils.openUrl(ipl_link, AgeFansDetailsActivity.this);
                                            return true;
                                        }
                                    });
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(AgeFansDetailsActivity.this, AgeFansViewActivity.class).putExtra("url", ipl_link)); // 打开剧集页面
                                        }
                                    });

                                    flexboxLayout.addView(button);
                                }
                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout);
                            }

                            if (i == 1) {
                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE);
                            }
                        }
                    }
                });
            }
        });

    }
}
