package m20.bgm.downloader.searchlist.halihali;

import android.app.Activity;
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

import com.google.gson.Gson;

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

public class HaliHaliActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_halihali);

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

        String keyword = getIntent().getStringExtra("keyword"); // 获取关键词传参
        Map<String, Object> keyMap = new HashMap<>();
        keyMap.put("q", keyword); // 初始化 URL 参数

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(UrlUtils.getParamUrl("http://119.29.7.157:7755/ssszz.php", keyMap))
                .build();
        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                HaliHaliActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载错误：" + e.toString());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                HaliHaliActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (data.equals("    []")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到相关条目"); // 没有搜索结果
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏加载提示
                            try {
                                Gson gson = new Gson();
                                HaliHaliJSONUtils[] buding520JSONUtils = gson.fromJson(data, HaliHaliJSONUtils[].class); // 解析 JSON

                                for (int i = 0; i < buding520JSONUtils.length; i++) {
                                    HaliHaliJSONUtils item_data = buding520JSONUtils[i];

                                    String url = UrlUtils.pathConvert(item_data.getUrl(), "halihali1.com", "http"); // 番剧网址
                                    String thumb = UrlUtils.pathConvert(item_data.getThumb(), "buding3.com", "https"); // 番剧图像
                                    String title = item_data.getTitle(); // 番剧名称
                                    String time = item_data.getTime(); // 番剧年代
                                    String staff = item_data.getStar(); // 番剧演职员
                                    String area = item_data.getArea(); // 番剧地区

                                    String item_info_packed = "地区：" + area + "  年代：" + time + "\n演员/声优：" + staff;

                                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    LayoutInflater layoutInflater = LayoutInflater.from(HaliHaliActivity.this);
                                    View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                    result_view.setLayoutParams(layoutParams);
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(title); // 设置番剧名称
                                    if (UIUtils.isDarkMode(HaliHaliActivity.this)) {
                                        ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                    }
                                    x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), thumb); // 设置番剧图像
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(item_info_packed); // 番剧详细信息
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            IntentUtils.openUrl(url, HaliHaliActivity.this); // 浏览器打开番剧条目
                                            return true;
                                        }
                                    });
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(HaliHaliActivity.this, HaliHaliDetailsActivity.class).putExtra("url", url).putExtra("name", title).putExtra("image", thumb).putExtra("info", item_info_packed)); // 打开番剧详情页面
                                        }
                                    });

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                    if (i == 0) {
                                        ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域
                                    }
                                }
                            } catch (Exception e) {
                                Toast.makeText(HaliHaliActivity.this, "解析列表失败", Toast.LENGTH_SHORT).show();
                                Log.e("halihali1_jsonparse", e.toString());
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

            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));


        }
    }
}
