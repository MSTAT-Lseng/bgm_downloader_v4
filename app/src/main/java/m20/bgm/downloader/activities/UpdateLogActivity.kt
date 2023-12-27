package m20.bgm.downloader.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import m20.bgm.downloader.BrowserActivity
import m20.bgm.downloader.Config
import m20.bgm.downloader.R
import m20.bgm.downloader.utils.UIUtils

class UpdateLogActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_log)

        if (UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarColor(this, resources.getColor(R.color.black))
        } else {
            UIUtils.setStatusBarColor(this, resources.getColor(R.color.white))
            UIUtils.setStatusBarFontIconDark(this)
        }

        (findViewById<View>(R.id.main_toolbar_back) as ImageView).setOnClickListener { finish() }

        val mainFrame = findViewById<LinearLayout>(R.id.activity_frame)
        val appVer = findViewById<TextView>(R.id.app_ver)
        val updateLog = findViewById<TextView>(R.id.update_log)
        val updateTitle = findViewById<TextView>(R.id.updlog_title)
        val updHr = findViewById<LinearLayout>(R.id.updhr)

        findViewById<TextView>(R.id.update_history).setOnClickListener {
            startActivity(
                Intent(this@UpdateLogActivity, BrowserActivity::class.java).putExtra(
                    "title",
                    "版本发布记录"
                ).putExtra(
                    "url",
                    "http://b.mstat.top/index.php/archives/354/"
                )
            ) // 打开隐私声明

        }

        // 设置版本
        if (Config.isTestVersionType) {
            // 测试版
            appVer.text =
                "版本：" + Config.appVersion + "（" + Config.testAppVersion + " 测试版）" + "；平台：Android";
        } else {
            appVer.text = "版本：" + Config.appVersion + "；平台：Android";
        }

        updateLog.text = "1. 新版纯白样式适配更多页面；\n" +
                "2. 新增 布米米影视 搜索源；\n" +
                "3. 修复部分搜索源的卡顿问题；\n" +
                "4. 优化 1.5K 屏幕的番剧日历排列。";

        if (UIUtils.isDarkMode(this)) {
            mainFrame.setBackgroundColor(resources.getColor(R.color.black))

            updateTitle.setTextColor(resources.getColor(R.color.grey_400))
            updateLog.setTextColor(resources.getColor(R.color.grey_500))
            appVer.setTextColor(resources.getColor(R.color.grey_500))

            updHr.setBackgroundColor(resources.getColor(R.color.grey_700))

            (findViewById<View>(R.id.main_toolbar_hr) as LinearLayout).setBackgroundColor(
                resources.getColor(R.color.grey_900)
            )

            (findViewById<View>(R.id.main_toolbar_title) as TextView).setTextColor(
                resources.getColor(R.color.white)
            )
            (findViewById<View>(R.id.main_toolbar_back) as ImageView).setImageResource(R.drawable.baseline_arrow_back_ios_24_light)
            (findViewById<View>(R.id.main_toolbar) as RelativeLayout).setBackgroundColor(
                resources.getColor(R.color.black)
            )

        }

    }

}
