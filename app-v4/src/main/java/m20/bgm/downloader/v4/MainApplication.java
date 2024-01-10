package m20.bgm.downloader.v4;

import android.app.Application;
import org.xutils.x;

// 应用入口：全局初始化 xUtils（网络/图片/数据库工具），后续组件依赖它先就位
public class MainApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        x.Ext.init(this);
    }
}
