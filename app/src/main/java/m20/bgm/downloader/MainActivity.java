package m20.bgm.downloader;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.content.SharedPreferences;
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

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerImageAdapter;
import com.youth.banner.holder.BannerImageHolder;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.listener.OnBannerListener;

import org.jsoup.Jsoup;
import org.xutils.x;

import java.io.IOException;
import java.util.Calendar;
import java.util.Objects;

import m20.bgm.downloader.activities.PictureSearchBangumiActivity;
import m20.bgm.downloader.activities.SearchHistoryActivity;
import m20.bgm.downloader.activities.TVConnectActivity;
import m20.bgm.downloader.activities.WaitingWatchActivity;
import m20.bgm.downloader.settings.MainSettingsActivity;
import m20.bgm.downloader.settings.SettingsInfo;
import m20.bgm.downloader.utils.ApplicationCheck;
import m20.bgm.downloader.utils.CollectionUtils;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.banner.BannerClickAction;
import m20.bgm.downloader.utils.banner.BannerDataBean;
import m20.bgm.downloader.utils.calendar.BgmCalendarJSONUtils;
import m20.bgm.downloader.utils.mainpage_top_hint.MainpageTopHintInfoGet;
import m20.bgm.downloader.utils.notice.WebNoticeUtils;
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

        // 状态栏相关
        UIUtils.setTranslucentStatus(this);
        View statusBar = findViewById(R.id.statusBarView);
        ViewGroup.LayoutParams layoutParams = statusBar.getLayoutParams();
        layoutParams.height = UIUtils.getStatusBarHeight();

        toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.main_toolbar_search) {
                    // 打开搜索页面
                    startActivity(new Intent(MainActivity.this, SearchActivity.class).putExtra("keyword", ""));
                } else if (item.getItemId() == R.id.main_toolbar_tv) {
                    startActivity(new Intent(MainActivity.this, TVConnectActivity.class).putExtra("shell", "[bgmTV_tryConnectAction][bgmTV_IPINFO]"));
                }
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

        // Banner 相关
        OkHttpClient bannerOkHttpClient = new OkHttpClient();
        final Request bannerRequest = new Request.Builder()
                .url(Config.bannerUrl).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call bannerCall = bannerOkHttpClient.newCall(bannerRequest);
        bannerCall.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String confdata = response.body().string(); // 获取的数据
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            ((Banner) findViewById(R.id.main_banner)).setAdapter(new BannerImageAdapter<BannerDataBean>(BannerDataBean.getTestData3(confdata, MainActivity.this)) {
                                        @Override
                                        public void onBindView(BannerImageHolder holder, BannerDataBean data, int position, int size) {
                                            //图片加载自己实现
                                            Glide.with(holder.itemView)
                                                    .load(data.imageUrl)
                                                    .into(holder.imageView);
                                        }
                                    })
                                    .setOnBannerListener(new OnBannerListener() {
                                        @Override
                                        public void OnBannerClick(Object data, int position) {
                                            String configDataClick = confdata.split("\n")[position].split(":m2bg_split:")[2];

                                            if (configDataClick.startsWith("http") || configDataClick.startsWith("https")) {
                                                IntentUtils.openUrl(configDataClick, MainActivity.this);
                                            } else {
                                                new BannerClickAction().taskAction(MainActivity.this, configDataClick);
                                            }
                                        }
                                    })
                                    .addBannerLifecycleObserver(MainActivity.this)//添加生命周期观察者
                                    .setIndicator(new CircleIndicator(MainActivity.this));

                            ((CardView) findViewById(R.id.main_banner_frame)).setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Log.e("main_banner_err", e.toString());
                        }
                    }
                });
            }

        });

        // 进行启动时检查
        ApplicationCheck.check(this);

        ((TextView) findViewById(R.id.main_appver)).setText("版本 " + Config.appVersion);

        // 新手指引
        // 获取是否是第一次打开软件
        SharedPreferences sharedPreferences = getSharedPreferences("app_flags", MODE_PRIVATE);
        final boolean[] isFirstOpenApplication = {sharedPreferences.getBoolean("first_open", true)};
        if (isFirstOpenApplication[0]) {
            // 打开新手指引
            startActivity(new Intent(MainActivity.this, BrowserActivity.class).putExtra("url", "file:///android_asset/user_guideline.htm").putExtra("title", "新手指引"));

            // 设置不是第一次打开了
            SharedPreferences.Editor editor = sharedPreferences.edit();
            //步骤3：将获取过来的值放入文件
            editor.putBoolean("first_open", false);
            //步骤4：提交
            editor.commit();
        }

        // mainpage_top_hint
        // 主页顶部提示栏内容加载
        try {
            new MainpageTopHintInfoGet().getInfo(this);
        } catch (Exception e) {
            Log.e("mainpage_top_hint_error", e.toString());
        }

        ((ImageView) findViewById(R.id.close_mainpage_top_hint_msg)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences sharedPreferences = getSharedPreferences("mainpage_tophint_sp", MODE_PRIVATE);

                //步骤2： 实例化SharedPreferences.Editor对象
                SharedPreferences.Editor editor = sharedPreferences.edit();
                //步骤3：将获取过来的值放入文件
                editor.putBoolean("read_" + ((TextView) findViewById(R.id.mainpage_top_hint_msg_id)).getText(), true);
                //步骤4：提交
                editor.commit();

                ((LinearLayout) findViewById(R.id.mainpage_top_hint_msg_frame)).setVisibility(View.GONE);
            }
        });

        // 搜索源列表信息
        String[] searchlist = new String[27];
        searchlist[0] = "蜜柑计划,https://mikanani.me/";
        searchlist[1] = "嘶哩嘶哩,http://www.silisili.tv/";
        searchlist[2] = "樱花动漫,http://www.dm88.me/";
        searchlist[3] = "AGE动漫,https://www.agemys.cc/";
        searchlist[4] = "布丁520,https://buding3.com/";
        searchlist[5] = "ACG.RIP,https://acg.rip/";
        searchlist[6] = "奇米奇米,http://www.qimiqimi.net/";
        searchlist[7] = "漫岛TV,https://www.mandao.tv/";
        searchlist[8] = "动漫岛,http://www.dmd85.com/";
        searchlist[9] = "ZzzFun,http://www.zzzfun.com/";
        searchlist[10] = "AcFun 弹幕视频网,https://www.acfun.cn/";
        searchlist[11] = "MioBT,http://miobt.com/";
        searchlist[12] = "哈哩哈哩,http://halihali1.com/";
        searchlist[13] = "末日动漫库,https://share.acgnx.se/";
        searchlist[14] = "Dfys6,http://dfys6.com/";
        searchlist[15] = "233动漫网,https://www.dm233.cc/";
        searchlist[16] = "Myself动漫,https://myself-bbs.com/";
        searchlist[17] = "动漫啦,http://www.dmla.cc/";
        searchlist[18] = "Gimy剧迷,https://gimytv.tv/";
        searchlist[19] = "Yhdmp,https://www.yhdmp.net/";
        searchlist[20] = "Omofun,https://omofun.tv/";
        searchlist[21] = "OCOC,https://ococ.me/";
        searchlist[22] = "异世界动漫,https://www.ysjdm.net/";
        searchlist[23] = "鸭奈飞影视,https://yanetflix.com/";
        searchlist[24] = "恐怖鸭影视,https://kongbuya.com/";
        searchlist[25] = "cokemv,http://cokemv.me/";
        searchlist[26] = "提交搜索源,https://wj.qq.com/s2/10995725/92ad/";

        // 循环添加搜索源到侧边栏
        for (String s : searchlist) {
            // 初始化搜索源条目控件
            LinearLayout siLinear = new LinearLayout(this); // 条目的容器
            siLinear.setPadding(50, 35, 50, 35);
            siLinear.setOrientation(LinearLayout.VERTICAL);
            siLinear.setBackground(UIUtils.getSelectableItemBackground(this));
            TextView siName = new TextView(this); // 搜索源名称
            siName.setTextSize(15);
            if (UIUtils.isDarkMode(MainActivity.this)) {
                siName.setTextColor(getResources().getColor(R.color.grey_400));
            } else {
                siName.setTextColor(Color.BLACK);
            }
            TextView siUrl = new TextView(this); // 搜索源网址
            siUrl.setPadding(0, 5, 0, 0);
            siUrl.setTextSize(13);
            if (UIUtils.isDarkMode(MainActivity.this)) {
                siUrl.setTextColor(getResources().getColor(R.color.grey_600));
            }
            siLinear.addView(siName); // 将搜索源名称添加到容器
            siLinear.addView(siUrl); // 将搜索源网址添加到容器

            String[] siInfo = s.split(","); // 切割搜索源名称和搜索源网址
            siName.setText(siInfo[0]); // 设置搜索源名称
            if (Objects.equals(siInfo[0], "提交搜索源")) {
                siUrl.setText("可以提交网站让资源更丰富！");
            } else {
                siUrl.setText(siInfo[1]); // 设置搜索源网址
            }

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

        // 稍后再看
        ((LinearLayout) findViewById(R.id.main_wating_watch)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, WaitingWatchActivity.class));
            }
        });

        // 跳转关于界面
        ((LinearLayout) findViewById(R.id.main_about_app)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
            }
        });

        // 以图搜番
        ((LinearLayout) findViewById(R.id.main_picture_search_bangumi)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, PictureSearchBangumiActivity.class));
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

        // 备用通知渠道加载
        OkHttpClient bakNoticeokHttpClient = new OkHttpClient();
        final Request bakNoticerequest = new Request.Builder()
                .url("https://docs.qq.com/doc/DTnp5TUJjS0VnZkNG").removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call bakNoticecall = bakNoticeokHttpClient.newCall(bakNoticerequest);
        bakNoticecall.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String data = response.body().string(); // 获取的数据
                    MainActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            String info = Jsoup.parse("<p>" + data.substring(data.indexOf("<title>") + "<title>".length(), data.indexOf("</title>")) + "</p>").getElementsByTag("p").first().text();
                            if (!info.equals("备用通知关闭中...")) {
                                Toast.makeText(MainActivity.this, info, Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                } catch (Exception e) {
                    Log.e("bak_notice_err", e.toString());
                }
            }
        });

        // 加载通知公告
        new WebNoticeUtils().showNotice(this);

        // 加载番剧日历
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(Config.bgmCalendarUrl).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (e.toString().contains("UnknownHostException")) {
                            // 断网情况下打开软件
                            ((TextView) findViewById(R.id.main_calendar_loading)).setText("番剧日历加载错误：" + e.toString() + "\n\n" + "请检查网络连接。");
                        } else {
                            // 可能需要魔法上网
                            ((TextView) findViewById(R.id.main_calendar_loading)).setText("番剧日历加载错误：" + e.toString() + "\n\n" + "网络环境不稳定。");
                        }
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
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
                            // 是否开启番剧日历回退功能
                            if (SettingsInfo.getCalendarBack(MainActivity.this)) {
                                // 回退定位
                                if ("2".equals(sysweek)) {
                                    weekstart = 6;
                                } else if ("3".equals(sysweek)) {
                                } else if ("4".equals(sysweek)) {
                                    weekstart = 1;
                                } else if ("5".equals(sysweek)) {
                                    weekstart = 2;
                                } else if ("6".equals(sysweek)) {
                                    weekstart = 3;
                                } else if ("7".equals(sysweek)) {
                                    weekstart = 4;
                                } else if ("1".equals(sysweek)) {
                                    weekstart = 5;
                                }
                            } else {
                                // 正常定位
                                if ("1".equals(sysweek)) {
                                    weekstart = 6;
                                } else if ("2".equals(sysweek)) {
                                } else if ("3".equals(sysweek)) {
                                    weekstart = 1;
                                } else if ("4".equals(sysweek)) {
                                    weekstart = 2;
                                } else if ("5".equals(sysweek)) {
                                    weekstart = 3;
                                } else if ("6".equals(sysweek)) {
                                    weekstart = 4;
                                } else if ("7".equals(sysweek)) {
                                    weekstart = 5;
                                }
                            }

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
                                if (UIUtils.isDarkMode(MainActivity.this)) {
                                    week.setTextColor(getResources().getColor(R.color.grey_400));
                                } else {
                                    week.setTextColor(0xff404040);
                                }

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
                                    layoutParams.width = 245;
                                    linearLayout.setLayoutParams(layoutParams);

                                    CardView cardView = new CardView(MainActivity.this);
                                    ViewGroup.LayoutParams layoutParams1 = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    layoutParams1.width = 220;
                                    layoutParams1.height = 220;
                                    cardView.setLayoutParams(layoutParams1);
                                    cardView.setUseCompatPadding(true); // 解决阴影问题
                                    cardView.setCardElevation(5); // 设置阴影

                                    LinearLayout imageLinear = new LinearLayout(MainActivity.this); // 图像区域
                                    imageLinear.setPadding(0, 0, 0, 0); // 设置边距

                                    cardView.addView(imageLinear);
                                    linearLayout.addView(cardView);

                                    TextView name_cn = new TextView(MainActivity.this);  // 番剧中文名称
                                    if (UIUtils.isDarkMode(MainActivity.this)) {
                                        name_cn.setTextColor(getResources().getColor(R.color.grey_500));
                                    } else {
                                        name_cn.setTextColor(0xff606060); // 设置颜色
                                    }
                                    name_cn.setTextSize(12); // 设置大小
                                    name_cn.setText(search_name); // 中文名称
                                    name_cn.setMaxLines(2); // 设置最大行数
                                    name_cn.setEllipsize(TextUtils.TruncateAt.END); //省略号在结尾显示

                                    linearLayout.addView(name_cn);

                                    ImageView imageView = new ImageView(MainActivity.this); // 番剧图片
                                    if (UIUtils.isDarkMode(MainActivity.this)) {
                                        imageView.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    }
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
                } catch (Exception e) {
                    Log.e("calendar_err", e.toString());
                }
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_content_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 主页背景
            ((TextView) findViewById(R.id.main_calendar_loading)).setTextColor(getResources().getColor(R.color.grey_400)); // 番剧日历加载提示
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(Color.parseColor("#607d8b")); // 标题栏

            ((NavigationView) findViewById(R.id.main_navigation)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 侧边栏背景
            ((TextView) findViewById(R.id.main_nav_sihint)).setTextColor(getResources().getColor(R.color.grey_600)); // 侧边栏搜索源提示
            ((LinearLayout) findViewById(R.id.main_nav_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 侧边栏分割线1
            ((TextView) findViewById(R.id.main_search_history_text)).setTextColor(getResources().getColor(R.color.grey_400)); // 搜索历史
            ((TextView) findViewById(R.id.main_settings_text)).setTextColor(getResources().getColor(R.color.grey_400)); // 设置
            ((LinearLayout) findViewById(R.id.main_nav_hr_2)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 侧边栏分割线2
            ((TextView) findViewById(R.id.main_tutorials_text)).setTextColor(getResources().getColor(R.color.grey_400)); // 使用教程
            ((TextView) findViewById(R.id.main_appver)).setTextColor(getResources().getColor(R.color.grey_600)); // app版本号
            ((TextView) findViewById(R.id.main_about_text)).setTextColor(getResources().getColor(R.color.grey_400)); // 关于App

            ((TextView) findViewById(R.id.main_ytsf_text)).setTextColor(getResources().getColor(R.color.grey_500)); //以图搜番
            ((TextView) findViewById(R.id.main_wdsc_text)).setTextColor(getResources().getColor(R.color.grey_500)); //我的收藏
            ((TextView) findViewById(R.id.main_shzk_text)).setTextColor(getResources().getColor(R.color.grey_500)); //稍后再看

            ((LinearLayout) findViewById(R.id.mainpage_top_hint_msg_style)).setBackgroundResource(R.drawable.mainpage_top_hint_black); // 主页顶部提示
            ((TextView) findViewById(R.id.mainpage_top_hint_msg)).setTextColor(getResources().getColor(R.color.grey_300));
            ((ImageView) findViewById(R.id.close_mainpage_top_hint_msg)).setImageDrawable(getResources().getDrawable(R.drawable.ic_baseline_close_white));
        }

    }

    @Override
    protected void onRestart() {
        super.onRestart();

        // 检测深色模式状态是否更改
        SharedPreferences sharedPreferences = getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean haveSiEdits = sharedPreferences.getBoolean(MainSettingsActivity.settings_darkmode_changed, false);

        if (haveSiEdits) {
            // 标记没有更改自定义搜索源内容
            //步骤2： 实例化SharedPreferences.Editor对象
            SharedPreferences.Editor editor = sharedPreferences.edit();
            //步骤3：将获取过来的值放入文件
            editor.putBoolean(MainSettingsActivity.settings_darkmode_changed, false);
            //步骤4：提交
            editor.commit();
            // 重构Activity
            recreate();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_toolbar_menu, menu);
        return true;
    }
}