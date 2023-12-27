package m20.bgm.downloader.utils.calendar;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;

import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayout;
import com.google.gson.Gson;

import org.xutils.common.util.DensityUtil;
import org.xutils.image.ImageOptions;
import org.xutils.x;

import java.io.IOException;
import java.util.Calendar;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.MainActivity;
import m20.bgm.downloader.R;
import m20.bgm.downloader.SearchActivity;
import m20.bgm.downloader.settings.SettingsInfo;
import m20.bgm.downloader.utils.CollectionUtils;
import m20.bgm.downloader.utils.UIUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class BgmCalendarShower {

    public static void showCalendar(Activity activity) {

        // 绑定按钮
        BindCalendarWeekButton(activity.findViewById(R.id.calendar_week_1), 1, activity);
        BindCalendarWeekButton(activity.findViewById(R.id.calendar_week_2), 2, activity);
        BindCalendarWeekButton(activity.findViewById(R.id.calendar_week_3), 3, activity);
        BindCalendarWeekButton(activity.findViewById(R.id.calendar_week_4), 4, activity);
        BindCalendarWeekButton(activity.findViewById(R.id.calendar_week_5), 5, activity);
        BindCalendarWeekButton(activity.findViewById(R.id.calendar_week_6), 6, activity);
        BindCalendarWeekButton(activity.findViewById(R.id.calendar_week_7), 7, activity);

        String calendarLoadChannel = "";
        if (SettingsInfo.getCalendarChannel(activity) == 0) {
            // 国内 CDN
            calendarLoadChannel = Config.bgmCalendarUrl;
        } else {
            // 源站
            calendarLoadChannel = Config.getBgmCalendarUrlNotCDN;
        }

        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(calendarLoadChannel).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (e.toString().contains("UnknownHostException")) {
                            // 断网情况下打开软件
                            ((TextView) activity.findViewById(R.id.main_calendar_loading)).setText("番剧日历加载错误：" + e.toString() + "\n\n" + "请检查网络连接。");
                        } else {
                            // 可能需要魔法上网
                            ((TextView) activity.findViewById(R.id.main_calendar_loading)).setText("番剧日历加载错误：" + e.toString() + "\n\n" + "网络环境不稳定。");
                        }
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    final String data = response.body().string(); // 获取的数据

                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {

                                ((LinearLayout) activity.findViewById(R.id.main_calendar_week_container)).setVisibility(View.VISIBLE);

                                Gson gson = new Gson();
                                BgmCalendarJSONUtils[] bgmCalendarJSONUtils = gson.fromJson(data, BgmCalendarJSONUtils[].class); // 解析 JSON

                                // 配置番剧日历列表
                                ((TextView) activity.findViewById(R.id.main_calendar_loading)).setVisibility(View.GONE); // 隐藏加载中提示

                                // 遍历星期
                                // 获取系统星期
                                Calendar calendar = Calendar.getInstance();
                                String sysweek = String.valueOf(calendar.get(Calendar.DAY_OF_WEEK));

                                for (int i = 0; i < bgmCalendarJSONUtils.length; i++) {

                                    // 初始化堆叠容器
                                    FlexboxLayout flexboxLayout = new FlexboxLayout(activity);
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

                                        DisplayMetrics metrics = new DisplayMetrics();
                                        activity.getWindowManager().getDefaultDisplay().getMetrics(metrics);
                                        int screenWidth = metrics.widthPixels;
                                        int screenHeight = metrics.heightPixels;

                                        // 初始化番剧信息列表
                                        LinearLayout linearLayout = new LinearLayout(activity); // 容器
                                        linearLayout.setBackground(UIUtils.getSelectableItemBackground(activity)); // 设置水波纹
                                        linearLayout.setOrientation(LinearLayout.VERTICAL); // 设置水平布局
                                        linearLayout.setPadding(8, 10, 8, 10); // 设置内边距
                                        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                        if (screenWidth == 1220 && screenHeight == 2712) {
                                            layoutParams.width = 285;
                                        } else {
                                            layoutParams.width = 255;
                                        }
                                        linearLayout.setLayoutParams(layoutParams);

                                        CardView cardView = new CardView(activity);
                                        ViewGroup.LayoutParams layoutParams1 = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

                                        if (screenWidth == 1220 && screenHeight == 2712) {
                                            layoutParams1.width = 260;
                                            layoutParams1.height = 350;
                                        } else {
                                            layoutParams1.width = 230;
                                            layoutParams1.height = 320;
                                        }

                                        cardView.setLayoutParams(layoutParams1);
                                        cardView.setUseCompatPadding(true); // 解决阴影问题
                                        cardView.setCardElevation(5); // 设置阴影

                                        LinearLayout imageLinear = new LinearLayout(activity); // 图像区域
                                        imageLinear.setPadding(0, 0, 0, 0); // 设置边距

                                        cardView.addView(imageLinear);
                                        linearLayout.addView(cardView);

                                        TextView name_cn = new TextView(activity);  // 番剧中文名称
                                        if (UIUtils.isDarkMode(activity)) {
                                            name_cn.setTextColor(activity.getResources().getColor(R.color.grey_500));
                                        } else {
                                            name_cn.setTextColor(0xff606060); // 设置颜色
                                        }
                                        name_cn.setTextSize(12); // 设置大小
                                        name_cn.setText(search_name); // 中文名称
                                        name_cn.setMaxLines(2); // 设置最大行数
                                        name_cn.setEllipsize(TextUtils.TruncateAt.END); //省略号在结尾显示

                                        linearLayout.addView(name_cn);

                                        ImageView imageView = new ImageView(activity); // 番剧图片
                                        if (UIUtils.isDarkMode(activity)) {
                                            imageView.setBackgroundColor(activity.getResources().getColor(R.color.grey_800));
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
                                                activity.startActivity(new Intent(activity, SearchActivity.class).putExtra("keyword", search_name)); // 打开搜索页并传值番剧名称
                                            }
                                        });

                                        linearLayout.setOnLongClickListener(new View.OnLongClickListener() {
                                            @Override
                                            public boolean onLongClick(View v) {
                                                try {
                                                    new CollectionUtils().insertKeyword(search_name, activity); // 尝试插入收藏
                                                    Toast.makeText(activity, "收藏番剧成功", Toast.LENGTH_SHORT).show(); // 提示成功
                                                } catch (Exception e) {
                                                    Toast.makeText(activity, "收藏番剧失败，请联系开发者报告问题：" + e.toString(), Toast.LENGTH_SHORT).show(); // 提示失败
                                                    Log.e("keyword_collection", e.toString()); // 打印 Log
                                                }
                                                return true;
                                            }
                                        });

                                        flexboxLayout.addView(linearLayout);
                                    }
                                    if (i == 0) {
                                        ((LinearLayout) activity.findViewById(R.id.main_calendar_week1)).addView(flexboxLayout);
                                    }
                                    if (i == 1) {
                                        ((LinearLayout) activity.findViewById(R.id.main_calendar_week2)).addView(flexboxLayout);
                                    }
                                    if (i == 2) {
                                        ((LinearLayout) activity.findViewById(R.id.main_calendar_week3)).addView(flexboxLayout);
                                    }
                                    if (i == 3) {
                                        ((LinearLayout) activity.findViewById(R.id.main_calendar_week4)).addView(flexboxLayout);
                                    }
                                    if (i == 4) {
                                        ((LinearLayout) activity.findViewById(R.id.main_calendar_week5)).addView(flexboxLayout);
                                    }
                                    if (i == 5) {
                                        ((LinearLayout) activity.findViewById(R.id.main_calendar_week6)).addView(flexboxLayout);
                                    }
                                    if (i == 6) {
                                        ((LinearLayout) activity.findViewById(R.id.main_calendar_week7)).addView(flexboxLayout);
                                    }// 设置番剧条目
                                }

                                // 是否开启番剧日历回退功能
                                if (SettingsInfo.getCalendarBack(activity)) {
                                    // 回退定位
                                    if ("2".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week7), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_7), 7, activity);
                                    } else if ("3".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week1), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_1), 1, activity);
                                    } else if ("4".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week2), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_2), 2, activity);
                                    } else if ("5".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week3), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_3), 3, activity);
                                    } else if ("6".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week4), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_4), 4, activity);
                                    } else if ("7".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week5), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_5), 5, activity);
                                    } else if ("1".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week6), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_6), 6, activity);
                                    }
                                } else {
                                    // 正常定位
                                    if ("1".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week7), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_7), 7, activity);
                                    } else if ("2".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week1), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_1), 1, activity);
                                    } else if ("3".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week2), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_2), 2, activity);
                                    } else if ("4".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week3), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_3), 3, activity);
                                    } else if ("5".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week4), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_4), 4, activity);
                                    } else if ("6".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week5), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_5), 5, activity);
                                    } else if ("7".equals(sysweek)) {
                                        showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week6), activity);
                                        BindCalendarWeekButtonAction(activity.findViewById(R.id.calendar_week_6), 6, activity);
                                    }
                                }
                            } catch (Exception e) {

                            }
                        }
                    });
                } catch (Exception e) {
                    Log.e("calendar_err", e.toString());
                }
            }
        });
    }

    public static void showCalendarBodyContent(LinearLayout linearLayout, Activity activity) {
        ((LinearLayout) activity.findViewById(R.id.main_calendar_week1)).setVisibility(View.GONE);
        ((LinearLayout) activity.findViewById(R.id.main_calendar_week2)).setVisibility(View.GONE);
        ((LinearLayout) activity.findViewById(R.id.main_calendar_week3)).setVisibility(View.GONE);
        ((LinearLayout) activity.findViewById(R.id.main_calendar_week4)).setVisibility(View.GONE);
        ((LinearLayout) activity.findViewById(R.id.main_calendar_week5)).setVisibility(View.GONE);
        ((LinearLayout) activity.findViewById(R.id.main_calendar_week6)).setVisibility(View.GONE);
        ((LinearLayout) activity.findViewById(R.id.main_calendar_week7)).setVisibility(View.GONE);

        linearLayout.setVisibility(View.VISIBLE);
    }


    public static void BindCalendarWeekButton(Button button, int id, Activity activity) {
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                BindCalendarWeekButtonAction(button, id, activity);
            }
        });
    }

    public static void BindCalendarWeekButtonAction(Button button, int id, Activity activity) {
        ((Button) activity.findViewById(R.id.calendar_week_1)).setBackgroundDrawable(activity.getResources().getDrawable(R.drawable.calendar_radius_noselected_bg));
        ((Button) activity.findViewById(R.id.calendar_week_2)).setBackgroundDrawable(activity.getResources().getDrawable(R.drawable.calendar_radius_noselected_bg));
        ((Button) activity.findViewById(R.id.calendar_week_3)).setBackgroundDrawable(activity.getResources().getDrawable(R.drawable.calendar_radius_noselected_bg));
        ((Button) activity.findViewById(R.id.calendar_week_4)).setBackgroundDrawable(activity.getResources().getDrawable(R.drawable.calendar_radius_noselected_bg));
        ((Button) activity.findViewById(R.id.calendar_week_5)).setBackgroundDrawable(activity.getResources().getDrawable(R.drawable.calendar_radius_noselected_bg));
        ((Button) activity.findViewById(R.id.calendar_week_6)).setBackgroundDrawable(activity.getResources().getDrawable(R.drawable.calendar_radius_noselected_bg));
        ((Button) activity.findViewById(R.id.calendar_week_7)).setBackgroundDrawable(activity.getResources().getDrawable(R.drawable.calendar_radius_noselected_bg));

        if (UIUtils.isDarkMode(activity)) {
            // 深色模式适配
            ((Button) activity.findViewById(R.id.calendar_week_1)).setTextColor(activity.getResources().getColor(R.color.white));
            ((Button) activity.findViewById(R.id.calendar_week_2)).setTextColor(activity.getResources().getColor(R.color.white));
            ((Button) activity.findViewById(R.id.calendar_week_3)).setTextColor(activity.getResources().getColor(R.color.white));
            ((Button) activity.findViewById(R.id.calendar_week_4)).setTextColor(activity.getResources().getColor(R.color.white));
            ((Button) activity.findViewById(R.id.calendar_week_5)).setTextColor(activity.getResources().getColor(R.color.white));
            ((Button) activity.findViewById(R.id.calendar_week_6)).setTextColor(activity.getResources().getColor(R.color.white));
            ((Button) activity.findViewById(R.id.calendar_week_7)).setTextColor(activity.getResources().getColor(R.color.white));
        } else {
            ((Button) activity.findViewById(R.id.calendar_week_1)).setTextColor(activity.getResources().getColor(R.color.black));
            ((Button) activity.findViewById(R.id.calendar_week_2)).setTextColor(activity.getResources().getColor(R.color.black));
            ((Button) activity.findViewById(R.id.calendar_week_3)).setTextColor(activity.getResources().getColor(R.color.black));
            ((Button) activity.findViewById(R.id.calendar_week_4)).setTextColor(activity.getResources().getColor(R.color.black));
            ((Button) activity.findViewById(R.id.calendar_week_5)).setTextColor(activity.getResources().getColor(R.color.black));
            ((Button) activity.findViewById(R.id.calendar_week_6)).setTextColor(activity.getResources().getColor(R.color.black));
            ((Button) activity.findViewById(R.id.calendar_week_7)).setTextColor(activity.getResources().getColor(R.color.black));
        }

        // recovery style selected.
        button.setBackgroundDrawable(activity.getResources().getDrawable(R.drawable.calendar_radius_bg));
        button.setTextColor(activity.getResources().getColor(R.color.white));

        switch (id) {
            case 1:
                showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week1), activity);
                break;
            case 2:
                showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week2), activity);
                break;
            case 3:
                showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week3), activity);
                break;
            case 4:
                showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week4), activity);
                break;
            case 5:
                showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week5), activity);
                break;
            case 6:
                showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week6), activity);
                break;
            case 7:
                showCalendarBodyContent(activity.findViewById(R.id.main_calendar_week7), activity);
                break;
        }
    }

}
