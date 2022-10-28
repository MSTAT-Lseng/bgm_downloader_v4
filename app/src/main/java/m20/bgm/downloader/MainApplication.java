package m20.bgm.downloader;

import android.app.Application;

import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

import org.xutils.x;

public class MainApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        x.Ext.init(this);
        x.Ext.setDebug(false); // 不启用调试模式

        // 友盟配置
        UMConfigure.preInit(this, Config.umeng_appkey, Config.umeng_channel);
        UMConfigure.init(this, Config.umeng_appkey, Config.umeng_channel, UMConfigure.DEVICE_TYPE_PHONE, null); // 初始化
        MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO); // 设置自动采集
    }
}
