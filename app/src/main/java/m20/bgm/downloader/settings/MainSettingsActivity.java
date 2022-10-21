package m20.bgm.downloader.settings;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import m20.bgm.downloader.activities.SearchHistoryActivity;
import m20.bgm.downloader.utils.ApplicationCheck;
import m20.bgm.downloader.utils.SearchHistoryUtils;
import m20.bgm.downloader.utils.UIUtils;

public class MainSettingsActivity extends Activity {

    public static String settings_sharedPreferences = "settings_sp";
    public static String settings_search_history = "search_history";
    public static String settings_darkmode = "darkmode";
    public static String show_webpage_player = "show_webpage_player";
    public static String joinTestVersion = "join_test_version";


    public static String settings_darkmode_changed = "darkmode_changed";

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
        if (highlight_item != null) {
            switch (highlight_item) {
                case "search_history":
                    if (UIUtils.isDarkMode(MainSettingsActivity.this)) {
                        ((LinearLayout) findViewById(R.id.settings_searchistory_frame)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                    } else {
                        ((LinearLayout) findViewById(R.id.settings_searchistory_frame)).setBackgroundColor(getResources().getColor(R.color.yellow_50));
                    }
                    break;
                case "show_webpage_player":
                    if (UIUtils.isDarkMode(MainSettingsActivity.this)) {
                        ((LinearLayout) findViewById(R.id.settings_show_webpage_player_frame)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                    } else {
                        ((LinearLayout) findViewById(R.id.settings_show_webpage_player_frame)).setBackgroundColor(getResources().getColor(R.color.yellow_50));
                    }
                    break;
                case "join_test_program":
                    if (UIUtils.isDarkMode(MainSettingsActivity.this)) {
                        ((LinearLayout) findViewById(R.id.settings_join_test_frame)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                    } else {
                        ((LinearLayout) findViewById(R.id.settings_join_test_frame)).setBackgroundColor(getResources().getColor(R.color.yellow_50));
                    }
                    break;
                default:
            }
        }

        // 读取相关配置信息
        SharedPreferences sharedPreferences= getSharedPreferences(settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean[] searchHistory = {SettingsInfo.getSearchHistorySettings(MainSettingsActivity.this)}; // 搜索历史记录
        final int[] darkmode = {SettingsInfo.getDarkModeSettings(MainSettingsActivity.this)}; // 深色模式
        final boolean[] showWebPagePlayer = {SettingsInfo.getShowWebPagePlayer(MainSettingsActivity.this)}; // 加载播放器时显示原网页

        final boolean[] joinTestVerionProgram = {SettingsInfo.getJoinTestProgram(MainSettingsActivity.this)}; // 加入测试版计划
        // 是测试版本
        if (Config.isTestVersionType) {
            // 测试版默认开启加入测试版计划
            switchJoinTestVersionProgram(true);
            ((Switch) findViewById(R.id.settings_join_test)).setEnabled(false); // 锁定切换按钮
        }

        // 配置界面开关
        if (searchHistory[0]) {
            ((Switch) findViewById(R.id.settings_searchistory)).setChecked(true); // 搜索历史记录
        }
        if (showWebPagePlayer[0]) {
            ((Switch) findViewById(R.id.settings_show_webpage_player)).setChecked(true); // 加载播放器时显示原网页
        }
        if (joinTestVerionProgram[0]) {
            ((Switch) findViewById(R.id.settings_join_test)).setChecked(true); // 加载播放器时显示原网页
        }

        // 配置深色模式
        setDarkModeText(darkmode, this);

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
                    switchSearchHistory(true);
                    searchHistory[0] = true;((Switch) findViewById(R.id.settings_searchistory)).setChecked(true);
                }
            }
        });

