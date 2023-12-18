package m20.bgm.downloader.searchlist.halihali;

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
import android.widget.RelativeLayout;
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

import m20.bgm.downloader.BrowserActivity;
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

public class HaliHaliDetailsActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_halihali_details);

        if (UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.black));
        } else {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.white));
            UIUtils.setStatusBarFontIconDark(this);
        }

        ((ImageView) findViewById(R.id.main_toolbar_back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        String url = getIntent().getStringExtra("url"); // 获取 URL 传参
        String name = getIntent().getStringExtra("name"); // 获取番剧名称
        String image = getIntent().getStringExtra("image"); // 获取番剧图像
        String info = getIntent().getStringExtra("info"); // 获取番剧信息

        String waitingWatch_name = name;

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
                HaliHaliDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (UIUtils.isDarkMode(HaliHaliDetailsActivity.this)) {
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
                HaliHaliDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();

                HaliHaliDetailsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.details_loading)).setVisibility(View.GONE); // 隐藏正在加载提示
                        ((LinearLayout) findViewById(R.id.details_bgminfo_frame)).setVisibility(View.VISIBLE); // 显示番剧信息

                        String bgm_introduce = Jsoup.parse(data).getElementsByClass("des2").first().text(); // 番剧介绍
                        ((TextView) findViewById(R.id.details_introduce_content)).setText(bgm_introduce); // 设置番剧介绍
                        ((LinearLayout) findViewById(R.id.details_introduce)).setVisibility(View.VISIBLE); // 显示番剧介绍

                        TextView textView = new TextView(HaliHaliDetailsActivity.this);
                        textView.setText("剧集列表");
                        if (UIUtils.isDarkMode(HaliHaliDetailsActivity.this)) {
                            textView.setTextColor(getResources().getColor(R.color.grey_400));
                        } else {
                            textView.setTextColor(getResources().getColor(R.color.grey_800));
                        }
                        textView.setTextSize(15);
                        textView.setPadding(0,0,0,15);
                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(textView);

                        String plistData = data.substring(data.indexOf("<div id=\"stab11\""), data.indexOf("<div id=\"stab12\"")).replaceAll("<!-- <li><a", "<span");
                        String[] plist = plistData.split("<a ");

                        FlexboxLayout flexboxLayout = new FlexboxLayout(HaliHaliDetailsActivity.this);
                        flexboxLayout.setPadding(0, 0, 0, 35);
                        flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                        for (int pli = 1; pli < plist.length; pli++) {
                            String plist_info = plist[pli];
                            // 剧集链接
                            String link = UrlUtils.pathConvert(plist_info.substring(plist_info.indexOf("href=\"") + "href=\"".length(), plist_info.indexOf("\">")), "halihali1.com", "http");
                            // 剧集名称
                            String name = Jsoup.parse("<p id=\"name\">" + plist_info.substring(plist_info.indexOf("\">") + "\">".length(), plist_info.indexOf("</a>")) + "</p>").getElementById("name").text();

                            Button button = new Button(HaliHaliDetailsActivity.this);
                            button.setText(name);
                            if (UIUtils.isDarkMode(HaliHaliDetailsActivity.this)) {
                                button.setBackgroundColor(getResources().getColor(R.color.grey_900));
                                button.setTextColor(getResources().getColor(R.color.grey_400));
                            }
                            button.setOnLongClickListener(new View.OnLongClickListener() {
                                @Override
                                public boolean onLongClick(View v) {
                                    // 稍后再看功能适配
                                    final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                    AlertDialog.Builder items = new AlertDialog.Builder(HaliHaliDetailsActivity.this);
                                    items.setTitle("选择操作");
                                    items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                IntentUtils.openUrl(link, HaliHaliDetailsActivity.this); // 打开链接
                                            } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                //添加到稍后再看
                                                double id_random = Math.random();
                                                String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "哈哩哈哩", waitingWatch_name + " " + button.getText(), link);
                                                new WaitingWatchUtils().insertKeyword(pkgdata, HaliHaliDetailsActivity.this);
                                                Toast.makeText(HaliHaliDetailsActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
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
                                    startActivity(new Intent(HaliHaliDetailsActivity.this, BrowserActivity.class).putExtra("url", link).putExtra("title", "在线观看"));
                                }
                            });
                            flexboxLayout.addView(button);
                        }
                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).addView(flexboxLayout);

                        ((LinearLayout) findViewById(R.id.details_playlist_frame)).setVisibility(View.VISIBLE); // 显示剧集列表
                    }
                });
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色

            ((TextView) findViewById(R.id.details_loading)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.bgmintro)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.details_introduce_content)).setTextColor(getResources().getColor(R.color.grey_600));
            ((TextView) findViewById(R.id.details_bgmtitle)).setTextColor(getResources().getColor(R.color.grey_200));
            ((TextView) findViewById(R.id.details_bgminfo)).setTextColor(getResources().getColor(R.color.grey_300));

            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));

        }

    }

}
