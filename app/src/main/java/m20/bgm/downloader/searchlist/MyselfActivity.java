package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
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
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import m20.bgm.downloader.utils.WaitingWatchUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MyselfActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_searchlist_myself);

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

        String keyword = getIntent().getStringExtra("keyword");
        String page = getIntent().getStringExtra("page");
        String reqUrl = getIntent().getStringExtra("requrl");

        // 请求数据
        OkHttpClient okHttpClient = new OkHttpClient();
        RequestBody requestBody = new FormBody.Builder()
                .add("mod", "search")
                .add("formhash", "704ae0b4")
                .add("srchtype", "title")
                .add("srhfid", "0")
                .add("srhlocality", "portal::index")
                .add("srchtxt", keyword)
                .add("searchsubmit", "true")
                .build();

        final Request request = new Request.Builder()
                .url(reqUrl)
                .post(requestBody)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                MyselfActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String data = response.body().string();

                MyselfActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (data.contains("<p class=\"emp xs2 xg2\"><font size=\"3\">搜尋結果可能因版權因素已下架，未予顯示</font>")) {
                            ((TextView) findViewById(R.id.search_loading)).setText("搜尋結果可能因版權因素已下架，未予顯示。"); // 设置加载失败提示
                        } else {
                            ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE); // 隐藏加载提示

                            String item_frame = data.substring(data.indexOf("</p><br>") + "</p><br>".length(), data.indexOf("<div id=\"ft\" class=\"w cl\">"));
                            String[] item = item_frame.split("<li class=\"pbw\"");

                            for (int i = 1; i < item.length; i++) {
                                String item_data = item[i];

                                String res_name = Jsoup.parse(item_data).getElementsByClass("xs3").first().text(); // 名称
                                String res_view = Jsoup.parse(item_data).getElementsByClass("xg1").first().text(); // 观看人数
                                String info = Jsoup.parse("<p>" + item_data.substring(item_data.indexOf("</p>\n" + "<p>") + ("</p>\n" + "<p>").length())).getElementsByTag("p").first().text(); // 详细信息
                                String link = "https://myself-bbs.com/" + item_data.substring(item_data.indexOf("<a href=\"") + "<a href=\"".length(), item_data.indexOf("\" target=\"_blank\" >")).replace("&amp;", "&"); // 链接

                                ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                LayoutInflater layoutInflater = LayoutInflater.from(MyselfActivity.this);
                                View result_view = layoutInflater.inflate(R.layout.myself_item_widget, null); // 加载搜索结果条目布局
                                result_view.setLayoutParams(layoutParams);
                                ((TextView) result_view.findViewById(R.id.mikan_item_name)).setText(res_name); // 设置番组名
                                ((TextView) result_view.findViewById(R.id.mikan_item_info)).setText(res_view + "\n" + info);
                                if (UIUtils.isDarkMode(MyselfActivity.this)) {
                                    ((TextView) result_view.findViewById(R.id.mikan_item_name)).setTextColor(getResources().getColor(R.color.grey_400)); // 设置番组名
                                    ((TextView) result_view.findViewById(R.id.mikan_item_info)).setTextColor(getResources().getColor(R.color.grey_600)); // 设置番组名
                                    ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                    ((ImageView) result_view.findViewById(R.id.copyicon)).setImageDrawable(getResources().getDrawable(R.drawable.copy_icon_light));
                                }
                                ((LinearLayout) result_view.findViewById(R.id.mikan_item)).setOnLongClickListener(new View.OnLongClickListener() {
                                    @Override
                                    public boolean onLongClick(View v) {
                                        // 稍后再看功能适配
                                        final String [] longClickSelection ={"在浏览器中打开","添加到稍后再看","复制链接到剪贴板"};
                                        AlertDialog.Builder items = new AlertDialog.Builder(MyselfActivity.this);
                                        items.setTitle("选择操作");
                                        items.setItems(longClickSelection, new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {
                                                if (longClickSelection[which].toString().equals("在浏览器中打开")) {
                                                    IntentUtils.openUrl(link, MyselfActivity.this); // 打开链接
                                                } else if (longClickSelection[which].toString().equals("添加到稍后再看")) {
                                                    //添加到稍后再看
                                                    double id_random = Math.random();
                                                    String pkgdata = new WaitingWatchUtils().createWWCFormat(id_random, "Myself 动漫", res_name, link);
                                                    new WaitingWatchUtils().insertKeyword(pkgdata, MyselfActivity.this);
                                                    Toast.makeText(MyselfActivity.this, "添加到稍后再看成功", Toast.LENGTH_SHORT).show();
                                                } else if (longClickSelection[which].toString().equals("复制链接到剪贴板")) {
                                                    ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                                                    ClipData clipData = ClipData.newPlainText("myself_link", link);
                                                    clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                                                    Toast.makeText(MyselfActivity.this, "已复制页面链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
                                                }
                                            }
                                        });
                                        items.create().show();

                                        return true;
                                    }
                                });
                                ((LinearLayout) result_view.findViewById(R.id.mikan_item)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        // 打开资源详情页面
                                        startActivity(new Intent(MyselfActivity.this, BrowserActivity.class).putExtra("url", link).putExtra("title", "在线观看"));
                                    }
                                });

                                ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加数据

                            }


                            TextView endPageTextView = new TextView(MyselfActivity.this);
                            endPageTextView.setText("已经到底啦~");
                            endPageTextView.setPadding(40, 40, 40, 40);
                            if (UIUtils.isDarkMode(MyselfActivity.this)) {
                                endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                            }
                            endPageTextView.setGravity(Gravity.CENTER);
                            // 页数判断
                            if (data.contains("<div class=\"pg\">")) {
                                // 多个页面

                                String totalPage = data.substring(data.indexOf("<span title=\"共 ") + "<span title=\"共 ".length(), data.indexOf(" 頁\"> / "));

                                // 是否是最后一页
                                if (page.equals(totalPage)) {
                                    // 是最后一页
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                } else {
                                    String nextUrl = "https://myself-bbs.com/search.php?mod=forum&searchid=" + data.substring(data.indexOf("<a href=\"search.php?mod=forum&searchid=") + "<a href=\"search.php?mod=forum&searchid=".length(), data.indexOf("&amp;page=")) + "&page=" + (Integer.parseInt(page) + 1);

                                    TextView textView = new TextView(MyselfActivity.this);
                                    textView.setPadding(40, 40, 40, 0);
                                    textView.setText("页数：" + page + " / " + totalPage + " 页");
                                    if (UIUtils.isDarkMode(MyselfActivity.this)) {
                                        textView.setTextColor(getResources().getColor(R.color.grey_500));
                                    }
                                    textView.setGravity(Gravity.CENTER);

                                    LinearLayout linearLayout = new LinearLayout(MyselfActivity.this);
                                    linearLayout.setPadding(40, 10, 40, 60);
                                    linearLayout.setGravity(Gravity.CENTER);

                                    Button button = new Button(MyselfActivity.this);
                                    button.setText("下一页");
                                    if (UIUtils.isDarkMode(MyselfActivity.this)) {
                                        button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        button.setTextColor(getResources().getColor(R.color.grey_400));
                                    }
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            startActivity(new Intent(MyselfActivity.this, MyselfActivity.class).putExtra("keyword", keyword).putExtra("page", (Integer.parseInt(page) + 1) + "").putExtra("requrl", nextUrl));
                                            finish(); // 关闭当前页
                                        }
                                    });

                                    linearLayout.addView(button);

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                }

                            } else {
                                // 只有一个页面
                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                            }

                            ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示数据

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
