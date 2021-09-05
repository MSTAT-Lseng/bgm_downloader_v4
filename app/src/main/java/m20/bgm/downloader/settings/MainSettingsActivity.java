package m20.bgm.downloader.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.R;

public class MainSettingsActivity extends Activity {

    public static String settings_sharedPreferences = "settings_sp";
    public static String settings_search_history = "search_history";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_main);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String highlight_item = getIntent().getStringExtra("highlight");
        // 高亮配置
        if (highlight_item != null && highlight_item.equals("search_history")) {
            ((LinearLayout) findViewById(R.id.settings_searchistory_frame)).setBackgroundColor(getResources().getColor(R.color.yellow_50));
        }

        // 读取相关配置信息
        SharedPreferences sharedPreferences= getSharedPreferences(settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean[] searchHistory = {sharedPreferences.getBoolean(settings_search_history, true)}; // 搜索历史记录

        // 配置界面开关
        if (searchHistory[0]) {
            ((Switch) findViewById(R.id.settings_searchistory)).setChecked(true); // 搜索历史记录
        }

        // 搜索历史记录
        ((LinearLayout) findViewById(R.id.settings_searchistory_frame)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (searchHistory[0]) {
                    ((Switch) findViewById(R.id.settings_searchistory)).setChecked(false);
                } else {
                    ((Switch) findViewById(R.id.settings_searchistory)).setChecked(true);
                }
            }
        });
        ((Switch) findViewById(R.id.settings_searchistory)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (searchHistory[0]) { switchSearchHistory(false);
                    Toast.makeText(MainSettingsActivity.this, "已记录的搜索不会清除，将停止记录新的搜索事件", Toast.LENGTH_SHORT).show();
                searchHistory[0] = false;((Switch) findViewById(R.id.settings_searchistory)).setChecked(false); } else {
                    Toast.makeText(MainSettingsActivity.this, "将继续记录新的搜索事件", Toast.LENGTH_SHORT).show();
                    switchSearchHistory(true);searchHistory[0] = true;((Switch) findViewById(R.id.settings_searchistory)).setChecked(true);
                }
            }
        });

    }

    // 切换搜索历史记录功能，传入是否开启
    public void switchSearchHistory(boolean enabled) {
        //步骤1：创建一个SharedPreferences对象
        SharedPreferences sharedPreferences= getSharedPreferences(settings_sharedPreferences,Context.MODE_PRIVATE);
        //步骤2： 实例化SharedPreferences.Editor对象
        SharedPreferences.Editor editor = sharedPreferences.edit();
        //步骤3：将获取过来的值放入文件
        editor.putBoolean(settings_search_history, enabled);
        //步骤4：提交
        editor.commit();
    }

}
