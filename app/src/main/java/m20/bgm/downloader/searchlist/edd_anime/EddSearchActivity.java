package m20.bgm.downloader.searchlist.edd_anime;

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

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.xutils.x;

import java.io.IOException;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.DetailsBrowseActivity;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class EddSearchActivity  extends Activity {

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String keyword = getIntent().getStringExtra("keyword");
        int page = getIntent().getIntExtra("page", 1);

        setContentView(R.layout.activity_searchlist_eddanime);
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

        // create get request.
        OkHttpClient client = new OkHttpClient();

        // 构建URL
        HttpUrl.Builder urlBuilder = HttpUrl.parse("http://edddh3.com/index.php").newBuilder();
        urlBuilder.addQueryParameter("s", "home-search-index-wd-" + keyword + "-sid-1-p-" + page);
        String url = urlBuilder.build().toString();

        // 构建请求
        Request request = new Request.Builder()
                .url(url)
                .header("X-Requested-With", "XMLHttpRequest")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                EddSearchActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                EddSearchActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        // 检查是否有搜索结果
                        String resultItemNum = data.substring(data.indexOf("<div class=\\\"more pull-right\\\" id=\\\"count\\\">共找到<span class=\\\"text-color\\\">“") + "<div class=\\\"more pull-right\\\" id=\\\"count\\\">共找到<span class=\\\"text-color\\\">“".length());
                        resultItemNum = resultItemNum.substring(0, resultItemNum.indexOf("”"));

                        if (resultItemNum.equals("0")) {
                            // 没有搜索结果
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到匹配的搜索结果");
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏加载提示

                            String[] list = data.split("details-info-min col-md-12 col-sm-12 col-xs-12 clearfix news-box-txt p-0");

                            for (int i = 1; i < list.length; i++) {
                                String list_data = list[i];

                                String name = list_data.substring(list_data.indexOf("title=\\\"") + "title=\\\"".length(), list_data.indexOf("\\\" data-original=\\\""));
                                String image = list_data.substring(list_data.indexOf("\\\" data-original=\\\"") + "\\\" data-original=\\\"".length(), list_data.indexOf("\\\" style=\\\"padding-top:150%;\\\""));
                                image = image.replace("\\/", "/");
                                String link = list_data.substring(list_data.indexOf("class=\\\"video-pic loading\\\" href=\\\"") + "class=\\\"video-pic loading\\\" href=\\\"".length(), list_data.indexOf("\\\" title=\\\""));
                                link = link.replace("\\/", "/");
                                link = UrlUtils.pathConvert(link, "edddh3.com", "http");

                                StringBuilder details = new StringBuilder();

                                String detailsContainer = list_data.substring(list_data.indexOf("<li class=\\\"col-md-12 col-sm-12 col-xs-12 hidden-xs\\\">") + "<li class=\\\"col-md-12 col-sm-12 col-xs-12 hidden-xs\\\">".length(), list_data.indexOf("<\\/li><\\/ul><\\/div><\\/div><\\/div>"));
                                detailsContainer = detailsContainer.replace("\\/", "/").replace("\\\"", "\"");
                                Document doc = Jsoup.parse(detailsContainer);
                                Elements elements = doc.select("span, a");

                                for (Element element : elements) {
                                    if (element.text().contains("状态：")) {
                                        String status = detailsContainer.substring(detailsContainer.indexOf("<span>状态：<\\/span>") + "<span>状态：<\\/span>".length());
                                        status = status.substring(0, status.indexOf("<"));
                                        details.append(element.text()).append(" ").append(status);
                                    } else if (element.text().contains("类型：") || element.text().contains("主演：")
                                    || element.text().contains("导演：")
                                    || element.text().contains("国家/地区：")
                                    || element.text().contains("语言/字幕：")
                                    || element.text().contains("更新时间：")
                                    || element.text().contains("详细介绍：")) {
                                        details.append("\n").append(element.text());
                                    } else {
                                        details.append(element.text()).append(" ");
                                    }
                                }

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(EddSearchActivity.this);
                                View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(name); // 设置番剧名称
                                if (UIUtils.isDarkMode(EddSearchActivity.this)) {
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                }
                                x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), image); // 设置番剧图像
                                ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(details); // 番剧详细信息
                                String finalLink = link;
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        IntentUtils.openUrl(finalLink, EddSearchActivity.this); // 浏览器打开番剧条目
                                        return true;
                                    }
                                });
                                String finalImage = image;
                                ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(EddSearchActivity.this, DetailsBrowseActivity.class)
                                                .putExtra("info_link", finalLink)
                                                .putExtra("item_name", name)
                                                .putExtra("item_image", finalImage)
                                                .putExtra("item_introduce", (CharSequence) details)
                                                .putExtra("path", "eddanime")
                                                .putExtra("domain", "edddh3.com")
                                                .putExtra("protocol", "http"));
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View

                            }

                            // 计算页数
                            int pages = (int) Math.ceil(Integer.parseInt(resultItemNum) / 10.0);
                            TextView endPageTextView = new TextView(EddSearchActivity.this);
                            endPageTextView.setText("已经到底啦~");
                            endPageTextView.setPadding(40, 40, 40, 40);
                            if (UIUtils.isDarkMode(EddSearchActivity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setGravity(Gravity.CENTER);
                            if (pages == page) {
                                // 最后一页
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            } else {
                                // 不是最后一页
                                TextView textView = new TextView(EddSearchActivity.this);
                                textView.setPadding(40, 40, 40, 0);
                                textView.setText("页数：" + page + " / " + pages + " 页");
                                if (UIUtils.isDarkMode(EddSearchActivity.this)) {
                                    textView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                textView.setGravity(Gravity.CENTER);

                                LinearLayout linearLayout = new LinearLayout(EddSearchActivity.this);
                                linearLayout.setPadding(40, 10, 40, 60);
                                linearLayout.setGravity(Gravity.CENTER);

                                Button button = new Button(EddSearchActivity.this);
                                button.setText("下一页");
                                if (UIUtils.isDarkMode(EddSearchActivity.this)) {
                                    button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    button.setTextColor(getResources().getColor(R.color.grey_400));
                                }
                                button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startActivity(new Intent(EddSearchActivity.this, EddSearchActivity.class).putExtra("keyword", keyword).putExtra("page", page + 1));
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

        // dark mode.
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // background color

            ((TextView) findViewById(R.id.search_loading)).setTextColor(getResources().getColor(R.color.grey_400));

            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));

        }

    }

}
