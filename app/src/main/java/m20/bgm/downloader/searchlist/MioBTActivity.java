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
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import org.jsoup.Jsoup;

import java.io.IOException;
import java.net.URLEncoder;

import m20.bgm.downloader.BrowserActivity;
import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MioBTActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String keyword = getIntent().getStringExtra("keyword");
        String page = getIntent().getStringExtra("page");

        setContentView(R.layout.activity_searchlist_miobt);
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

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url("https://www.miobt.com/search.php?keyword=" + URLEncoder.encode(keyword) + "&page=" + page).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                MioBTActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                MioBTActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        if (data.contains("<td colspan=\"8\">没有可显示资源</td>")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到资源"); // 设置加载失败提示
                        } else if (data.contains("<div class=\"content\">搜索关键字长度不能少于 3 个字符！<br />")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("搜索关键字长度不能少于 3 个字符"); // 设置加载失败提示
                        } else {
                            try {
                                // 截取范围
                                String itemData = data.substring(data.indexOf("<tbody class=\"tbody\" id=\"data_list\">"), data.indexOf("<div class=\"footer\">"));
                                // 切割条目
                                String[] item = itemData.split("<tr class=\"alt");

                                ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE);

                                for (int i = 1; i < item.length; i++) {
                                    String item_data = item[i];
                                    String[] itemList = item_data.split("<td");

                                    // 发布日期
                                    String pubDate = Jsoup.parse("<td" + itemList[1].replace("nowrap=\"nowrap\">", "nowrap=\"nowrap\"><p>").replace("</td>", "</p></td>")).getElementsByTag("p").first().text();
                                    // 类型
                                    String itemType = Jsoup.parse(itemList[2]).getElementsByTag("a").first().text();
                                    // 名称
                                    String itemName = Jsoup.parse("<td" + itemList[3]).getElementsByTag("a").first().text();
                                    // 大小
                                    String itemSize = Jsoup.parse(("<td" + itemList[4]).replace("<td>", "<td><p>").replace("</td>", "</p></td>")).getElementsByTag("p").first().text();
                                    // 上传者
                                    String itemUp = Jsoup.parse(itemList[8]).getElementsByTag("a").first().text();
                                    // 资源链接
                                    String itemLink = UrlUtils.pathConvert("/" + itemList[3].substring(itemList[3].indexOf("<a href=\"") + "<a href=\"".length(), itemList[3].indexOf("\" target=\"_blank\">")), "miobt.com", "http");

                                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    LayoutInflater layoutInflater = LayoutInflater.from(MioBTActivity.this);
                                    View result_view = layoutInflater.inflate(R.layout.acgrip_item_widget, null); // 加载搜索结果条目布局
                                    result_view.setLayoutParams(layoutParams);
                                    ((TextView) result_view.findViewById(R.id.mikan_item_name)).setText(itemName); // 设置番组名
                                    ((TextView) result_view.findViewById(R.id.mikan_item_info)).setText("类型：" + itemType + " 发布者：" + itemUp + " 发布时间：" + pubDate + " 大小：" + itemSize);
                                    if (UIUtils.isDarkMode(MioBTActivity.this)) {
                                        ((TextView) result_view.findViewById(R.id.mikan_item_name)).setTextColor(getResources().getColor(R.color.grey_400)); // 设置番组名
                                        ((TextView) result_view.findViewById(R.id.mikan_item_info)).setTextColor(getResources().getColor(R.color.grey_600)); // 设置番组名
                                        ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        ((ImageView) result_view.findViewById(R.id.copyicon)).setImageDrawable(getResources().getDrawable(R.drawable.copy_icon_light));
                                    }
                                    ((LinearLayout) result_view.findViewById(R.id.mikan_item)).setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            // 跳转到浏览器
                                            IntentUtils.openUrl(itemLink, MioBTActivity.this);
                                            return true;
                                        }
                                    });
                                    ((LinearLayout) result_view.findViewById(R.id.mikan_item)).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            // 打开资源详情页面
                                            startActivity(new Intent(MioBTActivity.this, BrowserActivity.class).putExtra("url", itemLink).putExtra("title", "资源详情"));
                                        }
                                    });

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加数据

                                }

                                ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示数据

                                // 页数判断
                                TextView endPageTextView = new TextView(MioBTActivity.this);
                                endPageTextView.setText("已经到底啦~");
                                if (UIUtils.isDarkMode(MioBTActivity.this)) {
                                    endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                endPageTextView.setPadding(40, 40, 40, 40);
                                endPageTextView.setGravity(Gravity.CENTER);

                                if (data.contains("<div class=\"pages clear\">")) {
                                    // 多个页面

                                    String itemNum = data.substring(data.indexOf("- &nbsp;共找到") + "- &nbsp;共找到".length(), data.indexOf("条匹配资源</span>&nbsp;&nbsp;"));
                                    int totalPage = (int) Math.ceil(Double.parseDouble(itemNum) / 50);

                                    if (totalPage == Integer.parseInt(page)) {
                                        // 尾页
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView); // 添加文本
                                    } else {
                                        // 不是尾页
                                        TextView textView = new TextView(MioBTActivity.this);
                                        textView.setPadding(40, 40, 40, 0);
                                        textView.setText("页数：" + page + " / " + totalPage + " 页");
                                        if (UIUtils.isDarkMode(MioBTActivity.this)) {
                                            textView.setTextColor(getResources().getColor(R.color.grey_500));
                                        }
                                        textView.setGravity(Gravity.CENTER);

                                        LinearLayout linearLayout = new LinearLayout(MioBTActivity.this);
                                        linearLayout.setPadding(40, 10, 40, 60);
                                        linearLayout.setGravity(Gravity.CENTER);

                                        Button button = new Button(MioBTActivity.this);
                                        button.setText("下一页");
                                        if (UIUtils.isDarkMode(MioBTActivity.this)) {
                                            button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                            button.setTextColor(getResources().getColor(R.color.grey_400));
                                        }
                                        button.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                startActivity(new Intent(MioBTActivity.this, MioBTActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
                                                finish(); // 关闭当前页
                                            }
                                        });

                                        linearLayout.addView(button);

                                        ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                    }

                                } else {
                                    // 只有一个页面
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView); // 添加文本
                                }
                            } catch (Exception e) {
                                ((TextView) findViewById(R.id.search_loading)).setVisibility(View.VISIBLE);
                                ((TextView) findViewById(R.id.search_loading)).setText("解析搜索源失败：" + e.toString() + "\n\n该搜索源可能需要魔法连接。");
                                Toast.makeText(MioBTActivity.this, "解析搜索源失败", Toast.LENGTH_SHORT).show();
                            }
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
