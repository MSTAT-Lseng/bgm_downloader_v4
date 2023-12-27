package m20.bgm.downloader

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import m20.bgm.downloader.customsi.AddCustomSearchIndexActivity
import m20.bgm.downloader.customsi.CustomSearchIndexViewActivity
import m20.bgm.downloader.searchlist.AcgRipActivity
import m20.bgm.downloader.searchlist.AcgnxActivity
import m20.bgm.downloader.searchlist.halihali.HaliHaliActivity
import m20.bgm.downloader.searchlist.MikanActivity
import m20.bgm.downloader.searchlist.MioBTActivity
import m20.bgm.downloader.searchlist.MyselfActivity
import m20.bgm.downloader.searchlist.bumimi3.Bumimi3Activity
import m20.bgm.downloader.searchlist.edd_anime.EddSearchActivity
import m20.bgm.downloader.searchlist.module_scriptor.ModuleOpener
import m20.bgm.downloader.settings.MainSettingsActivity
import m20.bgm.downloader.utils.CollectionUtils
import m20.bgm.downloader.utils.CustomSIParser
import m20.bgm.downloader.utils.CustomSIUtils
import m20.bgm.downloader.utils.JavaLuaModuleExchangeUtils
import m20.bgm.downloader.utils.MainUserGuidelineShower
import m20.bgm.downloader.utils.SearchHistoryUtils
import m20.bgm.downloader.utils.UIUtils
import m20.bgm.downloader.utils.UrlUtils
import m20.bgm.downloader.utils.db.CustomSIDatabaseHelper
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date

class SearchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        searchEditText = findViewById<EditText>(R.id.search_keyword) // 搜索框
        val searchEditText2 = searchEditText;
        // 获取传值关键词
        val keyword = intent.getStringExtra("keyword")
        (findViewById<View>(R.id.search_keyword) as EditText).setText(keyword) // 设置传值到搜索框

        findViewById<ImageView>(R.id.main_toolbar_back).setOnClickListener {
            finish()
        }

        if (UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarColor(this, resources.getColor(R.color.black));
        } else {
            UIUtils.setStatusBarColor(this, resources.getColor(R.color.white));
            UIUtils.setStatusBarFontIconDark(this);
        }

        // 初始化搜索源状态显示
        if (!isInitSearchlistStatus) {
            isInitSearchlistStatus = true
            searchlistStatus = intArrayOf(
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
            )
        }
        val searchlistStatusUrl = arrayOf(
            "https://mikanani.me/",
            "https://www.silisili.tv/",
            "http://www.yhdm9.net/",
            "https://www.agemys.org/",
            "http://buding3.com/",
            "https://acg.rip/",
            "http://www.qimiqimi.net/",
            "https://www.mandaowang.com/",
            "http://www.dmd85.com/",
            "http://www.zzzfun.com/",
            "https://www.acfun.cn/",
            "https://miobt.com/",
            "http://halihali1.com/",
            "https://share.acgnx.se/",
            "http://dfys6.com/",
            "https://myself-bbs.com/portal.php",
            "",
            "https://gimys.tv/",
            "",
            "https://ococ.me/",
            "http://cokemv.me/",
            "https://www.dmxq.cc/",
            "https://www.52gu.com/",
            "http://www.yinghuavideo.com/",
            "http://b.mstat.top/",
            "http://edddh3.com/",
            "http://m.bumimi3.com/"
        )

        // 搜索源绑定
        // 蜜柑计划
        runSearchlistCode(this, findViewById(R.id.search_mikan), 1)
        configSearchlistStatus(
            0,
            searchlistStatusUrl[0],
            findViewById(R.id.search_mikan_text),
            this
        )
        // 嘶哩嘶哩
        runSearchlistCode(this, findViewById(R.id.search_silisili), 2)
        configSearchlistStatus(
            1,
            searchlistStatusUrl[1],
            findViewById(R.id.search_silisili_text),
            this
        )
        // 樱花动漫
        runSearchlistCode(this, findViewById(R.id.search_imomoe), 3)
        configSearchlistStatus(
            2,
            searchlistStatusUrl[2],
            findViewById(R.id.search_imomoe_text),
            this
        )
        // AGE 动漫
        runSearchlistCode(this, findViewById(R.id.search_agefans), 4)
        configSearchlistStatus(
            3,
            searchlistStatusUrl[3],
            findViewById(R.id.search_agefans_text),
            this
        )
        // 布丁 520
        runSearchlistCode(this, findViewById(R.id.search_buding520), 5)
        configSearchlistStatus(
            4,
            searchlistStatusUrl[4],
            findViewById(R.id.search_buding520_text),
            this
        )
        // ACG.RIP
        runSearchlistCode(this, findViewById(R.id.search_acgrip), 6)
        configSearchlistStatus(
            5,
            searchlistStatusUrl[5],
            findViewById(R.id.search_acgrip_text),
            this
        )
        // 奇米奇米
        runSearchlistCode(this, findViewById(R.id.search_qimiqimi), 7)
        configSearchlistStatus(
            6,
            searchlistStatusUrl[6],
            findViewById(R.id.search_qimiqimi_text),
            this
        )
        // 风车动漫
        // 该搜索源已经废弃。
        // runSearchlistCode(this, findViewById(R.id.search_fengchedm), 8);
        // 漫岛TV
        runSearchlistCode(this, findViewById(R.id.search_mandaotv), 9)
        configSearchlistStatus(
            7,
            searchlistStatusUrl[7],
            findViewById(R.id.search_mandaotv_text),
            this
        )
        // 动漫岛
        runSearchlistCode(this, findViewById(R.id.search_dmd55), 10)
        configSearchlistStatus(
            8,
            searchlistStatusUrl[8],
            findViewById(R.id.search_dmd55_text),
            this
        )
        // ZzzFun
        runSearchlistCode(this, findViewById(R.id.search_zzzfun), 11)
        configSearchlistStatus(
            9,
            searchlistStatusUrl[9],
            findViewById(R.id.search_zzzfun_text),
            this
        )
        // EnliEnli
        /* 该搜索源已被废弃
        runSearchlistCode(this, findViewById(R.id.search_enlienli), 12);*/
        // AcFun
        runSearchlistCode(this, findViewById(R.id.search_acfun), 13)
        configSearchlistStatus(
            10,
            searchlistStatusUrl[10],
            findViewById(R.id.search_acfun_text),
            this
        )
        // MioBT
        runSearchlistCode(this, findViewById(R.id.search_miobt), 14)
        configSearchlistStatus(
            11,
            searchlistStatusUrl[11],
            findViewById(R.id.search_miobt_text),
            this
        )
        // 哈哩哈哩
        runSearchlistCode(this, findViewById(R.id.search_halihali), 15)
        configSearchlistStatus(
            12,
            searchlistStatusUrl[12],
            findViewById(R.id.search_halihali_text),
            this
        )
        // Acgnx
        runSearchlistCode(this, findViewById(R.id.search_acgnx), 16)
        configSearchlistStatus(
            13,
            searchlistStatusUrl[13],
            findViewById(R.id.search_acgnx_text),
            this
        )
        // Dfys6
        runSearchlistCode(this, findViewById(R.id.search_dfys6), 17)
        configSearchlistStatus(
            14,
            searchlistStatusUrl[14],
            findViewById(R.id.search_dfys6_text),
            this
        )
        // 233 动漫网
        // 该搜索源已经废弃
        // runSearchlistCode(this, findViewById(R.id.search_dm233), 18);
        // Myself 动漫
        runSearchlistCode(this, findViewById(R.id.search_myself), 19)
        configSearchlistStatus(
            15,
            searchlistStatusUrl[15],
            findViewById(R.id.search_myself_text),
            this
        )

        // Gimy 剧迷
        runSearchlistCode(this, findViewById(R.id.search_gimyjumi), 21)
        configSearchlistStatus(
            17,
            searchlistStatusUrl[17],
            findViewById(R.id.search_gimyjumi_text),
            this
        )

        // OCOC
        runSearchlistCode(this, findViewById(R.id.search_ococ), 23)
        configSearchlistStatus(
            19,
            searchlistStatusUrl[19],
            findViewById(R.id.search_ococ_text),
            this
        )
        // 鸭奈飞影视
        // 搜索源已经废弃 runSearchlistCode(this, findViewById(R.id.search_yanetflix), 24);
        // 恐怖鸭影视
        // 该搜索源已被废弃
        // runSearchlistCode(this, findViewById(R.id.search_kongbuya), 25);
        // cokemv
        runSearchlistCode(this, findViewById(R.id.search_cokemv), 26)
        configSearchlistStatus(
            20,
            searchlistStatusUrl[20],
            findViewById(R.id.search_cokemv_text),
            this
        )

        // 大米星球
        runSearchlistCode(this, findViewById(R.id.search_dmxq), 27)
        configSearchlistStatus(
            21,
            searchlistStatusUrl[21],
            findViewById(R.id.search_dmxq_text),
            this
        )

        // gzb007
        runSearchlistCode(this, findViewById(R.id.search_gzb007), 28)
        configSearchlistStatus(
            22,
            searchlistStatusUrl[22],
            findViewById(R.id.search_gzb007_text),
            this
        )

        // 樱花 CD
        runSearchlistCode(this, findViewById(R.id.search_yinghuacd), 29)
        configSearchlistStatus(
            23,
            searchlistStatusUrl[23],
            findViewById(R.id.search_yinghuacd_text),
            this
        )

        // 番剧屋
        runSearchlistCode(this, findViewById(R.id.search_animebox), 30)
        configSearchlistStatus(
            24,
            searchlistStatusUrl[24],
            findViewById(R.id.search_animebox_text),
            this
        )

        // EDD 动漫
        runSearchlistCode(this, findViewById(R.id.search_edd_anime), 31)
        configSearchlistStatus(
            25,
            searchlistStatusUrl[25],
            findViewById(R.id.search_edd_anime_text),
            this
        )

        // 布米米影视
        runSearchlistCode(this, findViewById(R.id.search_bumimi_anime), 32)
        configSearchlistStatus(
            26,
            searchlistStatusUrl[26],
            findViewById(R.id.search_bumimi_anime_text),
            this
        )

        // 添加关键词收藏
        (findViewById<View>(R.id.search_addcollection) as LinearLayout).setOnClickListener {
            // 判断输入框是否为空
            if (searchEditText2 != null) {
                if (TextUtils.isEmpty(searchEditText2.getText())) {
                    Toast.makeText(this@SearchActivity, "您当前没有输入内容", Toast.LENGTH_SHORT)
                        .show() // 提示没有输入内容
                } else {
                    CollectionUtils().insertKeyword(
                        searchEditText2.getText().toString(),
                        this@SearchActivity
                    ) // 尝试插入收藏
                    Toast.makeText(this@SearchActivity, "收藏成功", Toast.LENGTH_SHORT)
                        .show() // 提示成功
                }
            }
        }
        val customsiCursor = CustomSIUtils().queryKeyword(this) // 自定义搜索源读取
        if (customsiCursor.count != 0) {
            (findViewById<View>(R.id.current_no_si) as TextView).visibility = View.GONE
            // 添加条目
            while (customsiCursor.moveToNext()) {
                @SuppressLint("Range") val keywordItemData =
                    customsiCursor.getString(customsiCursor.getColumnIndex(CustomSIDatabaseHelper.KeywordTableBgmName)) // 获取条目数据
                val keywordItem = LinearLayout(this)
                keywordItem.setPadding(45, 35, 45, 35) // 设置边距
                keywordItem.orientation = LinearLayout.HORIZONTAL // 设置水平布局
                keywordItem.background = UIUtils.getSelectableItemBackground(this) // 设置水波纹
                val keywordItemText = TextView(this)
                keywordItemText.text = CustomSIParser.getSIName(keywordItemData) // 设置数据
                keywordItemText.textSize = 15f // 设置文字大小
                if (UIUtils.isDarkMode(this@SearchActivity)) {
                    keywordItemText.setTextColor(resources.getColor(R.color.grey_400))
                } else {
                    keywordItemText.setTextColor(Color.BLACK) // 设置文字颜色
                }
                keywordItemText.setPadding(0, 3, 25, 0) // 设置内边距
                val keywordImage = ImageView(this)
                keywordImage.setImageDrawable(resources.getDrawable(R.drawable.open_in_new_icon)) // 设置图标
                keywordImage.setColorFilter(resources.getColor(R.color.grey_600)) // 设置滤镜
                keywordItem.addView(keywordItemText) // 设置文本
                keywordItem.addView(keywordImage) // 设置图标
                keywordItem.setOnClickListener {
                    if (searchEditText2 != null) {
                        if (TextUtils.isEmpty(searchEditText2.getText().toString())) {
                            Toast.makeText(
                                this@SearchActivity,
                                "您当前没有输入内容",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            addSearchHistory(
                                searchEditText2.getText().toString(),
                                "自定义搜索源：" + CustomSIParser.getSIName(keywordItemData),
                                this@SearchActivity
                            ) // 添加历史记录
                            startActivity(
                                Intent(
                                    this@SearchActivity,
                                    CustomSearchIndexViewActivity::class.java
                                ).putExtra("data", keywordItemData)
                                    .putExtra("keyword", searchEditText2.getText().toString())
                            ) // 打开搜索源
                        }
                    }
                }
                keywordItem.setOnLongClickListener {
                    try {
                        CustomSIUtils().removeKeyword(
                            keywordItemData,
                            this@SearchActivity
                        ) // 执行删除数据
                        Toast.makeText(
                            this@SearchActivity,
                            "删除自定义条目成功",
                            Toast.LENGTH_SHORT
                        ).show() // 显示成功提示
                        recreate() // 更新界面
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@SearchActivity,
                            "删除自定义条目失败，请联系开发者报告问题：$e",
                            Toast.LENGTH_SHORT
                        ).show() // 提示失败
                        Log.e("keyword_customsi", e.toString()) // 打印 Log
                    }
                    true
                }
                (findViewById<View>(R.id.search_customsi_area) as LinearLayout).addView(keywordItem) // 添加条目
            }
        }

        // 添加自定义搜索源
        (findViewById<View>(R.id.add_custom_searchindex) as ImageButton).setOnClickListener {
            startActivity(Intent(this@SearchActivity, AddCustomSearchIndexActivity::class.java))
            //JavaLuaModuleExchangeUtils.runLuaModule(SearchActivity.this, "custom_sl");
        }

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            (findViewById<View>(R.id.main_frame) as LinearLayout).setBackgroundColor(
                resources.getColor(R.color.black)
            ) // 背景颜色

            findViewById<LinearLayout>(R.id.main_toolbar_hr).setBackgroundColor(resources.getColor(R.color.grey_900))

            findViewById<TextView>(R.id.main_toolbar_title).setTextColor(resources.getColor(R.color.white))
            findViewById<ImageView>(R.id.main_toolbar_back).setImageResource(R.drawable.baseline_arrow_back_ios_24_light)
            findViewById<RelativeLayout>(R.id.main_toolbar).setBackgroundColor(resources.getColor(R.color.black))

            (findViewById<View>(R.id.searchicon) as ImageView).setImageDrawable(
                resources.getDrawable(R.drawable.search_icon_light)
            ) // 搜索图标
            (findViewById<View>(R.id.search_keyword) as EditText).setTextColor(
                resources.getColor(R.color.grey_300)
            ) // 搜索输入框
            (findViewById<View>(R.id.search_keyword) as EditText).setHintTextColor(
                resources.getColor(R.color.grey_600)
            ) // 搜索输入框提示文本
            (findViewById<View>(R.id.addcollection) as TextView).setTextColor(
                resources.getColor(R.color.grey_400)
            ) // 提示收藏
            (findViewById<View>(R.id.addcollection_sub) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            ) // 收藏注释文本
            (findViewById<View>(R.id.ysssy) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            ) // 预设搜索源

            // 预设搜索源文本
            if (searchlistStatus[0] == 0) {
                (findViewById<View>(R.id.search_mikan_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            (findViewById<View>(R.id.search_mikan_sub) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            )
            if (searchlistStatus[1] == 0) {
                (findViewById<View>(R.id.search_silisili_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[2] == 0) {
                (findViewById<View>(R.id.search_imomoe_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[3] == 0) {
                (findViewById<View>(R.id.search_agefans_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[4] == 0) {
                (findViewById<View>(R.id.search_buding520_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            (findViewById<View>(R.id.search_buding520_sub) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            )
            if (searchlistStatus[5] == 0) {
                (findViewById<View>(R.id.search_acgrip_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            (findViewById<View>(R.id.search_acgrip_sub) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            )
            if (searchlistStatus[6] == 0) {
                (findViewById<View>(R.id.search_qimiqimi_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            /* 风车动漫 该搜索源已经废弃
            ((TextView) findViewById(R.id.search_fengchedm_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_fengchedm_sub)).setTextColor(getResources().getColor(R.color.grey_600));*/if (searchlistStatus[7] == 0) {
                (findViewById<View>(R.id.search_mandaotv_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[8] == 0) {
                (findViewById<View>(R.id.search_dmd55_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[9] == 0) {
                (findViewById<View>(R.id.search_zzzfun_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            /* EnliEnli 该搜索源已被废弃
            ((TextView) findViewById(R.id.search_enlienli_text)).setTextColor(getResources().getColor(R.color.grey_400));*/(findViewById<View>(
                R.id.search_miobt_sub
            ) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            )
            if (searchlistStatus[11] == 0) {
                (findViewById<View>(R.id.search_miobt_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[12] == 0) {
                (findViewById<View>(R.id.search_halihali_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[13] == 0) {
                (findViewById<View>(R.id.search_acgnx_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            (findViewById<View>(R.id.search_acgnx_sub) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            )
            if (searchlistStatus[10] == 0) {
                (findViewById<View>(R.id.search_acfun_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            (findViewById<View>(R.id.search_acfun_sub) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            )
            if (searchlistStatus[14] == 0) {
                (findViewById<View>(R.id.search_dfys6_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            // ((TextView) findViewById(R.id.search_dm233_text)).setTextColor(getResources().getColor(R.color.grey_400)); 233动漫网 搜索源已经废弃
            if (searchlistStatus[15] == 0) {
                (findViewById<View>(R.id.search_myself_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }

            if (searchlistStatus[19] == 0) {
                (findViewById<View>(R.id.search_ococ_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            // ((TextView) findViewById(R.id.search_yanetflix_text)).setTextColor(getResources().getColor(R.color.grey_400)); 鸭奈飞影视 搜索源已经废弃
            // ((TextView) findViewById(R.id.search_kongbuya_text)).setTextColor(getResources().getColor(R.color.grey_400)); 恐怖鸭影视 搜索源已被废弃
            if (searchlistStatus[20] == 0) {
                (findViewById<View>(R.id.search_cokemv_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[17] == 0) {
                (findViewById<View>(R.id.search_gimyjumi_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[21] == 0) {
                (findViewById<View>(R.id.search_dmxq_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[22] == 0) {
                (findViewById<View>(R.id.search_gzb007_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[23] == 0) {
                (findViewById<View>(R.id.search_yinghuacd_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[24] == 0) {
                (findViewById<View>(R.id.search_animebox_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[25] == 0) {
                (findViewById<View>(R.id.search_edd_anime_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            if (searchlistStatus[26] == 0) {
                (findViewById<View>(R.id.search_bumimi_anime_text) as TextView).setTextColor(
                    resources.getColor(R.color.grey_400)
                )
            }
            (findViewById<View>(R.id.search_animebox_sub) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            )
            (findViewById<View>(R.id.search_gimyjumi_sub) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            )
            (findViewById<View>(R.id.moresi_hint) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            ) // 更多搜索源
            (findViewById<View>(R.id.customsi_titletext) as TextView).setTextColor(
                resources.getColor(R.color.grey_600)
            ) // 自定义搜索源
            (findViewById<View>(R.id.current_no_si) as TextView).setTextColor(
                resources.getColor(R.color.grey_700)
            ) // 无已自定义的搜索源
            (findViewById<View>(R.id.main_hr_1) as LinearLayout).setBackgroundColor(
                resources.getColor(R.color.grey_800)
            ) // 分割线1
            (findViewById<View>(R.id.main_hr_2) as LinearLayout).setBackgroundColor(
                resources.getColor(R.color.grey_800)
            ) // 分割线2

            // 添加自定义搜索源按钮
            (findViewById<View>(R.id.add_custom_searchindex) as ImageButton).setBackgroundColor(
                resources.getColor(R.color.grey_900)
            )
            (findViewById<View>(R.id.add_custom_searchindex) as ImageButton).setImageDrawable(
                resources.getDrawable(R.drawable.add_icon_light)
            )
        }
    }

    override fun onRestart() {
        super.onRestart()
        // 读取是否有搜索源更改
        val sharedPreferences = getSharedPreferences("customsi", MODE_PRIVATE)
        val haveSiEdits = sharedPreferences.getBoolean("have_si_edit", false)
        if (haveSiEdits) {
            // 标记没有更改自定义搜索源内容
            //步骤2： 实例化SharedPreferences.Editor对象
            val editor = sharedPreferences.edit()
            //步骤3：将获取过来的值放入文件
            editor.putBoolean("have_si_edit", false)
            //步骤4：提交
            editor.commit()
            // 重构Activity
            recreate()
        }
    }

    companion object {
        var searchEditText: EditText? = null
        private const val searchAvailableCount = 0
        private lateinit var searchlistStatus: IntArray
        private var isInitSearchlistStatus = false

        // 运行搜索源代号
        fun runSearchlistCode(activity: Activity, view: View, code: Int) {
            view.setOnClickListener {
                startListActivity(code, searchEditText!!.text.toString(), activity) // 打开搜索源
            }
        }

        private fun configSearchlistStatus(
            code: Int,
            url: String,
            textView: TextView,
            activity: Activity
        ) {
            when (searchlistStatus[code]) {
                0 ->                 // no request
                    requestSearchlistStatus(url, textView, activity, code)

                1 ->                 // failed
                    setSearchlistStatusFailed(textView, activity)

                2 ->                 // available
                    setSearchlistStatusSuccess(textView, activity)
            }
        }

        private fun requestSearchlistStatus(
            url: String,
            view: TextView,
            activity: Activity,
            code: Int
        ) {
            val okHttpClient = OkHttpClient()
            val request = Request.Builder()
                .url(url).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build()
            val call = okHttpClient.newCall(request)
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    activity.runOnUiThread {
                        if (!e.toString().contains("UnknownHostException")) {
                            setSearchlistStatusFailed(view, activity)
                            searchlistStatus[code] = 1
                        }
                    }
                }

                @Throws(IOException::class)
                override fun onResponse(call: Call, response: Response) {
                    activity.runOnUiThread {
                        setSearchlistStatusSuccess(view, activity)
                        searchlistStatus[code] = 2
                    }
                }
            })
        }

        private fun setSearchlistStatusSuccess(view: TextView, activity: Activity) {
            if (UIUtils.isDarkMode(activity)) {
                view.setTextColor(activity.resources.getColor(R.color.green_700))
            } else {
                view.setTextColor(activity.resources.getColor(R.color.green_A700))
            }
        }

        private fun setSearchlistStatusFailed(view: TextView, activity: Activity) {
            if (UIUtils.isDarkMode(activity)) {
                view.setTextColor(activity.resources.getColor(R.color.red_A700))
            } else {
                view.setTextColor(activity.resources.getColor(R.color.red_A400))
            }
        }

        // 启动搜索源，传参搜索源代号、关键词、Activity
        fun startListActivity(searchCode: Int, keyword: String, activity: Activity) {
            if (TextUtils.isEmpty(keyword)) {
                Toast.makeText(activity, "您当前没有输入内容", Toast.LENGTH_SHORT).show()
            } else {
                // 提示信息
                if (MainUserGuidelineShower.isFirstActionSearch(activity)) {
                    MainUserGuidelineShower.showSearchNetworkHint(activity)
                } else {
                    when (searchCode) {
                        1 -> {
                            // Mikan Project
                            activity.startActivity(
                                Intent(
                                    activity,
                                    MikanActivity::class.java
                                ).putExtra("keyword", keyword)
                            ) // 跳转页面
                            addSearchHistory(keyword, "蜜柑计划", activity) // 添加历史记录
                        }

                        2 -> {
                            // Silisili
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "silisili", keyword)
                            )
                            addSearchHistory(keyword, "嘶哩嘶哩", activity) // 添加历史记录
                        }

                        3 -> {
                            // 樱花动漫
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "imomoe", keyword)
                            )
                            addSearchHistory(keyword, "樱花动漫", activity) // 添加历史记录
                        }

                        4 -> {
                            // AGE 动漫
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "agefans", keyword)
                            )
                            addSearchHistory(keyword, "AGE 动漫", activity) // 添加历史记录
                        }

                        5 -> {
                            // 布丁 520
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "buding520", keyword)
                            )
                            addSearchHistory(keyword, "布丁520", activity) // 添加历史记录
                        }

                        6 -> {
                            // ACG.RIP
                            activity.startActivity(
                                Intent(
                                    activity,
                                    AcgRipActivity::class.java
                                ).putExtra("keyword", keyword).putExtra("page", "1")
                            ) // 跳转页面
                            addSearchHistory(keyword, "ACG.RIP", activity) // 添加历史记录
                        }

                        7 -> {
                            // 奇米奇米
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "qimiqimi", keyword)
                            )
                            addSearchHistory(keyword, "奇米奇米", activity) // 添加历史记录
                        }

                        8 -> {}
                        9 -> {
                            // 漫岛TV
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "mandaotv", keyword)
                            )
                            addSearchHistory(keyword, "漫岛TV", activity) // 添加历史记录
                        }

                        10 -> {
                            // 动漫岛
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "dmd55", keyword)
                            )
                            addSearchHistory(keyword, "动漫岛", activity) // 添加历史记录
                        }

                        11 -> {
                            // ZzzFun
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "zzzfun", keyword)
                            )
                            addSearchHistory(keyword, "ZzzFun", activity) // 添加历史记录
                        }

                        12 -> {}
                        13 -> {
                            // AcFun
                            val keyMap: MutableMap<String, Any> = HashMap() // 初始化 URL 参数
                            keyMap["type"] = "bgm"
                            keyMap["keyword"] = keyword
                            activity.startActivity(
                                Intent(
                                    activity,
                                    BrowserActivity::class.java
                                ).putExtra("title", "AcFun").putExtra(
                                    "url",
                                    UrlUtils.getParamUrl("https://www.acfun.cn/search", keyMap)
                                )
                            )
                            addSearchHistory(keyword, "AcFun", activity)
                        }

                        14 -> {
                            // MioBT
                            activity.startActivity(
                                Intent(
                                    activity,
                                    MioBTActivity::class.java
                                ).putExtra("keyword", keyword).putExtra("page", "1")
                            )
                            addSearchHistory(keyword, "MioBT", activity) // 添加搜索记录
                        }

                        15 -> {
                            // 哈哩哈哩
                            activity.startActivity(
                                Intent(
                                    activity,
                                    HaliHaliActivity::class.java
                                ).putExtra("keyword", keyword)
                            )
                            addSearchHistory(keyword, "哈哩哈哩", activity) // 添加搜索记录
                        }

                        16 -> {
                            // Acgnx
                            activity.startActivity(
                                Intent(
                                    activity,
                                    AcgnxActivity::class.java
                                ).putExtra("keyword", keyword).putExtra("page", "1")
                            )
                            addSearchHistory(keyword, "末日动漫库", activity) // 添加搜索记录
                        }

                        17 -> {
                            // Dfys6
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "dfys6", keyword)
                            )
                            addSearchHistory(keyword, "Dfys6", activity) // 添加历史记录
                        }

                        18 -> {}
                        19 -> {
                            // Myself 动漫
                            activity.startActivity(
                                Intent(
                                    activity,
                                    MyselfActivity::class.java
                                ).putExtra("keyword", keyword).putExtra("page", "1").putExtra(
                                    "requrl",
                                    "https://myself-bbs.com/search.php?searchsubmit=yes"
                                )
                            )
                            addSearchHistory(keyword, "Myself动漫", activity) // 添加搜索记录
                        }

                        20 -> {
                            // 动漫啦

                        }

                        21 -> {
                            // Gimy 剧迷
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "gimytv", keyword)
                            )
                            addSearchHistory(keyword, "Gimy 剧迷", activity)
                        }

                        22 -> {
                            // Yhdmp
                        }

                        23 -> {
                            // OCOC
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "ococ", keyword)
                            )
                            addSearchHistory(keyword, "OCOC", activity) // 添加历史记录
                        }

                        24 -> {
                            // 鸭奈飞影视
                            /*activity.startActivity(
                                Intent(
                                    activity,
                                    YanetflixActivity::class.java
                                ).putExtra("keyword", keyword).putExtra("page", "1")
                            )
                            addSearchHistory(keyword, "鸭奈飞影视", activity)*/
                        }

                        25 -> {}
                        26 -> {
                            // cokemv
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "cokemv", keyword)
                            )
                            addSearchHistory(keyword, "cokemv", activity) // 添加历史记录
                        }

                        27 -> {
                            // 大米星球
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "dmxq", keyword)
                            )
                            addSearchHistory(keyword, "大米星球", activity) // 添加历史记录
                        }

                        28 -> {
                            // gzb007
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "gzb007", keyword)
                            )
                            addSearchHistory(keyword, "gzb007", activity) // 添加历史记录
                        }

                        29 -> {
                            // 樱花 CD
                            showTaskSearchlistModuleResult(
                                activity,
                                ModuleOpener.openAssetsModule(activity, "yinghuacd", keyword)
                            )
                            addSearchHistory(keyword, "樱花 CD", activity)
                        }


                        30 -> {
                            // 番剧屋
                            if (UIUtils.isDarkMode(activity)) {
                                JavaLuaModuleExchangeUtils.runLuaModule(activity, "<id>anime_box_search</id>" + keyword + "<dark>true</dark>")
                            } else {
                                JavaLuaModuleExchangeUtils.runLuaModule(activity, "<id>anime_box_search</id>" + keyword + "<dark>false</dark>")
                            }
                            addSearchHistory(keyword, "番剧屋", activity);
                        }

                        31-> {
                            // EDD 动漫
                            activity.startActivity(Intent(activity, EddSearchActivity::class.java)
                                .putExtra("keyword", keyword))
                        }

                        32 -> {
                            // 布米米影视
                            activity.startActivity(Intent(activity, Bumimi3Activity::class.java)
                                .putExtra("keyword", keyword))
                        }
                    }
                }
            }
        }

        private fun showTaskSearchlistModuleResult(activity: Activity, code: Int) {
            when (code) {
                ModuleOpener.ERROR_MODULE_PARSER_VERSION_TOO_LOW -> Toast.makeText(
                    activity,
                    "模块打开失败：当前模块不兼容此解析器，请将本软件更新到最新版本后重试。",
                    Toast.LENGTH_LONG
                ).show()

                ModuleOpener.SUCCESSFUL -> {}
            }
        }

        // 添加搜索历史，传参关键词，搜索源名称，Context
        fun addSearchHistory(keyword: String, searchindex: String, context: Context) {
            // 读取相关配置信息
            val sharedPreferences = context.getSharedPreferences(
                MainSettingsActivity.settings_sharedPreferences,
                MODE_PRIVATE
            )
            val searchHistory = booleanArrayOf(
                sharedPreferences.getBoolean(
                    MainSettingsActivity.settings_search_history,
                    true
                )
            ) // 搜索历史记录
            if (searchHistory[0]) {
                // 添加搜索记录
                try {
                    var sim = ""
                    sim = try {
                        // 获取当前系统时间
                        val date = Date()
                        val time = date.toLocaleString()
                        val dateFormat = SimpleDateFormat("MM月dd日 HH时mm分ss秒")
                        dateFormat.format(date)
                    } catch (e: Exception) {
                        "01月01日 00时00分00秒"
                    }
                    SearchHistoryUtils().insertKeyword(
                        keyword + "m20bdown_sinde" + searchindex + "m20bdown_stime" + sim,
                        context
                    ) // 尝试插入收藏
                } catch (e: Exception) {
                    Log.e("keyword_search_history", e.toString()) // 打印 Log
                }
            }
        }
    }
}