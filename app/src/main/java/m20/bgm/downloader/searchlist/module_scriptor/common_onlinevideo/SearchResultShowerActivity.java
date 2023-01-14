package m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.Toolbar;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import org.xutils.x;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.OCOCActivity;
import m20.bgm.downloader.searchlist.OCOCDetailsActivity;
import m20.bgm.downloader.searchlist.OCOCViewActivity;
import m20.bgm.downloader.searchlist.module_scriptor.ModuleOpener;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.scriptor.SearchTaskerConfigParser;
import m20.bgm.downloader.searchlist.module_scriptor.module_opener.ManifestJsonParser;
import m20.bgm.downloader.utils.FileUtils;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class SearchResultShowerActivity extends Activity {

    private static String commonModuleType, commonModuleName, commonModuleDomain, commonModuleProtocol,
            commonConfigData, commonKeyword;

    private static int commonModulePage, commonModulePages;
    private static boolean commonEnabledPagesMode;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 传参获取
        String configData = getIntent().getStringExtra("configData");
        commonConfigData = configData;
        String keyword = getIntent().getStringExtra("keyword");
        commonKeyword = keyword;
        int page = getIntent().getIntExtra("page", 1);
        commonModulePage = page;
        String moduleType = getIntent().getStringExtra("module_type");
        commonModuleType = moduleType;
        String moduleName = getIntent().getStringExtra("moduleName");
        commonModuleName = moduleName;

        Gson gson = new Gson();
        ManifestJsonParser manifestJsonParsers = gson.fromJson(configData, ManifestJsonParser.class); // 解析 JSON

        // 配置获取
        String configModuleName = manifestJsonParsers.getInfo().getName(); // 获取模块名称
        String moduleId = manifestJsonParsers.getInfo().getId(); // 获取模块ID

        String moduleDomain = manifestJsonParsers.getConfig().getDomain();
        commonModuleDomain = moduleDomain; // 获取模块域名
        String moduleProtocol = manifestJsonParsers.getConfig().getProtocol();
        commonModuleProtocol = moduleProtocol; // 获取模块协议
        int modulePages = manifestJsonParsers.getConfig().getPages();
        commonModulePages = modulePages; // 获取模块页数

        // 页面初始化
        setContentView(R.layout.activity_common_onlinevideo_searchresult_shower);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        }); // 标题栏返回按钮设置
        ((Toolbar) findViewById(R.id.main_toolbar)).setTitle(configModuleName); // 设置模块名称

        String searchTaskerConfig = "";
        if (moduleType.equals("assets")) {
            searchTaskerConfig = ModuleOpener.getAssetsStringData(this, moduleName, "search_tasker_config.json");
        }
        Gson searchTaskerGson = new Gson();
        SearchTaskerConfigParser searchTaskerConfigParser = searchTaskerGson.fromJson(searchTaskerConfig, SearchTaskerConfigParser.class); // 解析 JSON
        commonEnabledPagesMode = searchTaskerConfigParser.getEnabled_pages_mode(); // 是否启用页数解析

        // 获取搜索方法
        String searchMethod = searchTaskerConfigParser.getSearch_method();
        if (searchMethod.equals("GET")) {
            // GET 方法

            // 请求数据
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(searchTaskerConfigParser.getTimeout_seconds(), TimeUnit.SECONDS) // 设置超时
                    .writeTimeout(searchTaskerConfigParser.getTimeout_seconds(), TimeUnit.SECONDS) // 设置超时
                    .readTimeout(searchTaskerConfigParser.getTimeout_seconds() + 10, TimeUnit.SECONDS) // 设置超时
                    .build();
            final Request request = new Request.Builder()
                    .url(searchTaskerConfigParser.getSearch_link() + searchTaskerConfigParser.getData_params().replace("{bgd_search_keyword}", URLEncoder.encode(keyword)).replace("{bgd_pages}", page + "")).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                    .build();

            Call call = okHttpClient.newCall(request);
            call.enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    SearchResultShowerActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            ((TextView) findViewById(R.id.search_loading)).setText("加载失败：" + e.toString()); // 设置加载失败提示
                        }
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String data = response.body().string();
                    SearchResultShowerActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            // 写入缓存配置
                            // 获取匹配脚本
                            String searchTasker = "";
                            if (commonModuleType.equals("assets")) {
                                searchTasker = ModuleOpener.getAssetsStringData(SearchResultShowerActivity.this, commonModuleName, "search_tasker.js");
                            }
                            // 获取环境脚本
                            String moduleScriptor = ModuleOpener.getAssetsStringData_freePath(SearchResultShowerActivity.this, "module_scriptor/search_tasker.js");
                            // 制作HTML字段
                            String tasked_data = data.replace("\r\n", "{bgd_br}").replace("\n", "{bgd_br}").replace("\"", "\\\"").replace("script", "{bgd_script}");
                            String moduleCacheStr = "<!DOCTYPE html>\n<html>\n<head>\n<meta charset=\"UTF-8\">\n</head>\n<body>\n<script>\nvar moduleProtocol = \"" + commonModuleProtocol + "\";\nvar moduleDomain = \"" + commonModuleDomain + "\";\n\n" + moduleScriptor + "\n\nvar data = \"" + tasked_data + "\";\n\n" + searchTasker + "\n</script>\n</body>\n</html>";
                            // 先删除以前的缓存文件
                            FileUtils.clearCacheFile(SearchResultShowerActivity.this, "module_scriptor_cache/runner.htm", FileUtils.getCacheDirectory(SearchResultShowerActivity.this, ""));
                            // 写入模板 HTML
                            FileUtils.writeDataToFile(moduleCacheStr, FileUtils.getCacheDirectory(SearchResultShowerActivity.this, ""), "module_scriptor_cache/runner.htm");
                            // 运行模板
                            AgentWeb agentWeb = AgentWeb.with(SearchResultShowerActivity.this)
                                    .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                                    .useDefaultIndicator()
                                    .setWebViewClient(mWebViewClient)
                                    .createAgentWeb()
                                    .ready()
                                    .go("file://" + FileUtils.getCacheDirectory(SearchResultShowerActivity.this, "") + "module_scriptor_cache/runner.htm");

                        }
                    });

                }
            });
        }

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏

            ((TextView) findViewById(R.id.search_loading)).setTextColor(getResources().getColor(R.color.grey_400));
        }

    }


    private WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);

            // 第一步 进行匹配过滤
            view.evaluateJavascript("javascript:checkErrorResult();", new ValueCallback<String>() {
                @Override
                public void onReceiveValue(String value) {
                    if (value.substring(1, value.length() - 1).equals("SUCCESS")) {
                        // 匹配成功，有有效数据
                        ((TextView) findViewById(R.id.search_loading)).setVisibility(View.GONE);
                        ((LinearLayout) findViewById(R.id.search_result)).setVisibility(View.VISIBLE); // 显示搜索结果区域

                        // 第二步，进行结果解析
                        view.evaluateJavascript("javascript:parserResultItem();", new ValueCallback<String>() {
                            @Override
                            public void onReceiveValue(String value) {

                                String[] tasked_items_str = value.substring(1, value.length() - 1).split("\\{bgd_items_split\\}");
                                for (int i = 0; i < tasked_items_str.length; i++) {
                                    String itemsData = tasked_items_str[i];
                                    // 顺序必须是 name image link info.
                                    String itemName = itemsData.substring(itemsData.indexOf("{bgd_items_name}") + "{bgd_items_name}".length(), itemsData.indexOf("{bgd_items_image}"));
                                    String itemImage = itemsData.substring(itemsData.indexOf("{bgd_items_image}") + "{bgd_items_image}".length(), itemsData.indexOf("{bgd_items_link}"));
                                    String itemLink = itemsData.substring(itemsData.indexOf("{bgd_items_link}") + "{bgd_items_link}".length(), itemsData.indexOf("{bgd_items_info}"));
                                    // 详细信息对换行符进行额外的处理
                                    String itemInfo = itemsData.substring(itemsData.indexOf("{bgd_items_info}") + "{bgd_items_info}".length()).replace("\\n", "").replace("{bgd_br}", "\n").replace("{bgd_script}", "script");

                                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    LayoutInflater layoutInflater = LayoutInflater.from(SearchResultShowerActivity.this);
                                    View result_view = layoutInflater.inflate(R.layout.common_image_title_subtitle_list_widget, null); // 加载推荐条目布局
                                    result_view.setLayoutParams(layoutParams);
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setText(itemName); // 设置番剧名称
                                    x.image().bind(((ImageView) result_view.findViewById(R.id.common_itst_list_image)), itemImage); // 设置番剧图像
                                    if (UIUtils.isDarkMode(SearchResultShowerActivity.this)) {
                                        ((LinearLayout) result_view.findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_title)).setTextColor(getResources().getColor(R.color.grey_400));
                                        ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setTextColor(getResources().getColor(R.color.grey_600));
                                    }
                                    ((TextView) result_view.findViewById(R.id.common_itst_list_subtitle)).setText(itemInfo); // 番剧详细信息
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnLongClickListener(new View.OnLongClickListener() {
                                        @Override
                                        public boolean onLongClick(View v) {
                                            IntentUtils.openUrl(itemLink, SearchResultShowerActivity.this); // 浏览器打开番剧条目
                                            return true;
                                        }
                                    });
                                    ((LinearLayout) result_view.findViewById(R.id.common_image_title_subtitle_list_widget)).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            // 获取模块页数
                                            if (commonModulePages == 3) {
                                                startActivity(new Intent(SearchResultShowerActivity.this, DetailsBrowseActivity.class).putExtra("info_link", itemLink).putExtra("item_name", itemName).putExtra("item_image", itemImage).putExtra("item_introduce", itemInfo).putExtra("module_type", commonModuleType).putExtra("module_name", commonModuleName).putExtra("module_domain", commonModuleDomain).putExtra("module_protocol", commonModuleProtocol));
                                            } else if (commonModulePages == 2) {
                                                // 只有两页，直接跳转到 View 界面
                                            }
                                        }
                                    });

                                    ((LinearLayout) findViewById(R.id.search_result)).addView(result_view); // 添加 View
                                }

                                // 第三步，匹配页数信息
                                TextView endPageTextView = new TextView(SearchResultShowerActivity.this);
                                endPageTextView.setText("已经到底啦~");
                                endPageTextView.setPadding(40, 40, 40, 40);
                                if (UIUtils.isDarkMode(SearchResultShowerActivity.this)) {
                                    endPageTextView.setTextColor(getResources().getColor(R.color.grey_500));
                                }
                                endPageTextView.setGravity(Gravity.CENTER);
                                if (commonEnabledPagesMode) {
                                    // 启用页数匹配
                                    // 第二步，进行结果解析
                                    view.evaluateJavascript("javascript:getPagesParam();", new ValueCallback<String>() {
                                        @Override
                                        public void onReceiveValue(String value) {
                                            int totalPage = Integer.parseInt(value.substring(1, value.length() - 1));
                                            if (totalPage == commonModulePage) {
                                                // 最后一页
                                                ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                            } else {
                                                // 不是最后一页
                                                TextView textView = new TextView(SearchResultShowerActivity.this);
                                                textView.setPadding(40, 40, 40, 0);
                                                textView.setText("页数：" + commonModulePage + " / " + totalPage + " 页");
                                                if (UIUtils.isDarkMode(SearchResultShowerActivity.this)) {
                                                    textView.setTextColor(getResources().getColor(R.color.grey_500));
                                                }
                                                textView.setGravity(Gravity.CENTER);

                                                LinearLayout linearLayout = new LinearLayout(SearchResultShowerActivity.this);
                                                linearLayout.setPadding(40, 10, 40, 60);
                                                linearLayout.setGravity(Gravity.CENTER);

                                                Button button = new Button(SearchResultShowerActivity.this);
                                                button.setText("下一页");
                                                if (UIUtils.isDarkMode(SearchResultShowerActivity.this)) {
                                                    button.setBackgroundColor(getResources().getColor(R.color.grey_800));
                                                    button.setTextColor(getResources().getColor(R.color.grey_400));
                                                }
                                                button.setOnClickListener(new View.OnClickListener() {
                                                    @Override
                                                    public void onClick(View v) {
                                                        startActivity(new Intent(SearchResultShowerActivity.this, SearchResultShowerActivity.class).putExtra("configData", commonConfigData).putExtra("moduleName", commonModuleName).putExtra("keyword", commonKeyword).putExtra("page", commonModulePage + 1).putExtra("module_type", "assets"));
                                                        finish(); // 关闭当前页
                                                    }
                                                });

                                                linearLayout.addView(button);

                                                ((LinearLayout) findViewById(R.id.search_result)).addView(textView);
                                                ((LinearLayout) findViewById(R.id.search_result)).addView(linearLayout);
                                            }
                                        }
                                    });
                                } else {
                                    // 未启用页数匹配
                                    ((LinearLayout) findViewById(R.id.search_result)).addView(endPageTextView);
                                }

                            }
                        });

                    } else {
                        // 异常数据返回显示
                        ((TextView) findViewById(R.id.search_loading)).setText(value.substring(1, value.length() - 1));
                    }
                }
            });

        }
    };

}
