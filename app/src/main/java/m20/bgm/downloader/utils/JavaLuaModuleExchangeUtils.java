package m20.bgm.downloader.utils;

import android.app.Activity;
import android.content.Intent;

import com.androlua.Welcome;

public class JavaLuaModuleExchangeUtils {

    public static void runLuaModule(Activity activity, String moduleTag) {
        // 先删除以前的模块启动标识文件
        FileUtils.clearCacheFile(activity, "java_lua_exchange/module.txt", FileUtils.getCacheDirectory(activity, ""));
        // 写入模块启动标识文件
        FileUtils.writeDataToFileNoBr(moduleTag, FileUtils.getCacheDirectory(activity, ""), "java_lua_exchange/module.txt");
        // 启动Lua模块
        activity.startActivity(new Intent(activity, Welcome.class));
    }

}
