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

public class Dmd55Activity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_dmd55);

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
                .url("http://www.dmd85.com/search-pg-" + page + "-wd-" + URLEncoder.encode(keyword) + ".html")
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Dmd55Activity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                Dmd55Activity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (data.contains("<b>找到 0 条符合搜索条件&quot;")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("未找到相关条目");
                        } else if (data.contains("<h3>系统提示</h3><div class=\"infobox\"><h4 class=\"infotitle1\">请不要频繁操作，时间间隔为5秒</h4>")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("搜索间隔过短，请等一会再搜索");
                        } else if (data.contains("<h1>404</h1>")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("查找时出现错误");
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏搜索条目
                            ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果

                            String resframe = data.substring(data.indexOf("\" class=\"pagebtn\" /> </div><div class=\"cn_box2\">"), data.indexOf("</ul></div><div class=\"list2\"></div><div class=\"page\">")) + "</ul></div><div class=\"list2\"></div><div class=\"page\">";
                            String[] reslist = resframe.split("<div class=\"cn_box2\">");

                            for (int i = 1; i < reslist.length; i++) {
                                String listdata = reslist[i];
                                String image = UrlUtils.pathConvert(listdata.substring(listdata.indexOf("<img class=\"list_pic\" src=\"") + "<img class=\"list_pic\" src=\"".length(), listdata.indexOf("\" border=\"0\" alt=\"")), "www.dmd85.com", "http"); // 番剧图像
                                String name = Jsoup.parse(listdata).getElementsByClass("font_16").first().text(); // 番剧标题
                                String details = Jsoup.parse(listdata).getElementsByClass("list_20").first().text().replace(name, ""); // 番剧详细信息
                                String link = UrlUtils.pathConvert(listdata.substring(listdata.indexOf("<a href=\"") + "<a href=\"".length(), listdata.indexOf("\" title=\"")), "www.dmd85" +
                                        ".com", "http"); // 番剧链接

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(Dmd55Activity.this);
                                View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(name); // 设置番剧名称
                                if (UIUtils.isDarkMode(Dmd55Activity.this)) {
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                }
                                x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), image); // 设置番剧图像
                                ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(details); // 番剧详细信息
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        IntentUtils.openUrl(link, Dmd55Activity.this); // 浏览器打开番剧条目
                                        return true;
                                    }
                                });
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(Dmd55Activity.this, Dmd55DetailsActivity.class).putExtra("url", link).putExtra("name", name).putExtra("image", image).putExtra("introduce", details));
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                            }

                            // 页数判断
                            String total_page = (data.substring(data.indexOf("条数据&nbsp;当前:") + "条数据&nbsp;当前:".length(), data.indexOf("页&nbsp;"))).split("/")[1];
                            TextView endPageTextView = new TextView(Dmd55Activity.this);
                            endPageTextView.setText("已经到底啦~");
                            if (UIUtils.isDarkMode(Dmd55Activity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setPadding(40, 40, 40, 40);
                            endPageTextView.setGravity(Gravity.CENTER);

                            // 判断是否是最后一页
                            if (page.equals(total_page)) {
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            } else {
                                TextView textView = new TextView(Dmd55Activity.this);
                                textView.setPadding(40, 40, 40, 0);
                                textView.setText("页数：" + page + " / " + total_page + " 页");
                                if (UIUtils.isDarkMode(Dmd55Activity.this)) {
                                    textView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                textView.setGravity(Gravity.CENTER);

                                LinearLayout linearLayout = new LinearLayout(Dmd55Activity.this);
                                linearLayout.setPadding(40, 10, 40, 60);
                                linearLayout.setGravity(Gravity.CENTER);

                                Button button = new Button(Dmd55Activity.this);
                                button.setText("下一页");
                                if (UIUtils.isDarkMode(Dmd55Activity.this)) {
                                    button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    button.setTextColor(getResources().getColor(R.color.grey_400));
                                }
                                button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(Dmd55Activity.this, Dmd55Activity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
                                        finish(); // 关闭当前页
                                    }
                                });

                                linearLayout.addView(button);

                                ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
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
