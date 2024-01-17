package m20.bgm.downloader.v4.manager;

import android.content.Context;
import android.content.SharedPreferences;

// 通用设置项存取：所有 key 统一放在 SettingsPref；KEY_VALUE 常量定义后未使用
public class SettingsManager {
    private static final String KEY_VALUE = "key_value";
    private static final String PREF_NAME = "SettingsPref";
    private SharedPreferences.Editor editor;
    private SharedPreferences sharedPreferences;

    public SettingsManager(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, 0);
        this.sharedPreferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
    }

    public void saveValue(String key, String value) {
        this.editor.putString(key, value);
        this.editor.apply();
    }

    public String getValue(String key, String defaultValue) {
        return this.sharedPreferences.getString(key, defaultValue);
    }

    public void removeValue(String key) {
        this.editor.remove(key);
        this.editor.apply();
    }

    public void clearAllValues() {
        this.editor.clear();
        this.editor.apply();
    }
}
