package m20.bgm.downloader.utils.advertise;

import android.app.Activity;
import android.util.Log;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.superad.ad_lib.ADInitListener;
import com.superad.ad_lib.ADManage;
import com.superad.ad_lib.SuperBannerAD;
import com.superad.ad_lib.SuperHalfUnifiedInterstitialAD;
import com.superad.ad_lib.SuperHalfUnifiedInterstitialADListener;
import com.superad.ad_lib.SuperRewardVideoAD;
import com.superad.ad_lib.SuperRewardVideoADListener;
import com.superad.ad_lib.SuperUnifiedBannerADListener;

import java.util.Map;
import java.util.Random;

import m20.bgm.downloader.Config;

public class AdvertiseShower {

    // banner 横幅广告
    public static void showBannerAdvertisement(Activity activity, FrameLayout bannerView) {
        boolean ad_enabled = AdvertiseRemoteController.INSTANCE.getRemoteShowerStatus(activity);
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

    // 半屏弹窗广告
    public static void showSuperHalfUnifiedInterstitialAD(Activity activity) {
        boolean ad_enabled = AdvertiseRemoteController.INSTANCE.getRemoteShowerStatus(activity);
        if (ad_enabled) {
            new ADManage().initSDK(activity, Config.adid, new ADInitListener() {
                @Override
                public void onSuccess() {
                    Log.e("ad_init", "成功");
                    new SuperHalfUnifiedInterstitialAD(activity, new SuperHalfUnifiedInterstitialADListener() {
                        @Override
                        public void onError(Object error) {
                            Log.e("~~~~~", "onError" + error.toString());
                        }

                        @Override
                        public void onAdLoad() {
                            Log.e("~~~~~", "onAdLoad");
                        }

                        @Override
                        public void onAdClicked() {
                            Log.e("~~~~~", "onAdClicked");
                        }

                        @Override
                        public void onAdShow() {
                            Log.e("~~~~~", "onAdShow");
                        }

                        @Override
                        public void onADClosed() {
                            Log.e("~~~~~", "onADClosed");
                        }

                        @Override
                        public void onRenderSuccess() {
                            Log.e("~~~~~", "onRenderSuccess");
                        }

                        @Override
                        public void onRenderFail() {
                            Log.e("~~~~~", "onRenderFail");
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

}
