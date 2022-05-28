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
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.utils.ImomoeCookieStorageUtils;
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

public class ImomoeActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_imomoe);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 关键词
        String page = getIntent().getStringExtra("page"); // 页数

        try {
            String keyword_urlencode = URLEncoder.encode(keyword, "GB2312"); // URL 编码的关键词
            Map<String, Object> keyMap = new HashMap<>();
            keyMap.put("page", page);
            keyMap.put("searchword", keyword_urlencode); // 初始化 URL 参数

            String urlPacked = UrlUtils.getParamUrl("http://www.dmh8.com/search.asp", keyMap).replace("%25", "%");

            // 请求数据
            OkHttpClient okHttpClient = new OkHttpClient();
            final Request request = new Request.Builder()
                    .url(urlPacked)
                    .header("Cookie", ImomoeCookieStorageUtils.getCookieStorage(ImomoeActivity.this))
                    .build();
            Call call = okHttpClient.newCall(request);
            call.enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    ImomoeActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                        }
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String data = response.body().string(); // 响应的数据
                    ImomoeActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            // 判断是否有验证
                            if (data.contains("<title>系统安全验证</title>")) {
                                ((TextView) findViewById(R.id.search_loading)).setText("需要进行验证，验证成功后退出该页面重新执行搜索即可查看结果。");
                                startActivity(new Intent(ImomoeActivity.this, ImomoeCheckActivity.class).putExtra("url", urlPacked));
                            } else if (data.contains("没有找到您想要的结果哦！您可以 <a class=\"text-color\" href=\"/gbook.html\">“留言反馈”</a> 给我们")) {
                                // 没有任何记录
                                ((TextView) findViewById(R.id.search_loading)).setText("没有找到任何记录");
                            } else if (data.contains("<h4>请不要频繁操作，搜索时间间隔为")) {
                                // 频繁搜索提示
                                ((TextView) findViewById(R.id.search_loading)).setText("频繁操作，请等待5秒后重新进行搜素");
                            } else {
                                // 隐藏正在加载提示
                                ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏正在加载

                                try {
                                    String imomoe_list_data = data.substring(data.indexOf("<div class=\"myui-panel_bd col-pd clearfix\">"), data.lastIndexOf("<!-- 翻页 -->")); // 截取条目框架
                                    String[] imomoe_list = imomoe_list_data.split("<li class=\"clearfix\">");

                                    for (int i = 1; i < imomoe_list.length; i++) {
                                        String bgm_data = imomoe_list[i];
                                        // 番剧名称
                                        String bgm_name = Jsoup.parse("<p id=\"title\">" + bgm_data.substring(bgm_data.indexOf("<h4 class=\"title\">") + "<h4 class=\"title\">".length(), bgm_data.lastIndexOf("</h4>")) + "</p>").getElementById("title").text();
                                        // 番剧图像
                                        String image_str = bgm_data.substring(bgm_data.indexOf("data-original=\"") + "data-original=\"".length(), bgm_data.lastIndexOf("<span class=\"play hidden-xs\"></span>"));
                                        String bgm_image = UrlUtils.pathConvert(image_str.substring(0, image_str.indexOf("\">")), "www.dmh8.com", "http");

                                        String bgm_info = bgm_data.substring(bgm_data.indexOf("<div class=\"detail\">"), bgm_data.indexOf("<p class=\"margin-0\">")).replace("</p>", "</p>[bgmintbr]");
                                        // 详细信息
                                        String bgmInfo = Jsoup.parse(bgm_info).getElementsByClass("detail").first().text();


                                        // 番剧链接
                                        String bgm_link = UrlUtils.pathConvert(bgm_data.substring(bgm_data.indexOf("\"btn btn-sm btn-default hidden-xs\" href=\"") + "\"btn btn-sm btn-default hidden-xs\" href=\"".length(), bgm_data.lastIndexOf("\">查看详情 <i ")), "www.dmh8.com", "http");

                                        String item_info_packed = bgmInfo.replaceFirst(bgm_name, "").replace("[bgmintbr]", "\n").replace("地区：", " 地区：").replace("年份：", " 年份：").replace("详情 >", ""); // 封装详细信息

                                        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                        LayoutInflater layoutInflater = LayoutInflater.from(ImomoeActivity.this);
                                        View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                        result_view.setLayoutParams(layoutParams);
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(bgm_name); // 设置番剧名称
                                        x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), bgm_image); // 设置番剧图像
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(item_info_packed); // 番剧详细信息
                                        if (UIUtils.isDarkMode(ImomoeActivity.this)) {
                                            ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                            ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                            ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                        }
                                        ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                            @Override
                                            public boolean onLongClick(View v) {
                                                IntentUtils.openUrl(bgm_link, ImomoeActivity.this); // 浏览器打开番剧条目
                                                return true;
                                            }
                                        });
                                        ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                startActivity(new Intent(ImomoeActivity.this, ImomoeDetailsActivity.class).putExtra("url", bgm_link).putExtra("name", bgm_name).putExtra("image", bgm_image).putExtra("info", item_info_packed.substring(0, item_info_packed.indexOf("简介")))); // 打开番剧详情页面
                                            }
                                        });

                                        ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                        if (i == 1) {
                                            ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域
                                        }
                                    }

                                    TextView endPageTextView = new TextView(ImomoeActivity.this);
                                    endPageTextView.setText("已经到底啦~");
                                    if (UIUtils.isDarkMode(ImomoeActivity.this)) {
                                        endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    endPageTextView.setPadding(40, 40, 40, 40);
                                    endPageTextView.setGravity(Gravity.CENTER);

                                    // 判断页数
                                    if (!data.contains("\">首页</a></li>")) {
                                        // 只有一页
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                    } else {
                                        String page_data0 = data.substring(data.indexOf("<li class=\"visible-xs\"><a class=\"btn btn-warm\">") + "<li class=\"visible-xs\"><a class=\"btn btn-warm\">".length(), data.lastIndexOf("\">下一页</a></li>"));
                                        String page_data = page_data0.substring(0, page_data0.indexOf("</a></li>"));
                                        String[] page = page_data.split("/");
                                        String page_current = page[0]; // 当前页次
                                        String page_total = page[1]; // 总页次

                                        // 判断是否是最后一页
                                        if (page_current.equals(page_total)) {
                                            ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                        } else {
                                            TextView textView = new TextView(ImomoeActivity.this);
                                            textView.setPadding(40, 40, 40, 0);
                                            textView.setText("页数：" + page_current + " / " + page_total + " 页");
                                            if (UIUtils.isDarkMode(ImomoeActivity.this)) {
                                                textView.setTextColor(getResources().getColor(R.color.grey_500));
                                            }
                                            textView.setGravity(Gravity.CENTER);

                                            LinearLayout linearLayout = new LinearLayout(ImomoeActivity.this);
                                            linearLayout.setPadding(40, 10, 40, 60);
                                            linearLayout.setGravity(Gravity.CENTER);

                                            Button button = new Button(ImomoeActivity.this);
                                            button.setText("下一页");
                                            if (UIUtils.isDarkMode(ImomoeActivity.this)) {
                                                button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                                button.setTextColor(getResources().getColor(R.color.grey_400));
                                            }
                                            button.setOnClickListener(new View.OnClickListener() {
                                                @Override
                                                public void onClick(View v) {
                                                    startActivity(new Intent(ImomoeActivity.this, ImomoeActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page_current) + 1) + ""));
                                                    finish(); // 关闭当前页
                                                }
                                            });

                                            linearLayout.addView(button);

                                            ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                            ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                        }
                                    }
                                } catch (Exception e) {
                                    Log.e("imomoe_list_parse", e.toString());
                                }
                            }
                        }
                    });
                }
            });

        } catch (Exception e) {
            Log.e("gb2312_error", e.toString());
        }

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏
            ((TextView) findViewById(R.id.search_loading)).setTextColor(getResources().getColor(R.color.grey_400));
        }
    }
}
