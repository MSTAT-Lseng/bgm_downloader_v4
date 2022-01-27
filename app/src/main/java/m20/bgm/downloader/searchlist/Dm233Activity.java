package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import org.jsoup.Jsoup;
import org.xutils.x;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class Dm233Activity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_searchlist_dm233);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 关键词传参
        String page = getIntent().getStringExtra("page"); // 页数传参

        Map<String, Object> keyMap = new HashMap<>();
        keyMap.put("keyword", keyword);
        keyMap.put("seaex", "1");
        keyMap.put("pagesize", "24");
        keyMap.put("pageindex", (Integer.parseInt(page) - 1) + ""); // 初始化 URL 参数

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(UrlUtils.getParamUrl("https://www.dm233.cc/search", keyMap))
                .build();
        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Dm233Activity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载错误：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                Dm233Activity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (data.contains("<span class=\"pageinfo\">搜索到<strong>0</strong>部动画</span>")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("没有搜索到相关条目");
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏正在加载提示

                            String result_data = data.substring(data.indexOf("<div class=\"dhnew adj1\">"), data.indexOf("<div class=\"pagelist\">"));
                            String[] resdata = result_data.split("</li>");

                            for (int i = 0; i < (resdata.length - 1); i++) {
                                String itemData = resdata[i];
                                String name = Jsoup.parse("<p>" + itemData.substring(itemData.indexOf("<a title=\"") + "<a title=\"".length(), itemData.indexOf("\" href=\"")) + "</p>").getElementsByTag("p").first().text(); // 名称
                                String img = UrlUtils.pathConvert(itemData.substring(itemData.indexOf("<img referrerpolicy=\"no-referrer\" src=\"") + "<img referrerpolicy=\"no-referrer\" src=\"".length(), itemData.indexOf("\"></a>")), "www.dm233.cc", "https"); // 图像
                                String link = UrlUtils.pathConvert(itemData.substring(itemData.indexOf("\" href=\"") + "\" href=\"".length(), itemData.indexOf("\" target=\"_self\"")), "www.dm233.cc", "https"); // 链接

                                String update_to = Jsoup.parse(itemData.substring(itemData.indexOf("<p>更新至："), itemData.indexOf("<p>日期："))).getElementsByTag("p").first().text(); // 更新至
                                String date = Jsoup.parse(itemData.substring(itemData.indexOf("<p>日期："), itemData.indexOf("</font></p>")) + "</font></p>").getElementsByTag("p").first().text(); // 日期
                                String info = update_to + "\n" + date; // 详细信息

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(Dm233Activity.this);
                                View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(name); // 设置番剧名称
                                if (UIUtils.isDarkMode(Dm233Activity.this)) {
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                }
                                x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), img); // 设置番剧图像
                                ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(info); // 番剧详细信息
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        IntentUtils.openUrl(link, Dm233Activity.this); // 浏览器打开番剧条目
                                        return true;
                                    }
                                });
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(Dm233Activity.this, Dm233DetailsActivity.class).putExtra("url", link).putExtra("name", name).putExtra("image", img));
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                if (i == 0) {
                                    ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域
                                }

                            }

                            // 页数判断
                            int num_total = Integer.parseInt(data.substring(data.indexOf("<span class=\"pageinfo\">搜索到<strong>") + "<span class=\"pageinfo\">搜索到<strong>".length(), data.indexOf("</strong>部动画</span>")));

                            TextView endPageTextView = new TextView(Dm233Activity.this);
                            endPageTextView.setText("已经到底啦~");
                            if (UIUtils.isDarkMode(Dm233Activity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setPadding(40, 40, 40, 40);
                            endPageTextView.setGravity(Gravity.CENTER);

                            if (num_total < 25) {
                                // 只有一页
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            } else {

                                int page_total = (int) Math.ceil((double) num_total / (double) 24);
                                int page_current = Integer.parseInt(page);

                                if (page_total == page_current) {
                                    // 最后一页
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    TextView textView = new TextView(Dm233Activity.this);
                                    textView.setPadding(40, 40, 40, 0);
                                    textView.setText("页数：" + page_current + " / " + page_total + " 页");
                                    if (UIUtils.isDarkMode(Dm233Activity.this)) {
                                        textView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    textView.setGravity(Gravity.CENTER);

                                    LinearLayout linearLayout = new LinearLayout(Dm233Activity.this);
                                    linearLayout.setPadding(40, 10, 40, 60);
                                    linearLayout.setGravity(Gravity.CENTER);

                                    Button button = new Button(Dm233Activity.this);
                                    button.setText("下一页");
                                    if (UIUtils.isDarkMode(Dm233Activity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(Dm233Activity.this, Dm233Activity.class).putExtra("keyword", keyword).putExtra("page", (page_current + 1) + ""));
                                            finish(); // 关闭当前页
                                        }
                                    });

                                    linearLayout.addView(button);

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                }
                            }

                        }
                    }
                });
            }

        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏
            ((TextView) findViewById(R.id.search_loading)).setTextColor(getResources().getColor(R.color.grey_400));
        }

    }

}
