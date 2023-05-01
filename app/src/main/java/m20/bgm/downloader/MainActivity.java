package m20.bgm.downloader;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.navigation.NavigationView;

import m20.bgm.downloader.activities.AdvertiseCenterActivity;
import m20.bgm.downloader.activities.PicBgmFinderActivity;
import m20.bgm.downloader.activities.HistorySearchActivity;
import m20.bgm.downloader.activities.TVConnectActivity;
import m20.bgm.downloader.activities.LaterSeeActivity;
import m20.bgm.downloader.settings.MainSettingsActivity;
import m20.bgm.downloader.utils.ApplicationCheck;
import m20.bgm.downloader.utils.MainSearchlistUtils;
import m20.bgm.downloader.utils.MainUserGuidelineShower;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.advertise.AdvertiseShowerManager;
import m20.bgm.downloader.utils.advertise.DonateDialog;
import m20.bgm.downloader.utils.advertise.AdvertiseShower;
import m20.bgm.downloader.utils.advertise.StartTimesCounter;
import m20.bgm.downloader.utils.banner.MainBannerShower;
import m20.bgm.downloader.utils.calendar.BgmCalendarShower;
import m20.bgm.downloader.utils.mainpage_top_hint.MainpageTopHintInfoGet;
import m20.bgm.downloader.utils.notice.WebNoticeUtils;

public class MainActivity extends AppCompatActivity {

    public static int startTimes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        startTimes = StartTimesCounter.getStartTimes(this);

        Toolbar toolbar = findViewById(R.id.main_toolbar); // Toolbar
        setSupportActionBar(toolbar); // 设置 ActionBar 与 Toolbar 绑定

        // 状态栏相关
        UIUtils.setTranslucentStatus(this);
        View statusBar = findViewById(R.id.statusBarView);
        ViewGroup.LayoutParams layoutParams = statusBar.getLayoutParams();
        layoutParams.height = UIUtils.getStatusBarHeight();

