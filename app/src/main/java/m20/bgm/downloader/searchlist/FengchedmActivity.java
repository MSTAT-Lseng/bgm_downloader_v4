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
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class FengchedmActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_fengchedm);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭当前页面
            }
        });

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 获取关键词
        String page = getIntent().getStringExtra("page"); // 获取页数

        Map<String, Object> keyMap = new HashMap<>(); // 初始化 URL 参数
        keyMap.put("page", page);
        keyMap.put("searchword", keyword);
        keyMap.put("searchtype", "");

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(UrlUtils.getParamUrl("https://fengchedm.tv/search.php", keyMap))
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                FengchedmActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                FengchedmActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 搜索间隔判断
                        if (data.contains("document.write(\"搜索限制为3秒一次\");")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("搜索间隔过短，请退出后重新搜索"); // 设置加载失败提示
                        } else if (data.contains("对不起，没有找到任何记录,您可以<a target=")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到任何记录"); // 设置加载失败提示
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE);

                            // 显示提示
                            ((LinearLayout) findViewById(R.id.info_hint)).setVisibility(View.VISIBLE);
                            ((LinearLayout) findViewById(R.id.main_hr_1)).setVisibility(View.VISIBLE);

                            // 解析相关结果
                            String frame = data.substring(data.indexOf("<div class=\"myui-panel_bd col-pd clearfix\">"), data.indexOf("<ul class=\"myui-page text-center clearfix\">"));
                            String[] result = frame.split("<li class=\"active  clearfix\">");
                            for (int i = 1; i < result.length; i++) {
                                String r_item = result[i];

                                String image = UrlUtils.pathConvert(r_item.substring(r_item.indexOf("\" data-original=\"") + "\" data-original=\"".length(), r_item.indexOf("<span class=\"play hidden-xs\"></span>")).replaceAll("\">", "").replaceAll(" ", "").replaceAll("\n", "").replaceAll("\t", ""), "fengchedm.tv", "https");
                                String title = Jsoup.parse(r_item).getElementsByClass("title").first().text();
                                String detail_source = Jsoup.parse(r_item.replaceAll("</p>", "</p>bgmdownbr")).getElementsByClass("detail").first().text()
                                        .replaceFirst(title, "")
                                        .replaceAll("bgmdownbr", "\n")
                                        .replaceAll("详情 >", "")
                                        .replaceAll("立即播放", "")
                                        .replaceAll("查看详情", "");

                                String detail = dld2Line(detail_source);

                                String url = UrlUtils.pathConvert(r_item.substring(r_item.indexOf("<a class=\"btn btn-sm btn-default hidden-xs\" href=\"") + "<a class=\"btn btn-sm btn-default hidden-xs\" href=\"".length(), r_item.indexOf("\">查看详情 <i class=\"fa fa-angle-right\"></i></a>")), "fengchedm.tv", "https");

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(FengchedmActivity.this);
                                View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(title); // 设置番剧名称
                                if (UIUtils.isDarkMode(FengchedmActivity.this)) {
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                }
                                x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), image); // 设置番剧图像
                                ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(detail.toString()); // 番剧详细信息
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        IntentUtils.openUrl(url, FengchedmActivity.this); // 浏览器打开番剧条目
                                        return true;
                                    }
                                });

                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(FengchedmActivity.this, FengchedmDetailsActivity.class).putExtra("name", title).putExtra("image", image).putExtra("info", detail).putExtra("url", url));
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                            }

                            // 判断页数
                            String page_frame = data.substring(data.indexOf("<ul class=\"myui-page text-center clearfix\">") + "<ul class=\"myui-page text-center clearfix\">".length(), data.indexOf("<div class=\"col-lg-wide-3 col-xs-1 myui-sidebar hidden-sm hidden-xs\">"));
                            String page_str = Jsoup.parse(page_frame).getElementsByClass("visible-xs").first().text();
                            String total_page = page_str.substring(page_str.indexOf("/") + "/".length());

                            if (total_page.equals(page)) {
                                TextView endPageTextView = new TextView(FengchedmActivity.this);
                                endPageTextView.setText("已经到底啦~");
                                if (UIUtils.isDarkMode(FengchedmActivity.this)) {
                                    endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                endPageTextView.setPadding(40, 40, 40, 40);
                                endPageTextView.setGravity(Gravity.CENTER);
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            } else {
                                TextView textView = new TextView(FengchedmActivity.this);
                                textView.setPadding(40, 40, 40, 0);
                                textView.setText("页数：" + page + " / " + total_page + " 页");
                                if (UIUtils.isDarkMode(FengchedmActivity.this)) {
                                    textView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                textView.setGravity(Gravity.CENTER);

                                LinearLayout linearLayout = new LinearLayout(FengchedmActivity.this);
                                linearLayout.setPadding(40, 10, 40, 60);
                                linearLayout.setGravity(Gravity.CENTER);

                                Button button = new Button(FengchedmActivity.this);
                                button.setText("下一页");
                                if (UIUtils.isDarkMode(FengchedmActivity.this)) {
                                    button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    button.setTextColor(getResources().getColor(R.color.grey_400));
                                }
                                button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(FengchedmActivity.this, FengchedmActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
                                        finish(); // 关闭当前页
                                    }
                                });

                                linearLayout.addView(button);

                                ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                            }

                            ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE);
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

            ((ImageView) findViewById(R.id.info_hint_image)).setImageDrawable(getResources().getDrawable(R.drawable.error_outline_light));
            ((TextView) findViewById(R.id.info_hint_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((LinearLayout) findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));

        }

    }

    /**
     * 返回删除最后三行的文字
     */
    public static String dld2Line(String srcText) {
        int d1 = 0;
        int d2 = 0;
        int d3 = 0;

        while ((d3 = srcText.indexOf("\n", d3)) != -1) {
            d1 = d2;
            d2 = d3;
            d3 = d3 + "\n".length();
        }

        String res = srcText.substring(0, d1);

        return res;
    }
}
