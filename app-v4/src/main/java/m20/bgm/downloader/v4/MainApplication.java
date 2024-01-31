package m20.bgm.downloader.v4;

import android.app.Application;
import com.umeng.commonsdk.UMConfigure;
import m20.bgm.downloader.v4.component.ConfigComponent;
import org.xutils.x;

// 应用入口：全局初始化 xUtils（网络/图片/数据库工具），后续组件依赖它先就位
public class MainApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        x.Ext.init(this);
        // 4.0.2.5 新增：友盟统计预初始化。放在 try/catch 中，避免统计 SDK 异常影响应用启动。
        try {
            UMConfigure.preInit(this, ConfigComponent.UMENG_APP_KEY, ConfigComponent.UMENG_CHANNEL);
        } catch (Throwable ignored) {
        }
    }
}
