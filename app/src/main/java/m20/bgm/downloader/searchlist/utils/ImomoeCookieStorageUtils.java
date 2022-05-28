package m20.bgm.downloader.searchlist.utils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

public class ImomoeCookieStorageUtils {

    public static String spFileName = "imomoe_cookie_storage";
    public static String spCookieStorage = "cookie_content";

    // 获取 Cookie 存储内容
    public static String getCookieStorage(Activity activity) {
        SharedPreferences sharedPreferences= activity.getSharedPreferences(spFileName, Context.MODE_PRIVATE);
        final String[] cookieContent = {sharedPreferences.getString(spCookieStorage, "")}; // 搜索历史记录
        return cookieContent[0];
    }

    // 设置 Cookie 存储内容
    public static void setCookieStorage(String content, Activity activity) {
        //步骤1：创建一个SharedPreferences对象
        SharedPreferences sharedPreferences= activity.getSharedPreferences(spFileName, Context.MODE_PRIVATE);
        //步骤2： 实例化SharedPreferences.Editor对象
        SharedPreferences.Editor editor = sharedPreferences.edit();
        //步骤3：将获取过来的值放入文件
        editor.putString(spCookieStorage, content);
        //步骤4：提交
        editor.commit();
    }

}