        // 加载播放器时显示原网页
        ((Switch) findViewById(R.id.settings_show_webpage_player)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (showWebPagePlayer[0]) { switchShowWebpagePlayer(false);
                    Toast.makeText(MainSettingsActivity.this, "加载播放器时不会显示原网页", Toast.LENGTH_SHORT).show();
                    showWebPagePlayer[0] = false;((Switch) findViewById(R.id.settings_show_webpage_player)).setChecked(false); } else {
                    Toast.makeText(MainSettingsActivity.this, "加载播放器时将显示原网页，可能会影响使用体验", Toast.LENGTH_SHORT).show();
                    switchShowWebpagePlayer(true);showWebPagePlayer[0] = true;((Switch) findViewById(R.id.settings_show_webpage_player)).setChecked(true);
                }
            }
        });
        ((LinearLayout) findViewById(R.id.settings_show_webpage_player_frame)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (showWebPagePlayer[0]) {
                    ((Switch) findViewById(R.id.settings_show_webpage_player)).setChecked(false);
                } else {
                    ((Switch) findViewById(R.id.settings_show_webpage_player)).setChecked(true);
                }
            }
        });


        // 加入测试版体验计划
        ((Switch) findViewById(R.id.settings_join_test)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (joinTestVerionProgram[0]) {
                    switchJoinTestVersionProgram(false);
                    Toast.makeText(MainSettingsActivity.this, "取消加入测试版体验计划", Toast.LENGTH_SHORT).show();
                    joinTestVerionProgram[0] = false;((Switch) findViewById(R.id.settings_join_test)).setChecked(false);
                } else {
                    Toast.makeText(MainSettingsActivity.this, "加入测试版体验计划", Toast.LENGTH_SHORT).show();
                    switchJoinTestVersionProgram(true);
                    joinTestVerionProgram[0] = true;((Switch) findViewById(R.id.settings_join_test)).setChecked(true);
                    // 检查测试版更新
                    ApplicationCheck.checkUpd(MainSettingsActivity.this);
                }
            }
        });
        ((LinearLayout) findViewById(R.id.settings_join_test_frame)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Config.isTestVersionType) {
                    Toast.makeText(MainSettingsActivity.this, "测试版默认开启该选项且不可更改", Toast.LENGTH_SHORT).show();
                } else {
                    if (joinTestVerionProgram[0]) {
                        ((Switch) findViewById(R.id.settings_join_test)).setChecked(false);
                    } else {
                        ((Switch) findViewById(R.id.settings_join_test)).setChecked(true);
                    }
                }
            }
        });


        // 深色模式适配
        ((LinearLayout) findViewById(R.id.settings_darkmode_frame)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder;
                if (UIUtils.isDarkMode(MainSettingsActivity.this)) {
                    builder = new AlertDialog.Builder(MainSettingsActivity.this, R.style.Theme_MaterialComponents_DayNight_Dialog_Alert);
                } else {
                    builder = new AlertDialog.Builder(MainSettingsActivity.this);
                }
                builder.setTitle("深色模式选择");
                builder.setMessage("请选择软件显示的主题样式");
                builder.setCancelable(true);
                builder.setPositiveButton("跟随系统", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switchDarkMode(0);
                        recreate();
                    }
                });
                builder.setNegativeButton("始终深色", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switchDarkMode(1);
                        recreate();
                    }
                });
                builder.setNeutralButton("始终浅色", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switchDarkMode(2);
                        recreate();
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show(); // 显示弹窗
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏

            ((TextView) findViewById(R.id.settings_searchistory_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 记录搜索历史
            ((TextView) findViewById(R.id.settings_darkmode_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 深色模式
            ((TextView) findViewById(R.id.settings_show_webpage_player_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 加载播放器时显示原网页
            ((TextView) findViewById(R.id.settings_join_test_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 加入测试版

            ((LinearLayout) findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线1
            ((LinearLayout) findViewById(R.id.main_hr_2)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线2
            ((LinearLayout) findViewById(R.id.main_hr_3)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线3
            ((LinearLayout) findViewById(R.id.main_hr_4)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线3
        }

    }

    public void setDarkModeText(int[] darkmode, Activity activity) {
        // 配置深色模式文本
        if (darkmode[0] == 0) {
            // 0：跟随系统
            ((TextView) activity.findViewById(R.id.settings_darkmode)).setText("跟随系统");
        } else if (darkmode[0] == 1) {
            // 1：始终深色
            ((TextView) activity.findViewById(R.id.settings_darkmode)).setText("始终深色");
        } else if (darkmode[0] == 2) {
            // 2：始终浅色
            ((TextView) activity.findViewById(R.id.settings_darkmode)).setText("始终浅色");
        }
    }

    // 切换软件深色模式，传入代号
    public void switchDarkMode(int code) {
        //步骤1：创建一个SharedPreferences对象
        SharedPreferences sharedPreferences= getSharedPreferences(settings_sharedPreferences,Context.MODE_PRIVATE);
        //步骤2： 实例化SharedPreferences.Editor对象
        SharedPreferences.Editor editor = sharedPreferences.edit();
        //步骤3：将获取过来的值放入文件
        editor.putInt(settings_darkmode, code);
        editor.putBoolean(settings_darkmode_changed, true);
        //步骤4：提交
        editor.commit();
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

    // 加载播放器时显示原网页功能，传入是否开启
    public void switchShowWebpagePlayer(boolean enabled) {
        //步骤1：创建一个SharedPreferences对象
        SharedPreferences sharedPreferences= getSharedPreferences(settings_sharedPreferences,Context.MODE_PRIVATE);
        //步骤2： 实例化SharedPreferences.Editor对象
        SharedPreferences.Editor editor = sharedPreferences.edit();
        //步骤3：将获取过来的值放入文件
        editor.putBoolean(show_webpage_player, enabled);
        //步骤4：提交
        editor.commit();
    }

    // 加入测试版体验计划功能，传入是否开启
    public void switchJoinTestVersionProgram(boolean enabled) {
        //步骤1：创建一个SharedPreferences对象
        SharedPreferences sharedPreferences= getSharedPreferences(settings_sharedPreferences,Context.MODE_PRIVATE);
        //步骤2： 实例化SharedPreferences.Editor对象
        SharedPreferences.Editor editor = sharedPreferences.edit();
        //步骤3：将获取过来的值放入文件
        editor.putBoolean(joinTestVersion, enabled);
        //步骤4：提交
        editor.commit();
    }

}
