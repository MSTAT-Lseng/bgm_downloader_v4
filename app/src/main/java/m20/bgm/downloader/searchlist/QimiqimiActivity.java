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

import org.jsoup.Jsoup;
import org.xutils.x;

import java.io.IOException;
import java.io.Serializable;
import java.net.URLEncoder;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class QimiqimiActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_qimiqimi);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 获取关键词
        String page = getIntent().getStringExtra("page"); // 获取页数

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url("http://www.qimiqimi.net/index.php/vod/search/wd/" + URLEncoder.encode(keyword) + "/page/" + URLEncoder.encode(page) + ".html")
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                QimiqimiActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                QimiqimiActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 判断频繁操作
                        if (data.contains("页面自动 <a id=\"href\" href=\"javascript:history.back(-1);\">跳转</a> 等待时间：")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("操作过于频繁，请三秒钟后再次尝试搜索");
                        } else {
                            // 判断是否找到条目
                            if (data.contains("<h1>没有找到匹配数据</h1>")) {
                                ((TextView) findViewById(R.id.search_loading)).setText("没有找到匹配数据");
                            } else {
                                ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏加载提示
                                ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域

                                // 解析条目数据
                                try {
                                    String item_data = data.substring(data.indexOf("<!--搜索结果-->"), data.indexOf("<!--猜你喜欢-->"));
                                    String[] item = item_data.split("<li><a class=\"play-img\"");
                                    for (int i = 1; i < item.length; i++) {
                                        String il_data = "<li><a class=\"play-img\"" + item[i];

                                        // 番剧标题
                                        String il_name = Jsoup.parse(il_data).getElementsByTag("h2").first().text();
                                        // 番剧链接
                                        String il_link = UrlUtils.pathConvert(il_data.substring(il_data.indexOf("<li><a class=\"play-img\" href=\"") + "<li><a class=\"play-img\" href=\"".length(), il_data.indexOf("\"><img src=\"")), "www.qimiqimi.net", "http");
                                        // 番剧图像
                                        String il_image = UrlUtils.pathConvert(il_data.substring(il_data.indexOf("\"><img src=\"") + "\"><img src=\"".length(), il_data.indexOf("\" alt=\"")), "www.qimiqimi.net", "http");
                                        // 番剧介绍
                                        String[] introduce_container = il_data.split("<dl");
                                        String il_introduce = "";
                                        for (int id = 1; id < introduce_container.length; id++) {
                                            String id_con = "<dl id=\"id_con\" " + introduce_container[id];
                                            // 判断是否是剧情字段
                                            if (!id_con.contains("\">详细剧情</a>")) {
                                                il_introduce = il_introduce + (Jsoup.parse(id_con).getElementById("id_con").text() + "\n").replaceAll(" ", "");
                                            }
                                        }

                                        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                        LayoutInflater layoutInflater = LayoutInflater.from(QimiqimiActivity.this);
                                        View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                        result_view.setLayoutParams(layoutParams);
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(il_name); // 设置番剧名称
                                        x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), il_image); // 设置番剧图像
                                        if (UIUtils.isDarkMode(QimiqimiActivity.this)) {
                                            ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                            ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                            ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                        }
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(il_introduce.toString()); // 番剧详细信息
                                        ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                            @Override
                                            public boolean onLongClick(View v) {
                                                IntentUtils.openUrl(il_link, QimiqimiActivity.this); // 浏览器打开番剧条目
                                                return true;
                                            }
                                        });
                                        String finalIl_introduce = il_introduce;
                                        ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                startActivity(new Intent(QimiqimiActivity.this, QimiqimiDetailsActivity.class).putExtra("url", il_link).putExtra("name", il_name).putExtra("image", il_image).putExtra("introduce", finalIl_introduce));
                                            }
                                        });

                                        ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                    }

                                    // 页数判断
                                    TextView endPageTextView = new TextView(QimiqimiActivity.this);
                                    endPageTextView.setText("已经到底啦~");
                                    endPageTextView.setPadding(40, 40, 40, 40);
                                    if (UIUtils.isDarkMode(QimiqimiActivity.this)) {
                                        endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    endPageTextView.setGravity(Gravity.CENTER);
                                    if (data.contains("条数据,当前1/1页</div>")) {
                                        // 只有一页
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                    } else {
                                        // 总页数
                                        String total_page = Jsoup.parse(data).getElementsByClass("page_tip").first().text();
                                        total_page = total_page.substring(total_page.indexOf(",当前") + ",当前".length(), total_page.indexOf("页"));
                                        total_page = total_page.split("/")[1];

                                        // 判断是否是最后一页
                                        if (page.equals(total_page)) {
                                            ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                        } else {
                                            TextView textView = new TextView(QimiqimiActivity.this);
                                            textView.setPadding(40, 40, 40, 0);
                                            textView.setText("页数：" + page + " / " + total_page + " 页");
                                            if (UIUtils.isDarkMode(QimiqimiActivity.this)) {
                                                textView.setTextColor(getResources().getColor(R.color.grey_500));
                                            }
                                            textView.setGravity(Gravity.CENTER);

                                            LinearLayout linearLayout = new LinearLayout(QimiqimiActivity.this);
                                            linearLayout.setPadding(40, 10, 40, 60);
                                            linearLayout.setGravity(Gravity.CENTER);

                                            Button button = new Button(QimiqimiActivity.this);
                                            button.setText("下一页");
                                            if (UIUtils.isDarkMode(QimiqimiActivity.this)) {
                                                button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                                button.setTextColor(getResources().getColor(R.color.grey_400));
                                            }
                                            button.setOnClickListener(new View.OnClickListener() {
                                                @Override
                                                public void onClick(View v) {
                                                    startActivity(new Intent(QimiqimiActivity.this, QimiqimiActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
                                                    finish(); // 关闭当前页
                                                }
                                            });

                                            linearLayout.addView(button);

                                            ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                            ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                        }
                                    }
                                } catch (Exception e) {
                                    Toast.makeText(QimiqimiActivity.this, "解析该搜索源时出现问题。", Toast.LENGTH_SHORT).show();
                                    ((TextView) findViewById(R.id.search_loading)).setVisibility(View.VISIBLE); // 隐藏加载提示
                                    ((TextView) findViewById(R.id.search_loading)).setText("解析该搜索源时出现问题。"); // 隐藏加载提示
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
