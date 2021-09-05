package m20.bgm.downloader;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import java.text.SimpleDateFormat;
import java.util.Date;

import m20.bgm.downloader.searchlist.AcgRipActivity;
import m20.bgm.downloader.searchlist.AgeFansActivity;
import m20.bgm.downloader.searchlist.Buding520Activity;
import m20.bgm.downloader.searchlist.Dmd55Activity;
import m20.bgm.downloader.searchlist.FengchedmActivity;
import m20.bgm.downloader.searchlist.ImomoeActivity;
import m20.bgm.downloader.searchlist.MandaoTVActivity;
import m20.bgm.downloader.searchlist.MikanActivity;
import m20.bgm.downloader.searchlist.QimiqimiActivity;
import m20.bgm.downloader.searchlist.SilisiliActivity;
import m20.bgm.downloader.searchlist.ZzzFunActivity;
import m20.bgm.downloader.settings.MainSettingsActivity;
import m20.bgm.downloader.utils.CollectionUtils;
import m20.bgm.downloader.utils.SearchHistoryUtils;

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
        ((LinearLayout) findViewById(R.id.search_fengchedm)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startListActivity(8, searchEditText.getText().toString(), SearchActivity.this); // 打开搜索源
            }
        });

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

        // 添加自定义搜索源
        ((ImageButton) findViewById(R.id.add_custom_searchindex)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(SearchActivity.this, "该功能正在开发中，预计下一个正式版发布前开发完成", Toast.LENGTH_LONG).show();
            }
        });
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
                    addSearchHistory(keyword, "蜜柑计划", SearchActivity.this); // 添加历史记录
                    break;
                case 2:
                    // Silisili
                    startActivity(new Intent(activity, SilisiliActivity.class).putExtra("keyword", keyword)); // 跳转页面
                    addSearchHistory(keyword, "嘶哩嘶哩", SearchActivity.this); // 添加历史记录
                    break;
                case 3:
                    // 樱花动漫
                    startActivity(new Intent(activity, ImomoeActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "樱花动漫", SearchActivity.this); // 添加历史记录
                    break;
                case 4:
                    // AGE 动漫
                    startActivity(new Intent(activity, AgeFansActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "AGE 动漫", SearchActivity.this); // 添加历史记录
                    break;
                case 5:
                    // 布丁 520
                    startActivity(new Intent(activity, Buding520Activity.class).putExtra("keyword", keyword)); // 跳转页面
                    addSearchHistory(keyword, "布丁520", SearchActivity.this); // 添加历史记录
                    break;
                case 6:
                    // ACG.RIP
                    startActivity(new Intent(activity, AcgRipActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "ACG.RIP", SearchActivity.this); // 添加历史记录
                    break;
                case 7:
                    // 奇米奇米
                    startActivity(new Intent(activity, QimiqimiActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "奇米奇米", SearchActivity.this); // 添加历史记录
                    break;
                case 8:
                    // 风车动漫
                    startActivity(new Intent(activity, FengchedmActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "风车动漫", SearchActivity.this); // 添加历史记录
                    break;
                case 9:
                    // 漫岛TV
                    startActivity(new Intent(activity, MandaoTVActivity.class).putExtra("keyword", keyword).putExtra("page", "1").putExtra("tpage", "0")); // 跳转页面
                    addSearchHistory(keyword, "漫岛TV", SearchActivity.this); // 添加历史记录
                    break;
                case 10:
                    // 动漫岛
                    startActivity(new Intent(activity, Dmd55Activity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    addSearchHistory(keyword, "动漫岛", SearchActivity.this); // 添加历史记录
                    break;
                case 11:
                    // ZzzFun
                    startActivity(new Intent(activity, ZzzFunActivity.class).putExtra("keyword", keyword));
                    addSearchHistory(keyword, "ZzzFun", SearchActivity.this); // 添加历史记录
                    break;
            }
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
