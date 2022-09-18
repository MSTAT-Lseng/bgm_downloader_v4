package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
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

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import m20.bgm.downloader.utils.WaitingWatchUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class EnliEnliActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_searchlist_enlienli);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String keyword = getIntent().getStringExtra("keyword");
        String page = getIntent().getStringExtra("page");

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url("https://enlienli.com/vodsearch/" + URLEncoder.encode(keyword) + "----------" + page + "---.html")
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                EnliEnliActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();
                EnliEnliActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 判断频繁搜索
                        if (data.contains("<img src=\"/mxtheme/images/nofound.svg\">")) {
                            // 没有找到搜索结果
                            ((TextView) findViewById(R.id.search_loading)).setText("没有找到匹配数据");
                        } else {
                            try {
                                String item_container = data.substring(data.indexOf("<div class=\"module-items module-card-items\">"), data.indexOf("<div class=\"fixedGroup\">"));
                                String item[] = item_container.split("<div class=\"module-card-item module-item\">");
                                ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE);
                                ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE);
                                for (int i = 1; i < item.length; i++) {
                                    String item_data = item[i];
                                    String name = Jsoup.parse("<h3>" + item_data.substring(item_data.indexOf("<strong>") + "<strong>".length(), item_data.indexOf("</strong></a>")) + "<h3>").getElementsByTag("h3").first().text();
                                    String image = UrlUtils.pathConvert(item_data.substring(item_data.indexOf("<img class=\"lazy lazyload\" data-original=\"") + "<img class=\"lazy lazyload\" data-original=\"".length(), item_data.indexOf("\" alt=\"")), "enlienli.com", "https");

                                    String details = "";
                                    try {
                                        String[] details_container = item_data.split("<div class=\"module-info-item-content\">");
                                        for (int denum = 1; denum < details_container.length; denum++) {
                                            String de_item = details_container[denum];
                                            String details_item = Jsoup.parse("<p id=\"details\">" + de_item.substring(0, de_item.indexOf("</div>")) + "</p>").getElementById("details").text();
                                            details = details + details_item + "\n";
                                        }
                                    } catch (Exception e) {
                                        Log.e("enlienli_details_error", e.toString());
                                    }

                                    String link = UrlUtils.pathConvert(item_data.substring(item_data.indexOf("<a href=\"") + "<a href=\"".length(), item_data.indexOf("\" class=\"module-card-item-poster\">")), "enlienli.com", "https");
                                    String detailLink = link;

                                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    LayoutInflater layoutInflater = LayoutInflater.from(EnliEnliActivity.this);
                                    View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                    result_view.setLayoutParams(layoutParams);
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(name); // 设置番剧名称
                                    x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), image); // 设置番剧图像
                                    if (UIUtils.isDarkMode(EnliEnliActivity.this)) {
                                        ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                    }
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(details); // 番剧详细信息
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            // 稍后再看功能适配
                                            final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看"};
                                            AlertDialog.Builder items = new AlertDialog.Builder(EnliEnliActivity.this);
                                            items.setTitle("选择操作");
                                            items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int which) {
                                                    if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                        IntentUtils.openUrl(detailLink, EnliEnliActivity.this); // 浏览器打开番剧条目
                                                    } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                        //添加到稍后再看
                                                        double id_random = Math.random();
                                                        String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "EnliEnli", name, detailLink);
                                                        new WaitingWatchUtils().insertKeyword(pkgdata, EnliEnliActivity.this);
                                                        Toast.makeText(EnliEnliActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
                                                    }
                                                }
                                            });
                                            items.create().show();

                                            return true;
                                        }
                                    });
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(EnliEnliActivity.this, EnliEnliDetailsActivity.class).putExtra("url", detailLink));
                                        }
                                    });

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                }

                                TextView endPageTextView = new TextView(EnliEnliActivity.this);
                                endPageTextView.setText("已经到底啦~");
                                if (UIUtils.isDarkMode(EnliEnliActivity.this)) {
                                    endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                endPageTextView.setPadding(40, 40, 40, 40);
                                endPageTextView.setGravity(Gravity.CENTER);

                                // 分页判断
                                if (!data.contains("class=\"page-link page-next\" title=\"尾页\">尾页</a>")) {
                                    // 只有一页
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    String result_container = data.substring(data.indexOf("$('.mac_total').html('") + "$('.mac_total').html('".length());
                                    String result_number = result_container.substring(0, result_container.indexOf("');"));
                                    int resnumber = Integer.parseInt(result_number);
                                    int total_page = (int) Math.ceil((double) resnumber / 16);

                                    if (total_page == Integer.parseInt(page)) {
                                        // 最后一页
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                    } else {
                                        TextView textView = new TextView(EnliEnliActivity.this);
                                        textView.setPadding(40, 40, 40, 0);
                                        textView.setText("页数：" + page + " / " + total_page + " 页");
                                        if (UIUtils.isDarkMode(EnliEnliActivity.this)) {
                                            textView.setTextColor(getResources().getColor(R.color.grey_500));
                                        }
                                        textView.setGravity(Gravity.CENTER);

                                        LinearLayout linearLayout = new LinearLayout(EnliEnliActivity.this);
                                        linearLayout.setPadding(40, 10, 40, 60);
                                        linearLayout.setGravity(Gravity.CENTER);

                                        Button button = new Button(EnliEnliActivity.this);
                                        button.setText("下一页");
                                        if (UIUtils.isDarkMode(EnliEnliActivity.this)) {
                                            button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                            button.setTextColor(getResources().getColor(R.color.grey_400));
                                        }
                                        button.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                startActivity(new Intent(EnliEnliActivity.this, EnliEnliActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + ""));
                                                finish(); // 关闭当前页
                                            }
                                        });

                                        linearLayout.addView(button);

                                        ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                        ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                    }
                                }
                            } catch (Exception e) {
                                ((TextView) findViewById(R.id.search_loading)).setVisibility(View.VISIBLE);
                                ((TextView) findViewById(R.id.search_loading)).setText("解析数据失败");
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
