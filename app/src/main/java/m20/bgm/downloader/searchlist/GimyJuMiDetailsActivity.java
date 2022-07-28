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

public class GimyJuMiDetailsActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_gimyjumi_details);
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
                GimyJuMiDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(GimyJuMiDetailsActivity.this)) {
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
                GimyJuMiDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据
                GimyJuMiDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏加载提示
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息
                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表

                        try {
                            // 加载剧情
                            String bgm_info_details = "<div id=\"ypp_details\">" + data.substring(data.indexOf("<div class=\"col-pd text-collapse content\">") + "<div class=\"col-pd text-collapse content\">".length());
                            String bgm_info = Jsoup.parse(bgm_info_details).getElementById("ypp_details").text();
                            ((TextView) findViewById(R.id.details_introduce_content)).setText(bgm_info); // 设置文本
                            ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Log.e("gimyjumi_bgminfo", e.toString());
                        }


                        try {
                            // 加载剧集
                            String plist_container = data.substring(data.indexOf("<div class=\"col-md-wide-7 col-xs-1 padding-0\">"), data.indexOf("<!-- 下載地址-->"));
                            String[] plist = plist_container.split("<div class=\"myui-panel myui-panel-bg clearfix\">");
                            for (int pl = 1; pl < plist.length; pl++) {
                                String plist_data = plist[pl];

                                // 播放列表标题
                                String title = Jsoup.parse(plist_data).getElementsByClass("title").first().text();

                                TextView textView = new TextView(GimyJuMiDetailsActivity.this);
                                textView.setText(title);
                                if (UIUtils.isDarkMode(GimyJuMiDetailsActivity.this)) {
                                    textView.setTextColor(getResources().getColor(R.color.grey_400));
                                } else {
                                    textView.setTextColor(getResources().getColor(R.color.grey_800));
                                }
                                textView.setTextSize(15);
                                textView.setPadding(0, 0, 0, 15);

                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                                FlexboxLayout flexboxLayout = new FlexboxLayout(GimyJuMiDetailsActivity.this);
                                flexboxLayout.setPadding(0, 0, 0, 35);
                                flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                                // 分集列表
                                String[] list = plist_data.split("<li class=\"col-lg-8 col-md-7 col-sm-6 col-xs-4\">");
                                for (int lis = 1; lis < list.length; lis++) {
                                    String lisdata = list[lis];
                                    // 分集URL
                                    String lisurl = UrlUtils.pathConvert(lisdata.substring(lisdata.indexOf("<a class=\"btn btn-default\" href=\"") + "<a class=\"btn btn-default\" href=\"".length(), lisdata.indexOf("\">")), "gimytv.co", "https");
                                    // 分集名称
                                    String lisname = Jsoup.parse(lisdata).getElementsByTag("a").first().text();

                                    Button button = new Button(GimyJuMiDetailsActivity.this);
                                    button.setText(lisname);
                                    if (UIUtils.isDarkMode(GimyJuMiDetailsActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            // 稍后再看功能适配
                                            /*final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                            AlertDialog.Builder items = new AlertDialog.Builder(QimiqimiDetailsActivity.this);
                                            items.setTitle("选择操作");
                                            items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int which) {
                                                    if (longClickSelection[which].toString().equals("在浏览器中打开")) {*/
                                                        IntentUtils.openUrl(lisurl, GimyJuMiDetailsActivity.this); // 用浏览器打开
                                                    /*} else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                        //添加到稍后再看
                                                        double id_random = Math.random();
                                                        String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "奇米奇米", name + " " + button.getText(), lisurl);
                                                        new WaitingWatchUtils().insertKeyword(pkgdata, QimiqimiDetailsActivity.this);
                                                        Toast.makeText(QimiqimiDetailsActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
                                                    }
                                                }
                                            });
                                            items.create().show();*/

                                            return true;
                                        }
                                    });
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(GimyJuMiDetailsActivity.this, GimyJuMiViewActivity.class).putExtra("url", lisurl)); // 打开剧集页面
                                        }
                                    });

                                    flexboxLayout.addView(button);
                                }

                                ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout);
                            }
                        } catch (Exception e) {
                            Log.e("gimyjumi_playlist", e.toString());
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
