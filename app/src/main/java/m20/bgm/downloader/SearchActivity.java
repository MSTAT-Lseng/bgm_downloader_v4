package m20.bgm.downloader;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import m20.bgm.downloader.customsi.AddCustomSearchIndexActivity;
import m20.bgm.downloader.customsi.CustomSearchIndexViewActivity;
import m20.bgm.downloader.searchlist.AcgRipActivity;
import m20.bgm.downloader.searchlist.AcgnxActivity;
import m20.bgm.downloader.searchlist.Dfys6Activity;
import m20.bgm.downloader.searchlist.DmlaActivity;
import m20.bgm.downloader.searchlist.GimyJuMiActivity;
import m20.bgm.downloader.searchlist.HaliHaliActivity;
import m20.bgm.downloader.searchlist.MikanActivity;
import m20.bgm.downloader.searchlist.MioBTActivity;
import m20.bgm.downloader.searchlist.MyselfActivity;
import m20.bgm.downloader.searchlist.OCOCActivity;
import m20.bgm.downloader.searchlist.YanetflixActivity;
import m20.bgm.downloader.searchlist.YhdmpActivity;
import m20.bgm.downloader.searchlist.ZzzFunActivity;
import m20.bgm.downloader.searchlist.module_scriptor.ModuleOpener;
import m20.bgm.downloader.settings.MainSettingsActivity;
import m20.bgm.downloader.utils.CollectionUtils;
import m20.bgm.downloader.utils.CustomSIParser;
import m20.bgm.downloader.utils.CustomSIUtils;
import m20.bgm.downloader.utils.MainUserGuidelineShower;
import m20.bgm.downloader.utils.SearchHistoryUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import m20.bgm.downloader.utils.advertise.AdvertiseShower;
import m20.bgm.downloader.utils.advertise.SearchCountManager;
import m20.bgm.downloader.utils.db.CustomSIDatabaseHelper;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class SearchActivity extends Activity {

    public static EditText searchEditText;
    private static int searchAvailableCount;
    private static int[] searchlistStatus;
    private static boolean isInitSearchlistStatus = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_search);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 返回主界面
            }
        }); // 标题栏返回按钮

        searchEditText = findViewById(R.id.search_keyword); // 搜索框
        // 获取传值关键词
        String keyword = getIntent().getStringExtra("keyword");
        ((EditText) findViewById(R.id.search_keyword)).setText(keyword); // 设置传值到搜索框

        // 获取搜索次数
        searchAvailableCount = SearchCountManager.getAvailableCount(this);
        ((TextView) findViewById(R.id.available_text_count)).setText(searchAvailableCount + "");
        ((ImageView) findViewById(R.id.available_text_hint_btn)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SearchCountManager.showHintDialog(SearchActivity.this);
            }
        });

        // 广告显示
        AdvertiseShower.showBannerAdvertisement(this, findViewById(R.id.search_bannerad));

        // 初始化搜索源状态显示
        if (!isInitSearchlistStatus) {
            isInitSearchlistStatus = true;
            searchlistStatus = new int[]{
                    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
            };
        }

        String[] searchlistStatusUrl = new String[]{
                "https://mikanani.me/",
                "https://www.silisili.tv/",
                "http://www.dm88.me/",
                "https://www.agemys.net/",
                "http://buding3.com/",
                "https://acg.rip/",
                "http://www.qimiqimi.net/",
                "https://www.mandaoo.com/",
                "http://www.dmd85.com/",
                "http://www.zzzfun.com/",
                "https://www.acfun.cn/",
                "https://miobt.com/",
                "http://halihali1.com/",
                "https://share.acgnx.se/",
                "http://dfys6.com/",
                "https://myself-bbs.com/portal.php",
                "http://www.dmlaa.com/",
                "https://gimys.tv/",
                "https://www.yhdmp.net/",
                "https://ococ.me/",
                "http://cokemv.me/"
        };

        // 搜索源绑定
        // 蜜柑计划
        runSearchlistCode(this, findViewById(R.id.search_mikan), 1);
        configSearchlistStatus(0, searchlistStatusUrl[0], findViewById(R.id.search_mikan_text), this);
        // 嘶哩嘶哩
        runSearchlistCode(this, findViewById(R.id.search_silisili), 2);
        configSearchlistStatus(1, searchlistStatusUrl[1], findViewById(R.id.search_silisili_text), this);
        // 樱花动漫
        runSearchlistCode(this, findViewById(R.id.search_imomoe), 3);
        configSearchlistStatus(2, searchlistStatusUrl[2], findViewById(R.id.search_imomoe_text), this);
        // AGE 动漫
        runSearchlistCode(this, findViewById(R.id.search_agefans), 4);
        configSearchlistStatus(3, searchlistStatusUrl[3], findViewById(R.id.search_agefans_text), this);
        // 布丁 520
        runSearchlistCode(this, findViewById(R.id.search_buding520), 5);
        configSearchlistStatus(4, searchlistStatusUrl[4], findViewById(R.id.search_buding520_text), this);
        // ACG.RIP
        runSearchlistCode(this, findViewById(R.id.search_acgrip), 6);
        configSearchlistStatus(5, searchlistStatusUrl[5], findViewById(R.id.search_acgrip_text), this);
        // 奇米奇米
        runSearchlistCode(this, findViewById(R.id.search_qimiqimi), 7);
        configSearchlistStatus(6, searchlistStatusUrl[6], findViewById(R.id.search_qimiqimi_text), this);
        // 风车动漫
        // 该搜索源已经废弃。
        // runSearchlistCode(this, findViewById(R.id.search_fengchedm), 8);
        // 漫岛TV
        runSearchlistCode(this, findViewById(R.id.search_mandaotv), 9);
        configSearchlistStatus(7, searchlistStatusUrl[7], findViewById(R.id.search_mandaotv_text), this);
        // 动漫岛
        runSearchlistCode(this, findViewById(R.id.search_dmd55), 10);
        configSearchlistStatus(8, searchlistStatusUrl[8], findViewById(R.id.search_dmd55_text), this);
        // ZzzFun
        runSearchlistCode(this, findViewById(R.id.search_zzzfun), 11);
        configSearchlistStatus(9, searchlistStatusUrl[9], findViewById(R.id.search_zzzfun_text), this);
        // EnliEnli
        /* 该搜索源已被废弃
        runSearchlistCode(this, findViewById(R.id.search_enlienli), 12);*/
        // AcFun
        runSearchlistCode(this, findViewById(R.id.search_acfun), 13);
        configSearchlistStatus(10, searchlistStatusUrl[10], findViewById(R.id.search_acfun_text), this);
        // MioBT
        runSearchlistCode(this, findViewById(R.id.search_miobt), 14);
        configSearchlistStatus(11, searchlistStatusUrl[11], findViewById(R.id.search_miobt_text), this);
        // 哈哩哈哩
        runSearchlistCode(this, findViewById(R.id.search_halihali), 15);
        configSearchlistStatus(12, searchlistStatusUrl[12], findViewById(R.id.search_halihali_text), this);
        // Acgnx
        runSearchlistCode(this, findViewById(R.id.search_acgnx), 16);
        configSearchlistStatus(13, searchlistStatusUrl[13], findViewById(R.id.search_acgnx_text), this);
        // Dfys6
        runSearchlistCode(this, findViewById(R.id.search_dfys6), 17);
        configSearchlistStatus(14, searchlistStatusUrl[14], findViewById(R.id.search_dfys6_text), this);
        // 233 动漫网
        // 该搜索源已经废弃
        // runSearchlistCode(this, findViewById(R.id.search_dm233), 18);
        // Myself 动漫
        runSearchlistCode(this, findViewById(R.id.search_myself), 19);
        configSearchlistStatus(15, searchlistStatusUrl[15], findViewById(R.id.search_myself_text), this);
        // 动漫啦
        runSearchlistCode(this, findViewById(R.id.search_dmla), 20);
        configSearchlistStatus(16, searchlistStatusUrl[16], findViewById(R.id.search_dmla_text), this);
        // Gimy 剧迷
        runSearchlistCode(this, findViewById(R.id.search_gimyjumi), 21);
        configSearchlistStatus(17, searchlistStatusUrl[17], findViewById(R.id.search_gimyjumi_text), this);
        // Yhdmp
        runSearchlistCode(this, findViewById(R.id.search_yhdmp), 22);
        configSearchlistStatus(18, searchlistStatusUrl[18], findViewById(R.id.search_yhdmp_text), this);
        // OCOC
        runSearchlistCode(this, findViewById(R.id.search_ococ), 23);
        configSearchlistStatus(19, searchlistStatusUrl[19], findViewById(R.id.search_ococ_text), this);
        // 鸭奈飞影视
        // 搜索源已经废弃 runSearchlistCode(this, findViewById(R.id.search_yanetflix), 24);
        // 恐怖鸭影视
        // 该搜索源已被废弃
        // runSearchlistCode(this, findViewById(R.id.search_kongbuya), 25);
        // cokemv
        runSearchlistCode(this, findViewById(R.id.search_cokemv), 26);
        configSearchlistStatus(20, searchlistStatusUrl[20], findViewById(R.id.search_cokemv_text), this);

        // 添加关键词收藏
        ((LinearLayout) findViewById(R.id.search_addcollection)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 判断输入框是否为空
                if (TextUtils.isEmpty(searchEditText.getText())) {
                    Toast.makeText(SearchActivity.this, "您当前没有输入内容", Toast.LENGTH_SHORT).show(); // 提示没有输入内容
                } else {
                    new CollectionUtils().insertKeyword(searchEditText.getText().toString(), SearchActivity.this); // 尝试插入收藏
                    Toast.makeText(SearchActivity.this, "收藏成功", Toast.LENGTH_SHORT).show(); // 提示成功
                }
            }
        });

        Cursor customsiCursor = new CustomSIUtils().queryKeyword(this); // 自定义搜索源读取
        if (!(customsiCursor.getCount() == 0)) {
            ((TextView) findViewById(R.id.current_no_si)).setVisibility(View.GONE);
            // 添加条目
            while (customsiCursor.moveToNext()) {
                String keywordItemData = customsiCursor.getString(customsiCursor.getColumnIndex(CustomSIDatabaseHelper.KeywordTableBgmName)); // 获取条目数据

                LinearLayout keywordItem = new LinearLayout(this);
                keywordItem.setPadding(45, 35, 45, 35); // 设置边距
                keywordItem.setOrientation(LinearLayout.HORIZONTAL); // 设置水平布局
                keywordItem.setBackground(UIUtils.getSelectableItemBackground(this)); // 设置水波纹

                TextView keywordItemText = new TextView(this);
                keywordItemText.setText(CustomSIParser.getSIName(keywordItemData)); // 设置数据
                keywordItemText.setTextSize(15); // 设置文字大小
                if (UIUtils.isDarkMode(SearchActivity.this)) {
                    keywordItemText.setTextColor(getResources().getColor(R.color.grey_400));
                } else {
                    keywordItemText.setTextColor(Color.BLACK); // 设置文字颜色
                }
                keywordItemText.setPadding(0, 3, 25, 0); // 设置内边距

                ImageView keywordImage = new ImageView(this);
                keywordImage.setImageDrawable(getResources().getDrawable(R.drawable.open_in_new_icon)); // 设置图标
                keywordImage.setColorFilter(getResources().getColor(R.color.grey_600)); // 设置滤镜

                keywordItem.addView(keywordItemText); // 设置文本
                keywordItem.addView(keywordImage); // 设置图标
                keywordItem.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (TextUtils.isEmpty(searchEditText.getText().toString())) {
                            Toast.makeText(SearchActivity.this, "您当前没有输入内容", Toast.LENGTH_SHORT).show();
                        } else {
                            addSearchHistory(searchEditText.getText().toString(), "自定义搜索源：" + CustomSIParser.getSIName(keywordItemData), SearchActivity.this); // 添加历史记录
                            startActivity(new Intent(SearchActivity.this, CustomSearchIndexViewActivity.class).putExtra("data", keywordItemData).putExtra("keyword", searchEditText.getText().toString())); // 打开搜索源
                        }
                    }
                });
                keywordItem.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        try {
                            new CustomSIUtils().removeKeyword(keywordItemData, SearchActivity.this); // 执行删除数据
                            Toast.makeText(SearchActivity.this, "删除自定义条目成功", Toast.LENGTH_SHORT).show(); // 显示成功提示
                            SearchActivity.this.recreate(); // 更新界面
                        } catch (Exception e) {
                            Toast.makeText(SearchActivity.this, "删除自定义条目失败，请联系开发者报告问题：" + e.toString(), Toast.LENGTH_SHORT).show(); // 提示失败
                            Log.e("keyword_customsi", e.toString()); // 打印 Log
                        }
                        return true;
                    }
                });

                ((LinearLayout) findViewById(R.id.search_customsi_area)).addView(keywordItem); // 添加条目
            }
        }

        // 添加自定义搜索源
        ((ImageButton) findViewById(R.id.add_custom_searchindex)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SearchActivity.this, AddCustomSearchIndexActivity.class));
                //JavaLuaModuleExchangeUtils.runLuaModule(SearchActivity.this, "custom_sl");
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏

            ((ImageView) findViewById(R.id.searchicon)).setImageDrawable(getResources().getDrawable(R.drawable.search_icon_light)); // 搜索图标
            ((EditText) findViewById(R.id.search_keyword)).setTextColor(getResources().getColor(R.color.grey_300)); // 搜索输入框
            ((EditText) findViewById(R.id.search_keyword)).setHintTextColor(getResources().getColor(R.color.grey_600)); // 搜索输入框提示文本
            ((TextView) findViewById(R.id.addcollection)).setTextColor(getResources().getColor(R.color.grey_400)); // 提示收藏
            ((TextView) findViewById(R.id.addcollection_sub)).setTextColor(getResources().getColor(R.color.grey_600)); // 收藏注释文本
            ((TextView) findViewById(R.id.ysssy)).setTextColor(getResources().getColor(R.color.grey_600)); // 预设搜索源

            // 预设搜索源文本
            if (searchlistStatus[0] == 0) {
                ((TextView) findViewById(R.id.search_mikan_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            ((TextView) findViewById(R.id.search_mikan_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            if (searchlistStatus[1] == 0) {
                ((TextView) findViewById(R.id.search_silisili_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[2] == 0) {
                ((TextView) findViewById(R.id.search_imomoe_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[3] == 0) {
                ((TextView) findViewById(R.id.search_agefans_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[4] == 0) {
                ((TextView) findViewById(R.id.search_buding520_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            ((TextView) findViewById(R.id.search_buding520_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            if (searchlistStatus[5] == 0) {
                ((TextView) findViewById(R.id.search_acgrip_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            ((TextView) findViewById(R.id.search_acgrip_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            if (searchlistStatus[6] == 0) {
                ((TextView) findViewById(R.id.search_qimiqimi_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            /* 风车动漫 该搜索源已经废弃
            ((TextView) findViewById(R.id.search_fengchedm_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_fengchedm_sub)).setTextColor(getResources().getColor(R.color.grey_600));*/
            if (searchlistStatus[7] == 0) {
                ((TextView) findViewById(R.id.search_mandaotv_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[8] == 0) {
                ((TextView) findViewById(R.id.search_dmd55_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[9] == 0) {
                ((TextView) findViewById(R.id.search_zzzfun_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            ((TextView) findViewById(R.id.search_zzzfun_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            /* EnliEnli 该搜索源已被废弃
            ((TextView) findViewById(R.id.search_enlienli_text)).setTextColor(getResources().getColor(R.color.grey_400));*/
            ((TextView) findViewById(R.id.search_miobt_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            if (searchlistStatus[11] == 0) {
                ((TextView) findViewById(R.id.search_miobt_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[12] == 0) {
                ((TextView) findViewById(R.id.search_halihali_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[13] == 0) {
                ((TextView) findViewById(R.id.search_acgnx_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            ((TextView) findViewById(R.id.search_acgnx_sub)).setTextColor(getResources().getColor(R.color.grey_600));

            if (searchlistStatus[10] == 0) {
                ((TextView) findViewById(R.id.search_acfun_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            ((TextView) findViewById(R.id.search_acfun_sub)).setTextColor(getResources().getColor(R.color.grey_600));

            if (searchlistStatus[14] == 0) {
                ((TextView) findViewById(R.id.search_dfys6_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            // ((TextView) findViewById(R.id.search_dm233_text)).setTextColor(getResources().getColor(R.color.grey_400)); 233动漫网 搜索源已经废弃
            if (searchlistStatus[15] == 0) {
                ((TextView) findViewById(R.id.search_myself_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[16] == 0) {
                ((TextView) findViewById(R.id.search_dmla_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[18] == 0) {
                ((TextView) findViewById(R.id.search_yhdmp_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            if (searchlistStatus[19] == 0) {
                ((TextView) findViewById(R.id.search_ococ_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            // ((TextView) findViewById(R.id.search_yanetflix_text)).setTextColor(getResources().getColor(R.color.grey_400)); 鸭奈飞影视 搜索源已经废弃
            // ((TextView) findViewById(R.id.search_kongbuya_text)).setTextColor(getResources().getColor(R.color.grey_400)); 恐怖鸭影视 搜索源已被废弃
            if (searchlistStatus[20] == 0) {
                ((TextView) findViewById(R.id.search_cokemv_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }

            if (searchlistStatus[17] == 0) {
                ((TextView) findViewById(R.id.search_gimyjumi_text)).setTextColor(getResources().getColor(R.color.grey_400));
            }
            ((TextView) findViewById(R.id.search_gimyjumi_sub)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) findViewById(R.id.moresi_hint)).setTextColor(getResources().getColor(R.color.grey_600)); // 更多搜索源
            ((TextView) findViewById(R.id.customsi_titletext)).setTextColor(getResources().getColor(R.color.grey_600)); // 自定义搜索源
            ((TextView) findViewById(R.id.current_no_si)).setTextColor(getResources().getColor(R.color.grey_700)); // 无已自定义的搜索源

            ((TextView) findViewById(R.id.available_text_first)).setTextColor(getResources().getColor(R.color.grey_600)); // 搜索次数提示
            ((TextView) findViewById(R.id.available_text_times)).setTextColor(getResources().getColor(R.color.grey_600)); // 搜索次数提示
            ((TextView) findViewById(R.id.available_text_count)).setTextColor(getResources().getColor(R.color.red_A200)); // 搜索次数提示
            ((ImageView) findViewById(R.id.available_text_hint_btn)).setImageDrawable(getResources().getDrawable(R.drawable.ic_outline_info_24_white));

            ((LinearLayout) findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线1
            ((LinearLayout) findViewById(R.id.main_hr_2)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线2

            // 添加自定义搜索源按钮
            ((ImageButton) findViewById(R.id.add_custom_searchindex)).setBackgroundColor(getResources().getColor(R.color.grey_900));
            ((ImageButton) findViewById(R.id.add_custom_searchindex)).setImageDrawable(getResources().getDrawable(R.drawable.add_icon_light));
        }
    }

    // 运行搜索源代号
    public static void runSearchlistCode(Activity activity, View view, int code) {
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startListActivity(code, searchEditText.getText().toString(), activity); // 打开搜索源
            }
        });
    }

    private static void configSearchlistStatus(int code, String url, TextView textView, Activity activity) {
        switch (searchlistStatus[code]) {
            case 0:
                // no request
                requestSearchlistStatus(url, textView, activity, code);
                break;
            case 1:
                // failed
                setSearchlistStatusFailed(textView, activity);
                break;
            case 2:
                // available
                setSearchlistStatusSuccess(textView, activity);
                break;
        }
    }

    private static void requestSearchlistStatus(String url, TextView view, Activity activity, int code) {
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(url).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!e.toString().contains("UnknownHostException")) {
                            setSearchlistStatusFailed(view, activity);
                            searchlistStatus[code] = 1;
                        }
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        setSearchlistStatusSuccess(view, activity);
                        searchlistStatus[code] = 2;
                    }
                });
            }
        });
    }

    private static void setSearchlistStatusSuccess(TextView view, Activity activity) {
        if (UIUtils.isDarkMode(activity)) {
            view.setTextColor(activity.getResources().getColor(R.color.green_700));
        } else {
            view.setTextColor(activity.getResources().getColor(R.color.green_A700));
        }
    }

    private static void setSearchlistStatusFailed(TextView view, Activity activity) {
        if (UIUtils.isDarkMode(activity)) {
            view.setTextColor(activity.getResources().getColor(R.color.red_A700));
        } else {
            view.setTextColor(activity.getResources().getColor(R.color.red_A400));
        }
    }

    // 启动搜索源，传参搜索源代号、关键词、Activity
    public static void startListActivity(int searchCode, String keyword, Activity activity) {
        if (TextUtils.isEmpty(keyword)) {
            Toast.makeText(activity, "您当前没有输入内容", Toast.LENGTH_SHORT).show();
        } else {
            // 提示信息
            if (MainUserGuidelineShower.isFirstActionSearch(activity)) {
                MainUserGuidelineShower.showSearchNetworkHint(activity);
            } else {
                if (searchAvailableCount > 0) {
                    // 搜索次数记录
                    SearchCountManager.writeAvailableCount(activity, searchAvailableCount - 1);
                    searchAvailableCount = searchAvailableCount - 1;
                    ((TextView) activity.findViewById(R.id.available_text_count)).setText(searchAvailableCount + "");
                }
                switch (searchCode) {
                    case 1:
                        // Mikan Project
                        activity.startActivity(new Intent(activity, MikanActivity.class).putExtra("keyword", keyword)); // 跳转页面
                        addSearchHistory(keyword, "蜜柑计划", activity); // 添加历史记录
                        break;
                    case 2:
                        // Silisili
                        showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "silisili", keyword));
                        addSearchHistory(keyword, "嘶哩嘶哩", activity); // 添加历史记录
                        break;
                    case 3:
                        // 樱花动漫
                        showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "imomoe", keyword));
                        addSearchHistory(keyword, "樱花动漫", activity); // 添加历史记录
                        break;
                    case 4:
                        // AGE 动漫
                        showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "agefans", keyword));
                        addSearchHistory(keyword, "AGE 动漫", activity); // 添加历史记录
                        break;
                    case 5:
                        // 布丁 520
                        showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "buding520", keyword));
                        addSearchHistory(keyword, "布丁520", activity); // 添加历史记录
                        break;
                    case 6:
                        // ACG.RIP
                        activity.startActivity(new Intent(activity, AcgRipActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                        addSearchHistory(keyword, "ACG.RIP", activity); // 添加历史记录
                        break;
                    case 7:
                        // 奇米奇米
                        showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "qimiqimi", keyword));
                        addSearchHistory(keyword, "奇米奇米", activity); // 添加历史记录
                        break;
                    case 8:
                        // 风车动漫
                        // 该搜索源已经废弃
                        /*startActivity(new Intent(activity, FengchedmActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                        addSearchHistory(keyword, "风车动漫", activity); // 添加历史记录*/
                        break;
                    case 9:
                        // 漫岛TV
                        showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "mandaotv", keyword));
                        addSearchHistory(keyword, "漫岛TV", activity); // 添加历史记录
                        break;
                    case 10:
                        // 动漫岛
                        showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "dmd55", keyword));
                        addSearchHistory(keyword, "动漫岛", activity); // 添加历史记录
                        break;
                    case 11:
                        // ZzzFun
                        activity.startActivity(new Intent(activity, ZzzFunActivity.class).putExtra("keyword", keyword));
                        addSearchHistory(keyword, "ZzzFun", activity); // 添加历史记录
                        break;
                    case 12:
                        // EnliEnli 该搜索源已被废弃
                        // startActivity(new Intent(activity, EnliEnliActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        // addSearchHistory(keyword, "EnliEnli", activity);
                        break;
                    case 13:
                        // AcFun
                        Map<String, Object> keyMap = new HashMap<>(); // 初始化 URL 参数
                        keyMap.put("type", "bgm");
                        keyMap.put("keyword", keyword);

                        activity.startActivity(new Intent(activity, BrowserActivity.class).putExtra("title", "AcFun").putExtra("url", UrlUtils.getParamUrl("https://www.acfun.cn/search", keyMap)));
                        addSearchHistory(keyword, "AcFun", activity);
                        break;
                    case 14:
                        // MioBT
                        activity.startActivity(new Intent(activity, MioBTActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        addSearchHistory(keyword, "MioBT", activity); // 添加搜索记录
                        break;
                    case 15:
                        // 哈哩哈哩
                        activity.startActivity(new Intent(activity, HaliHaliActivity.class).putExtra("keyword", keyword));
                        addSearchHistory(keyword, "哈哩哈哩", activity); // 添加搜索记录
                        break;
                    case 16:
                        // Acgnx
                        activity.startActivity(new Intent(activity, AcgnxActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        addSearchHistory(keyword, "末日动漫库", activity); // 添加搜索记录
                        break;
                    case 17:
                        // Dfys6
                        activity.startActivity(new Intent(activity, Dfys6Activity.class).putExtra("keyword", keyword));
                        addSearchHistory(keyword, "Dfys6", activity); // 添加搜索记录
                        break;
                    case 18:
                        // Dm233
                        // 该搜索源已经废弃
                        // activity.startActivity(new Intent(activity, Dm233Activity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        // addSearchHistory(keyword, "233动漫网", activity); // 添加搜索记录
                        break;
                    case 19:
                        // Myself 动漫
                        activity.startActivity(new Intent(activity, MyselfActivity.class).putExtra("keyword", keyword).putExtra("page", "1").putExtra("requrl", "https://myself-bbs.com/search.php?searchsubmit=yes"));
                        addSearchHistory(keyword, "Myself动漫", activity); // 添加搜索记录
                        break;
                    case 20:
                        // 动漫啦
                        activity.startActivity(new Intent(activity, DmlaActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        addSearchHistory(keyword, "动漫啦", activity); // 添加搜索记录
                        break;
                    case 21:
                        // Gimy 剧迷
                        activity.startActivity(new Intent(activity, GimyJuMiActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        addSearchHistory(keyword, "Gimy 剧迷", activity);
                        break;
                    case 22:
                        // Yhdmp
                        activity.startActivity(new Intent(activity, YhdmpActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        addSearchHistory(keyword, "Yhdmp", activity);
                        break;
                    case 23:
                        // OCOC
                        activity.startActivity(new Intent(activity, OCOCActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        addSearchHistory(keyword, "OCOC", activity);
                        break;
                    case 24:
                        // 鸭奈飞影视
                        activity.startActivity(new Intent(activity, YanetflixActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                        addSearchHistory(keyword, "鸭奈飞影视", activity);
                        break;
                    case 25:
                        // 恐怖鸭影视
                        // 搜索源已被废弃
                        // showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "kongbuya", keyword));
                        // addSearchHistory(keyword, "恐怖鸭影视", activity);
                        break;
                    case 26:
                        // cokemv
                        showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "cokemv", keyword));
                        break;
                }
            }
        }
    }

    private static void showTaskSearchlistModuleResult(Activity activity, int code) {
        switch (code) {
            case ModuleOpener.ERROR_MODULE_PARSER_VERSION_TOO_LOW:
                Toast.makeText(activity, "模块打开失败：当前模块不兼容此解析器，请将本软件更新到最新版本后重试。", Toast.LENGTH_LONG).show();
                break;
            case ModuleOpener.SUCCESSFUL:
                // 搜索成功
                break;
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        // 读取是否有搜索源更改
        SharedPreferences sharedPreferences = getSharedPreferences("customsi", this.MODE_PRIVATE);
        final boolean haveSiEdits = sharedPreferences.getBoolean("have_si_edit", false);

        if (haveSiEdits) {
            // 标记没有更改自定义搜索源内容
            //步骤2： 实例化SharedPreferences.Editor对象
            SharedPreferences.Editor editor = sharedPreferences.edit();
            //步骤3：将获取过来的值放入文件
            editor.putBoolean("have_si_edit", false);
            //步骤4：提交
            editor.commit();
            // 重构Activity
            recreate();
        }

        // 读取剩余搜索次数
        searchAvailableCount = SearchCountManager.getAvailableCount(this);
        ((TextView) findViewById(R.id.available_text_count)).setText(searchAvailableCount + "");

    }

    // 添加搜索历史，传参关键词，搜索源名称，Context
    public static void addSearchHistory(String keyword, String searchindex, Context context) {
        // 读取相关配置信息
        SharedPreferences sharedPreferences = context.getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, context.MODE_PRIVATE);
        final boolean[] searchHistory = {sharedPreferences.getBoolean(MainSettingsActivity.settings_search_history, true)}; // 搜索历史记录
        if (searchHistory[0]) {
            // 添加搜索记录
            try {
                String sim = "";
                try {
                    // 获取当前系统时间
                    Date date = new Date();
                    String time = date.toLocaleString();
                    SimpleDateFormat dateFormat = new SimpleDateFormat("MM月dd日 HH时mm分ss秒");
                    sim = dateFormat.format(date);
                } catch (Exception e) {
                    sim = "01月01日 00时00分00秒";
                }

                new SearchHistoryUtils().insertKeyword(keyword + "m20bdown_sinde" + searchindex + "m20bdown_stime" + sim, context); // 尝试插入收藏
            } catch (Exception e) {
                Log.e("keyword_search_history", e.toString()); // 打印 Log
            }
        }
    }
}
