package m20.bgm.downloader.customsi;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.AgeFansViewActivity;
import m20.bgm.downloader.searchlist.ImomoeViewActivity;
import m20.bgm.downloader.utils.CustomSIParser;

public class CustomSearchIndexViewActivity extends AppCompatActivity {

    String videoUrl = "";
    String script = "script";
    boolean toolbarHint = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customsi_view);

        setSupportActionBar((Toolbar) findViewById(R.id.main_toolbar));
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String siData = getIntent().getStringExtra("data");
        String siDataBackup = siData;

        // 关键词获取和转义
        String siKeyword = getIntent().getStringExtra("keyword");
        siKeyword.replace("\\", "\\\\");
        siKeyword.replace("\"", "\\\"");

        // 执行脚本
        String siScript = CustomSIParser.getSIScript(siData);
        String siScript2 = siScript.replace("bgmdown_cusi_search_keyword", "\"" + siKeyword + "\""); // 固定关键词替换
        script = siScript2;

        // 自定义搜索源名称
        String siName = CustomSIParser.getSIName(siData);
        ((Toolbar) findViewById(R.id.main_toolbar)).setTitle(siName);

        // 自定义搜索源链接
        String siLink = CustomSIParser.getSILink(siData);

        AgentWeb agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go(siLink);

        ((Toolbar) findViewById(R.id.main_toolbar)).setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.KITKAT)
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.run_cusi_task) {
                    Toast.makeText(CustomSearchIndexViewActivity.this, "手动执行脚本", Toast.LENGTH_SHORT).show();
                    // 加载脚本
                    agentWeb.getWebCreator().getWebView().evaluateJavascript(script, new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {
                        }
                    });
                } else if (item.getItemId() == R.id.run_cusi_video) {
                    if (videoUrl.equals("")) {
                        Toast.makeText(CustomSearchIndexViewActivity.this, "请先播放视频后再试", Toast.LENGTH_SHORT).show();
                    } else {
                        ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        ClipData clipData = ClipData.newPlainText("videourl", videoUrl);
                        clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                        Toast.makeText(CustomSearchIndexViewActivity.this, "已复制视频链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
                    }
                } else if (item.getItemId() == R.id.run_cusi_edit) {
                    // 编辑自定义搜索源
                    startActivity(new Intent(CustomSearchIndexViewActivity.this, EditCustomSearchIndexActivity.class).putExtra("data", siDataBackup));
                }
                return true;
            }
        });
    }

    private WebViewClient mWebViewClient = new WebViewClient() {
        @RequiresApi(api = Build.VERSION_CODES.KITKAT)
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            // 加载脚本
            view.evaluateJavascript(script, new ValueCallback<String>() {
                @Override
                public void onReceiveValue(String value) {
                }
            });

            if (!toolbarHint) {
                Toast.makeText(CustomSearchIndexViewActivity.this, "播放视频后立即点击页面右上角可复制视频链接", Toast.LENGTH_LONG).show();
                toolbarHint = true;
            }
        }

        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            // 拦截视频资源
            videoUrl = request.getUrl().toString();
            return super.shouldInterceptRequest(view, request);
        }
    };

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.cusi_control_menu, menu);
        return true;
    }
}
