package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import com.google.android.flexbox.FlexboxLayout;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.xutils.x;

import java.io.IOException;

import m20.bgm.downloader.R;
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

public class SilisiliActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_silisili);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 获取搜索关键词

        OkHttpClient okHttpClient = new OkHttpClient();
        RequestBody requestBody = new FormBody.Builder()
                .add("show", "title")
                .add("tbname", "movie")
                .add("tempid", "1")
                .add("keyboard", keyword)
                .build();
        Request request = new Request.Builder()
                .url("http://www.silisili.in/e/search/index.php")
                .post(requestBody)
                .build();

        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                SilisiliActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载错误：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                SilisiliActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏正在加载提示
                        if (data.contains("<br><a href=\"javascript:history.go(-1)\">如果您的浏览器没有自动跳转，请点击这里</a>")) {
                            // 没有查询到结果
                            ((LinearLayout) findViewById(R.id.search_noresult)).setVisibility(View.VISIBLE); // 显示提示
                        } else {
                            // 截取搜索结果范围
                            String result_data = data.substring(data.indexOf("<div class=\"anime_list\">"), data.lastIndexOf("<div class=\"aside_rig movebox\">"));
                            String[] result_list = result_data.split("<dl>"); // 切割成列表
                            for (int i = 0; i < result_list.length; i++) {
                                if (i != 0) {
                                    String item_data = result_list[i];
                                    // 番剧名称
                                    String item_name = Jsoup.parse("<div id=\"title\">" + item_data.substring(item_data.indexOf("<h3>"), item_data.lastIndexOf("</h3>")) + "</h3></div>").getElementById("title").text();
                                    // 番剧图片
                                    String item_image = UrlUtils.pathConvert(item_data.substring(item_data.indexOf("<img src=\"") + "<img src=\"".length(), item_data.lastIndexOf("\"/></a></dt>")), "www.silisili.in", "http");
                                    // 番剧链接
                                    String item_link = UrlUtils.pathConvert(item_data.substring(item_data.indexOf("<dt><a href=\"") + "<dt><a href=\"".length(), item_data.lastIndexOf("\"><img src=\"")), "www.silisili.in", "http");
                                    // 番剧详细信息 Parse
                                    Document item_info = Jsoup.parse(data);
                                    // 番剧地区
                                    String item_area = item_info.getElementsByClass("d_label").get(0).text();
                                    // 番剧年代
                                    String item_year = item_info.getElementsByClass("d_label").get(1).text();
                                    // 番剧标签
                                    String item_tag = item_info.getElementsByClass("d_label").get(2).text();
                                    // 番剧状态
                                    String item_status;
                                    try {
                                        item_status = Jsoup.parse("<p id=\"status\">" + item_data.substring(item_data.indexOf("<b style=\"color:#F00\">"), item_data.lastIndexOf("</dd>"))).getElementById("status").text();
                                    } catch (Exception e) {
                                        item_status = "状态：未知";
                                    }
                                    String item_info_packed = item_area + "\n" + item_year + "\n" + item_tag + "\n" + item_status;

                                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    LayoutInflater layoutInflater = LayoutInflater.from(SilisiliActivity.this);
                                    View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                    result_view.setLayoutParams(layoutParams);
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(item_name); // 设置番剧名称
                                    if (UIUtils.isDarkMode(SilisiliActivity.this)) {
                                        ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                    }
                                    x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), item_image); // 设置番剧图像
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(item_info_packed); // 番剧详细信息
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            IntentUtils.openUrl(item_link, SilisiliActivity.this); // 浏览器打开番剧条目
                                            return true;
                                        }
                                    });
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(SilisiliActivity.this, SilisiliDetailsActivity.class)
                                                    .putExtra("name", item_name)
                                                    .putExtra("image", item_image)
                                                    .putExtra("info", item_info_packed)
                                                    .putExtra("url", item_link)); // 打开详细信息页面
                                        }
                                    });

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                    if (i == 1) {
                                        ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示相关推荐
                                    }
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
            ((TextView) findViewById(R.id.search_noresult_text)).setTextColor(getResources().getColor(R.color.grey_400));
        }

    }
}
