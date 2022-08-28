package m20.bgm.downloader.activities;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import java.io.IOException;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.AgeFansDetailsActivity;
import m20.bgm.downloader.searchlist.AgeFansViewActivity;
import m20.bgm.downloader.searchlist.Buding520DetailsActivity;
import m20.bgm.downloader.searchlist.Buding520ViewActivity;
import m20.bgm.downloader.searchlist.Dfys6ViewActivity;
import m20.bgm.downloader.searchlist.Dm233DetailsActivity;
import m20.bgm.downloader.searchlist.Dm233ViewActivity;
import m20.bgm.downloader.searchlist.Dmd55ViewActivity;
import m20.bgm.downloader.searchlist.EnliEnliDetailsActivity;
import m20.bgm.downloader.searchlist.FengchedmViewActivity;
import m20.bgm.downloader.searchlist.GimyJuMiDetailsActivity;
import m20.bgm.downloader.searchlist.GimyJuMiViewActivity;
import m20.bgm.downloader.searchlist.HaliHaliViewActivity;
import m20.bgm.downloader.searchlist.ImomoeDetailsActivity;
import m20.bgm.downloader.searchlist.ImomoeViewActivity;
import m20.bgm.downloader.searchlist.MandaoTVDetailsActivity;
import m20.bgm.downloader.searchlist.MandaoTViewActivity;
import m20.bgm.downloader.searchlist.MyselfViewActivity;
import m20.bgm.downloader.searchlist.QimiqimiViewActivity;
import m20.bgm.downloader.searchlist.SilisiliDetailsActivity;
import m20.bgm.downloader.searchlist.SilisiliViewActivity;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.WaitingWatchUtils;
import m20.bgm.downloader.utils.db.WaitingWatchDatabaseHelper;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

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
                    keywordItem.setPadding(45,35,45,35);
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
                                    Toast.makeText(WaitingWatchActivity.this, "正在获取视频页面", Toast.LENGTH_SHORT).show();
                                    OkHttpClient okHttpClient = new OkHttpClient();
                                    final Request request = new Request.Builder()
                                            .url(WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))
                                            .build();
                                    Call call = okHttpClient.newCall(request);
                                    call.enqueue(new Callback() {
                                        @Override
                                        public void onFailure(Call call, IOException e) {
                                            Toast.makeText(WaitingWatchActivity.this, "直接获取视频页面失败，请通过长按剧集在线观看视频", Toast.LENGTH_SHORT).show();
                                            Log.e("dump_videourl", e.toString());
                                        }

                                        @Override
                                        public void onResponse(Call call, Response response) throws IOException {
                                            String data = response.body().string();
                                            String video_url = SilisiliDetailsActivity.parseSilisiliPlayerLink(data);
                                            WaitingWatchActivity.this.runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    startActivity(new Intent(WaitingWatchActivity.this, SilisiliViewActivity.class).putExtra("url", video_url)); // 打开视频页面
                                                }
                                            });
                                        }
                                    });
                                    break;
                                case "樱花动漫":
                                    startActivity(new Intent(WaitingWatchActivity.this, ImomoeViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 在线观看页面跳转
                                    break;
                                case "AGE 动漫":
                                    startActivity(new Intent(WaitingWatchActivity.this, AgeFansViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "布丁520":
                                    startActivity(new Intent(WaitingWatchActivity.this, Buding520ViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "奇米奇米":
                                    startActivity(new Intent(WaitingWatchActivity.this, QimiqimiViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "漫岛TV":
                                    startActivity(new Intent(WaitingWatchActivity.this, MandaoTViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "风车动漫":
                                    startActivity(new Intent(WaitingWatchActivity.this, FengchedmViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "动漫岛":
                                    startActivity(new Intent(WaitingWatchActivity.this, Dmd55ViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "EnliEnli":
                                    startActivity(new Intent(WaitingWatchActivity.this, EnliEnliDetailsActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "哈哩哈哩":
                                    startActivity(new Intent(WaitingWatchActivity.this, HaliHaliViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "Dfys6":
                                    startActivity(new Intent(WaitingWatchActivity.this, Dfys6ViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "233动漫网":
                                    startActivity(new Intent(WaitingWatchActivity.this, Dm233ViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "Myself 动漫":
                                    startActivity(new Intent(WaitingWatchActivity.this, MyselfViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
                                    break;
                                case "Gimy 剧迷":
                                    startActivity(new Intent(WaitingWatchActivity.this, GimyJuMiViewActivity.class).putExtra("url", WaitingWatchUtils.getWWCFormatResult(keywordItemData, "link"))); // 打开剧集页面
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

                } catch (Exception e){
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
        }

    }
}
