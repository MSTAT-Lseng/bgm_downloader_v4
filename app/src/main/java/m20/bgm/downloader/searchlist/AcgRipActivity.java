package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import org.jsoup.Jsoup;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import m20.bgm.downloader.BrowserActivity;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class AcgRipActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_acgrip);


        if (UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.black));
        } else {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.white));
            UIUtils.setStatusBarFontIconDark(this);
        }

        ((ImageView) findViewById(R.id.main_toolbar_back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 获取关键词
        String page = getIntent().getStringExtra("page"); // 获取页数

        Map<String, Object> keyMap = new HashMap<>(); // 初始化 URL 参数
        keyMap.put("term", keyword);

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(UrlUtils.getParamUrl("https://acg.rip/page/" + page, keyMap))
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                AcgRipActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                AcgRipActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 截取范围
                        String item_data = data.substring(data.indexOf("<table class=\"table table-hover table-condensed post-index\">"), data.indexOf("<div class=\"footer\">"));
                        // 判断是否有搜索结果
                        if (item_data.contains("</td>")) {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏加载提示

                            // 切割搜索结果
                            String[] itemlist = item_data.split("<td class=\"date hidden-xs hidden-sm\">");
                            for (int il = 1; il < itemlist.length; il++) {
                                String il_data = itemlist[il];

                                // 条目名称
                                String il_name = Jsoup.parse(il_data).getElementsByClass("title").first().text();
                                // 条目发布者
                                String il_from = Jsoup.parse(il_data).getElementsByTag("a").first().text();
                                // 发布时间
                                String il_date = Jsoup.parse(il_data).getElementsByTag("time").first().text();
                                // 条目大小
                                String il_size = Jsoup.parse("<p id=\"size\">" + il_data.substring(il_data.indexOf("<td class=\"size\">") + "<td class=\"size\">".length(), il_data.indexOf("<td class=\"peers\">")).replaceAll("</td>", "</p>")).getElementById("size").text();
                                // 下载链接
                                String il_dlink = UrlUtils.pathConvert(il_data.substring(il_data.indexOf("<td class=\"action\"><a href=\"") + "<td class=\"action\"><a href=\"".length(), il_data.indexOf("\"><i class=\"fa fa-download\"></i>")), "acg.rip", "https");
                                // 详细链接
                                String il_link = il_dlink.replaceAll(".torrent", "");

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(AcgRipActivity.this);
                                View result_view = layoutInflater.inflate(R.layout.acgrip_item_widget, null); // 加载搜索结果条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.mikan_item_name)).setText(il_name); // 设置番组名
                                ((TextView) result_view.findViewById(R.id.mikan_item_info)).setText("发布者：" + il_from + " 发布时间：" + il_date + "前 大小：" + il_size);
                                if (UIUtils.isDarkMode(AcgRipActivity.this)) {
                                    ((TextView) result_view.findViewById(R.id.mikan_item_name)).setTextColor(getResources().getColor(R.color.grey_400)); // 设置番组名
                                    ((TextView) result_view.findViewById(R.id.mikan_item_info)).setTextColor(getResources().getColor(R.color.grey_600)); // 设置番组名
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((ImageView) result_view.findViewById(R.id.copyicon)).setImageDrawable(getResources().getDrawable(R.drawable.copy_icon_light));
                                }
                                ((LinearLayout) result_view.findViewById(R.id.mikan_item)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        // 打开资源详情页面
                                        startActivity(new Intent(AcgRipActivity.this, BrowserActivity.class).putExtra("url", il_link).putExtra("title", "资源详情"));
                                        return true;
                                    }
                                });
                                ((LinearLayout) result_view.findViewById(R.id.mikan_item)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                                        ClipData clipData = ClipData.newPlainText("acgrip_torrent", il_dlink);
                                        clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                                        Toast.makeText(AcgRipActivity.this, "已复制种子链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加数据
                            }

                            ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示数据

                            // 页数判断
                            TextView endPageTextView = new TextView(AcgRipActivity.this);
                            endPageTextView.setText("已经到底啦~");
                            if (UIUtils.isDarkMode(AcgRipActivity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setPadding(40, 40, 40, 40);
                            endPageTextView.setGravity(Gravity.CENTER);

                            if (data.contains("<ul class=\"pagination pull-right")) {
                                // 判断是否是尾页
                                if (data.contains("<li class=\"next disabled\"><span>下一页</span></li>")) {
                                    // 是尾页
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView); // 添加文本
                                } else {
                                    String page_data = data.substring(data.indexOf("<ul class=\"pagination pull-right"), data.indexOf("<li class=\"next\"><a rel=\"next\""));
                                    String total_page = Jsoup.parse(page_data).getElementsByTag("a").last().text(); // 获取总页数

                                    // 不是尾页
                                    TextView textView = new TextView(AcgRipActivity.this);
                                    textView.setPadding(40, 40, 40, 0);
                                    textView.setText("页数：" + page + " / " + total_page + " 页");
                                    if (UIUtils.isDarkMode(AcgRipActivity.this)) {
                                        textView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    textView.setGravity(Gravity.CENTER);

                                    LinearLayout linearLayout = new LinearLayout(AcgRipActivity.this);
                                    linearLayout.setPadding(40, 10, 40, 60);
                                    linearLayout.setGravity(Gravity.CENTER);

                                    Button button = new Button(AcgRipActivity.this);
                                    button.setText("下一页");
                                    if (UIUtils.isDarkMode(AcgRipActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(AcgRipActivity.this, AcgRipActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
                                            finish(); // 关闭当前页
                                        }
                                    });

                                    linearLayout.addView(button);

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                }
                            } else {
                                // 只有一页
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView); // 添加文本
                            }
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到搜索结果"); // 提示没有搜索结果
                        }
                    }
                });
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色

            ((TextView) findViewById(R.id.search_loading)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_result_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_result_hint)).setTextColor(getResources().getColor(R.color.grey_600));

            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));


        }

    }
}