        // 标题栏设置
        toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.main_toolbar_search) {
                    // 打开搜索页面
                    startActivity(new Intent(MainActivity.this, SearchActivity.class).putExtra("keyword", ""));
                } else if (item.getItemId() == R.id.main_toolbar_tv) {
                    // 连接电视页面
                    startActivity(new Intent(MainActivity.this, TVConnectActivity.class).putExtra("shell", "[bgmTV_tryConnectAction][bgmTV_IPINFO]"));
                } else if (item.getItemId() == R.id.main_toolbar_donate) {
                    DonateDialog.showDonateDialog(MainActivity.this);
                }
                return true;
            }
        });

        // 点击菜单展开侧边栏
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((DrawerLayout) findViewById(R.id.main_drawer)).openDrawer(Gravity.LEFT);
            }
        });

        // Banner 相关
        MainBannerShower.showBanner(MainActivity.this, MainActivity.this);

        // 进行启动时检查
        ApplicationCheck.check(this);

        ((TextView) findViewById(R.id.main_appver)).setText("版本 " + Config.appVersion);

        // 新手指引
        MainUserGuidelineShower.showUserGuideline(MainActivity.this);

        // 广告中心
        if (AdvertiseShowerManager.INSTANCE.getADShowerStatus(this)) {
            if (UIUtils.isDarkMode(this)) {
                ((LinearLayout) findViewById(R.id.main_drawer_adcenter_background)).setBackgroundColor(0xff2a1313);
            }
        } else {
            if (UIUtils.isDarkMode(this)) {
                ((LinearLayout) findViewById(R.id.main_drawer_adcenter_background)).setBackgroundColor(0xff172418);
            } else {
                ((LinearLayout) findViewById(R.id.main_drawer_adcenter_background)).setBackgroundColor(0xffe8f5e9);
            }
            ((TextView) findViewById(R.id.main_nav_adhint)).setText("免广告权益生效中");
        }

        if (UIUtils.isDarkMode(this)) {
            ((TextView) findViewById(R.id.main_nav_adhint)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.main_nav_adhint_sub)).setTextColor(getResources().getColor(R.color.grey_500));
        }

        (findViewById(R.id.main_drawer_adcenter)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, AdvertiseCenterActivity.class));
            }
        });

        // 广告
        if (AdvertiseShowerManager.INSTANCE.getADShowerStatus(this)) {
            AdvertiseShower.showBannerAdvertisement(this, findViewById(R.id.main_ad));
        } else {
            ((LinearLayout) findViewById(R.id.main_ad_frame)).setVisibility(View.GONE);
        }

        // 捐赠提示
        // 在第 25、100 次启动时提示捐赠
        if (startTimes == 25 || startTimes == 100) {
            DonateDialog.showDonateDialog(this);
        }

        // mainpage_top_hint
        // 主页顶部提示栏内容加载
        MainpageTopHintInfoGet.getInfo(this);
        // 关闭提示内容
        findViewById(R.id.close_mainpage_top_hint_msg).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainpageTopHintInfoGet.setCancelInfo(MainActivity.this);
                findViewById(R.id.mainpage_top_hint_msg_frame).setVisibility(View.GONE);
            }
        });

        // 配置 searchlist
        MainSearchlistUtils.configSearchlist(this);

        // 使用教程
        setViewClickStartActivity(findViewById(R.id.main_tutorials), new Intent(this, BrowserActivity.class).putExtra("title", "使用教程").putExtra("url", "http://b.mstat.top/forum/?tid=12"), this);
        // 稍后再看
        setViewClickStartActivity(findViewById(R.id.main_wating_watch), new Intent(this, LaterSeeActivity.class), this);
        // 跳转关于界面
        setViewClickStartActivity(findViewById(R.id.main_about_app), new Intent(this, AboutActivity.class), this);
        // 以图搜番
        setViewClickStartActivity(findViewById(R.id.main_picture_search_bangumi), new Intent(this, PicBgmFinderActivity.class), this);
        // 进入收藏页面
        setViewClickStartActivity(findViewById(R.id.main_collection), new Intent(this, CollectionActivity.class), this);
        // 跳转搜索历史
        setViewClickStartActivity(findViewById(R.id.main_search_history), new Intent(this, HistorySearchActivity.class), this);
        // 跳转到设置页
        setViewClickStartActivity(findViewById(R.id.main_settings), new Intent(this, MainSettingsActivity.class), this);

        // 备用通知渠道加载
        WebNoticeUtils.showBackupNotice(this);

        // 加载通知公告
        WebNoticeUtils.showNotice(this);

        // 加载番剧日历
        BgmCalendarShower.showCalendar(this);

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_content_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 主页背景
            ((TextView) findViewById(R.id.main_calendar_loading)).setTextColor(getResources().getColor(R.color.grey_400)); // 番剧日历加载提示
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(Color.parseColor("#607d8b")); // 标题栏

            ((LinearLayout) findViewById(R.id.main_nav_hr_0)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 侧边栏分割线0

            ((NavigationView) findViewById(R.id.main_navigation)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 侧边栏背景
            ((TextView) findViewById(R.id.main_nav_sihint)).setTextColor(getResources().getColor(R.color.grey_600)); // 侧边栏搜索源提示
            ((LinearLayout) findViewById(R.id.main_nav_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 侧边栏分割线1
            ((TextView) findViewById(R.id.main_search_history_text)).setTextColor(getResources().getColor(R.color.grey_400)); // 搜索历史
            ((TextView) findViewById(R.id.main_settings_text)).setTextColor(getResources().getColor(R.color.grey_400)); // 设置
            ((LinearLayout) findViewById(R.id.main_nav_hr_2)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 侧边栏分割线2
            ((TextView) findViewById(R.id.main_tutorials_text)).setTextColor(getResources().getColor(R.color.grey_400)); // 使用教程
            ((TextView) findViewById(R.id.main_appver)).setTextColor(getResources().getColor(R.color.grey_600)); // app版本号
            ((TextView) findViewById(R.id.main_about_text)).setTextColor(getResources().getColor(R.color.grey_400)); // 关于App

            ((TextView) findViewById(R.id.main_ytsf_text)).setTextColor(getResources().getColor(R.color.grey_500)); //以图搜番
            ((TextView) findViewById(R.id.main_wdsc_text)).setTextColor(getResources().getColor(R.color.grey_500)); //我的收藏
            ((TextView) findViewById(R.id.main_shzk_text)).setTextColor(getResources().getColor(R.color.grey_500)); //稍后再看

            ((LinearLayout) findViewById(R.id.mainpage_top_hint_msg_style)).setBackgroundResource(R.drawable.mainpage_top_hint_black); // 主页顶部提示
            ((TextView) findViewById(R.id.mainpage_top_hint_msg)).setTextColor(getResources().getColor(R.color.grey_300));
            ((ImageView) findViewById(R.id.close_mainpage_top_hint_msg)).setImageDrawable(getResources().getDrawable(R.drawable.ic_baseline_close_white));
        }

    }

    public static void setViewClickStartActivity(View view, Intent intent, Activity activity) {
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity.startActivity(intent);
            }
        });
    }

    @Override
    protected void onRestart() {
        super.onRestart();

        // 检测深色模式状态是否更改
        SharedPreferences sharedPreferences = getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean haveSiEdits = sharedPreferences.getBoolean(MainSettingsActivity.settings_darkmode_changed, false);

        if (haveSiEdits) {
            // 标记没有更改自定义搜索源内容
            //步骤2： 实例化SharedPreferences.Editor对象
            SharedPreferences.Editor editor = sharedPreferences.edit();
            //步骤3：将获取过来的值放入文件
            editor.putBoolean(MainSettingsActivity.settings_darkmode_changed, false);
            //步骤4：提交
            editor.commit();
            // 重构Activity
            recreate();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_toolbar_menu, menu);
        return true;
    }
}