package m20.bgm.downloader;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayout;
import com.google.gson.Gson;

import org.xutils.x;

import java.io.IOException;
import java.util.Calendar;

import m20.bgm.downloader.activities.SearchHistoryActivity;
import m20.bgm.downloader.searchlist.Dmd55DetailsActivity;
import m20.bgm.downloader.settings.MainSettingsActivity;
import m20.bgm.downloader.utils.ApplicationCheck;
import m20.bgm.downloader.utils.ApplicationCheckJSONUtils;
import m20.bgm.downloader.utils.CollectionUtils;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.calendar.BgmCalendarJSONUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.main_toolbar); // Toolbar
        setSupportActionBar(toolbar); // 设置 ActionBar 与 Toolbar 绑定
        UIUtils.setTranslucentStatus(this); // 设置 StatusBar 样式
        toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                // 打开搜索页面
                startActivity(new Intent(MainActivity.this, SearchActivity.class).putExtra("keyword", ""));
                return true;
            }
        });

        // 点击菜单展开侧边栏
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((DrawerLayout) findViewById(R.id.main_drawer)).openDrawer(Gravity.LEFT);
            }
        });

        // 进行启动时检查
        ApplicationCheck.check(this);

        ((TextView) findViewById(R.id.main_appver)).setText("版本 " + Config.appVersion);

        // 搜索源列表信息
        String[] searchlist = new String[17];
        searchlist[0] = "蜜柑计划,https://mikanani.me/";
        searchlist[1] = "嘶哩嘶哩,http://www.silisili.in/";
        searchlist[2] = "樱花动漫,http://www.imomoe.ai/";
        searchlist[3] = "AGE动漫,https://www.agefans.cc/";
        searchlist[4] = "布丁520,http://buding520.com/";
        searchlist[5] = "ACG.RIP,https://acg.rip/";
        searchlist[6] = "奇米奇米,http://www.qimiqimi.co/";
        searchlist[7] = "风车动漫,http://www.fengchedm.tv/";
        searchlist[8] = "漫岛TV,https://www.mandao.tv/";
        searchlist[9] = "动漫岛,http://dmd55.com/";
        searchlist[10] = "ZzzFun,http://www.zzzfun.com/";
        searchlist[11] = "EnliEnli,https://enlienli.com/";
        searchlist[12] = "AcFun 弹幕视频网,https://www.acfun.cn/";
        searchlist[13] = "MioBT,http://miobt.com/";
        searchlist[14] = "哈哩哈哩,http://halihali1.com/";
        searchlist[15] = "末日动漫库,http://halihali1.com/";
        searchlist[16] = "Dfys6,http://dfys6.com/";

        // 循环添加搜索源到侧边栏
        for (String s : searchlist) {
            // 初始化搜索源条目控件
            LinearLayout siLinear = new LinearLayout(this); // 条目的容器
            siLinear.setPadding(50, 35, 50, 35);
            siLinear.setOrientation(LinearLayout.VERTICAL);
            siLinear.setBackground(UIUtils.getSelectableItemBackground(this));
            TextView siName = new TextView(this); // 搜索源名称
            siName.setTextSize(15);
            siName.setTextColor(Color.BLACK);
            TextView siUrl = new TextView(this); // 搜索源网址
            siUrl.setPadding(0, 5, 0, 0);
            siUrl.setTextSize(13);
            siLinear.addView(siName); // 将搜索源名称添加到容器
            siLinear.addView(siUrl); // 将搜索源网址添加到容器

            String[] siInfo = s.split(","); // 切割搜索源名称和搜索源网址
            siName.setText(siInfo[0]); // 设置搜索源名称
            siUrl.setText(siInfo[1]); // 设置搜索源网址

            siLinear.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    IntentUtils.openUrl(siInfo[1], MainActivity.this); // 打开网址
                }
            });
            ((LinearLayout) findViewById(R.id.main_drawer_searchindex)).addView(siLinear); // 添加包装好的条目
        }

        // 使用教程
        ((LinearLayout) findViewById(R.id.main_tutorials)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, BrowserActivity.class).putExtra("title", "使用教程").putExtra("url", "http://b.mstat.top/forum/?tid=12")); // 打开使用教程
            }
        });

        // 跳转关于界面
        ((LinearLayout) findViewById(R.id.main_about_app)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
            }
        });

        // 进入收藏页面
        ((LinearLayout) findViewById(R.id.main_collection)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, CollectionActivity.class)); // 进入收藏页面
            }
        });

        // 跳转搜索历史
        ((LinearLayout) findViewById(R.id.main_search_history)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SearchHistoryActivity.class)); // 进入搜索历史页面
            }
        });

        // 跳转到设置页
        ((LinearLayout) findViewById(R.id.main_settings)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, MainSettingsActivity.class)); // 进入设置页
            }
        });

        // 首页样式小调查
        ((TextView) findViewById(R.id.shouye_yangshi_diaocha)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, BrowserActivity.class).putExtra("title", "首页样式小调查").putExtra("url", "https://wj.qq.com/s2/8955390/b109/")); // 打开问卷页
            }
        });

        // 加载番剧日历
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(Config.bgmCalendarUrl)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.main_calendar_loading)).setText("番剧日历加载错误：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据

                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Gson gson = new Gson();
                        BgmCalendarJSONUtils[] bgmCalendarJSONUtils = gson.fromJson(data, BgmCalendarJSONUtils[].class); // 解析 JSON

                        // 配置番剧日历列表
                        ((TextView) findViewById(R.id.main_calendar_loading)).setVisibility(View.GONE); // 隐藏加载中提示

                        // 遍历星期
                        // 获取系统星期
                        Calendar calendar = Calendar.getInstance();
                        String sysweek = String.valueOf(calendar.get(Calendar.DAY_OF_WEEK));
                        int weekstart = 0;

                        // 星期对应起始符映射表
                        if("1".equals(sysweek)){ weekstart = 6; }else if("2".equals(sysweek)){ }
                        else if("3".equals(sysweek)){ weekstart = 1; }else if("4".equals(sysweek)){ weekstart = 2; }
                        else if("5".equals(sysweek)){ weekstart = 3; }else if("6".equals(sysweek)){ weekstart = 4; }
                        else if("7".equals(sysweek)){ weekstart = 5; }

                        for (int i114514 = weekstart; i114514 < bgmCalendarJSONUtils.length + weekstart; i114514++) {
                            // 起始符对应星期符映射表
                            int i = 0;
                            if (weekstart > 0) {
                                if (i114514 > bgmCalendarJSONUtils.length - 1) {
                                    i = i114514 - bgmCalendarJSONUtils.length;
                                } else {
                                    i = i114514;
                                }
                            } else {
                                i = i114514;
                            }

                            // 初始化星期文本
                            TextView week = new TextView(MainActivity.this); // 文本控件
                            week.setText(bgmCalendarJSONUtils[i].getWeekday().getCn()); // 设置星期
                            week.setPadding(0, 40, 0, 20); // 设置边距
                            week.setTextSize(18);
                            week.setTextColor(0xff404040);

                            ((LinearLayout) findViewById(R.id.main_calendar)).addView(week);

                            // 初始化堆叠容器
                            FlexboxLayout flexboxLayout = new FlexboxLayout(MainActivity.this);
                            flexboxLayout.setPadding(0, 0, 0, 0);
                            flexboxLayout.setFlexWrap(FlexWrap.WRAP);

                            // 遍历番剧列表，根据当前日期开始
                            for (int i2 = 0; i2 < bgmCalendarJSONUtils[i].getItems().size(); i2++) {
                                // 读取番剧信息
                                String bgm_name = bgmCalendarJSONUtils[i].getItems().get(i2).getName(); // 番剧名称
                                String bgm_name_cn = bgmCalendarJSONUtils[i].getItems().get(i2).getName_cn(); // 番剧中文名
                                String search_name; // 用来搜索的名称
                                // 配置搜索名称
                                if (bgm_name_cn.length() == 0) {
                                    search_name = bgm_name;
                                } else {
                                    search_name = bgm_name_cn;
                                }

                                // 初始化番剧信息列表
                                LinearLayout linearLayout = new LinearLayout(MainActivity.this); // 容器
                                linearLayout.setBackground(UIUtils.getSelectableItemBackground(MainActivity.this)); // 设置水波纹
                                linearLayout.setOrientation(LinearLayout.VERTICAL); // 设置水平布局
                                linearLayout.setPadding(15, 15, 15, 15); // 设置内边距
                                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                layoutParams.width = 235;
                                linearLayout.setLayoutParams(layoutParams);

                                CardView cardView = new CardView(MainActivity.this);
                                ViewGroup.LayoutParams layoutParams1 = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                layoutParams1.width = 210;
                                layoutParams1.height = 210;
                                cardView.setLayoutParams(layoutParams1);
                                cardView.setUseCompatPadding(true); // 解决阴影问题
                                cardView.setCardElevation(5); // 设置阴影

                                LinearLayout imageLinear = new LinearLayout(MainActivity.this); // 图像区域
                                imageLinear.setPadding(0, 0, 0, 0); // 设置边距

                                cardView.addView(imageLinear);
                                linearLayout.addView(cardView);

                                TextView name_cn = new TextView(MainActivity.this);  // 番剧中文名称
                                name_cn.setTextColor(0xff606060); // 设置颜色
                                name_cn.setTextSize(12); // 设置大小
                                name_cn.setText(search_name); // 中文名称
                                name_cn.setMaxLines(2); // 设置最大行数
                                name_cn.setEllipsize(TextUtils.TruncateAt.END); //省略号在结尾显示

                                linearLayout.addView(name_cn);

                                ImageView imageView = new ImageView(MainActivity.this); // 番剧图片
                                String errImg = "https://wx1.sinaimg.cn/mw2000/006BZCh2ly1gq2rlpola5j304g06oq2s.jpg"; // 未设置番剧图片加载
                                try {
                                    String img = bgmCalendarJSONUtils[i].getItems().get(i2).getImages().getCommon();
                                    if (img.equals("")) {
                                        img = errImg;
                                    }
                                    x.image().bind(imageView, img); // 设置图片
                                } catch (Exception e) {
                                    x.image().bind(imageView, errImg); // 设置图片
                                }
                                ViewGroup.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                                imageView.setLayoutParams(layoutParams2);


                                imageLinear.addView(imageView); // 设置番剧图片
                                linearLayout.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(MainActivity.this, SearchActivity.class).putExtra("keyword", search_name)); // 打开搜索页并传值番剧名称
                                    }
                                });

                                linearLayout.setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        try {
                                            new CollectionUtils().insertKeyword(search_name, MainActivity.this); // 尝试插入收藏
                                            Toast.makeText(MainActivity.this, "收藏番剧成功", Toast.LENGTH_SHORT).show(); // 提示成功
                                        } catch (Exception e) {
                                            Toast.makeText(MainActivity.this, "收藏番剧失败，请联系开发者报告问题：" + e.toString(), Toast.LENGTH_SHORT).show(); // 提示失败
                                            Log.e("keyword_collection", e.toString()); // 打印 Log
                                        }
                                        return true;
                                    }
                                });

                                flexboxLayout.addView(linearLayout);
                            }
                            ((LinearLayout) findViewById(R.id.main_calendar)).addView(flexboxLayout); // 设置番剧条目
                        }
                    }
                });
            }
        });

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_toolbar_menu, menu);
        return true;
    }
}