package m20.bgm.downloader;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.superad.ad_lib.ADInitListener;
import com.superad.ad_lib.ADManage;
import com.superad.ad_lib.SuperSplashAD;
import com.superad.ad_lib.SuperSplashADListener;

import java.util.Random;

import m20.bgm.downloader.utils.advertise.AdvertiseRemoteController;
import m20.bgm.downloader.utils.advertise.AdvertiseShowerManager;

public class SplashScreenActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_splash_screen);

        FrameLayout splash_container = findViewById(R.id.splash_container);
        if (AdvertiseShowerManager.INSTANCE.getADShowerStatus(this) && AdvertiseRemoteController.INSTANCE.getRemoteShowerStatus(this)) {
            int random = new Random().nextInt(9) + 1; // 生成最低1，最高9
            if (random > 6) {
                // 有三分之一几率显示开屏广告
                new ADManage().initSDK(this, Config.adid, new ADInitListener() {
                    @Override
                    public void onSuccess() {
                        Log.e("ad_init", "成功");
                        new SuperSplashAD(SplashScreenActivity.this, splash_container, new SuperSplashADListener() {
                            @Override
                            public void onError(Object error) {
                                startActivity(new Intent(SplashScreenActivity.this, MainActivity.class));
                                finish();
                            }

                            @Override
                            public void onAdLoad() {

                            }

                            @Override
                            public void onADShow() {

                            }

                            @Override
                            public void onADClicked() {

                            }

                            @Override
                            public void onADDismissed() {
                                splash_container.removeAllViews();
                                splash_container.setVisibility(View.GONE);
                                startActivity(new Intent(SplashScreenActivity.this, MainActivity.class));
                                finish();
                            }

                            @Override
                            public void onAdTypeNotSupport() {
                                startActivity(new Intent(SplashScreenActivity.this, MainActivity.class));
                                finish();
                            }
                        });

                    }

                    @Override
                    public void onError(int code, String message) {
                        Log.e("ad_init", "失败");
                        startActivity(new Intent(SplashScreenActivity.this, MainActivity.class));
                        finish();
                    }
                });
            } else {
                // 直接跳转
                startActivity(new Intent(SplashScreenActivity.this, MainActivity.class));
                finish();
            }
        } else {
            // 免广告直接跳转
            startActivity(new Intent(SplashScreenActivity.this, MainActivity.class));
            finish();
        }

    }

}
