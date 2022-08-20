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

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MandaoTVActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchlist_mandaotv);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword"); // 获取关键词
        String page = getIntent().getStringExtra("page"); // 获取页数
        String t_page = getIntent().getStringExtra("tpage"); // 获取传参的总页数

        Map<String, Object> keyMap = new HashMap<>(); // 初始化 URL 参数
        keyMap.put("page", page);
        keyMap.put("searchword", keyword);
        keyMap.put("searchtype", "");

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(UrlUtils.getParamUrl("https://www.mandao.tv/search.php", keyMap))
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                MandaoTVActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                MandaoTVActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 判断搜索间隔
                        if (data.equals("")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("请求数据为空，该搜索源不建议使用魔法上网。");
                        } else {
                            if (data.contains("document.write(\"搜索限制为3秒一次\");")) {
                                ((TextView) findViewById(R.id.search_loading)).setText("搜索间隔过短，请重新提交搜索请求");
                            } else if (data.contains("document.write(\"关键字不能为空！\");")) {
                                // 关键词错误
                                ((TextView) findViewById(R.id.search_loading)).setText("关键字错误，请换个关键词重试");
                            } else if (data.startsWith("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">")) {
                                // 特殊字符
                                ((TextView) findViewById(R.id.search_loading)).setText("关键词中含有特殊字符，请避免关键词中含有英文符号。");
                            } else if (data.contains("对不起，没有找到任何记录,<a target='_blank' href='gbook.php")) {
                                // 没有搜索结果
                                ((TextView) findViewById(R.id.search_loading)).setText("没有找到搜索结果");
                            } else {
                                // 隐藏加载提示
                                ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE);

                                // 截取条目
                                String resdata = data.substring(data.indexOf("<div class=\"index-tj mb clearfix\">"), data.indexOf("<div class=\"page mb clearfix\">"));
                                String[] resitem = resdata.split("<li class=\"mb");
                                for (int i = 1; i < resitem.length; i++) {
                                    String idata = resitem[i];
                                    // 番剧图像
                                    String image = UrlUtils.pathConvert(idata.substring(idata.indexOf("data-original=\"") + "data-original=\"".length(), idata.indexOf("\" src=\"")).replaceAll("\"", ""), "www.mandao.tv", "https");
                                    // 番剧名称
                                    String name = Jsoup.parse(idata).getElementsByClass("name").first().text();
                                    // 番剧集数
                                    String epnum = Jsoup.parse(idata).getElementsByClass("bz").first().text();
                                    // 番剧链接
                                    String link = UrlUtils.pathConvert(idata.substring(idata.indexOf("<a class=\"li-hv\" href=\"") + "<a class=\"li-hv\" href=\"".length(), idata.indexOf("\" title=\"")), "www.mandao.tv", "https");

                                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    LayoutInflater layoutInflater = LayoutInflater.from(MandaoTVActivity.this);
                                    View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                    result_view.setLayoutParams(layoutParams);
                                    if (UIUtils.isDarkMode(MandaoTVActivity.this)) {
                                        ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                    }
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(name); // 设置番剧名称
                                    x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), image); // 设置番剧图像
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(epnum); // 番剧详细信息
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            IntentUtils.openUrl(link, MandaoTVActivity.this); // 浏览器打开番剧条目
                                            return true;
                                        }
                                    });
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(MandaoTVActivity.this, MandaoTVDetailsActivity.class).putExtra("url", link).putExtra("name", name).putExtra("image", image));
                                        }
                                    });

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                }
                                ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE);

                                // 页数判断
                                TextView endPageTextView = new TextView(MandaoTVActivity.this);
                                endPageTextView.setText("已经到底啦~");
                                if (UIUtils.isDarkMode(MandaoTVActivity.this)) {
                                    endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                endPageTextView.setPadding(40, 40, 40, 40);
                                endPageTextView.setGravity(Gravity.CENTER);

                                String page_frame = data.substring(data.indexOf("<div class=\"page mb clearfix\">"), data.indexOf("<div class=\"footer clearfix\">"));
                                if (!page_frame.contains("2") && t_page.equals("0")) {
                                    // 只有一页
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    // 总页数
                                    String total_page = "";
                                    if (t_page.equals("0")) {
                                        total_page = Jsoup.parse("<a id=\"page\">" + page_frame.substring(page_frame.indexOf("..") + "..".length())).getElementById("page").text();
                                    } else {
                                        total_page = t_page;
                                    }

                                    // 判断是否是最后一页
                                    if (page.equals(total_page)) {
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                    } else {
                                        TextView textView = new TextView(MandaoTVActivity.this);
                                        textView.setPadding(40, 40, 40, 0);
                                        if (UIUtils.isDarkMode(MandaoTVActivity.this)) {
                                            textView.setTextColor(getResources().getColor(R.color.grey_500));
                                        }
                                        textView.setText("页数：" + page + " / " + total_page + " 页");
                                        textView.setGravity(Gravity.CENTER);

                                        LinearLayout linearLayout = new LinearLayout(MandaoTVActivity.this);
                                        linearLayout.setPadding(40, 10, 40, 60);
                                        linearLayout.setGravity(Gravity.CENTER);

                                        Button button = new Button(MandaoTVActivity.this);
                                        button.setText("下一页");
                                        if (UIUtils.isDarkMode(MandaoTVActivity.this)) {
                                            button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                            button.setTextColor(getResources().getColor(R.color.grey_400));
                                        }
                                        String finalTotal_page = total_page;
                                        button.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                startActivity(new Intent(MandaoTVActivity.this, MandaoTVActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + "").putExtra("tpage", finalTotal_page));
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
