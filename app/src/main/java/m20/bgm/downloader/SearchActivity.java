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
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import m20.bgm.downloader.customsi.AddCustomSearchIndexActivity;
import m20.bgm.downloader.customsi.CustomSearchIndexViewActivity;
import m20.bgm.downloader.searchlist.AcgRipActivity;
import m20.bgm.downloader.searchlist.AcgnxActivity;
import m20.bgm.downloader.searchlist.AgeFansActivity;
import m20.bgm.downloader.searchlist.Buding520Activity;
import m20.bgm.downloader.searchlist.Dfys6Activity;
import m20.bgm.downloader.searchlist.Dm233Activity;
import m20.bgm.downloader.searchlist.Dmd55Activity;
import m20.bgm.downloader.searchlist.DmlaActivity;
import m20.bgm.downloader.searchlist.GimyJuMiActivity;
import m20.bgm.downloader.searchlist.HaliHaliActivity;
import m20.bgm.downloader.searchlist.ImomoeActivity;
import m20.bgm.downloader.searchlist.MandaoTVActivity;
import m20.bgm.downloader.searchlist.MandaoTVDetailsActivity;
import m20.bgm.downloader.searchlist.MikanActivity;
import m20.bgm.downloader.searchlist.MioBTActivity;
import m20.bgm.downloader.searchlist.MyselfActivity;
import m20.bgm.downloader.searchlist.OCOCActivity;
import m20.bgm.downloader.searchlist.QimiqimiActivity;
import m20.bgm.downloader.searchlist.SilisiliActivity;
import m20.bgm.downloader.searchlist.YanetflixActivity;
import m20.bgm.downloader.searchlist.YhdmpActivity;
import m20.bgm.downloader.searchlist.ZzzFunActivity;
import m20.bgm.downloader.searchlist.module_scriptor.ModuleOpener;
import m20.bgm.downloader.settings.MainSettingsActivity;
import m20.bgm.downloader.utils.CollectionUtils;
import m20.bgm.downloader.utils.CustomSIParser;
import m20.bgm.downloader.utils.CustomSIUtils;
import m20.bgm.downloader.utils.SearchHistoryUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import m20.bgm.downloader.utils.db.CollectionDatabaseHelper;
import m20.bgm.downloader.utils.db.CustomSIDatabaseHelper;

