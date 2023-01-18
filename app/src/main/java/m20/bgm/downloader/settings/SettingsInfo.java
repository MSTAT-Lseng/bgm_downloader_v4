package m20.bgm.downloader.settings;

import android.app.Activity;
import android.content.SharedPreferences;
import android.widget.Switch;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;

public class SettingsInfo {

    // 搜索历史记录
    public static boolean getSearchHistorySettings(Activity activity) {
        SharedPreferences sharedPreferences = getCommonSP(activity);
        return new boolean[]{sharedPreferences.getBoolean(MainSettingsActivity.settings_search_history, true)}[0];
    }

    // 深色模式
    public static int getDarkModeSettings(Activity activity) {
        SharedPreferences sharedPreferences = getCommonSP(activity);
        return new int[]{sharedPreferences.getInt(MainSettingsActivity.settings_darkmode, 0)}[0];
    }

    // 加载播放器时显示原网页
    public static boolean getShowWebPagePlayer(Activity activity) {
        SharedPreferences sharedPreferences = getCommonSP(activity);
        return new boolean[]{sharedPreferences.getBoolean(MainSettingsActivity.show_webpage_player, false)}[0];
    }

    // 加入测试版体验计划
    public static boolean getJoinTestProgram(Activity activity) {
        SharedPreferences sharedPreferences = getCommonSP(activity);
        final boolean[] joinTestVerionProgram = {sharedPreferences.getBoolean(MainSettingsActivity.joinTestVersion, false)}; // 加载播放器时显示原网页
        boolean statusPacked = false;
        if (Config.isTestVersionType) {
            // 已经是是测试版
            statusPacked = true;
        } else {
            statusPacked = joinTestVerionProgram[0];
        }
        return statusPacked;
    }

    // 番剧日历回退
    public static boolean getCalendarBack(Activity activity) {
        SharedPreferences sharedPreferences = getCommonSP(activity);
        return new boolean[]{sharedPreferences.getBoolean(MainSettingsActivity.calendarBack, false)}[0];
    }

    // 番剧日历渠道
    public static int getCalendarChannel(Activity activity) {
        SharedPreferences sharedPreferences = getCommonSP(activity);
        return new int[]{sharedPreferences.getInt(MainSettingsActivity.calendarChannel, 0)}[0];
    }

    public static SharedPreferences getCommonSP(Activity activity) {
        return activity.getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, activity.MODE_PRIVATE);
    }

}
