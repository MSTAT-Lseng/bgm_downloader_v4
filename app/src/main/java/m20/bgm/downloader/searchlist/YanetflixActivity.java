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
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class YanetflixActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_searchlist_yanetflix);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword");
        String page = getIntent().getStringExtra("page");

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(50, TimeUnit.SECONDS)
                .build();
        final Request request = new Request.Builder()
                .url("https://yanetflix.com/vodsearch/" + URLEncoder.encode(keyword) + "----------" + page + "---.html")
                .build();

        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                YanetflixActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                YanetflixActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 判断是否有搜索结果
                        if (data.contains("<div class=\"nofound\">没有找到与 \"")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到任何记录"); // 设置加载失败提示
                        } else {
                            String[] itemsplit = data.split("<div class=\"module-card-item module-item\">");
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE);
                            ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域

                            for (int i = 1; i < itemsplit.length; i++) {
                                String itemdata = itemsplit[i];

                                String name = Jsoup.parse(itemdata).getElementsByTag("strong").first().text();
                                String image = UrlUtils.pathConvert(itemdata.substring(itemdata.indexOf("\" data-original=\"") + "\" data-original=\"".length(), itemdata.indexOf("\" alt=\"")), "yanetflix.com", "https");
                                String link = UrlUtils.pathConvert(itemdata.substring(itemdata.indexOf("<a href=\"") + "<a href=\"".length(), itemdata.indexOf("\" class=\"module-card-item-poster\"")), "yanetflix.com", "https");

                                String introduce = "";
                                try {
                                    introduce = introduce + Jsoup.parse(itemdata).getElementsByClass("module-info-item-content").first().text();
                                } catch (Exception ignored) {
                                }
                                try {
                                    introduce = introduce + "\n" + Jsoup.parse(itemdata).getElementsByClass("module-info-item-content").get(1).text();
                                } catch (Exception ignored) {
                                }
                                String introduce_packed = introduce;

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(YanetflixActivity.this);
                                View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(name); // 设置番剧名称
                                x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), image); // 设置番剧图像
                                if (UIUtils.isDarkMode(YanetflixActivity.this)) {
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                }
                                ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(introduce_packed); // 番剧详细信息
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        IntentUtils.openUrl(link, YanetflixActivity.this); // 浏览器打开番剧条目
                                        return true;
                                    }
                                });
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(YanetflixActivity.this, YanetflixDetailsActivity.class).putExtra("url", link).putExtra("name", name).putExtra("image", image).putExtra("introduce", introduce_packed));
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                            }

                            // 页数判断
                            int itemNum = Integer.parseInt(data.substring(data.indexOf("$('.mac_total').html('") + "$('.mac_total').html('".length(), data.indexOf("');")));

                            // 页数判断
                            TextView endPageTextView = new TextView(YanetflixActivity.this);
                            endPageTextView.setText("已经到底啦~");
                            endPageTextView.setPadding(40, 40, 40, 40);
                            if (UIUtils.isDarkMode(YanetflixActivity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setGravity(Gravity.CENTER);

                            if (itemNum < 17) {
                                // 只有一页
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            } else {
                                // 多页
                                int total_page = (int) Math.ceil((double) itemNum / (double) 16);
                                if (Objects.equals(page, total_page + "")) {
                                    // 最后一页
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    // 不是最后一页
                                    TextView textView = new TextView(YanetflixActivity.this);
                                    textView.setPadding(40, 40, 40, 0);
                                    textView.setText("页数：" + page + " / " + total_page + " 页");
                                    if (UIUtils.isDarkMode(YanetflixActivity.this)) {
                                        textView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    textView.setGravity(Gravity.CENTER);

                                    LinearLayout linearLayout = new LinearLayout(YanetflixActivity.this);
                                    linearLayout.setPadding(40, 10, 40, 60);
                                    linearLayout.setGravity(Gravity.CENTER);

                                    Button button = new Button(YanetflixActivity.this);
                                    button.setText("下一页");
                                    if (UIUtils.isDarkMode(YanetflixActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(YanetflixActivity.this, YanetflixActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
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
