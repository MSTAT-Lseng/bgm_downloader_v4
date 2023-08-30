package m20.bgm.downloader.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import m20.bgm.downloader.BrowserActivity
import m20.bgm.downloader.Config
import m20.bgm.downloader.R
import m20.bgm.downloader.utils.UIUtils

class UpdateLogActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_log)

        (findViewById<View>(R.id.main_toolbar) as Toolbar).setNavigationOnClickListener {
            finish() // 返回搜索页
        }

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

        updateLog.text = "1. 本次修复了番剧日历在深色模式下显示有误的问题；\n" +
                "2. 移除了 Dmla、Yhdmp 搜索源；\n" +
                "3. 重写了 Gimy 剧迷、AGE 动漫 搜索源；\n" +
                "4. 本次新增了 樱花 CD 搜索源；\n" +
                "5. 本次适配了 樱花 CD 的稍后再看；\n" +
                "6. 更新了 樱花动漫、AGE 动漫 的搜索源链接；\n" +
                "7. 修复了奇米奇米搜索源的在线观看问题；\n" +
                "8. 修复了 漫岛 TV 搜索源显示搜索结果错误的问题、更新了 漫岛 TV 的搜索源链接。";

        if (UIUtils.isDarkMode(this)) {
            mainFrame.setBackgroundColor(resources.getColor(R.color.grey_900))

            updateTitle.setTextColor(resources.getColor(R.color.grey_400))
            updateLog.setTextColor(resources.getColor(R.color.grey_500))
            appVer.setTextColor(resources.getColor(R.color.grey_500))

            updHr.setBackgroundColor(resources.getColor(R.color.grey_700))

        }

    }

}