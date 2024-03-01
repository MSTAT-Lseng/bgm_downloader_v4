package m20.bgm.downloader.v4;

import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import java.util.Objects;
import m20.bgm.downloader.v4.component.UI;
import m20.bgm.downloader.v4.manager.SettingsManager;

// 设置页外壳：只承载 SettingsFragment，实际偏好读写都在 Fragment 内
public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_activity);
        // 仅首次创建时装载 Fragment，旋转重建时由系统恢复，避免重复添加
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.settings, new SettingsFragment()).commit();
        }
        ((ActionBar) Objects.requireNonNull(getSupportActionBar())).setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.background_color)));
        ActionBar supportActionBar = getSupportActionBar();
        SpannableString spannableString = new SpannableString(getResources().getString(R.string.title_activity_settings));
        spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.title_textcolor)), 0, spannableString.length(), 18);
        supportActionBar.setTitle(spannableString);
        Drawable drawableWrap = DrawableCompat.wrap(getResources().getDrawable(R.drawable.arrow_back_24px));
        DrawableCompat.setTint(drawableWrap, getResources().getColor(R.color.summary_textcolor));
        DrawableCompat.setTintMode(drawableWrap, PorterDuff.Mode.SRC_IN);
        supportActionBar.setHomeAsUpIndicator(drawableWrap);
        supportActionBar.setDisplayHomeAsUpEnabled(true);
        supportActionBar.setHomeButtonEnabled(true);
        if (UI.isNightMode(this)) {
            return;
        }
        getWindow().getDecorView().setSystemUiVisibility(8192);
    }

    // 偏好界面：从 SettingsManager 读旧值回填控件，改动时再写回
    public static class SettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
        static final boolean $assertionsDisabled = false;

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.root_preferences, rootKey);
            SettingsManager settingsManager = new SettingsManager(getActivity());
            ListPreference listPreference = (ListPreference) findPreference("use_dashboard");
            SwitchPreferenceCompat switchPreferenceCompat = (SwitchPreferenceCompat) findPreference("enabled_search_history");
            SwitchPreferenceCompat switchPreferenceCompat2 = (SwitchPreferenceCompat) findPreference("auto_check_updates");
            // XML 里只定义了选项列表，选中项需按持久化值手动回填（含空值兜底）
            if (settingsManager.getValue("use_dashboard", "").equals("acgrip")) {
                listPreference.setValue("acgrip");
            } else if (settingsManager.getValue("use_dashboard", "").equals("agefans")) {
                listPreference.setValue("agefans");
            } else if (settingsManager.getValue("use_dashboard", "").equals("mikan")) {
                listPreference.setValue("mikan");
            } else if (settingsManager.getValue("use_dashboard", "").equals("dmxq")) {
                listPreference.setValue("dmxq");
            } else if (settingsManager.getValue("use_dashboard", "").equals("ysjdm")) {
                listPreference.setValue("ysjdm");
            } else if (settingsManager.getValue("use_dashboard", "").equals("libvio")) {
                listPreference.setValue("libvio");
            } else if (settingsManager.getValue("use_dashboard", "").equals("qimiqimi")) {
                listPreference.setValue("qimiqimi");
            } else {
                listPreference.setValue("");
            }
            // 两个开关的偏好 key 与展示 key 不同名，需注意映射关系
            switchPreferenceCompat.setChecked(settingsManager.getValue("save_history", "true").equals("true"));
            switchPreferenceCompat2.setChecked(settingsManager.getValue("auto_check_update", "true").equals("true"));
            listPreference.setOnPreferenceChangeListener(this);
            switchPreferenceCompat.setOnPreferenceChangeListener(this);
            switchPreferenceCompat2.setOnPreferenceChangeListener(this);
        }

        @Override
        public boolean onPreferenceChange(Preference preference, Object newValue) {
            SettingsManager settingsManager = new SettingsManager(getActivity());
            String key = preference.getKey();
            // 按偏好 key 分流写回：UI key 与存储 key 不一致，最后一种情况是站点选择
            if (key.equals("enabled_search_history")) {
                settingsManager.saveValue("save_history", String.valueOf(newValue));
                return true;
            }
            if (key.equals("auto_check_updates")) {
                settingsManager.saveValue("auto_check_update", String.valueOf(newValue));
                return true;
            }
            settingsManager.saveValue("use_dashboard", String.valueOf(newValue));
            return true;
        }
    }
}
