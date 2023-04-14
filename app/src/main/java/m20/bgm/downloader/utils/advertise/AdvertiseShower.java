package m20.bgm.downloader.utils.advertise;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.superad.ad_lib.ADInitListener;
import com.superad.ad_lib.ADManage;
import com.superad.ad_lib.SuperBannerAD;
import com.superad.ad_lib.SuperNativeADListener;
import com.superad.ad_lib.SuperNativeExpressAD;
import com.superad.ad_lib.SuperRewardVideoAD;
import com.superad.ad_lib.SuperRewardVideoADListener;
import com.superad.ad_lib.SuperUnifiedBannerADListener;

import org.xutils.x;

import java.io.IOException;
import java.util.Map;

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

public class AdvertiseShower {

    private static final boolean ad_enabled = true;

    public static void showBannerAdvertisement(Activity activity, FrameLayout bannerView) {
        if (ad_enabled) {
            new ADManage().initSDK(activity, Config.adid, new ADInitListener() {
                @Override
                public void onSuccess() {
                    Log.e("ad_init", "成功");

                    new SuperBannerAD(activity, bannerView, new SuperUnifiedBannerADListener() {
                        @Override
                        public void onError(Object var1) {
                            Log.e("~~~~", "onError");
                        }

                        @Override
                        public void onADLoad() {
                            Log.e("~~~~", "onADLoad");
                        }

                        @Override
                        public void onADShow() {
                            Log.e("~~~~", "onADShow");
                        }

                        @Override
                        public void onADClick() {
                            Log.e("~~~~", "onADClick");
                        }

                        @Override
                        public void onADClose() {
                            Log.e("~~~~", "onADClose");
                        }

                        @Override
                        public void onRenderFail() {
                            Log.e("~~~~", "onRenderFail");
                        }

                        @Override
                        public void onRenderSuccess() {
                            Log.e("~~~~", "onRenderSuccess");
                        }

                        @Override
                        public void onAdTypeNotSupport() {
                            Log.e("~~~~~", "onAdTypeNotSupport");
                        }
                    });
                }

                @Override
                public void onError(int code, String message) {
                    Log.e("ad_init", "失败");
                }
            });
        }
    }

    public static void showRewardVideoAD(Activity activity) {
        new ADManage().initSDK(activity, Config.adid, new ADInitListener() {
            @Override
            public void onSuccess() {
                new SuperRewardVideoAD(activity, new SuperRewardVideoADListener() {
                    @Override
                    public void onADLoad() {
                        Log.e("~~~~~", "onADLoad");
                    }

                    @Override
                    public void onADShow() {
                        Log.e("~~~~~", "onADShow");
                    }

                    @Override
                    public void onReward(Map<String, Object> var1) {
                        Log.e("~~~~~", "onReward");
                    }

                    @Override
                    public void onADClick() {
                        Log.e("~~~~~", "onADClick");
                    }

                    @Override
                    public void onVideoComplete() {
                        Log.e("~~~~~", "onVideoComplete");
                    }

                    @Override
                    public void onADClose() {
                        Log.e("~~~~~", "onADClose");
                    }

                    @Override
                    public void onError(Object var1) {
                        Log.e("~~~~~", "onError");
                    }

                    @Override
                    public void onAdTypeNotSupport() {

                    }
                });
            }

            @Override
            public void onError(int code, String message) {
                Log.e("ad_init", "失败");
            }
        });
    }

}
