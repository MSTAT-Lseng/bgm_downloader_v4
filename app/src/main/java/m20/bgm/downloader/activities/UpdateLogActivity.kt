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

        updateLog.text = "1. 本次重新适配了ZzzFun搜索源；\n" +
                "2. 本次适配了大米星球搜索源；\n" +
                "3. 本次适配了gzb007搜索源；\n" +
                "4. 优化了开屏广告的显示次数和显示方式；\n" +
                "5. 优化了免广告的策略和范围；优化了广告显示控制；\n" +
                "6. 优化了深色模式下App显示的部分细节；\n" +
                "7. 本次添加了樱花cd，EDD动漫，布米米影视，cykz，freeok，MX动漫搜索源列表";

        if (UIUtils.isDarkMode(this)) {
            mainFrame.setBackgroundColor(resources.getColor(R.color.grey_900))

            updateTitle.setTextColor(resources.getColor(R.color.grey_400))
            updateLog.setTextColor(resources.getColor(R.color.grey_500))
            appVer.setTextColor(resources.getColor(R.color.grey_500))

            updHr.setBackgroundColor(resources.getColor(R.color.grey_700))

        }

    }

}