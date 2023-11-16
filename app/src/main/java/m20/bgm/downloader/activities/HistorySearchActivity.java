package m20.bgm.downloader.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.R;
import m20.bgm.downloader.SearchActivity;
import m20.bgm.downloader.settings.MainSettingsActivity;
import m20.bgm.downloader.utils.SearchHistoryUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.db.SearchHistoryDatabaseHelper;

public class HistorySearchActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_history);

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

        Cursor keywordHistory = new SearchHistoryUtils().queryKeyword(this); // 关键词收藏读取

        TextView disabledSearchHistory = new TextView(this);
        disabledSearchHistory.setTextColor(getResources().getColor(R.color.blue_400));
        disabledSearchHistory.setPadding(45,5,45,25);
        disabledSearchHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HistorySearchActivity.this, MainSettingsActivity.class).putExtra("highlight", "search_history"));
            }
        });

        SharedPreferences sharedPreferences= getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean[] searchHistory = {sharedPreferences.getBoolean(MainSettingsActivity.settings_search_history, true)}; // 搜索历史记录

        // 判断关键词收藏是否为空
        if ((keywordHistory.getCount() == 0)) {
            if (!searchHistory[0]) {
                disabledSearchHistory.setGravity(Gravity.CENTER);
                disabledSearchHistory.setText("搜索历史功能已关闭，点击设置");
                ((LinearLayout) findViewById(R.id.search_history_container)).addView(disabledSearchHistory);
            }
        } else {
            // 搜索历史不为空
            // 隐藏搜索历史为空提示
            ((TextView) findViewById(R.id.no_search_history)).setVisibility(View.GONE);
            // 配置相关内容
            LinearLayout keywordLinear = new LinearLayout(this); // 关键词收藏容器
            if (searchHistory[0]) {
                keywordLinear.setPadding(45, 50, 45, 25); // 设置内边距
            } else {
                keywordLinear.setPadding(45,50,45,5);
            }
            keywordLinear.setOrientation(LinearLayout.VERTICAL); // 设置垂直布局
            TextView keywordInfo = new TextView(this);
            keywordInfo.setText("点击执行快速搜索，长按删除条目");
            keywordInfo.setTextSize(14);
            if (UIUtils.isDarkMode(HistorySearchActivity.this)) {
                keywordInfo.setTextColor(getResources().getColor(R.color.grey_400));
            }
            keywordInfo.setPadding(0, 5, 0, 10); // 设置边距
            keywordLinear.addView(keywordInfo); // 添加文本
            ((LinearLayout) findViewById(R.id.search_history_container)).addView(keywordLinear); // 添加布局
            if (!searchHistory[0]) {
                disabledSearchHistory.setText("搜索历史功能关闭，将停止记录新的搜索事件。点击设置 >");
                ((LinearLayout) findViewById(R.id.search_history_container)).addView(disabledSearchHistory); // 添加布局
            }

            // 添加条目
            while (keywordHistory.moveToNext()) {
                String keywordItemData = keywordHistory.getString(keywordHistory.getColumnIndex(SearchHistoryDatabaseHelper.KeywordTableBgmName)); // 历史搜索数据
                try {
                    LinearLayout keywordItem = new LinearLayout(this);
                    keywordItem.setPadding(45,35,45,35);
                    keywordItem.setOrientation(LinearLayout.VERTICAL);
                    keywordItem.setBackground(UIUtils.getSelectableItemBackground(this)); // 设置水波纹

                    LinearLayout itemHrLinear = new LinearLayout(this); // 条目分隔线
                    itemHrLinear.setMinimumHeight(1);
                    if (UIUtils.isDarkMode(HistorySearchActivity.this)) {
                        itemHrLinear.setBackgroundColor(getResources().getColor(R.color.grey_800)); // 设置背景
                    } else {
                        itemHrLinear.setBackgroundColor(getResources().getColor(R.color.grey_300)); // 设置背景
                    }

                    TextView keywordItemText = new TextView(this);
                    keywordItemText.setText(keywordItemData.substring(0, keywordItemData.indexOf("m20bdown_sinde"))); // 设置数据
                    keywordItemText.setTextSize(16); // 设置文字大小
                    if (UIUtils.isDarkMode(HistorySearchActivity.this)) {
                        keywordItemText.setTextColor(getResources().getColor(R.color.grey_400)); // 设置文字颜色
                    } else {
                        keywordItemText.setTextColor(Color.BLACK); // 设置文字颜色
                    }
                    keywordItemText.setPadding(0, 3, 25, 0); // 设置内边距

                    TextView keywordItemDetailsText = new TextView(this);
                    keywordItemDetailsText.setText(keywordItemData.substring(
                            keywordItemData.indexOf("m20bdown_sinde") + "m20bdown_sinde".length(), keywordItemData.indexOf("m20bdown_stime"))
                            + "  搜索时间："
                            + keywordItemData.substring(keywordItemData.indexOf("m20bdown_stime") + "m20bdown_stime".length())
                    ); // 设置数据
                    keywordItemDetailsText.setTextSize(14); // 设置文字大小
                    if (UIUtils.isDarkMode(HistorySearchActivity.this)) {
                        keywordItemDetailsText.setTextColor(getResources().getColor(R.color.grey_600)); // 设置文字颜色
                    } else {
                        keywordItemDetailsText.setTextColor(0xff555555); // 设置文字颜色
                    }
                    keywordItemDetailsText.setPadding(0, 3, 25, 0); // 设置内边距

                    keywordItem.addView(keywordItemText); // 设置文本
                    keywordItem.addView(keywordItemDetailsText); // 设置文本
                    keywordItem.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            startActivity(new Intent(HistorySearchActivity.this, SearchActivity.class).putExtra("keyword", keywordItemData.substring(0, keywordItemData.indexOf("m20bdown_sinde")))); // 打开搜索页
                        }
                    });
                    keywordItem.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            try {
                                new SearchHistoryUtils().removeKeyword(keywordItemData, HistorySearchActivity.this); // 执行删除数据
                                Toast.makeText(HistorySearchActivity.this, "删除历史记录成功", Toast.LENGTH_SHORT).show(); // 显示成功提示
                                HistorySearchActivity.this.recreate(); // 更新界面
                            } catch (Exception e) {
                                Toast.makeText(HistorySearchActivity.this, "删除历史记录失败，请联系开发者报告问题：" + e.toString(), Toast.LENGTH_SHORT).show(); // 提示失败
                                Log.e("keyword_search_history", e.toString()); // 打印 Log
                            }
                            return true;
                        }
                    });

                    ((LinearLayout) findViewById(R.id.search_history_container)).addView(keywordItem); // 添加条目
                    ((LinearLayout) findViewById(R.id.search_history_container)).addView(itemHrLinear); // 添加分割线

                } catch (Exception e){
                    LinearLayout keywordItem = new LinearLayout(this);
                    keywordItem.setPadding(45, 35, 45, 35); // 设置边距
                    keywordItem.setOrientation(LinearLayout.HORIZONTAL); // 设置水平布局
                    keywordItem.setBackground(UIUtils.getSelectableItemBackground(this)); // 设置水波纹

                    LinearLayout itemHrLinear = new LinearLayout(this); // 条目分隔线
                    itemHrLinear.setMinimumHeight(1);
                    itemHrLinear.setBackgroundColor(getResources().getColor(R.color.grey_300)); // 设置背景

                    TextView keywordItemText = new TextView(this);
                    keywordItemText.setText(keywordItemData); // 设置数据
                    keywordItemText.setTextSize(15); // 设置文字大小
                    keywordItemText.setTextColor(Color.BLACK); // 设置文字颜色
                    keywordItemText.setPadding(0, 3, 25, 0); // 设置内边距

                    keywordItem.addView(keywordItemText); // 设置文本
                    keywordItem.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            startActivity(new Intent(HistorySearchActivity.this, SearchActivity.class).putExtra("keyword", keywordItemData)); // 打开搜索页
                        }
                    });
                    keywordItem.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            try {
                                new SearchHistoryUtils().removeKeyword(keywordItemData, HistorySearchActivity.this); // 执行删除数据
                                Toast.makeText(HistorySearchActivity.this, "删除历史记录成功", Toast.LENGTH_SHORT).show(); // 显示成功提示
                                HistorySearchActivity.this.recreate(); // 更新界面
                            } catch (Exception e) {
                                Toast.makeText(HistorySearchActivity.this, "删除历史记录失败，请联系开发者报告问题：" + e.toString(), Toast.LENGTH_SHORT).show(); // 提示失败
                                Log.e("keyword_search_history", e.toString()); // 打印 Log
                            }
                            return true;
                        }
                    });

                    ((LinearLayout) findViewById(R.id.search_history_container)).addView(keywordItem); // 添加条目
                    ((LinearLayout) findViewById(R.id.search_history_container)).addView(itemHrLinear); // 添加分割线
                }
            }
        }

        // 清空历史记录
        ((ImageView) findViewById(R.id.main_toolbar_delete)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder;
                if (UIUtils.isDarkMode(HistorySearchActivity.this)) {
                    builder = new AlertDialog.Builder(HistorySearchActivity.this, R.style.Theme_MaterialComponents_DayNight_Dialog_Alert);
                } else {
                    builder = new AlertDialog.Builder(HistorySearchActivity.this);
                }
                builder.setTitle("清空搜索历史");
                builder.setMessage("确定要删除所有搜索历史记录吗？");
                builder.setCancelable(true);
                builder.setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        new SearchHistoryUtils().clearTable(HistorySearchActivity.this); // 执行删除操作
                        Toast.makeText(HistorySearchActivity.this, "清空搜索历史完成", Toast.LENGTH_SHORT).show();
                        ((TextView) findViewById(R.id.no_search_history)).setVisibility(View.VISIBLE); // 显示无搜索记录
                        ((LinearLayout) findViewById(R.id.search_history_container)).setVisibility(View.GONE); // 隐藏搜索记录
                    }
                });
                builder.setNegativeButton("取消", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show(); // 显示弹窗
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 背景颜色
            ((TextView) findViewById(R.id.no_search_history)).setTextColor(getResources().getColor(R.color.grey_300)); // 没有搜索记录

            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));

            ((ImageView) findViewById(R.id.main_toolbar_delete)).setImageDrawable(getResources().getDrawable(R.drawable.delete_icon_light));
        }

    }

    @Override
    protected void onRestart() {
        super.onRestart();

        // 检测深色模式状态是否更改
        SharedPreferences sharedPreferences= getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean haveSiEdits = sharedPreferences.getBoolean(MainSettingsActivity.settings_darkmode_changed, false);

        if (haveSiEdits) {
            // 重构Activity
            recreate();
        }
    }

}
