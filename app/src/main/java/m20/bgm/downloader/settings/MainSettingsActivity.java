package m20.bgm.downloader.settings;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.BrowserActivity;
import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.ApplicationCheck;
import m20.bgm.downloader.utils.UIUtils;

public class MainSettingsActivity extends Activity {

    public static String settings_sharedPreferences = "settings_sp", settings_search_history = "search_history", settings_darkmode = "darkmode", show_webpage_player = "show_webpage_player", joinTestVersion = "join_test_version", calendarBack = "calendar_back", calendarChannel = "calendar_channel", settings_darkmode_changed = "darkmode_changed";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_main);

        ((ImageView) findViewById(R.id.main_toolbar_back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        if (UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.black));
        } else {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.white));
            UIUtils.setStatusBarFontIconDark(this);
        }

        String highlight_item = getIntent().getStringExtra("highlight");

        // 高亮配置
        if (highlight_item != null) {
            switch (highlight_item) {
                case "search_history":
                    highLightItem(this, findViewById(R.id.settings_searchistory_frame));
                    break;
                case "show_webpage_player":
                    highLightItem(this, findViewById(R.id.settings_show_webpage_player_frame));
                    break;
                case "join_test_program":
                    highLightItem(this, findViewById(R.id.settings_join_test_frame));
                    break;
                case "calendar_back":
                    highLightItem(this, findViewById(R.id.settings_calendar_back_frame));
                    break;
                case "calendar_channel":
                    highLightItem(this, findViewById(R.id.settings_calendar_channel_frame));
                    break;
                default:
            }
        }

        // 读取相关配置信息
        final boolean[] searchHistory = {SettingsInfo.getSearchHistorySettings(this)} // 搜索历史记录
                , showWebPagePlayer = {SettingsInfo.getShowWebPagePlayer(this)} // 加载播放器时显示原网页
                , joinTestVerionProgram = {SettingsInfo.getJoinTestProgram(this)} // 加入测试版计划
                , calendarBackConfig = {SettingsInfo.getCalendarBack(this)}; // 番剧日历回退
        final int[] darkmode = {SettingsInfo.getDarkModeSettings(this)} // 深色模式
                , configCalendarChannel = {SettingsInfo.getCalendarChannel(this)}; // 番剧日历加载渠道

        // 是测试版本
        if (Config.isTestVersionType) {
            // 测试版默认开启加入测试版计划
            switchJoinTestVersionProgram(MainSettingsActivity.this, true);
            findViewById(R.id.settings_join_test).setEnabled(false); // 锁定切换按钮
            findViewById(R.id.settings_beta_version_frame).setVisibility(View.VISIBLE);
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
            findViewById(R.id.settings_beta_version_frame).setVisibility(View.VISIBLE);
        }
        if (calendarBackConfig[0]) {
            ((Switch) findViewById(R.id.settings_calendar_back)).setChecked(true); // 番剧日历回退
        }

        // 配置深色模式
        setDarkModeText(darkmode, this);
        // 配置搜索源渠道
        setCalendarChannelText(configCalendarChannel, this);

        // 搜索历史记录
        findViewById(R.id.settings_searchistory_frame).setOnClickListener(new View.OnClickListener() {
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
                if (searchHistory[0]) {
                    switchSearchHistory(MainSettingsActivity.this, false);
                    Toast.makeText(MainSettingsActivity.this, "已记录的搜索不会清除，将停止记录新的搜索事件", Toast.LENGTH_SHORT).show();
                    searchHistory[0] = false;
                    ((Switch) findViewById(R.id.settings_searchistory)).setChecked(false);
                } else {
                    Toast.makeText(MainSettingsActivity.this, "将继续记录新的搜索事件", Toast.LENGTH_SHORT).show();
                    switchSearchHistory(MainSettingsActivity.this, true);
                    searchHistory[0] = true;
                    ((Switch) findViewById(R.id.settings_searchistory)).setChecked(true);
                }
            }
        });

        // 加载播放器时显示原网页
        ((Switch) findViewById(R.id.settings_show_webpage_player)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (showWebPagePlayer[0]) {
                    switchShowWebpagePlayer(MainSettingsActivity.this, false);
                    Toast.makeText(MainSettingsActivity.this, "加载播放器时不会显示原网页", Toast.LENGTH_SHORT).show();
                    showWebPagePlayer[0] = false;
                    ((Switch) findViewById(R.id.settings_show_webpage_player)).setChecked(false);
                } else {
                    Toast.makeText(MainSettingsActivity.this, "加载播放器时将显示原网页，可能会影响使用体验", Toast.LENGTH_SHORT).show();
                    switchShowWebpagePlayer(MainSettingsActivity.this, true);
                    showWebPagePlayer[0] = true;
                    ((Switch) findViewById(R.id.settings_show_webpage_player)).setChecked(true);
                }
            }
        });
        findViewById(R.id.settings_show_webpage_player_frame).setOnClickListener(new View.OnClickListener() {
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
                    switchJoinTestVersionProgram(MainSettingsActivity.this, false);
                    Toast.makeText(MainSettingsActivity.this, "取消加入测试版体验计划", Toast.LENGTH_SHORT).show();
                    joinTestVerionProgram[0] = false;
                    ((Switch) findViewById(R.id.settings_join_test)).setChecked(false);
                    findViewById(R.id.settings_beta_version_frame).setVisibility(View.GONE);
                } else {
                    Toast.makeText(MainSettingsActivity.this, "加入测试版体验计划", Toast.LENGTH_SHORT).show();
                    switchJoinTestVersionProgram(MainSettingsActivity.this, true);
                    joinTestVerionProgram[0] = true;
                    ((Switch) findViewById(R.id.settings_join_test)).setChecked(true);
                    // 检查测试版更新
                    ApplicationCheck.checkUpd(MainSettingsActivity.this);
                    findViewById(R.id.settings_beta_version_frame).setVisibility(View.VISIBLE);
                }
            }
        });
        findViewById(R.id.settings_join_test_frame).setOnClickListener(new View.OnClickListener() {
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

        // 获取内测版安装包
        ((LinearLayout) findViewById(R.id.settings_beta_version_frame)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainSettingsActivity.this, BrowserActivity.class).putExtra("title", "获取内测版安装包").putExtra("url", "http://b.mstat.top/index.php/archives/729/"));
            }
        });

        // 番剧日历回退
        ((Switch) findViewById(R.id.settings_calendar_back)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (calendarBackConfig[0]) {
                    switchCalendarBack(MainSettingsActivity.this, false);
                    Toast.makeText(MainSettingsActivity.this, "日历回退功能关闭，重启软件生效", Toast.LENGTH_SHORT).show();
                    calendarBackConfig[0] = false;
                    ((Switch) findViewById(R.id.settings_calendar_back)).setChecked(false);
                } else {
                    Toast.makeText(MainSettingsActivity.this, "日历回退功能开启，重启软件生效", Toast.LENGTH_SHORT).show();
                    switchCalendarBack(MainSettingsActivity.this, true);
                    calendarBackConfig[0] = true;
                    ((Switch) findViewById(R.id.settings_calendar_back)).setChecked(true);
                }
            }
        });
        findViewById(R.id.settings_calendar_back_frame).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (calendarBackConfig[0]) {
                    ((Switch) findViewById(R.id.settings_calendar_back)).setChecked(false);
                } else {
                    ((Switch) findViewById(R.id.settings_calendar_back)).setChecked(true);
                }
            }
        });

        // 深色模式适配
        findViewById(R.id.settings_darkmode_frame).setOnClickListener(new View.OnClickListener() {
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
                        switchDarkMode(MainSettingsActivity.this, 0);
                        recreate();
                    }
                });
                builder.setNegativeButton("始终深色", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switchDarkMode(MainSettingsActivity.this, 1);
                        recreate();
                    }
                });
                builder.setNeutralButton("始终浅色", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switchDarkMode(MainSettingsActivity.this, 2);
                        recreate();
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show(); // 显示弹窗
            }
        });

        // 番剧日历回退
        findViewById(R.id.settings_calendar_channel_frame).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder;
                if (UIUtils.isDarkMode(MainSettingsActivity.this)) {
                    builder = new AlertDialog.Builder(MainSettingsActivity.this, R.style.Theme_MaterialComponents_DayNight_Dialog_Alert);
                } else {
                    builder = new AlertDialog.Builder(MainSettingsActivity.this);
                }
                builder.setTitle("番剧日历加载渠道选择");
                builder.setMessage("国内CDN加载速度快，但是日历内容可能更新不及时；源站内容保持最新，但是部分网络环境下可能加载日历出错。");
                builder.setCancelable(true);
                builder.setPositiveButton("国内CDN", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switchCalendarChannel(MainSettingsActivity.this, 0);
                        recreate();
                    }
                });
                builder.setNegativeButton("源站", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switchCalendarChannel(MainSettingsActivity.this, 1);
                        recreate();
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show(); // 显示弹窗
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 背景颜色

            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));


            ((TextView) findViewById(R.id.settings_searchistory_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 记录搜索历史
            ((TextView) findViewById(R.id.settings_darkmode_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 深色模式
            ((TextView) findViewById(R.id.settings_show_webpage_player_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 加载播放器时显示原网页
            ((TextView) findViewById(R.id.settings_join_test_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 加入测试版
            ((TextView) findViewById(R.id.settings_beta_version_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 获取测试版安装包
            ((TextView) findViewById(R.id.settings_calendar_back_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 番剧日历回退
            ((TextView) findViewById(R.id.settings_calendar_channel_text)).setTextColor(getResources().getColor(R.color.grey_300)); // 番剧日历回退

            ((LinearLayout) findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线1
            ((LinearLayout) findViewById(R.id.main_hr_2)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线2
            ((LinearLayout) findViewById(R.id.main_hr_3)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线3
            ((LinearLayout) findViewById(R.id.main_hr_4)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线4
            ((LinearLayout) findViewById(R.id.main_hr_5)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线5
            ((LinearLayout) findViewById(R.id.main_hr_6)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线6
            ((LinearLayout) findViewById(R.id.main_hr_7)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线7
        }
    }

    // 高亮条目
    private static void highLightItem(Activity activity, LinearLayout linearLayout) {
        if (UIUtils.isDarkMode(activity)) {
            linearLayout.setBackgroundColor(activity.getResources().getColor(R.color.grey_800));
        } else {
            linearLayout.setBackgroundColor(activity.getResources().getColor(R.color.yellow_50));
        }
    }

    // 配置深色模式文本
    public static void setDarkModeText(int[] darkmode, Activity activity) {
        switch (darkmode[0]) {
            case 0:
                // 0：跟随系统
                ((TextView) activity.findViewById(R.id.settings_darkmode)).setText("跟随系统");
                break;
            case 1:
                // 1：始终深色
                ((TextView) activity.findViewById(R.id.settings_darkmode)).setText("始终深色");
                break;
            case 2:
                // 2：始终浅色
                ((TextView) activity.findViewById(R.id.settings_darkmode)).setText("始终浅色");
                break;
        }
    }

    // 番剧日历加载渠道文本
    public static void setCalendarChannelText(int[] channelCode, Activity activity) {
        switch (channelCode[0]) {
            case 0:
                // 0：国内CDN
                ((TextView) activity.findViewById(R.id.settings_calendar_channel)).setText("国内CDN");
                break;
            case 1:
                // 1：源站
                ((TextView) activity.findViewById(R.id.settings_calendar_channel)).setText("源站");
                break;
        }
    }

    // 切换软件深色模式，传入代号
    public static void switchDarkMode(Activity activity, int code) {
        commonEditSP(activity, settings_darkmode, code);
        commonEditSP(activity, settings_darkmode_changed, true);
    }

    // 切换番剧日历加载渠道，传入代号
    public static void switchCalendarChannel(Activity activity, int code) {
        commonEditSP(activity, calendarChannel, code);
        Toast.makeText(activity, "更改成功，重启软件即可生效", Toast.LENGTH_SHORT).show();
    }

    // 切换搜索历史记录功能，传入是否开启
    public static void switchSearchHistory(Activity activity, boolean enabled) {
        commonEditSP(activity, settings_search_history, enabled);
    }

    // 加载播放器时显示原网页功能，传入是否开启
    public static void switchShowWebpagePlayer(Activity activity, boolean enabled) {
        commonEditSP(activity, show_webpage_player, enabled);
    }

    // 加入测试版体验计划功能，传入是否开启
    public static void switchJoinTestVersionProgram(Activity activity, boolean enabled) {
        commonEditSP(activity, joinTestVersion, enabled);
    }

    // 番剧日历回退功能，传入是否开启
    public static void switchCalendarBack(Activity activity, boolean enabled) {
        commonEditSP(activity, calendarBack, enabled);
    }

    // 编辑 boolean 方法
    public static void commonEditSP(Activity activity, String key, boolean enabled) {
        SharedPreferences.Editor editor = commonEditSPKernel(activity);
        //步骤3：将获取过来的值放入文件
        editor.putBoolean(key, enabled);
        //步骤4：提交
        editor.commit();
    }

    // 编辑 int 方法
    public static void commonEditSP(Activity activity, String key, int code) {
        SharedPreferences.Editor editor = commonEditSPKernel(activity);
        //步骤3：将获取过来的值放入文件
        editor.putInt(key, code);
        //步骤4：提交
        editor.commit();
    }

    public static SharedPreferences.Editor commonEditSPKernel(Activity activity) {
        //步骤1：创建一个SharedPreferences对象
        SharedPreferences sharedPreferences = activity.getSharedPreferences(settings_sharedPreferences, Context.MODE_PRIVATE);
        //步骤2： 实例化SharedPreferences.Editor对象
        SharedPreferences.Editor editor = sharedPreferences.edit();
        return editor;
    }

}
