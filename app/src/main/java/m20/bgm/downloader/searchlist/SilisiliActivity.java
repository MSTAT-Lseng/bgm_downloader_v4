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
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import com.google.android.flexbox.FlexboxLayout;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.xutils.x;

import java.io.IOException;
import java.net.URLEncoder;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SilisiliActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_silisili);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 获取搜索关键词
        String page = "1"; // 页数
        if (getIntent().getStringExtra("page") != null) {
            page = getIntent().getStringExtra("page");
        }
        String page_packed = page;

        OkHttpClient okHttpClient = new OkHttpClient();
        Request request = new Request.Builder()
                .url("http://www.silisili.tv/vodsearch" + URLEncoder.encode(keyword) + "/page/" + URLEncoder.encode(page) + ".html")
                .build();

        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                SilisiliActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载错误：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                SilisiliActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏正在加载提示
                        if (data.contains("<div class=\"text\">请不要频繁操作，搜索时间间隔为3秒</div>")) {
                            ((LinearLayout) findViewById(R.id.search_noresult)).setVisibility(View.VISIBLE);
                            // 提交太频繁
                            ((TextView) findViewById(R.id.search_noresult_text)).setText("搜索提交过于频繁，请三秒后再尝试提交。");
                        } else if (!data.contains("<article class=\"post-list\">")) {
                            // 没有查询到结果
                            ((LinearLayout) findViewById(R.id.search_noresult)).setVisibility(View.VISIBLE); // 显示提示
                        } else {
                            // 截取搜索结果范围
                            String[] result_list = data.split("<article class=\"post-list\">"); // 切割成列表
                            for (int i = 0; i < result_list.length; i++) {
                                if (i != 0) {
                                    String item_data = result_list[i];
                                    // 番剧名称
                                    String item_name = Jsoup.parse("<div id=\"title\">" + item_data.substring(item_data.indexOf("<div class=\"entry-title\">") + "<div class=\"entry-title\">".length(), item_data.indexOf("</a></div>")) + "</a></div>").getElementById("title").text();
                                    // 番剧图片
                                    String item_image = UrlUtils.pathConvert(item_data.substring(item_data.indexOf("<img srcset=\"") + "<img srcset=\"".length(), item_data.lastIndexOf("\" referrerpolicy=\"no-referrer\" alt=\"\">")), "www.silisili.tv", "http");
                                    // 番剧链接
                                    String item_link_frame = item_data.substring(item_data.indexOf("<div class=\"entry-title\"><a href=\"") + "<div class=\"entry-title\"><a href=\"".length(), item_data.lastIndexOf("</a></div>"));
                                    String item_link = UrlUtils.pathConvert(item_link_frame.substring(0, item_link_frame.indexOf("\">")), "www.silisili.tv", "http");
                                    // 番剧详细信息 Parse
                                    Document item_info = Jsoup.parse(item_data);
                                    // 番剧状态
                                    String item_area = item_info.getElementsByClass("entry-meta").get(0).text();
                                    // 番剧简介
                                    String item_introduce = item_info.getElementsByClass("entry-summary").get(0).text();

                                    String item_introduce_packed = "";
                                    if (item_introduce.length() < 40) {
                                        item_introduce_packed = item_introduce;
                                    } else {
                                        item_introduce_packed = item_introduce.substring(0,40) + "...";
                                    }

                                    String item_info_packed = item_area + "\n\n" + item_introduce_packed;

                                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    LayoutInflater layoutInflater = LayoutInflater.from(SilisiliActivity.this);
                                    View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                    result_view.setLayoutParams(layoutParams);
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(item_name); // 设置番剧名称
                                    if (UIUtils.isDarkMode(SilisiliActivity.this)) {
                                        ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                    }
                                    x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), item_image); // 设置番剧图像
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(item_info_packed); // 番剧详细信息
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            IntentUtils.openUrl(item_link, SilisiliActivity.this); // 浏览器打开番剧条目
                                            return true;
                                        }
                                    });
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(SilisiliActivity.this, SilisiliDetailsActivity.class)
                                                    .putExtra("name", item_name)
                                                    .putExtra("image", item_image)
                                                    .putExtra("info", item_area)
                                                    .putExtra("introduce", item_introduce)
                                                    .putExtra("url", item_link)); // 打开详细信息页面
                                        }
                                    });

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                    if (i == 1) {
                                        ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示相关推荐
                                    }
                                }
                            }

                            // 页数判断
                            TextView endPageTextView = new TextView(SilisiliActivity.this);
                            endPageTextView.setText("已经到底啦~");
                            endPageTextView.setPadding(40, 40, 40, 40);
                            if (UIUtils.isDarkMode(SilisiliActivity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setGravity(Gravity.CENTER);
                            if (!data.contains("<ul class=\"list-page\">")) {
                                // 只有一页
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            } else {
                                // 总页数
                                boolean isLastPage = true;
                                // 截取范围
                                String page_container = data.substring(data.indexOf("<ul class=\"list-page\">"), data.indexOf("<div class=\"col-md-3 widget-area\" id=\"secondary\">"));
                                String[] page_info = page_container.split("</a></li>"); // 切割范围
                                for (int pagenum = 0; pagenum < page_info.length; pagenum++) {
                                    String pagenum_info = page_info[pagenum];

                                    // 截取当前页面
                                    if (pagenum_info.contains("hidden-xs active")) {
                                        // 匹配当前页面是否为最后页面
                                        if (pagenum == (page_info.length - 3)) {
                                            isLastPage = true;
                                        } else {
                                            isLastPage = false;
                                        }
                                    }

                                }

                                // 判断是否是最后一页
                                if (isLastPage) {
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    TextView textView = new TextView(SilisiliActivity.this);
                                    textView.setPadding(40, 40, 40, 0);
                                    textView.setText("当前第 " + page_packed + " 页");
                                    if (UIUtils.isDarkMode(SilisiliActivity.this)) {
                                        textView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    textView.setGravity(Gravity.CENTER);

                                    LinearLayout linearLayout = new LinearLayout(SilisiliActivity.this);
                                    linearLayout.setPadding(40, 10, 40, 60);
                                    linearLayout.setGravity(Gravity.CENTER);

                                    Button button = new Button(SilisiliActivity.this);
                                    button.setText("下一页");
                                    if (UIUtils.isDarkMode(SilisiliActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(SilisiliActivity.this, SilisiliActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page_packed) + 1) + ""));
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
            ((TextView) findViewById(R.id.search_noresult_text)).setTextColor(getResources().getColor(R.color.grey_400));
        }

    }
}
