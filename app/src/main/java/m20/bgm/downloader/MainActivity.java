package m20.bgm.downloader;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;

import org.xutils.x;

import java.io.IOException;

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
        String[] searchlist = new String[13];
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
                        for (int i = 0; i < bgmCalendarJSONUtils.length; i++) {
                            // 初始化星期文本
                            TextView week = new TextView(MainActivity.this); // 文本控件
                            week.setText(bgmCalendarJSONUtils[i].getWeekday().getCn()); // 设置星期
                            week.setPadding(0, 40, 0, 20); // 设置边距

                            ((LinearLayout) findViewById(R.id.main_calendar)).addView(week);

                            // 遍历番剧列表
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
                                linearLayout.setOrientation(LinearLayout.HORIZONTAL); // 设置水平布局
                                linearLayout.setPadding(20, 45, 20, 45); // 设置内边距

                                LinearLayout borderLinear = new LinearLayout(MainActivity.this); // 分割线 Linear
                                borderLinear.setMinimumHeight(1); // 设置高度
                                borderLinear.setBackgroundColor(getResources().getColor(R.color.grey_300)); // 设置背景

                                LinearLayout imageLinear = new LinearLayout(MainActivity.this); // 图像区域
                                imageLinear.setPadding(5, 0, 15, 0); // 设置边距
                                LinearLayout contentLinear = new LinearLayout(MainActivity.this); // 内容区域
                                contentLinear.setOrientation(LinearLayout.VERTICAL); // 设置垂直布局
                                contentLinear.setPadding(35, 30, 15, 30); // 设置边距

                                linearLayout.addView(imageLinear);
                                linearLayout.addView(contentLinear);

                                TextView name_cn = new TextView(MainActivity.this);  // 番剧中文名称
                                name_cn.setTextColor(Color.BLACK); // 设置颜色
                                name_cn.setTextSize(16); // 设置大小
                                name_cn.setText(search_name); // 中文名称

                                TextView name = new TextView(MainActivity.this); // 番剧名称
                                name.setTextSize(14); // 设置大小
                                name.setPadding(0, 5, 0, 0); // 设置间隔
                                name.setText(bgm_name); // 设置名称

                                contentLinear.addView(name_cn);
                                contentLinear.addView(name);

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

                                ((LinearLayout) findViewById(R.id.main_calendar)).addView(linearLayout); // 设置番剧条目
                                ((LinearLayout) findViewById(R.id.main_calendar)).addView(borderLinear); // 设置分割线
                            }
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