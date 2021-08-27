package m20.bgm.downloader;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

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
import m20.bgm.downloader.utils.CollectionUtils;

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
                    break;
                case 2:
                    // Silisili
                    startActivity(new Intent(activity, SilisiliActivity.class).putExtra("keyword", keyword)); // 跳转页面
                    break;
                case 3:
                    // 樱花动漫
                    startActivity(new Intent(activity, ImomoeActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    break;
                case 4:
                    // AGE 动漫
                    startActivity(new Intent(activity, AgeFansActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    break;
                case 5:
                    // 布丁 520
                    startActivity(new Intent(activity, Buding520Activity.class).putExtra("keyword", keyword)); // 跳转页面
                    break;
                case 6:
                    // ACG.RIP
                    startActivity(new Intent(activity, AcgRipActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    break;
                case 7:
                    // 奇米奇米
                    startActivity(new Intent(activity, QimiqimiActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    break;
                case 8:
                    // 风车动漫
                    startActivity(new Intent(activity, FengchedmActivity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    break;
                case 9:
                    // 漫岛TV
                    startActivity(new Intent(activity, MandaoTVActivity.class).putExtra("keyword", keyword).putExtra("page", "1").putExtra("tpage", "0")); // 跳转页面
                    break;
                case 10:
                    // 动漫岛
                    startActivity(new Intent(activity, Dmd55Activity.class).putExtra("keyword", keyword).putExtra("page", "1")); // 跳转页面
                    break;
            }
        }
    }
}
