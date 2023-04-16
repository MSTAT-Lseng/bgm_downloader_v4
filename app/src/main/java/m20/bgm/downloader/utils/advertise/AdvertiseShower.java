package m20.bgm.downloader.utils.advertise;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.superad.ad_lib.ADInitListener;
import com.superad.ad_lib.ADManage;
import com.superad.ad_lib.SuperBannerAD;
import com.superad.ad_lib.SuperHalfUnifiedInterstitialAD;
import com.superad.ad_lib.SuperHalfUnifiedInterstitialADListener;
import com.superad.ad_lib.SuperNativeADListener;
import com.superad.ad_lib.SuperNativeExpressAD;
import com.superad.ad_lib.SuperRewardVideoAD;
import com.superad.ad_lib.SuperRewardVideoADListener;
import com.superad.ad_lib.SuperUnifiedBannerADListener;

import org.xutils.x;

import java.io.IOException;
import java.util.Map;
import java.util.Random;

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

    public static void showRewardVideoADCountReward(Activity activity, int finishedCount, int clickedCount) {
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
                        int random = new Random().nextInt(10 + 1) + 1;
                        if (random > 6) {
                            // 概率弹出提示
                            Toast.makeText(activity, "播放完毕后点击广告可获得更多奖励", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onReward(Map<String, Object> var1) {
                        Log.e("~~~~~", "onReward");
                        Toast.makeText(activity, "广告奖励已发放", Toast.LENGTH_SHORT).show();
                        SearchCountManager.writeAvailableCount(activity, SearchCountManager.getAvailableCount(activity) + finishedCount);
                    }

                    @Override
                    public void onADClick() {
                        Log.e("~~~~~", "onADClick");
                        Toast.makeText(activity, "您已经获得了更多的免广告搜索次数", Toast.LENGTH_SHORT).show();
                        SearchCountManager.writeAvailableCount(activity, SearchCountManager.getAvailableCount(activity) + clickedCount);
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
                        Toast.makeText(activity, "广告加载失败", Toast.LENGTH_SHORT).show();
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

    public static void showSuperHalfUnifiedInterstitialAD(Activity activity) {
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
