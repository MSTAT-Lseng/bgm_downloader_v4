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
    }
}
