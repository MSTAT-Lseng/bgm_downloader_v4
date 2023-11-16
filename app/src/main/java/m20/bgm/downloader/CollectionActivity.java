package m20.bgm.downloader;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.utils.CollectionUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.db.CollectionDatabaseHelper;

public class CollectionActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collection);

        if (UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.black));
        } else {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.white));
            UIUtils.setStatusBarFontIconDark(this);
        }

        ((ImageView) findViewById(R.id.main_toolbar_back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        LinearLayout collectionContent = findViewById(R.id.collection_content);

        Cursor keywordCollection = new CollectionUtils().queryKeyword(this); // 关键词收藏读取

        // 判断关键词收藏是否为空
        if (keywordCollection.getCount() == 0) {
            // 关键词收藏为空
            LinearLayout keywordLinear = new LinearLayout(this);
            keywordLinear.setGravity(Gravity.CENTER); // 设置文字居中
            keywordLinear.setPadding(30, 125, 30, 125); // 设置内边距
            TextView keywordText = new TextView(this);
            keywordText.setText("您还没有收藏过关键词");
            if (UIUtils.isDarkMode(CollectionActivity.this)) {
                keywordText.setTextColor(getResources().getColor(R.color.grey_300));
            }
            keywordLinear.addView(keywordText);
            ((LinearLayout) findViewById(R.id.collection_content)).addView(keywordLinear); // 提示还没有收藏关键词
        } else {
            // 关键词收藏不为空
            LinearLayout keywordLinear = new LinearLayout(this); // 关键词收藏容器
            keywordLinear.setPadding(45, 50, 45, 25); // 设置内边距
            keywordLinear.setOrientation(LinearLayout.VERTICAL); // 设置垂直布局
            TextView keywordTitle = new TextView(this);
            keywordTitle.setText("关键词收藏");
            keywordTitle.setTextSize(18); // 设置文字大小
            if (UIUtils.isDarkMode(CollectionActivity.this)) {
                keywordTitle.setTextColor(getResources().getColor(R.color.grey_300));
            } else {
                keywordTitle.setTextColor(Color.BLACK); // 设置文字颜色
            }
            TextView keywordInfo = new TextView(this);
            keywordInfo.setText("点击执行快速搜索，长按删除所有相同条目");
            keywordInfo.setTextSize(14);
            if (UIUtils.isDarkMode(CollectionActivity.this)) {
                keywordInfo.setTextColor(getResources().getColor(R.color.grey_500));
            }
            keywordInfo.setPadding(0, 5, 0, 10); // 设置边距
            keywordLinear.addView(keywordTitle); // 添加文本
            keywordLinear.addView(keywordInfo); // 添加文本
            collectionContent.addView(keywordLinear); // 添加布局

            // 添加条目
            while (keywordCollection.moveToNext()) {
                String keywordItemData = keywordCollection.getString(keywordCollection.getColumnIndex(CollectionDatabaseHelper.KeywordTableBgmName)); // 收藏条目数据

                LinearLayout keywordItem = new LinearLayout(this);
                keywordItem.setPadding(45, 35, 45, 35); // 设置边距
                keywordItem.setOrientation(LinearLayout.HORIZONTAL); // 设置水平布局
                keywordItem.setBackground(UIUtils.getSelectableItemBackground(this)); // 设置水波纹

                LinearLayout itemHrLinear = new LinearLayout(this); // 条目分隔线
                itemHrLinear.setMinimumHeight(1);
                if (UIUtils.isDarkMode(CollectionActivity.this)) {
                    itemHrLinear.setBackgroundColor(getResources().getColor(R.color.grey_800));
                } else {
                    itemHrLinear.setBackgroundColor(getResources().getColor(R.color.grey_300)); // 设置背景
                }

                TextView keywordItemText = new TextView(this);
                keywordItemText.setText(keywordItemData); // 设置数据
                keywordItemText.setTextSize(15); // 设置文字大小
                if (UIUtils.isDarkMode(CollectionActivity.this)) {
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
                        startActivity(new Intent(CollectionActivity.this, SearchActivity.class).putExtra("keyword", keywordItemData)); // 打开搜索页
                    }
                });
                keywordItem.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        try {
                            new CollectionUtils().removeKeyword(keywordItemData, CollectionActivity.this); // 执行删除数据
                            Toast.makeText(CollectionActivity.this, "删除收藏成功", Toast.LENGTH_SHORT).show(); // 显示成功提示
                            CollectionActivity.this.recreate(); // 更新界面
                        } catch (Exception e) {
                            Toast.makeText(CollectionActivity.this, "删除收藏失败，请联系开发者报告问题：" + e.toString(), Toast.LENGTH_SHORT).show(); // 提示失败
                            Log.e("keyword_collection", e.toString()); // 打印 Log
                        }
                        return true;
                    }
                });

                collectionContent.addView(keywordItem); // 添加条目
                collectionContent.addView(itemHrLinear); // 添加分割线
            }

            TextView waitText = new TextView(this);
            waitText.setPadding(45, 30, 45, 30);
            waitText.setText("特定搜索源收藏将陆续添加...");
            waitText.setTextSize(13);
            waitText.setTextColor(getResources().getColor(R.color.grey_600));
            collectionContent.addView(waitText);
        }

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 背景颜色

            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));

        }

    }
}
