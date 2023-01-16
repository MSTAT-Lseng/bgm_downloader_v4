package m20.bgm.downloader.utils.banner;

import android.app.Activity;
import android.util.Log;
import android.view.View;

import androidx.cardview.widget.CardView;
import androidx.lifecycle.LifecycleOwner;

import com.bumptech.glide.Glide;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerImageAdapter;
import com.youth.banner.holder.BannerImageHolder;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.listener.OnBannerListener;

import java.io.IOException;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.MainActivity;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainBannerShower {

    public static void showBanner(Activity activity, LifecycleOwner lifecycleOwner) {
        OkHttpClient bannerOkHttpClient = new OkHttpClient();
        final Request bannerRequest = new Request.Builder()
                .url(Config.bannerUrl).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call bannerCall = bannerOkHttpClient.newCall(bannerRequest);
        bannerCall.enqueue(new Callback() {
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
                final String confdata = response.body().string(); // 获取的数据
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            ((Banner) activity.findViewById(R.id.main_banner)).setAdapter(new BannerImageAdapter<BannerDataBean>(BannerDataBean.getTestData3(confdata, activity)) {
                                        @Override
                                        public void onBindView(BannerImageHolder holder, BannerDataBean data, int position, int size) {
                                            //图片加载自己实现
                                            Glide.with(holder.itemView)
                                                    .load(data.imageUrl)
                                                    .into(holder.imageView);
                                        }
                                    })
                                    .setOnBannerListener(new OnBannerListener() {
                                        @Override
                                        public void OnBannerClick(Object data, int position) {
                                            String configDataClick = confdata.split("\n")[position].split(":m2bg_split:")[2];

                                            if (configDataClick.startsWith("http") || configDataClick.startsWith("https")) {
                                                IntentUtils.openUrl(configDataClick, activity);
                                            } else {
                                                new BannerClickAction().taskAction(activity, configDataClick);
                                            }
                                        }
                                    })
                                    .addBannerLifecycleObserver(lifecycleOwner)//添加生命周期观察者
                                    .setIndicator(new CircleIndicator(activity));

                            ((CardView) activity.findViewById(R.id.main_banner_frame)).setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Log.e("main_banner_err", e.toString());
                        }
                    }
                });
            }

        });
    }

}
