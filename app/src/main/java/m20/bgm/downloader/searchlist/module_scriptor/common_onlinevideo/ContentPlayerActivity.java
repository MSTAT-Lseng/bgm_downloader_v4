package m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import java.io.IOException;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.OCOCViewActivity;
import m20.bgm.downloader.searchlist.module_scriptor.ModuleOpener;
import m20.bgm.downloader.utils.FileUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ContentPlayerActivity extends AppCompatActivity {

    public static String commonModuleType, commonModuleName, videoRecord;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_common_onlinevideo_contentplayer);

        setSupportActionBar((Toolbar) findViewById(R.id.main_toolbar));
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        }); // 标题栏返回按钮设置

        String playUrl = getIntent().getStringExtra("play_url"); // 获取 URL
        String moduleName = getIntent().getStringExtra("module_name"); // 获取模块名称
        commonModuleName = moduleName;
        String moduleType = getIntent().getStringExtra("module_type"); // 获取模块类型
        commonModuleType = moduleType;

        AgentWeb agentWeb = AgentWeb.with(ContentPlayerActivity.this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go("about:blank");

        agentWeb.getUrlLoader().loadData("<span style=\"display: block; padding: 5px; font-size: 14px\">加载中...</span>", "text/html", "UTF-8");

        // 加载数据
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(playUrl).removeHeader("User-Agent").addHeader("User-Agent", Config.commonMobileUA)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                ContentPlayerActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // loadData 需要 '#', '%', '\', '?' 转换 %23, %25, %27, %3f ，loadDataWithBaseURL 不需要
                        agentWeb.getUrlLoader().loadData("<span style=\"display: block; padding: 5px; font-size: 14px\">加载失败：" + e.toString().replace("#", "%23").replace("%", "%25").replace("\\", "%27").replace("?", "%3f") + "</span>", "text/html", "UTF-8");
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据
                ContentPlayerActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 获取匹配脚本
                        String searchTasker = "";
                        if (commonModuleType.equals("assets")) {
                            searchTasker = ModuleOpener.getAssetsStringData(ContentPlayerActivity.this, commonModuleName, "player_scriptor.js");
                        }
                        // 获取环境脚本
                        String moduleScriptor = ModuleOpener.getAssetsStringData_freePath(ContentPlayerActivity.this, "module_scriptor/player_scriptor_api.js");

                        agentWeb.getUrlLoader().loadDataWithBaseURL(playUrl, data + "<script>" + moduleScriptor + searchTasker + "</script>", "text/html", "UTF-8", playUrl);
                    }
                });
            }
        });

        ((Toolbar) findViewById(R.id.main_toolbar)).setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.KITKAT)
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                // 此处还有极大的优化空间，实现匹配m3u8资源记录，过滤等操作。
                ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clipData = ClipData.newPlainText("videourl", videoRecord);
                clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                Toast.makeText(ContentPlayerActivity.this, "已复制视频链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
                return true;
            }
        });

    }

    private WebViewClient mWebViewClient = new WebViewClient() {

        // 待完善内容：限制页面跳转次数，防止跳转到其他页面。

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
        }

        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            // 拦截视频资源
            videoRecord = request.getUrl().toString();
            return super.shouldInterceptRequest(view, request);
        }
    };

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.common_onlinevideo_player_dump_video, menu);
        return true;
    }

}
