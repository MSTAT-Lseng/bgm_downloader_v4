package m20.bgm.downloader;

import android.app.Application;
import android.util.Log;
import android.widget.Toast;

import com.superad.ad_lib.ADInitListener;
import com.superad.ad_lib.ADManage;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

import org.xutils.x;

public class MainApplication {

    // LuaApplication调用此方法
    public void onCreateConfig(Application application) {
        x.Ext.init(application);
        x.Ext.setDebug(false); // 不启用调试模式

        // 友盟配置
        UMConfigure.preInit(application, Config.umeng_appkey, Config.umeng_channel);
        UMConfigure.init(application, Config.umeng_appkey, Config.umeng_channel, UMConfigure.DEVICE_TYPE_PHONE, null); // 初始化
        MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO); // 设置自动采集

        // 广告配置
        new ADManage().initSDK(application, "1645676368381612033", new ADInitListener() {
            @Override
            public void onSuccess() {
                Log.e("ad_init","成功");
            }
            @Override
            public void onError(int code, String message) {
                Log.e("ad_init","失败");
            }
        });

    }

}