public class SearchActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        EditText searchEditText = findViewById(R.id.search_keyword); // 搜索框

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 返回主界面
            }
        });

        // 获取传值关键词
        String keyword = getIntent().getStringExtra("keyword");
        ((EditText) findViewById(R.id.search_keyword)).setText(keyword); // 设置传值到搜索框

        // 添加关键词
        ((LinearLayout) findViewById(R.id.search_addcollection)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 判断输入框是否为空
                if (TextUtils.isEmpty(searchEditText.getText())) {
                    Toast.makeText(SearchActivity.this, "您当前没有输入内容", Toast.LENGTH_SHORT).show(); // 提示没有输入内容
                } else {
                    try {
                        new CollectionUtils().insertKeyword(searchEditText.getText().toString(), SearchActivity.this); // 尝试插入收藏
                        Toast.makeText(SearchActivity.this, "收藏成功", Toast.LENGTH_SHORT).show(); // 提示成功
                    } catch (Exception e) {
                        Toast.makeText(SearchActivity.this, "收藏失败，请联系开发者报告问题：" + e.toString(), Toast.LENGTH_SHORT).show(); // 提示失败
                        Log.e("keyword_collection", e.toString()); // 打印 Log
                    }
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

        SharedPreferences sharedPreferences= getSharedPreferences("search_hint_prfs", this.MODE_PRIVATE);
        final boolean[] showWebPagePlayer = {sharedPreferences.getBoolean("show_swp_hint", true)}; // 是否显示原网页提示

        if (showWebPagePlayer[0]) {
            ((LinearLayout) findViewById(R.id.hint_show_webpage_player_frame)).setVisibility(View.VISIBLE); // 隐藏提示
            ((LinearLayout) findViewById(R.id.main_hr_swp)).setVisibility(View.VISIBLE); // 隐藏提示
        }

        // 关闭 "加载播放器时显示原网页" 提示
        ((ImageButton) findViewById(R.id.close_swp_hint_btn)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //步骤1：创建一个SharedPreferences对象
                SharedPreferences sharedPreferences= getSharedPreferences("search_hint_prfs",Context.MODE_PRIVATE);
                //步骤2： 实例化SharedPreferences.Editor对象
                SharedPreferences.Editor editor = sharedPreferences.edit();
                //步骤3：将获取过来的值放入文件
                editor.putBoolean("show_swp_hint", false);
                //步骤4：提交
                editor.commit();

                ((LinearLayout) findViewById(R.id.hint_show_webpage_player_frame)).setVisibility(View.GONE);
                ((LinearLayout) findViewById(R.id.main_hr_swp)).setVisibility(View.GONE);
            }
        });

        // 设置显示原网页
        ((LinearLayout) findViewById(R.id.hint_show_webpage_player_frame)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(SearchActivity.this, "打开“加载播放器时显示原网页”开关即可实时预览。", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SearchActivity.this, MainSettingsActivity.class).putExtra("highlight", "show_webpage_player"));
            }
        });

        // 蜜柑计划
        ((LinearLayout) findViewById(R.id.search_mikan)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(1, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 嘶哩嘶哩
        ((LinearLayout) findViewById(R.id.search_silisili)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(2, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 樱花动漫
        ((LinearLayout) findViewById(R.id.search_imomoe)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(3, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // AGE 动漫
        ((LinearLayout) findViewById(R.id.search_agefans)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(4, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 布丁 520
        ((LinearLayout) findViewById(R.id.search_buding520)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(5, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // ACG.RIP
        ((LinearLayout) findViewById(R.id.search_acgrip)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(6, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 奇米奇米
        ((LinearLayout) findViewById(R.id.search_qimiqimi)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(7, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 风车动漫
        // 该搜索源已经废弃。
        /*((LinearLayout) findViewById(R.id.search_fengchedm)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(SearchActivity.this, "该搜索源原站出现问题，暂时停止使用。", Toast.LENGTH_SHORT).show();
                //startListActivity(8, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });*/

        // 漫岛TV
        ((LinearLayout) findViewById(R.id.search_mandaotv)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(9, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 樱花动漫
        ((LinearLayout) findViewById(R.id.search_dmd55)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(10, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // ZzzFun
        ((LinearLayout) findViewById(R.id.search_zzzfun)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(11,searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // EnliEnli
        /* 该搜索源已被废弃
        ((LinearLayout) findViewById(R.id.search_enlienli)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(12, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });*/

        // AcFun
        ((LinearLayout) findViewById(R.id.search_acfun)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(13, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // MioBT
        ((LinearLayout) findViewById(R.id.search_miobt)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startListActivity(14, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 哈哩哈哩
        ((LinearLayout) findViewById(R.id.search_halihali)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startListActivity(15, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // Gimy 剧迷
        ((LinearLayout) findViewById(R.id.search_gimyjumi)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startListActivity(21, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 添加自定义搜索源
        ((ImageButton) findViewById(R.id.add_custom_searchindex)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SearchActivity.this, AddCustomSearchIndexActivity.class));
            }
        });

        // Acgnx
        ((LinearLayout) findViewById(R.id.search_acgnx)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(16, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // Dfys6
        ((LinearLayout) findViewById(R.id.search_dfys6)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(17, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 233动漫网
        ((LinearLayout) findViewById(R.id.search_dm233)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(18, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // Myself 动漫
        ((LinearLayout) findViewById(R.id.search_myself)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(19, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // 动漫啦
        ((LinearLayout) findViewById(R.id.search_dmla)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(20, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

        // Yhdmp
        ((LinearLayout) findViewById(R.id.search_yhdmp)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startListActivity(22, searchEditText.getText().toString(), SearchActivity.this); // 打开 yhdmp 搜索源
            }
        });

        // OCOC
        ((LinearLayout) findViewById(R.id.search_ococ)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startListActivity(23, searchEditText.getText().toString(), SearchActivity.this); // 打开 OCOC 搜索源
            }
        });

        // 鸭奈飞影视
        ((LinearLayout) findViewById(R.id.search_yanetflix)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startListActivity(24, searchEditText.getText().toString(), SearchActivity.this); // 打开 鸭奈飞影视 搜索源
            }
        });

        // 恐怖鸭影视
        ((LinearLayout) findViewById(R.id.search_kongbuya)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startListActivity(25, searchEditText.getText().toString(), SearchActivity.this); // 打开 恐怖鸭影视 搜索源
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
            ((TextView) findViewById(R.id.search_mikan_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_mikan_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            ((TextView) findViewById(R.id.search_silisili_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_imomoe_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_agefans_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_buding520_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_buding520_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            ((TextView) findViewById(R.id.search_acgrip_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_acgrip_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            ((TextView) findViewById(R.id.search_qimiqimi_text)).setTextColor(getResources().getColor(R.color.grey_400));
            /* 风车动漫 该搜索源已经废弃
            ((TextView) findViewById(R.id.search_fengchedm_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_fengchedm_sub)).setTextColor(getResources().getColor(R.color.grey_600));*/
            ((TextView) findViewById(R.id.search_mandaotv_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_dmd55_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_zzzfun_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_zzzfun_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            /* EnliEnli 该搜索源已被废弃
            ((TextView) findViewById(R.id.search_enlienli_text)).setTextColor(getResources().getColor(R.color.grey_400));*/
            ((TextView) findViewById(R.id.search_miobt_sub)).setTextColor(getResources().getColor(R.color.grey_600));
            ((TextView) findViewById(R.id.search_miobt_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_halihali_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_acgnx_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_acgnx_sub)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) findViewById(R.id.search_acfun_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_acfun_sub)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) findViewById(R.id.search_dfys6_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_dm233_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_myself_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_dmla_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_yhdmp_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_ococ_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_yanetflix_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_kongbuya_text)).setTextColor(getResources().getColor(R.color.grey_400));

            ((TextView) findViewById(R.id.search_gimyjumi_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_gimyjumi_sub)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) findViewById(R.id.moresi_hint)).setTextColor(getResources().getColor(R.color.grey_600)); // 更多搜索源
            ((TextView) findViewById(R.id.customsi_titletext)).setTextColor(getResources().getColor(R.color.grey_600)); // 自定义搜索源
            ((TextView) findViewById(R.id.current_no_si)).setTextColor(getResources().getColor(R.color.grey_700)); // 无已自定义的搜索源

            ((LinearLayout) findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线1
            ((LinearLayout) findViewById(R.id.main_hr_2)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线2
            ((LinearLayout) findViewById(R.id.main_hr_swp)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线2


            ((TextView) findViewById(R.id.hint_swp_text)).setTextColor(getResources().getColor(R.color.grey_600));

            // 添加自定义搜索源按钮
            ((ImageButton) findViewById(R.id.add_custom_searchindex)).setBackgroundColor(getResources().getColor(R.color.grey_900));
            ((ImageButton) findViewById(R.id.add_custom_searchindex)).setImageDrawable(getResources().getDrawable(R.drawable.add_icon_light));

            // 关闭加载时显示原网页提示按钮
            ((ImageButton) findViewById(R.id.close_swp_hint_btn)).setBackgroundColor(getResources().getColor(R.color.grey_900));
            ((ImageButton) findViewById(R.id.close_swp_hint_btn)).setImageDrawable(getResources().getDrawable(R.drawable.ic_baseline_close_white));

            // 关闭加载时显示原网页提示图片
            ((ImageView) findViewById(R.id.open_swp_hint_image)).setImageDrawable(getResources().getDrawable(R.drawable.open_show_webpage_player_dark));
        }
    }

    // 启动搜索源，传参搜索源代号、关键词、Activity
    public void startListActivity(int searchCode, String keyword, Activity activity) {
        if (TextUtils.isEmpty(keyword)) {
            Toast.makeText(activity, "您当前没有输入内容", Toast.LENGTH_SHORT).show();
        } else {
            switch (searchCode) {
                case 1:
                    // Mikan Project
                    startActivity(new Intent(activity, MikanActivity.class).putExtra("keyword", keyword)); // 跳转页面
                    addSearchHistory(keyword, "蜜柑计划", activity); // 添加历史记录
                    break;
                case 2:
                    // Silisili
                    startActivity(new Intent(activity, SilisiliActivity.class).putExtra("keyword", keyword)); // 跳转页面
                    addSearchHistory(keyword, "嘶哩嘶哩", activity); // 添加历史记录
                    break;
                case 3:
                    // 樱花动漫
                    startActivity(new Intent(activity, ImomoeActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "樱花动漫", activity); // 添加历史记录
                    break;
                case 4:
                    // AGE 动漫
                    startActivity(new Intent(activity, AgeFansActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "AGE 动漫", activity); // 添加历史记录
                    break;
                case 5:
                    // 布丁 520
                    startActivity(new Intent(activity, Buding520Activity.class).putExtra("keyword", keyword)); // 跳转页面
                    addSearchHistory(keyword, "布丁520", activity); // 添加历史记录
                    break;
                case 6:
                    // ACG.RIP
                    startActivity(new Intent(activity, AcgRipActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "ACG.RIP", activity); // 添加历史记录
                    break;
                case 7:
                    // 奇米奇米
                    startActivity(new Intent(activity, QimiqimiActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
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
                    startActivity(new Intent(activity, MandaoTVActivity.class).putExtra("keyword", keyword).putExtra("page", "1").putExtra("tpage", "0")); // 跳转页面
                    addSearchHistory(keyword, "漫岛TV", activity); // 添加历史记录
                    break;
                case 10:
                    // 动漫岛
                    startActivity(new Intent(activity, Dmd55Activity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "动漫岛", activity); // 添加历史记录
                    break;
                case 11:
                    // ZzzFun
                    startActivity(new Intent(activity, ZzzFunActivity.class).putExtra("keyword", keyword));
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

                    startActivity(new Intent(activity, BrowserActivity.class).putExtra("title", "AcFun").putExtra("url", UrlUtils.getParamUrl("https://www.acfun.cn/search", keyMap)));
                    addSearchHistory(keyword, "AcFun", activity);
                    break;
                case 14:
                    // MioBT
                    startActivity(new Intent(activity, MioBTActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                    addSearchHistory(keyword, "MioBT", activity); // 添加搜索记录
                    break;
                case 15:
                    // 哈哩哈哩
                    startActivity(new Intent(activity, HaliHaliActivity.class).putExtra("keyword", keyword));
                    addSearchHistory(keyword, "哈哩哈哩", activity); // 添加搜索记录
                    break;
                case 16:
                    // Acgnx
                    startActivity(new Intent(activity, AcgnxActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                    addSearchHistory(keyword, "末日动漫库", activity); // 添加搜索记录
                    break;
                case 17:
                    // Dfys6
                    startActivity(new Intent(activity, Dfys6Activity.class).putExtra("keyword", keyword));
                    addSearchHistory(keyword, "Dfys6", activity); // 添加搜索记录
                    break;
                case 18:
                    // Dm233
                    startActivity(new Intent(activity, Dm233Activity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                    addSearchHistory(keyword, "233动漫网", activity); // 添加搜索记录
                    break;
                case 19:
                    // Myself 动漫
                    startActivity(new Intent(activity, MyselfActivity.class).putExtra("keyword", keyword).putExtra("page", "1").putExtra("requrl", "https://myself-bbs.com/search.php?searchsubmit=yes"));
                    addSearchHistory(keyword, "Myself动漫", activity); // 添加搜索记录
                    break;
                case 20:
                    // 动漫啦
                    startActivity(new Intent(activity, DmlaActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                    addSearchHistory(keyword, "动漫啦", activity); // 添加搜索记录
                    break;
                case 21:
                    // Gimy 剧迷
                    startActivity(new Intent(activity, GimyJuMiActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                    addSearchHistory(keyword, "Gimy 剧迷", activity);
                    break;
                case 22:
                    // Yhdmp
                    startActivity(new Intent(activity, YhdmpActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                    addSearchHistory(keyword, "Yhdmp", activity);
                    break;
                case 23:
                    // OCOC
                    startActivity(new Intent(activity, OCOCActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                    addSearchHistory(keyword, "OCOC", activity);
                    break;
                case 24:
                    // 鸭奈飞影视
                    startActivity(new Intent(activity, YanetflixActivity.class).putExtra("keyword", keyword).putExtra("page", "1"));
                    addSearchHistory(keyword, "鸭奈飞影视", activity);
                    break;
                case 25:
                    // 恐怖鸭影视
                    showTaskSearchlistModuleResult(activity, ModuleOpener.openAssetsModule(activity, "kongbuya", keyword));
                    addSearchHistory(keyword, "恐怖鸭影视", activity);
                    break;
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
        SharedPreferences sharedPreferences= getSharedPreferences("customsi", this.MODE_PRIVATE);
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

    }

    // 添加搜索历史，传参关键词，搜索源名称，Context
    public void addSearchHistory(String keyword, String searchindex, Context context) {
        // 读取相关配置信息
        SharedPreferences sharedPreferences= getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, this.MODE_PRIVATE);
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
