package m20.bgm.downloader.activities

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnLongClickListener
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import com.superad.ad_lib.ADInitListener
import com.superad.ad_lib.ADManage
import com.superad.ad_lib.SuperRewardVideoAD
import com.superad.ad_lib.SuperRewardVideoADListener
import m20.bgm.downloader.Config
import m20.bgm.downloader.R
import m20.bgm.downloader.utils.ClipboardUtils
import m20.bgm.downloader.utils.UIUtils
import m20.bgm.downloader.utils.advertise.AdvertiseShowerManager
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date

class AdvertiseCenterActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_advertise_center)

        val status_hint_frame = findViewById<LinearLayout>(R.id.status_hint_frame)
        val statusBar = findViewById<View>(R.id.statusBarView)
        val statusBackground = findViewById<LinearLayout>(R.id.status_background)
        val task_cardbutton = findViewById<CardView>(R.id.task_cardbutton)

        val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd");

        var rewardCount = 0;

        // 状态栏相关
        UIUtils.setTranslucentStatus(this)
        val layoutParams = statusBar.layoutParams
        layoutParams.height = UIUtils.getStatusBarHeight()

        fun refreshState() {
            if (AdvertiseShowerManager.getADShowerStatus(this)) {
                // 显示广告
                if (UIUtils.isDarkMode(this)) {
                    task_cardbutton.setCardBackgroundColor(0xfff44336.toInt())
                    status_hint_frame.setBackgroundColor(0xffd32f2f.toInt())
                    statusBar.setBackgroundColor(0xffd32f2f.toInt())
                } else {
                    status_hint_frame.setBackgroundColor(0xffe67b75.toInt())
                    statusBar.setBackgroundColor(0xffe67b75.toInt())
                }
            } else {
                // 不显示广告
                if (UIUtils.isDarkMode(this)) {
                    task_cardbutton.setCardBackgroundColor(0xff4caf50.toInt())
                    status_hint_frame.setBackgroundColor(0xff388e3c.toInt())
                    statusBar.setBackgroundColor(0xff388e3c.toInt())
                } else {
                    status_hint_frame.setBackgroundColor(0xff31b06b.toInt())
                    statusBar.setBackgroundColor(0xff31b06b.toInt())
                }

                findViewById<TextView>(R.id.task_b_title).text = "免广告权益生效中";
                findViewById<TextView>(R.id.task_b_subtitle).text =
                    "截止至 " + simpleDateFormat.format(
                        AdvertiseShowerManager.getDisabledADDate(this)
                    );
            }
        }

        fun runTaskShow() {
            ADManage().initSDK(
                this@AdvertiseCenterActivity,
                Config.adid,
                object : ADInitListener {
                    override fun onSuccess() {
                        SuperRewardVideoAD(
                            this@AdvertiseCenterActivity,
                            object : SuperRewardVideoADListener {
                                override fun onADLoad() {
                                    Log.e("~~~~~", "onADLoad")
                                }

                                override fun onADShow() {
                                    Log.e("~~~~~", "onADShow")
                                }

                                override fun onReward(var1: Map<String, Any>) {
                                    Log.e("~~~~~", "onReward")
                                }

                                override fun onADClick() {
                                    Log.e("~~~~~", "onADClick")
                                }

                                override fun onVideoComplete() {
                                    Log.e("~~~~~", "onVideoComplete")
                                }

                                override fun onADClose() {
                                    Log.e("~~~~~", "onADClose")
                                    rewardCount += 1;
                                    Toast.makeText(
                                        this@AdvertiseCenterActivity,
                                        "您完成了一次广告任务",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    if (rewardCount == 2) {
                                        rewardCount = 0;
                                        // 添加日期
                                        AdvertiseShowerManager.addDisabledADDate(
                                            this@AdvertiseCenterActivity,
                                            1
                                        );
                                        findViewById<TextView>(R.id.task_finishcount).visibility =
                                            View.GONE;
                                    } else if (rewardCount == 1) {
                                        findViewById<TextView>(R.id.task_finishcount).visibility =
                                            View.VISIBLE;
                                    } else {
                                        findViewById<TextView>(R.id.task_finishcount).visibility =
                                            View.GONE;
                                    }
                                    refreshState();
                                }

                                override fun onError(var1: Any) {
                                    Log.e("~~~~~", "onError")
                                    Toast.makeText(
                                        this@AdvertiseCenterActivity,
                                        "广告加载失败",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                override fun onAdTypeNotSupport() {
                                    Log.e("~~~~~", "onAdTypeNotSupport")
                                }
                            })
                    }

                    override fun onError(code: Int, message: String) {
                        Toast.makeText(
                            this@AdvertiseCenterActivity,
                            "广告获取失败",
                            Toast.LENGTH_SHORT
                        )
                            .show()
                        Log.e("ad_init", "失败")
                    }
                })
        }

        fun checkDate(responseStr: String) {
            val responseDate = responseStr.substring(
                responseStr.indexOf("\"t\":\"") + "\"t\":\"".length,
                responseStr.indexOf("\"}}")
            ).toLong()
            val formatResponseDate = Date(responseDate)
            val currentDate = Date()

            if (formatResponseDate.year == currentDate.year && formatResponseDate.month == currentDate.month && formatResponseDate.day == currentDate.day) {
                runTaskShow()
            } else {
                Toast.makeText(
                    this@AdvertiseCenterActivity,
                    "网络日期与当前日期不匹配，请检查您的系统时间后重试。",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        refreshState();

        // 关闭提示内容
        findViewById<CardView>(R.id.task_cardbutton).setOnClickListener {
            val bakNoticeokHttpClient = OkHttpClient()
            val bakNoticerequest = Request.Builder()
                .url("http://api.m.taobao.com/rest/api3.do?api=mtop.common.getTimestamp")
                .removeHeader("User-Agent")
                .addHeader("User-Agent", Config.commonUA)
                .build()
            val bakNoticecall = bakNoticeokHttpClient.newCall(bakNoticerequest)
            bakNoticecall.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    this@AdvertiseCenterActivity.runOnUiThread(Runnable {
                        Toast.makeText(
                            this@AdvertiseCenterActivity,
                            "请连接网络",
                            Toast.LENGTH_SHORT
                        ).show();
                    })
                }

                @Throws(IOException::class)
                override fun onResponse(call: Call, response: Response) {
                    this@AdvertiseCenterActivity.runOnUiThread(Runnable {

                        response.body()?.let { it1 -> checkDate(it1.string()) }

                    })
                }
            })

        }

        findViewById<CardView>(R.id.task_cardbutton).setOnLongClickListener(OnLongClickListener {
            if (ClipboardUtils.getClipboardContent(this).equals("%Ddq_x9Z5RJvy0dPyn2C")) {
                AdvertiseShowerManager.addDisabledADDate(
                    this@AdvertiseCenterActivity,
                    15
                );
                Toast.makeText(this, "已经成功获取15日免广告权益", Toast.LENGTH_SHORT).show()
                refreshState()
                true
            } else {
                false
            }
        })


        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            statusBackground.setBackgroundResource(R.color.grey_900)
            findViewById<TextView>(R.id.adcenter_introduce_0).setTextColor(resources.getColor(R.color.grey_400))
            findViewById<TextView>(R.id.adcenter_introduce_1).setTextColor(resources.getColor(R.color.grey_400))
            findViewById<TextView>(R.id.adcenter_introduce_2).setTextColor(resources.getColor(R.color.grey_400))
            findViewById<TextView>(R.id.adcenter_introduce_3).setTextColor(resources.getColor(R.color.grey_400))

            findViewById<TextView>(R.id.task_textbutton).setTextColor(resources.getColor(R.color.grey_200))

            findViewById<ImageView>(R.id.nobanner_example).setImageResource(R.drawable.adcenter_nobanner_dark)
            findViewById<ImageView>(R.id.example_nosplash_adcenter).setImageResource(R.drawable.adcenter_nosplash_dark)
            findViewById<ImageView>(R.id.example_noalert_adcenter).setImageResource(R.drawable.adcenter_noalert_dark)
        }

    }

}