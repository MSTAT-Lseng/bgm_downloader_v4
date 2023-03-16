package m20.bgm.downloader.utils.advertise;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import org.xutils.x;

import java.io.IOException;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.StaticUUIDUtils;
import m20.bgm.downloader.utils.UIUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainAdvertiseShower {

    public static void showAdvertisement(Activity activity) {
        String uuid = StaticUUIDUtils.getStaticUUID(activity);
        String config = "http://b.mstat.top/bgmdown_webapp/bgd_advertise_config.php?uuid=" + uuid;
        Log.d("advertise_request", "use uuid " + uuid + " request advertisement config.");

        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(config).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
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

                    // 判断是否关闭广告功能
                    if (!data.equals("disable")) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                String taskedData = data.replace("[uuid]", uuid);
                                ImageView adImageView = (ImageView) activity.findViewById(R.id.main_advertisement_image);

                                String lightImage = taskedData.substring(taskedData.indexOf("[image-light]") + "[image-light]".length(), taskedData.indexOf("[/image-light]"));
                                String darkImage = taskedData.substring(taskedData.indexOf("[image-dark]") + "[image-dark]".length(), taskedData.indexOf("[/image-dark]"));
                                String link = taskedData.substring(taskedData.indexOf("[url]") + "[url]".length(), taskedData.indexOf("[/url]"));

                                if (UIUtils.isDarkMode(activity)) {
                                    x.image().bind(adImageView, darkImage); // 设置图片
                                } else {
                                    x.image().bind(adImageView, lightImage); // 设置图片
                                }

                                adImageView.setVisibility(View.VISIBLE); // 显示图片

                                adImageView.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        IntentUtils.openUrl(link, activity);
                                    }
                                });
                            }
                        });
                    }

                } catch (Exception e) {
                    Log.e("advertise_req", "ad_load_err");
                }
            }
        });

    }

}
