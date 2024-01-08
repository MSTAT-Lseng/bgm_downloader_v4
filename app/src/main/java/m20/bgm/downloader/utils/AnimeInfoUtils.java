package m20.bgm.downloader.utils;

import android.app.Activity;
import android.media.Image;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.xutils.common.util.DensityUtil;
import org.xutils.image.ImageOptions;
import org.xutils.x;

import java.io.IOException;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class AnimeInfoUtils {

    public static void showAnimeInfo(Activity activity) {

        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url("https://chulisheng.gitee.io/bgm_downloader/main_anime_information.html").removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    final String data = response.body().string(); // 获取的数据

                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                // 远程资讯地址失效时会返回 HTML，无有效 <url> 标签则直接跳过，避免解析崩溃
                                if (!data.contains("<url>")) return;

                            ((LinearLayout) activity.findViewById(R.id.main_anime_info)).setVisibility(View.VISIBLE);

                            String[] list = data.split("</item>");

                            for (int i = 0; i < list.length; i++) {
                                String info = list[i];
                                String url = info.substring(info.indexOf("<url>") + "<url>".length(), info.indexOf("</url>"));
                                String image = info.substring(info.indexOf("<image>") + "<image>".length(), info.indexOf("</image>"));
                                String title = info.substring(info.indexOf("<title>") + "<title>".length(), info.indexOf("</title>"));
                                String msg = info.substring(info.indexOf("<msg>") + "<msg>".length(), info.indexOf("</msg>"));

                                LinearLayout linearLayout = new LinearLayout(activity);
                                linearLayout.setBackground(UIUtils.getSelectableItemBackground(activity)); // 设置水波纹
                                linearLayout.setOrientation(LinearLayout.HORIZONTAL);
                                linearLayout.setPadding(activity.getResources().getDimensionPixelSize(R.dimen.dp10), activity.getResources().getDimensionPixelSize(R.dimen.dp10), activity.getResources().getDimensionPixelSize(R.dimen.dp10), activity.getResources().getDimensionPixelSize(R.dimen.dp10));
                                linearLayout.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        IntentUtils.openUrl(url, activity);
                                    }
                                });

                                LinearLayout linearLayout1 = new LinearLayout(activity);
                                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                                linearLayout1.setLayoutParams(layoutParams);

                                ImageView imageView = new ImageView(activity);
                                ViewGroup.LayoutParams layoutParams1 = new ViewGroup.LayoutParams(activity.getResources().getDimensionPixelSize(R.dimen.dp80), ViewGroup.LayoutParams.WRAP_CONTENT);
                                imageView.setLayoutParams(layoutParams1);
                                imageView.setAdjustViewBounds(true);

                                String errImg = "https://wx1.sinaimg.cn/mw2000/006BZCh2ly1gq2rlpola5j304g06oq2s.jpg"; // 未设置番剧图片加载
                                ImageOptions imageOptions = new ImageOptions.Builder()
                                        .setSize(-1, -1)
                                        .setRadius(DensityUtil.dip2px(5))
                                        //设置使用缓存
                                        .setUseMemCache(true)
                                        //设置支持gif
                                        .setIgnoreGif(false)
                                        //设置显示圆形图片
                                        .setCircular(false)
                                        .setSquare(true)
                                        .build();

                                try {
                                    x.image().bind(imageView, image, imageOptions); // 设置图片
                                } catch (Exception e) {
                                    x.image().bind(imageView, errImg); // 设置图片
                                }
                                linearLayout1.addView(imageView);

                                LinearLayout linearLayout2 = new LinearLayout(activity);
                                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 100.0f);
                                linearLayout2.setLayoutParams(layoutParams2);
                                linearLayout2.setPadding(activity.getResources().getDimensionPixelSize(R.dimen.dp10), 0, 0, 0);
                                linearLayout2.setOrientation(LinearLayout.VERTICAL);

                                TextView textView = new TextView(activity);
                                textView.setText(title);
                                textView.setTextColor(activity.getResources().getColor(R.color.grey_900));
                                textView.setTextSize(17);
                                textView.setPadding(0, 0, 0, 8);

                                TextView textView1 = new TextView(activity);
                                textView1.setText(msg);
                                textView1.setTextSize(13);


                                if (UIUtils.isDarkMode(activity)) {
                                    textView.setTextColor(activity.getResources().getColor(R.color.grey_400));
                                    textView1.setTextColor(activity.getResources().getColor(R.color.grey_600));
                                }

                                linearLayout2.addView(textView);
                                linearLayout2.addView(textView1);

                                linearLayout.addView(linearLayout1);
                                linearLayout.addView(linearLayout2);

                                LinearLayout hr = new LinearLayout(activity);
                                LinearLayout.LayoutParams layoutParams_hr = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                                hr.setLayoutParams(layoutParams_hr);
                                if (UIUtils.isDarkMode(activity)) {
                                    hr.setBackgroundColor(activity.getResources().getColor(R.color.grey_900));
                                } else {
                                    hr.setBackgroundColor(activity.getResources().getColor(R.color.grey_300));
                                }

                                ((LinearLayout) activity.findViewById(R.id.main_anime_info)).addView(linearLayout);
                                ((LinearLayout) activity.findViewById(R.id.main_anime_info)).addView(hr);

                            }
                            } catch (Exception e) {
                                Log.e("anime_info_err", e.toString());
                            }

                        }
                    });
                } catch (Exception e) {
                    Log.e("calendar_err", e.toString());
                }
            }
        });
    }

}
