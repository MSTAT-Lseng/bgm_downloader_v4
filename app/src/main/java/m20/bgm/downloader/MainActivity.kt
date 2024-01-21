package m20.bgm.downloader

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.drawerlayout.widget.DrawerLayout
import com.github.mmin18.widget.RealtimeBlurView
import com.google.android.material.navigation.NavigationView
import m20.bgm.downloader.activities.HistorySearchActivity
import m20.bgm.downloader.activities.LaterSeeActivity
import m20.bgm.downloader.activities.PicBgmFinderActivity
import m20.bgm.downloader.settings.MainSettingsActivity
import m20.bgm.downloader.utils.AnimeInfoUtils
import m20.bgm.downloader.utils.ApplicationCheck
import m20.bgm.downloader.utils.IntentUtils
import m20.bgm.downloader.utils.MainSearchlistUtils
import m20.bgm.downloader.utils.MainUserGuidelineShower
import m20.bgm.downloader.utils.UIUtils
import m20.bgm.downloader.utils.advertise.DonateDialog
import m20.bgm.downloader.utils.advertise.StartTimesCounter
import m20.bgm.downloader.utils.banner.MainBannerShower
import m20.bgm.downloader.utils.calendar.BgmCalendarShower
import m20.bgm.downloader.utils.mainpage_top_hint.MainpageTopHintInfoGet
import m20.bgm.downloader.utils.notice.WebNoticeUtils

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        startTimes = StartTimesCounter.getStartTimes(this)

        // 状态栏相关
        UIUtils.setTranslucentStatus(this)
        val statusBar = findViewById<RelativeLayout>(R.id.main_headerbar)
        statusBar.setPadding(resources.getDimensionPixelSize(R.dimen.dp10), UIUtils.getStatusBarHeight() + resources.getDimensionPixelSize(R.dimen.dp10), resources.getDimensionPixelSize(R.dimen.dp10), resources.getDimensionPixelSize(R.dimen.dp8));
        statusBar.setOnClickListener {  } // 屏蔽底层点击。

        val layoutParams = findViewById<RealtimeBlurView>(R.id.main_headerbar_blur).layoutParams
        layoutParams.height = UIUtils.getStatusBarHeight() + resources.getDimensionPixelSize(R.dimen.dp55);

        if (UIUtils.isDarkMode(this@MainActivity)) {
            findViewById<RealtimeBlurView>(R.id.main_headerbar_blur).setOverlayColor(0xcc000000.toInt());

            // 浅色文字
            findViewById<TextView>(R.id.main_headerbar_title).setTextColor(resources.getColor(R.color.white));
            findViewById<ImageView>(R.id.main_toolbar_menu).setImageResource(R.drawable.menu_icon_light);
            findViewById<ImageView>(R.id.main_toolbar_donate).setImageResource(R.drawable.ic_baseline_card_giftcard_24);
            findViewById<ImageView>(R.id.main_toolbar_search).setImageResource(R.drawable.search_icon_light);
        }

        findViewById<LinearLayout>(R.id.main_scrollview_topfull).setPadding(0, UIUtils.getStatusBarHeight() + resources.getDimensionPixelSize(R.dimen.dp55) + + resources.getDimensionPixelSize(R.dimen.dp8),0,0)

        // 深色标题栏设置
        if (!UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarFontIconDark(this);
        }

        // 标题栏设置
        findViewById<ImageView>(R.id.main_toolbar_search).setOnClickListener {
            // 打开搜索页面
            startActivity(
                Intent(
                    this@MainActivity,
                    SearchActivity::class.java
                ).putExtra("keyword", "")
            )
        };

        findViewById<ImageView>(R.id.main_toolbar_donate).setOnClickListener {
            DonateDialog.showDonateDialog(this@MainActivity)
        };

        findViewById<ImageView>(R.id.main_toolbar_menu).setOnClickListener {
            // 打开侧边栏
            (findViewById<View>(R.id.main_drawer) as DrawerLayout).openDrawer(
                Gravity.LEFT
            )
            UIUtils.setStatusBarFontIconLight(this@MainActivity)
        }

        (findViewById<View>(R.id.main_drawer) as DrawerLayout).setDrawerListener(object :
            DrawerLayout.DrawerListener {
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {}
            override fun onDrawerOpened(drawerView: View) {
                UIUtils.setStatusBarFontIconLight(this@MainActivity)
            }
            override fun onDrawerClosed(drawerView: View) {
                if (!UIUtils.isDarkMode(this@MainActivity)) {
                    UIUtils.setStatusBarFontIconDark(this@MainActivity)
                }
            }
            override fun onDrawerStateChanged(newState: Int) {}
        })

        /*
        if (item.itemId == R.id.main_toolbar_tv) {
                // 连接电视页面
                startActivity(
                    Intent(
                        this@MainActivity,
                        TVConnectActivity::class.java
                    ).putExtra("shell", "[bgmTV_tryConnectAction][bgmTV_IPINFO]")
                )
            }
        }
        */

        // 关注 bilibili 账号
        findViewById<TextView>(R.id.main_bili_follow_1).setOnClickListener {
            openBilibiliAccount(this@MainActivity)
        }
        findViewById<ImageView>(R.id.main_bili_follow_2).setOnClickListener {
            openBilibiliAccount(this@MainActivity)
        }
        findViewById<TextView>(R.id.main_bili_follow_3).setOnClickListener {
            openBilibiliAccount(this@MainActivity)
        }
        findViewById<TextView>(R.id.main_bili_follow_4).setOnClickListener {
            openBilibiliAccount(this@MainActivity)
        }
        if (UIUtils.isDarkMode(this@MainActivity)) {
            findViewById<TextView>(R.id.main_bili_follow_1).setTextColor(resources.getColor(R.color.grey_600))
            findViewById<TextView>(R.id.main_bili_follow_3).setTextColor(resources.getColor(R.color.grey_600))
            findViewById<TextView>(R.id.main_bili_follow_4).setTextColor(resources.getColor(R.color.grey_600))
        }

        // Banner 相关
        MainBannerShower.showBanner(this@MainActivity, this@MainActivity)

        // 进行启动时检查
        ApplicationCheck.check(this)
        (findViewById<View>(R.id.main_appver) as TextView).text = "版本 " + Config.appVersion

        // 新手指引
        MainUserGuidelineShower.showUserGuideline(this@MainActivity)

        // 捐赠提示
        // 在第 25、50、100、200 次启动时提示捐赠
        if (startTimes == 25 || startTimes == 50 || startTimes == 100|| startTimes == 200) {
            DonateDialog.showDonateDialog(this)
        }

        // mainpage_top_hint
        // 主页顶部提示栏内容加载
        MainpageTopHintInfoGet.getInfo(this)
        // 关闭提示内容
        findViewById<View>(R.id.close_mainpage_top_hint_msg).setOnClickListener {
            MainpageTopHintInfoGet.setCancelInfo(this@MainActivity)
            findViewById<View>(R.id.mainpage_top_hint_msg_frame).visibility = View.GONE
        }

        // 配置 searchlist 搜索源列表
        MainSearchlistUtils.configSearchlist(this)

        // 使用教程
        setViewClickStartActivity(
            findViewById(R.id.main_tutorials),
            Intent(this, BrowserActivity::class.java).putExtra("title", "使用教程")
                .putExtra("url", "http://b.mstat.top/forum/?tid=12"),
            this
        )
        // 稍后再看
        setViewClickStartActivity(
            findViewById(R.id.main_wating_watch),
            Intent(this, LaterSeeActivity::class.java),
            this
        )
        // 跳转关于界面
        setViewClickStartActivity(
            findViewById(R.id.main_about_app),
            Intent(this, AboutActivity::class.java),
            this
        )
        // 以图搜番
        setViewClickStartActivity(
            findViewById(R.id.main_picture_search_bangumi),
            Intent(this, PicBgmFinderActivity::class.java),
            this
        )
        // 进入收藏页面
        setViewClickStartActivity(
            findViewById(R.id.main_collection),
            Intent(this, CollectionActivity::class.java),
            this
        )
        // 跳转搜索历史
        setViewClickStartActivity(
            findViewById(R.id.main_search_history),
            Intent(this, HistorySearchActivity::class.java),
            this
        )
        // 跳转到设置页
        setViewClickStartActivity(
            findViewById(R.id.main_settings),
            Intent(this, MainSettingsActivity::class.java),
            this
        )

        // 加载番剧资讯
        AnimeInfoUtils.showAnimeInfo(this);

        // 备用通知渠道加载
        WebNoticeUtils.showBackupNotice(this)

        // 加载通知公告
        WebNoticeUtils.showNotice(this)

        // 加载番剧日历
        BgmCalendarShower.showCalendar(this)

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            (findViewById<View>(R.id.main_content_frame) as FrameLayout).setBackgroundColor(
                resources.getColor(R.color.black)
            ) // 主页背景
            (findViewById<View>(R.id.main_calendar_loading) as TextView).setTextColor(
                resources.getColor(R.color.grey_400)
            ) // 番剧日历加载提示
            (findViewById<View>(R.id.main_nav_hr_0) as LinearLayout).setBackgroundColor(
                resources.getColor(R.color.grey_800)
            ) // 侧边栏分割线0
            (findViewById<View>(R.id.main_navigation) as NavigationView).setBackgroundColor(
                resources.getColor(R.color.grey_900)
            ) // 侧边栏背景
            (findViewById<View>(R.id.main_nav_sihint) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            ) // 侧边栏搜索源提示
            (findViewById<View>(R.id.main_nav_hr_1) as LinearLayout).setBackgroundColor(
                resources.getColor(R.color.grey_800)
            ) // 侧边栏分割线1
            (findViewById<View>(R.id.main_search_history_text) as TextView).setTextColor(
                resources.getColor(R.color.grey_400)
            ) // 搜索历史
            (findViewById<View>(R.id.main_settings_text) as TextView).setTextColor(
                resources.getColor(R.color.grey_400)
            ) // 设置
            (findViewById<View>(R.id.main_nav_hr_2) as LinearLayout).setBackgroundColor(
                resources.getColor(R.color.grey_800)
            ) // 侧边栏分割线2
            (findViewById<View>(R.id.main_tutorials_text) as TextView).setTextColor(
                resources.getColor(R.color.grey_400)
            ) // 使用教程
            (findViewById<View>(R.id.main_appver) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            ) // app版本号
            (findViewById<View>(R.id.main_about_text) as TextView).setTextColor(
                resources.getColor(R.color.grey_400)
            ) // 关于App
            (findViewById<View>(R.id.main_ytsf_text) as TextView).setTextColor(
                resources.getColor(R.color.grey_500)
            ) //以图搜番
            (findViewById<View>(R.id.main_wdsc_text) as TextView).setTextColor(
                resources.getColor(R.color.grey_500)
            ) //我的收藏
            (findViewById<View>(R.id.main_shzk_text) as TextView).setTextColor(
                resources.getColor(R.color.grey_500)
            ) //稍后再看
            (findViewById<View>(R.id.mainpage_top_hint_msg_style) as LinearLayout).setBackgroundResource(
                R.drawable.mainpage_top_hint_black
            ) // 主页顶部提示
            (findViewById<View>(R.id.mainpage_top_hint_msg) as TextView).setTextColor(
                resources.getColor(R.color.grey_300)
            )
            (findViewById<View>(R.id.close_mainpage_top_hint_msg) as ImageView).setImageDrawable(
                resources.getDrawable(R.drawable.ic_baseline_close_white)
            )

            findViewById<TextView>(R.id.main_anime_info_title).setTextColor(resources.getColor(R.color.grey_400))
        }
    }

    override fun onRestart() {
        super.onRestart()

        // 检测深色模式状态是否更改
        val sharedPreferences =
            getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, MODE_PRIVATE)
        val haveSiEdits =
            sharedPreferences.getBoolean(MainSettingsActivity.settings_darkmode_changed, false)
        if (haveSiEdits) {
            // 标记没有更改自定义搜索源内容
            //步骤2： 实例化SharedPreferences.Editor对象
            val editor = sharedPreferences.edit()
            //步骤3：将获取过来的值放入文件
            editor.putBoolean(MainSettingsActivity.settings_darkmode_changed, false)
            //步骤4：提交
            editor.commit()
            // 重构Activity
            recreate()
        }
    }

    companion object {
        var startTimes = 0
        fun setViewClickStartActivity(view: View, intent: Intent?, activity: Activity) {
            view.setOnClickListener { activity.startActivity(intent) }
        }

        fun openBilibiliAccount(activity: Activity) {
            IntentUtils.openUrl(Config.bilibiliUserURL, activity)
        }
    }
}