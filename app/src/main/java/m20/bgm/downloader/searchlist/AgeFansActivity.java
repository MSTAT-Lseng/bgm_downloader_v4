package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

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

public class AgeFansActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_agefans);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 获取关键词
        String page = getIntent().getStringExtra("page"); // 获取页数

        Map<String, Object> keyMap = new HashMap<>(); // 初始化 URL 参数
        keyMap.put("query", keyword);
        keyMap.put("page", page);

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(UrlUtils.getParamUrl("https://www.agefans.vip/search", keyMap))
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                AgeFansActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                AgeFansActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (data.contains("<span id=\"result_count\">0纪录</span>")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到相关结果");
                        } else if (data.equals("ipchk:操作太频繁 请稍后再试")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("操作太频繁 请稍后再试");
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏正在加载提示
                            String[] item = data.substring(data.indexOf("<div class=\"blockcontent1\">"), data.lastIndexOf("<div class=\"blockcontent\">")).split("<div class=\"cell blockdiff");
                            for (int i = 1; i < item.length; i++) {
                                String item_data = item[i];
                                // 条目名称
                                String item_name = Jsoup.parse("<div id=\"name\"><a href=\"#\">" + item_data.substring(item_data.indexOf("class=\"cell_imform_name\">") + "class=\"cell_imform_name\">".length(), item_data.lastIndexOf("<div class=\"cell_imform_kvs\">"))).getElementById("name").text();
                                // 条目信息框架
                                String info_frame = item_data.substring(item_data.indexOf("<div class=\"cell_imform_kvs\">") + "<div class=\"cell_imform_kvs\">".length(), item_data.indexOf("<div class=\"cell_imform_btns\">"));
                                String info[] = info_frame.split("<div class=\"cell_imform_kv\">");
                                StringBuilder item_info_packed = new StringBuilder();
                                for (int tp = 1; tp < info.length; tp++) {
                                    String info_tag = Jsoup.parse(info[tp]).getElementsByClass("cell_imform_tag").first().text();
                                    String info_val = Jsoup.parse(info[tp]).getElementsByClass("cell_imform_value").first().text();

                                    item_info_packed.append(info_tag).append(info_val).append("\n");

                                }
                                // 番剧简介
                                String item_introduce = Jsoup.parse(item_data).getElementsByClass("cell_imform_desc").first().text();
                                // 番剧图像
                                String item_image = UrlUtils.pathConvert(item_data.substring(item_data.indexOf("\" src=\"") + "\" src=\"".length(), item_data.indexOf("\" alt=\"")), "www.agefans.vip", "https");
                                // 番剧链接
                                String item_link = UrlUtils.pathConvert(item_data.substring(item_data.indexOf("<a href=\"") + "<a href=\"".length(), item_data.indexOf("\" class=\"cell_poster\">")), "www.agefans.vip", "https");

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(AgeFansActivity.this);
                                View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(item_name); // 设置番剧名称
                                if (UIUtils.isDarkMode(AgeFansActivity.this)) {
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                }
                                x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), item_image); // 设置番剧图像
                                ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(item_info_packed.toString()); // 番剧详细信息
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        IntentUtils.openUrl(item_link, AgeFansActivity.this); // 浏览器打开番剧条目
                                        return true;
                                    }
                                });
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(AgeFansActivity.this, AgeFansDetailsActivity.class).putExtra("url", item_link).putExtra("name", item_name).putExtra("image", item_image).putExtra("info", (Serializable) item_info_packed).putExtra("introduce", item_introduce));
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                if (i == 1) {
                                    ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域
                                }

                            }
                            String pagef = data.substring(data.indexOf("<div class=\"blockcontent\">"), data.indexOf("<div style=\"text-align: center; line-height: 36px;\">"));
                            int page_total = (int) Math.ceil((double) Integer.parseInt(pagef.substring(pagef.indexOf("<span id=\"result_count\">") + "<span id=\"result_count\">".length(), pagef.indexOf("纪录</span>"))) / 24);// 获取页数
                            int page_current = (int) Integer.parseInt(page);

                            TextView endPageTextView = new TextView(AgeFansActivity.this);
                            endPageTextView.setText("已经到底啦~");
                            if (UIUtils.isDarkMode(AgeFansActivity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setPadding(40, 40, 40, 40);
                            endPageTextView.setGravity(Gravity.CENTER);

                            // 判断页数
                            if (page_total == 1) {
                                // 只有一页
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            } else {
                                // 判断是否是最后一页
                                if (page_current == page_total) {
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    TextView textView = new TextView(AgeFansActivity.this);
                                    textView.setPadding(40, 40, 40, 0);
                                    textView.setText("页数：" + page_current + " / " + page_total + " 页");
                                    if (UIUtils.isDarkMode(AgeFansActivity.this)) {
                                        textView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    textView.setGravity(Gravity.CENTER);

                                    LinearLayout linearLayout = new LinearLayout(AgeFansActivity.this);
                                    linearLayout.setPadding(40, 10, 40, 60);
                                    linearLayout.setGravity(Gravity.CENTER);

                                    Button button = new Button(AgeFansActivity.this);
                                    button.setText("下一页");
                                    if (UIUtils.isDarkMode(AgeFansActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(AgeFansActivity.this, AgeFansActivity.class).putExtra("keyword", keyword).putExtra("page", (page_current + 1) + ""));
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
