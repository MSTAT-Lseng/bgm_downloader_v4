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

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import org.jsoup.Jsoup;
import org.xutils.x;

import java.io.IOException;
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

public class YhdmpActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_searchlist_yhdmp);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword");
        String page = getIntent().getStringExtra("page");

        int page_int = Integer.parseInt(page);
        int real_pageindex = page_int - 1;

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url("https://www.yhdmp.net/s_all?kw=" + URLEncoder.encode(keyword) + "&pagesize=24&pageindex=" + real_pageindex)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                YhdmpActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                YhdmpActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 判断是否有搜索结果
                        if (data.contains("<h1>\"\" 搜索结果, 共0个</h1></div>")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到任何记录"); // 设置加载失败提示
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE);
                            ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域

                            // 截取范围
                            String item_frame = data.substring(data.indexOf("<div class=\"fire l\">"), data.indexOf("<div class=\"pages\">"));
                            String[] item_list = item_frame.split("<li>"); // 切割条目

                            for (int i = 1; i < item_list.length; i++) {
                                String il_data = item_list[i];

                                // 番剧标题
                                String il_name = Jsoup.parse(il_data).getElementsByTag("h2").first().text();
                                // 番剧链接
                                String il_link = UrlUtils.pathConvert(il_data.substring(il_data.indexOf("<a href=\"") + "<a href=\"".length(), il_data.indexOf("\">")), "www.yhdmp.net", "https");
                                // 番剧图像
                                String il_image = UrlUtils.pathConvert(il_data.substring(il_data.indexOf("<img referrerpolicy=\"no-referrer\" src=\"") + "<img referrerpolicy=\"no-referrer\" src=\"".length(), il_data.indexOf("\" alt=\"")), "www.yhdmp.net", "https");
                                // 番剧介绍
                                String il_introduce = "";

                                String introduce_1 = Jsoup.parse(il_data).getElementsByTag("span").get(0).text();
                                String introduce_2 = Jsoup.parse(il_data).getElementsByTag("span").get(1).text();
                                String introduce_3 = Jsoup.parse(il_data).getElementsByTag("p").first().text();

                                String introduce_3_packed = "";

                                if (introduce_3.length() < 40) {
                                    introduce_3_packed = introduce_3;
                                } else {
                                    introduce_3_packed = introduce_3.substring(0, 40) + "...";
                                }

                                il_introduce = introduce_1 + "\n" + introduce_2 + "\n" + introduce_3_packed;

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(YhdmpActivity.this);
                                View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(il_name); // 设置番剧名称
                                x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), il_image); // 设置番剧图像
                                if (UIUtils.isDarkMode(YhdmpActivity.this)) {
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                }
                                ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(il_introduce.toString()); // 番剧详细信息
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        IntentUtils.openUrl(il_link, YhdmpActivity.this); // 浏览器打开番剧条目
                                        return true;
                                    }
                                });
                                String finalIl_introduce = il_introduce;
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(YhdmpActivity.this, YhdmpDetailsActivity.class).putExtra("url", il_link).putExtra("name", il_name).putExtra("image", il_image).putExtra("introduce", introduce_1 + "\n" + introduce_2).putExtra("introduct", introduce_3));
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                            }

                            // 页数判断
                            TextView endPageTextView = new TextView(YhdmpActivity.this);
                            endPageTextView.setText("已经到底啦~");
                            endPageTextView.setPadding(40, 40, 40, 40);
                            if (UIUtils.isDarkMode(YhdmpActivity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setGravity(Gravity.CENTER);
                            if (data.contains("<span style=\"color:#FA3D8D;border-color:#FA3D8D;\">尾页</span>")) {
                                // 只有一页
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            } else {
                                // 总页数
                                String total_page = "1";

                                String total_page_data = data.substring(data.indexOf("<div class=\"pages\">"), data.indexOf("<div class=\"sido r\">"));
                                String[] total_data = total_page_data.split("<a href=\"");
                                for (int itot = 1; itot < total_data.length; itot++) {
                                    if ((itot + 1) == total_data.length) {
                                        String itot_current = total_data[itot];
                                        total_page = (Integer.parseInt(itot_current.substring(itot_current.indexOf("&pagesize=24&pageindex=") + "&pagesize=24&pageindex=".length(), itot_current.indexOf("\">尾页</a>"))) + 1) + "";
                                    }
                                }


                                // 判断是否是最后一页
                                if (page.equals(total_page)) {
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    TextView textView = new TextView(YhdmpActivity.this);
                                    textView.setPadding(40, 40, 40, 0);
                                    textView.setText("页数：" + page + " / " + total_page + " 页");
                                    if (UIUtils.isDarkMode(YhdmpActivity.this)) {
                                        textView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    textView.setGravity(Gravity.CENTER);

                                    LinearLayout linearLayout = new LinearLayout(YhdmpActivity.this);
                                    linearLayout.setPadding(40, 10, 40, 60);
                                    linearLayout.setGravity(Gravity.CENTER);

                                    Button button = new Button(YhdmpActivity.this);
                                    button.setText("下一页");
                                    if (UIUtils.isDarkMode(YhdmpActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(YhdmpActivity.this, YhdmpActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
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
