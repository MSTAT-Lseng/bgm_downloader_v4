package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.github.mmin18.widget.RealtimeBlurView;
import com.google.android.flexbox.FlexboxLayout;

import org.jsoup.Jsoup;
import org.xutils.x;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MikanActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_mikan);

        String searchUrl = "https://mikanani.me/Home/Search"; // 搜索 URL

        // 状态栏相关
        UIUtils.setTranslucentStatus(this);
        RelativeLayout statusBar = findViewById(R.id.main_headerbar);
        statusBar.setPadding(getResources().getDimensionPixelSize(R.dimen.dp10), UIUtils.getStatusBarHeight() + getResources().getDimensionPixelSize(R.dimen.dp10), getResources().getDimensionPixelSize(R.dimen.dp10), getResources().getDimensionPixelSize(R.dimen.dp8));
        statusBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        }); // 屏蔽底层点击。

        ViewGroup.LayoutParams layoutParams = findViewById(R.id.main_headerbar_blur).getLayoutParams();
        layoutParams.height = UIUtils.getStatusBarHeight() + getResources().getDimensionPixelSize(R.dimen.dp55);

        if (UIUtils.isDarkMode(this)) {
            ((RealtimeBlurView) findViewById(R.id.main_headerbar_blur)).setOverlayColor(0xcc000000);
            // 浅色文字
            ((TextView) findViewById(R.id.main_headerbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
        }

        ((LinearLayout) findViewById(R.id.search_mikan_content)).setPadding(0, UIUtils.getStatusBarHeight() + getResources().getDimensionPixelSize(R.dimen.dp55) + getResources().getDimensionPixelSize(R.dimen.dp8),0,0);

        // 深色标题栏设置
        if (!UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarFontIconDark(this);
        }

        ((ImageView) findViewById(R.id.main_toolbar_back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 获取传参关键词
        Map<String, Object> keyMap = new HashMap<>();
        keyMap.put("searchstr", keyword); // 创建 URL 参数

        LinearLayout contentView = findViewById(R.id.search_mikan_content);

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(UrlUtils.getParamUrl(searchUrl, keyMap))
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                MikanActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.mikan_search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string(); // 响应的数据

                MikanActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.mikan_search_loading)).setVisibility(View.GONE); // 隐藏正在加载
                        // 判断有没有搜索结果
                        if (data.contains("找不到对应结果 &gt;_&lt; 试试别的关键词吧。</div>")) {
                            ((LinearLayout) (findViewById(R.id.mikan_noresult))).setVisibility(View.VISIBLE); // 显示没有结果提示
                        } else {
                            String searchresult_tag = "<span class=\"header2-text\">搜索结果";
                            // 相关推荐区块解析
                            try {
                                String recommend_tag = "<span class=\"header2-text\">相关推荐</span>";
                                if (data.contains(recommend_tag) && data.contains(searchresult_tag)) {
                                    String recommend_data = data.substring(data.indexOf(recommend_tag), data.lastIndexOf(searchresult_tag)); // 截取范围
                                    String[] recommend_data_list = recommend_data.split("<li>");
                                    for (int i = 0; i < recommend_data_list.length; i++) {
                                        if (i != 0) {
                                            String item = recommend_data_list[i];
                                            // 番剧名称
                                            String bgm_name = Jsoup.parse("<p id=\"name\">" + item.substring(item.indexOf("<div class=\"an-text\" title=\"") + "<div class=\"an-text\" title=\"".length(), item.lastIndexOf("\" style=\"white-space:nowrap")) + "</p>").getElementById("name").text();
                                            // 详细信息网址
                                            String bgm_url = UrlUtils.pathConvert(item.substring(item.indexOf("<a href=\"") + "<a href=\"".length(), item.lastIndexOf("\" target=\"_blank\"")), "mikanani.me", "https");
                                            // 番剧图片
                                            String bgm_image = UrlUtils.pathConvert(item.substring(item.indexOf("<span data-src=\"") + "<span data-src=\"".length(), item.lastIndexOf("\" class=\"b-lazy\"></span>")), "mikanani.me", "https");

                                            ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                            LayoutInflater layoutInflater = LayoutInflater.from(MikanActivity.this);
                                            View recommend_view = layoutInflater.inflate(R.layout.mikan_recommend_widget, null); // 加载推荐条目布局
                                            recommend_view.setLayoutParams(layoutParams);
                                            ((TextView) recommend_view.findViewById(R.id.mikan_recommend_title)).setText(bgm_name); // 设置番剧名称
                                            x.image().bind(((ImageView) recommend_view.findViewById(R.id.mikan_recommend_image)), bgm_image); // 设置番剧图像
                                            if (UIUtils.isDarkMode(MikanActivity.this)) {
                                                ((CardView) recommend_view.findViewById(R.id.maincard)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                                ((TextView) recommend_view.findViewById(R.id.mikan_recommend_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                            }
                                            ((LinearLayout) recommend_view.findViewById(R.id.mikan_recommend_widget)).setOnClickListener(new View.OnClickListener() {
                                                @Override
                                                public void onClick(View v) {
                                                    startActivity(new Intent(MikanActivity.this, MikanDetailsActivity.class).putExtra("url", bgm_url)); // 打开详细信息页
                                                }
                                            });
                                            ((LinearLayout) recommend_view.findViewById(R.id.mikan_recommend_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                                @Override
                                                public boolean onLongClick(View v) {
                                                    IntentUtils.openUrl(bgm_url, MikanActivity.this);
                                                    return true;
                                                }
                                            });

                                            ((FlexboxLayout) findViewById(R.id.mikan_recommend_content)).addView(recommend_view); // 添加 View
                                            if (i == 1) {
                                                ((LinearLayout) findViewById(R.id.mikan_recommend)).setVisibility(View.VISIBLE); // 显示相关推荐
                                            }
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                Log.e("jsoup_parse", e.toString()); // 打印 Log
                            }
                            // 搜索结果区块解析
                            try {
                                String search_result_finish_tag = "<div class=\"search-results-pagination pull-right\"";
                                if (data.contains(searchresult_tag) && data.contains(search_result_finish_tag)) {
                                    String sresult_data = data.substring(data.indexOf(searchresult_tag), data.lastIndexOf(search_result_finish_tag)); // 截取搜索结果范围
                                    String[] sresult_data_list = sresult_data.split("<tr class=\"js-search-results-row\""); // 切割成列表
                                    for (int i = 0; i < sresult_data_list.length; i++) {
                                        if (i != 0) {
                                            String item_data = sresult_data_list[i];
                                            String[] td_data = item_data.split("<td>");

                                            // 番组详细信息
                                            String item_details = UrlUtils.pathConvert(td_data[1].substring(td_data[1].indexOf("<a href=\"") + "<a href=\"".length(), td_data[1].lastIndexOf("\" target=\"_blank\" class=\"magnet-link-wrap\"")), "mikanani.me", "https");
                                            // 番组名
                                            String item_name = Jsoup.parse("<p id=\"item_name\">" + td_data[1].substring(td_data[1].indexOf("class=\"magnet-link-wrap\">") + "class=\"magnet-link-wrap\">".length(), td_data[1].lastIndexOf("</a> <a data-clipboard-text=")) + "</p>").getElementById("item_name").text();
                                            // 大小
                                            String item_size = Jsoup.parse("<p id=\"item_size\">" + td_data[2].substring(0, td_data[2].lastIndexOf("</td>")) + "</p>").getElementById("item_size").text();
                                            // 更新时间
                                            String item_date = Jsoup.parse("<p id=\"item_date\">" + td_data[3].substring(0, td_data[3].lastIndexOf("</td>")) + "</p>").getElementById("item_date").text();
                                            // 种子链接
                                            String item_link = UrlUtils.pathConvert(td_data[4].substring(td_data[4].indexOf("<a href=\"") + "<a href=\"".length(), td_data[4].lastIndexOf("\"><img src=\"")), "mikanani.me", "https");

                                            ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                            LayoutInflater layoutInflater = LayoutInflater.from(MikanActivity.this);
                                            View result_view = layoutInflater.inflate(R.layout.mikan_search_item_widget, null); // 加载搜索结果条目布局
                                            result_view.setLayoutParams(layoutParams);
                                            ((TextView) result_view.findViewById(R.id.mikan_item_name)).setText(item_name); // 设置番组名
                                            ((TextView) result_view.findViewById(R.id.mikan_item_info)).setText("大小：" + item_size + " 发布日期：" + item_date);
                                            if (UIUtils.isDarkMode(MikanActivity.this)) {
                                                ((TextView) result_view.findViewById(R.id.mikan_item_name)).setTextColor(getResources().getColor(R.color.grey_400)); // 设置番组名
                                                ((TextView) result_view.findViewById(R.id.mikan_item_info)).setTextColor(getResources().getColor(R.color.grey_600)); // 设置番组名
                                                ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                                ((ImageView) result_view.findViewById(R.id.copyicon)).setImageDrawable(getResources().getDrawable(R.drawable.copy_icon_light));
                                            }
                                            ((LinearLayout) result_view.findViewById(R.id.mikan_item)).setOnLongClickListener(new View.OnLongClickListener() {
                                                @Override
                                                public boolean onLongClick(View v) {
                                                    IntentUtils.openUrl(item_details, MikanActivity.this); // 打开番剧详情页面
                                                    return true;
                                                }
                                            });
                                            ((LinearLayout) result_view.findViewById(R.id.mikan_item)).setOnClickListener(new View.OnClickListener() {
                                                @Override
                                                public void onClick(View v) {
                                                    ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                                                    ClipData clipData = ClipData.newPlainText("mikan_torrent", item_link);
                                                    clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                                                    Toast.makeText(MikanActivity.this, "已复制种子链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
                                                }
                                            });

                                            ((LinearLayout) findViewById(R.id.mikan_search_result)).addView(result_view); // 添加 View
                                            if (i == 1) {
                                                ((LinearLayout) findViewById(R.id.mikan_search_result)).setVisibility(View.VISIBLE); // 显示搜索结果
                                            }
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                Log.e("jsoup_parse", e.toString()); // 打印 Log
                            }
                        }
                    }
                });
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((RelativeLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 背景颜色

            // 正在加载
            ((TextView) findViewById(R.id.mikan_search_loading)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.mikan_noresult_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.mikan_recommend_title)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_result_text)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.search_result_hint)).setTextColor(getResources().getColor(R.color.grey_600));

        }

    }
}
