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

public class GimyJuMiActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_searchlist_gimyjumi);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword");
        String page = getIntent().getStringExtra("page");

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url("https://gimytv.tv/search/" + URLEncoder.encode(keyword) + "----------" + URLEncoder.encode(page) + "---.html")
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                GimyJuMiActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                GimyJuMiActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 判断是否未查询到搜索结果
                        if (data.contains("<h4>没有找到您想要的结果哦！您可以 <a class=\"text-color\" href=\"/gbook.html\">“留言反馈”</a> 给我们</h4>")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("未查询到搜索结果"); // 设置未查询到搜索结果提示
                        } else if (data.contains("<h3>你似乎來到了沒有視頻存在的荒原<b id=\"wait\">")) {
                            // 提交速度过快检查
                            ((TextView) findViewById(R.id.search_loading)).setText("搜索出现错误，可能是提交速度过快，可尝试等一会再试。"); // 设置提交速度过快提示
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏加载提示
                            ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域

                            // 解析条目数据
                            try {
                                String item_data = data.substring(data.indexOf("<div class=\"myui-panel_bd col-pd clearfix\">"), data.indexOf("<div class=\"col-pd text-center\">"));
                                String[] item = item_data.split("<li class=\"clearfix\">");
                                for (int i = 1; i < item.length; i++) {
                                    String il_data = item[i];

                                    // 番剧标题
                                    String il_name = Jsoup.parse(il_data).getElementsByClass("title").first().text();
                                    // 番剧链接
                                    String il_link = UrlUtils.pathConvert(il_data.substring(il_data.indexOf("<a class=\"btn btn-sm btn-default hidden-xs\" href=\"") + "<a class=\"btn btn-sm btn-default hidden-xs\" href=\"".length(), il_data.indexOf("\">查看詳情 <i class=\"fa fa-angle-right\"></i></a>")), "gimytv.tv", "https");
                                    // 番剧图像
                                    String il_image = UrlUtils.pathConvert(il_data.substring(il_data.indexOf("\" data-original=\"") + "\" data-original=\"".length(), il_data.indexOf("<span class=\"play hidden-xs\"></span>")).replace("\">", "").replace("\n", "").replace(" ", "").replace("\t", ""), "gimytv.tv", "https");
                                    // 番剧介绍
                                    String introduce_data = il_data.substring(il_data.indexOf("<div class=\"detail\">"));
                                    String[] introduce_container = introduce_data.split("<p>");
                                    String il_introduce = "";
                                    for (int id = 1; id < introduce_container.length; id++) {
                                        String id_con = "<p id=\"id_con\">" + introduce_container[id];
                                        // 判断是否是剧情字段
                                        if (!id_con.contains("<p class=\"margin-0\">") && !id_con.contains("<p class=\"hidden-xs\">")) {
                                            il_introduce = il_introduce + (Jsoup.parse(id_con).getElementById("id_con").text() + "\n").replaceAll(" ", "");
                                        }
                                    }

                                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    LayoutInflater layoutInflater = LayoutInflater.from(GimyJuMiActivity.this);
                                    View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                    result_view.setLayoutParams(layoutParams);
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(il_name); // 设置番剧名称
                                    x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), il_image); // 设置番剧图像
                                    if (UIUtils.isDarkMode(GimyJuMiActivity.this)) {
                                        ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                    }
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(il_introduce.toString()); // 番剧详细信息
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            IntentUtils.openUrl(il_link, GimyJuMiActivity.this); // 浏览器打开番剧条目
                                            return true;
                                        }
                                    });
                                    String finalIl_introduce = il_introduce;
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(GimyJuMiActivity.this, GimyJuMiDetailsActivity.class).putExtra("url", il_link).putExtra("name", il_name).putExtra("image", il_image).putExtra("introduce", finalIl_introduce));
                                        }
                                    });

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                }

                                // 页数判断
                                TextView endPageTextView = new TextView(GimyJuMiActivity.this);
                                endPageTextView.setText("已经到底啦~");
                                endPageTextView.setPadding(40, 40, 40, 40);
                                if (UIUtils.isDarkMode(GimyJuMiActivity.this)) {
                                    endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                endPageTextView.setGravity(Gravity.CENTER);
                                if (!data.contains("<ul class=\"myui-page text-center clearfix\">")) {
                                    // 只有一页
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    // 总页数
                                    String total_page = "1";

                                    String[] total_data = data.split("<li><a class=\"btn btn-default\" href=\"");
                                    for (int itot = 1; itot < total_data.length; itot++) {
                                        if ((itot + 1) == total_data.length) {
                                            String itot_current = total_data[itot];
                                            total_page = itot_current.substring(itot_current.indexOf("----------") + "----------".length(), itot_current.indexOf("---.html\">"));
                                        }
                                    }


                                    // 判断是否是最后一页
                                    if (page.equals(total_page)) {
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                    } else {
                                        TextView textView = new TextView(GimyJuMiActivity.this);
                                        textView.setPadding(40, 40, 40, 0);
                                        textView.setText("页数：" + page + " / " + total_page + " 页");
                                        if (UIUtils.isDarkMode(GimyJuMiActivity.this)) {
                                            textView.setTextColor(getResources().getColor(R.color.grey_500));
                                        }
                                        textView.setGravity(Gravity.CENTER);

                                        LinearLayout linearLayout = new LinearLayout(GimyJuMiActivity.this);
                                        linearLayout.setPadding(40, 10, 40, 60);
                                        linearLayout.setGravity(Gravity.CENTER);

                                        Button button = new Button(GimyJuMiActivity.this);
                                        button.setText("下一页");
                                        if (UIUtils.isDarkMode(GimyJuMiActivity.this)) {
                                            button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                            button.setTextColor(getResources().getColor(R.color.grey_400));
                                        }
                                        button.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                startActivity(new Intent(GimyJuMiActivity.this, GimyJuMiActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
                                                finish(); // 关闭当前页
                                            }
                                        });

                                        linearLayout.addView(button);

                                        ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                    }
                                }
                            } catch (Exception e) {
                                Toast.makeText(GimyJuMiActivity.this, "解析该搜索源时出现问题。该搜索源不建议使用魔法上网，建议关闭魔法上网后再试！", Toast.LENGTH_SHORT).show();
                                ((TextView) findViewById(R.id.search_loading)).setVisibility(View.VISIBLE); // 隐藏加载提示
                                ((TextView) findViewById(R.id.search_loading)).setText("解析该搜索源时出现问题。"); // 隐藏加载提示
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
