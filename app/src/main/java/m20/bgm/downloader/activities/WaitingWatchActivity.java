package m20.bgm.downloader.activities;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.Dfys6ViewActivity;
import m20.bgm.downloader.searchlist.Dmd55ViewActivity;
import m20.bgm.downloader.searchlist.GimyJuMiViewActivity;
import m20.bgm.downloader.searchlist.HaliHaliViewActivity;
import m20.bgm.downloader.searchlist.MandaoTViewActivity;
import m20.bgm.downloader.searchlist.MyselfViewActivity;
import m20.bgm.downloader.searchlist.OCOCViewActivity;
import m20.bgm.downloader.searchlist.YanetflixViewActivity;
import m20.bgm.downloader.searchlist.YhdmpViewActivity;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.ContentPlayerActivity;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.WaitingWatchUtils;
import m20.bgm.downloader.utils.db.WaitingWatchDatabaseHelper;

public class WaitingWatchActivity extends Activity {

    private int showWaitingState = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wating_watch);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        // 判断是否有稍后再看条目
        Cursor waitingwatchCursor = new WaitingWatchUtils().queryKeyword(this); // 自定义搜索源读取
        if (!(waitingwatchCursor.getCount() == 0)) {
            // 有稍后再看条目
            ((TextView) findViewById(R.id.wating_watch_nolist)).setVisibility(View.GONE);
            ((LinearLayout) findViewById(R.id.wating_watch_hint)).setVisibility(View.GONE);

            // 添加条目
            while (waitingwatchCursor.moveToNext()) {
                String keywordItemData = waitingwatchCursor.getString(waitingwatchCursor.getColumnIndex(WaitingWatchDatabaseHelper.KeywordTableBgmName)); // 稍后再看数据
                try {
                    LinearLayout keywordItem = new LinearLayout(this);
                    keywordItem.setPadding(45, 35, 45, 35);
                    keywordItem.setOrientation(LinearLayout.VERTICAL);
                    keywordItem.setBackground(UIUtils.getSelectableItemBackground(this)); // 设置水波纹

                    LinearLayout itemHrLinear = new LinearLayout(this); // 条目分隔线
                    itemHrLinear.setMinimumHeight(1);
                    if (UIUtils.isDarkMode(WaitingWatchActivity.this)) {
                        itemHrLinear.setBackgroundColor(getResources().getColor(R.color.grey_800)); // 设置背景
                    } else {
                        itemHrLinear.setBackgroundColor(getResources().getColor(R.color.grey_300)); // 设置背景
                    }

                    TextView keywordItemText = new TextView(this);
                    keywordItemText.setText(WaitingWatchUtils.getWWCFormatResult(keywordItemData, "name")); // 设置数据
                    keywordItemText.setTextSize(16); // 设置文字大小
                    if (UIUtils.isDarkMode(WaitingWatchActivity.this)) {
                        keywordItemText.setTextColor(getResources().getColor(R.color.grey_400)); // 设置文字颜色
                    } else {
                        keywordItemText.setTextColor(Color.BLACK); // 设置文字颜色
                    }
                    keywordItemText.setPadding(0, 3, 25, 0); // 设置内边距

                    TextView keywordItemDetailsText = new TextView(this);
                    keywordItemDetailsText.setText(WaitingWatchUtils.getWWCFormatResult(keywordItemData, "si")); // 设置数据
                    keywordItemDetailsText.setTextSize(14); // 设置文字大小
                    if (UIUtils.isDarkMode(WaitingWatchActivity.this)) {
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
                            switch (WaitingWatchUtils.getWWCFormatResult(keywordItemData, "si")) {
                                case "嘶哩嘶哩":
                                    startActivity(new Intent(WaitingWatchActivity.this, ContentPlayerActivity.class).putExtra("play_url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link")).putExtra("module_name", "silisili").putExtra("module_type", "{PARAM_JS_CODE}" + "_bgd_function(function(){" +
                                            "document.getElementsByClassName('conch-headwrap conch-hasconch hl-hide-sm')[0].style.display = 'none';" +
                                            "document.getElementsByClassName('hl-player-notice hl-this-box hl-text-white')[0].style.display = 'none';" +
                                            "document.getElementsByClassName('hl-setups-op')[0].style.display = 'none';" +
                                            "document.getElementsByClassName('hl-col-xs-12 hl-playinfo-wrap')[0].style.display = 'none';" +
                                            "document.getElementsByClassName('hl-col-xs-12 hl-col-md-30w hl-col-lg-3 hl-playside-wrap')[0].style.display = 'none';" +
                                            "document.getElementsByClassName('conch-ctwrap hl-pa0')[0].style.display = 'none';" +
                                            "document.getElementById('conch-footer').style.display = 'none';" +
                                            "document.getElementById('conch-header').style.display = 'none';" +
                                            "});")); // 打开剧集页面
                                    break;
                                case "樱花动漫":
                                    startActivity(new Intent(WaitingWatchActivity.this, ContentPlayerActivity.class).putExtra("play_url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link")).putExtra("module_name", "imomoe").putExtra("module_type", "{PARAM_JS_CODE}" + "setInterval(function(){\n" +
                                            "    if ((typeof MacPlayer.Parse === 'undefined') || (typeof MacPlayer.PlayUrl === 'undefined')) {\n" +
                                            "    } else {\n" +
                                            "        window.location.href = MacPlayer.Parse + MacPlayer.PlayUrl;\n" +
                                            "    }\n" +
                                            "}, 500);")); // 打开剧集页面
                                    break;
                                case "AGE 动漫":
                                    startActivity(new Intent(WaitingWatchActivity.this, ContentPlayerActivity.class).putExtra("play_url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link")).putExtra("module_name", "agefans").putExtra("module_type", "{PARAM_JS_CODE}" + "_bgd_function(function(){document.getElementById(\"cpraid\").style.display = 'none';" +
                                            "document.getElementById(\"age_playfram\").style.display = 'block';" +
                                            "document.getElementById(\"root\").style.width = '100%';" +
                                            "document.getElementById(\"top\").style.display = 'none';" +
                                            "document.getElementById(\"nav\").style.display = 'none';" +
                                            "document.getElementById(\"new_tip1\").style.display = 'none';" +
                                            "document.getElementsByClassName(\"app-dl-m\")[0].style.display = 'none';" +
                                            "document.getElementById(\"playlist-div\").style.display = 'none';" +
                                            "document.getElementsByTagName(\"body\")[0].style.background = '#202020';" +
                                            "document.getElementById(\"container\").style.border = '0';" +
                                            "document.getElementById(\"footer\").style.display = 'none';" +
                                            "document.getElementsByClassName(\"baseblock\")[0].style.display = 'none';" +
                                            "document.getElementsByClassName(\"baseblock\")[2].style.display = 'none';" +
                                            "document.getElementsByClassName(\"baseblock\")[3].style.display = 'none';" +
                                            "document.getElementsByClassName(\"baseblock\")[4].style.display = 'none';" +
                                            "document.getElementsByClassName(\"baseblock\")[5].style.display = 'none';" +
                                            "document.getElementsByClassName(\"baseblock\")[6].style.display = 'none';" +
                                            "document.getElementsByClassName(\"baseblock\")[7].style.display = 'none';" +
                                            "document.getElementsByClassName(\"baseblock\")[8].style.display = 'none';});")); // 打开剧集页面
                                    break;
                                case "布丁520":
                                    startActivity(new Intent(WaitingWatchActivity.this, ContentPlayerActivity.class).putExtra("play_url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link")).putExtra("module_name", "buding520").putExtra("module_type", "{PARAM_JS_CODE}" + "setInterval(function(){\n" +
                                            "    if (document.getElementById(\"playiframe\") == null) {\n" +
                                            "    } else {\n" +
                                            "        window.location.href = document.getElementById(\"playiframe\").src;\n" +
                                            "    }\n" +
                                            "}, 500);")); // 打开剧集页面
                                    break;
                                case "奇米奇米":
                                    startActivity(new Intent(WaitingWatchActivity.this, ContentPlayerActivity.class).putExtra("play_url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link")).putExtra("module_name", "qimiqimi").putExtra("module_type", "{PARAM_JS_CODE}" + "setInterval(function(){\n" +
                                            "    if (typeof MacPlayer.PlayUrl === 'undefined') {} else {" +
                                            "window.location.href = '/qimiqimidz/index.php?url=' + MacPlayer.PlayUrl;" +
                                            "}" +
                                            "}, 500);")); // 打开剧集页面
                                    break;
                                case "漫岛TV":
                                    startActivity(new Intent(WaitingWatchActivity.this, MandaoTViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "风车动漫":
                                    Toast.makeText(WaitingWatchActivity.this, "该搜索源已被废弃，无法查看", Toast.LENGTH_SHORT).show();
                                    // startActivity(new Intent(WaitingWatchActivity.this, FengchedmViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "动漫岛":
                                    startActivity(new Intent(WaitingWatchActivity.this, Dmd55ViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "EnliEnli":
                                    Toast.makeText(WaitingWatchActivity.this, "该搜索源已被废弃，无法查看", Toast.LENGTH_SHORT).show();
                                    // startActivity(new Intent(WaitingWatchActivity.this, EnliEnliDetailsActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "哈哩哈哩":
                                    startActivity(new Intent(WaitingWatchActivity.this, HaliHaliViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "Dfys6":
                                    startActivity(new Intent(WaitingWatchActivity.this, Dfys6ViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "233动漫网":
                                    // 该搜索源已经废弃
                                    Toast.makeText(WaitingWatchActivity.this, "该搜索源已被废弃，无法查看", Toast.LENGTH_SHORT).show();
                                    // startActivity(new Intent(WaitingWatchActivity.this, Dm233ViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "Myself 动漫":
                                    startActivity(new Intent(WaitingWatchActivity.this, MyselfViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "Gimy 剧迷":
                                    startActivity(new Intent(WaitingWatchActivity.this, GimyJuMiViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "Yhdmp":
                                    startActivity(new Intent(WaitingWatchActivity.this, YhdmpViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "OCOC":
                                    startActivity(new Intent(WaitingWatchActivity.this, OCOCViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "鸭奈飞影视":
                                    startActivity(new Intent(WaitingWatchActivity.this, YanetflixViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                            }
                        }
                    });
                    keywordItem.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            try {
                                new WaitingWatchUtils().removeKeyword(keywordItemData, WaitingWatchActivity.this); // 执行删除数据
                                Toast.makeText(WaitingWatchActivity.this, "删除稍后再看成功", Toast.LENGTH_SHORT).show(); // 显示成功提示
                                WaitingWatchActivity.this.recreate(); // 更新界面
                            } catch (Exception e) {
                                Toast.makeText(WaitingWatchActivity.this, "删除稍后再看失败，请联系开发者报告问题：" + e.toString(), Toast.LENGTH_SHORT).show(); // 提示失败
                                Log.e("waiting_watch_remove", e.toString()); // 打印 Log
                            }
                            return true;
                        }
                    });

                    ((LinearLayout) findViewById(R.id.waiting_watch_list_container)).addView(keywordItem); // 添加条目
                    ((LinearLayout) findViewById(R.id.waiting_watch_list_container)).addView(itemHrLinear); // 添加分割线

                } catch (Exception e) {
                    Toast.makeText(WaitingWatchActivity.this, "解析数据时发生错误，请联系开发者报告问题", Toast.LENGTH_SHORT).show();
                    Log.e("waiting_watch_parse", e.toString());
                }
            }

        } else {
            ((LinearLayout) findViewById(R.id.waiting_watch_list_frame)).setVisibility(View.GONE);
        }

        // 显示稍后再看添加指引
        ((LinearLayout) findViewById(R.id.show_waiting_watch_guide)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (showWaitingState == 0) {
                    ((TextView) findViewById(R.id.show_waiting_watch_guide_text)).setText("隐藏稍后再看添加指引");
                    ((LinearLayout) findViewById(R.id.wating_watch_hint)).setVisibility(View.VISIBLE);
                    showWaitingState = 1;
                } else {
                    ((TextView) findViewById(R.id.show_waiting_watch_guide_text)).setText("显示稍后再看添加指引");
                    ((LinearLayout) findViewById(R.id.wating_watch_hint)).setVisibility(View.GONE);
                    showWaitingState = 0;
                }
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_content_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 主页背景
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏

            ((TextView) findViewById(R.id.wating_watch_nolist)).setTextColor(getResources().getColor(R.color.grey_400)); // 没有添加稍后再看提示
            ((TextView) findViewById(R.id.waiting_watch_guide_text)).setTextColor(getResources().getColor(R.color.grey_600)); // 添加指引1
            ((TextView) findViewById(R.id.waiting_watch_guide_text2)).setTextColor(getResources().getColor(R.color.grey_600)); // 添加指引2

            ((ImageView) findViewById(R.id.waiting_watch_guide_image)).setImageDrawable(getResources().getDrawable(R.drawable.waiting_watch_guide_dark));
        }

    }
}
