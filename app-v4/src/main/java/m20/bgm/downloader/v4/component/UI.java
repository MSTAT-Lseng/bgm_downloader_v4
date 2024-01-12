package m20.bgm.downloader.v4.component;

import android.content.Context;
import android.os.Build;

// 夜间模式判断：uiMode 掩码 0x30（UI_MODE_NIGHT_MASK），0x20（UI_MODE_NIGHT_YES）为夜间
public class UI {
    // 48 = UI_MODE_NIGHT_MASK、32 = UI_MODE_NIGHT_YES；两个 SDK 分支代码相同，版本判断实为冗余
    private static boolean isSystemNightMode(Context context) {
        if (Build.VERSION.SDK_INT >= 29) {
            return (context.getResources().getConfiguration().uiMode & 48) == 32;
        }
        return (context.getResources().getConfiguration().uiMode & 48) == 32;
    }

    public static boolean isNightMode(Context context) {
        return isSystemNightMode(context);
    }
}
