package m20.bgm.downloader.searchlist;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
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
import m20.bgm.downloader.settings.MainSettingsActivity;

public class Buding520ViewActivity extends AppCompatActivity {

    boolean toolbarHint = false;
    String videoUrl = "";
    AgentWeb agentWeb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buding520_view);

        String url = getIntent().getStringExtra("url"); // 获取 URL 传参

        setSupportActionBar((Toolbar) findViewById(R.id.main_toolbar));

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        SharedPreferences sharedPreferences= getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean[] showWebPagePlayer = {sharedPreferences.getBoolean(MainSettingsActivity.show_webpage_player, false)}; // 是否显示原网页

        if (!showWebPagePlayer[0]) {
            ((LinearLayout) findViewById(R.id.view_agentweb)).setVisibility(View.GONE); // 先隐藏原始页面
        }
        Toast.makeText(this, "正在加载中...", Toast.LENGTH_SHORT).show();

        agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go(url);

        ((Toolbar) findViewById(R.id.main_toolbar)).setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.KITKAT)
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (videoUrl.equals("")) {
                    Toast.makeText(Buding520ViewActivity.this, "请先播放视频后再试", Toast.LENGTH_SHORT).show();
                } else {
                    ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clipData = ClipData.newPlainText("buding520_videourl", videoUrl);
                    clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                    Toast.makeText(Buding520ViewActivity.this, "已复制视频链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
                }
                return true;
            }
        });

    }

    private WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            if (!toolbarHint) {
                Toast.makeText(Buding520ViewActivity.this, "播放视频后立即点击页面右上角可复制视频链接", Toast.LENGTH_LONG).show();
                agentWeb.getWebCreator().getWebView().evaluateJavascript("window.location.href = document.getElementById(\"playiframe\").src;", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        ((LinearLayout) findViewById(R.id.view_agentweb)).setVisibility(View.VISIBLE);
                    }
                });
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
        getMenuInflater().inflate(R.menu.buding520_dump_video, menu);
        return true;
    }
}
