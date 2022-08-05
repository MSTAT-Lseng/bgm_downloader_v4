package m20.bgm.downloader.searchlist;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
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
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import m20.bgm.downloader.R;
import m20.bgm.downloader.settings.MainSettingsActivity;

public class Dfys6ViewActivity extends AppCompatActivity {
    boolean toolbarHint = false;
    String videoUrl = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_buding520_view);

        String url = getIntent().getStringExtra("url"); // 获取 URL 传参

        SharedPreferences sharedPreferences= getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean[] showWebPagePlayer = {sharedPreferences.getBoolean(MainSettingsActivity.show_webpage_player, false)}; // 是否显示原网页

        if (!showWebPagePlayer[0]) {
            ((LinearLayout) findViewById(R.id.view_agentweb)).setVisibility(View.GONE); // 先隐藏原始页面
        }
        Toast.makeText(this, "正在加载中...", Toast.LENGTH_SHORT).show();

        setSupportActionBar((Toolbar) findViewById(R.id.main_toolbar));

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        AgentWeb agentWeb = AgentWeb.with(this)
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
                    Toast.makeText(Dfys6ViewActivity.this, "请先播放视频后再试", Toast.LENGTH_SHORT).show();
                } else {
                    ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clipData = ClipData.newPlainText("dfys6_videourl", videoUrl);
                    clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                    Toast.makeText(Dfys6ViewActivity.this, "已复制视频链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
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
                Toast.makeText(Dfys6ViewActivity.this, "播放视频后立即点击页面右上角可复制视频链接", Toast.LENGTH_LONG).show();
                // 优化播放器
                view.evaluateJavascript("function setNoDisplayScr() {\n" +
                        "\tfor (var i = 0; i < document.getElementsByTagName(\"*\").length; i++) {\n" +
                        "\t\tvar current_elemen = document.getElementsByTagName(\"*\")[i];\n" +
                        "\n" +
                        "\t\tif ((current_elemen.tagName != 'BODY') && (current_elemen.tagName != 'IFRAME') && (current_elemen.tagName != 'HTML') && (current_elemen.tagName != 'SCRIPT') && (current_elemen.className != 'wrap') && (current_elemen.id != 'player')) {\n" +
                        "\t\t\tcurrent_elemen.style.display = 'none';\n" +
                        "\t\t}\n" +
                        "\t}\n" +
                        "\t$('body').append('<style>body:after{background-image:url()!important;}</style>');\n" +
                        "}\n" +
                        "setNoDisplayScr();\n", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        // 显示加载好的播放器
                        ((LinearLayout) findViewById(R.id.view_agentweb)).setVisibility(View.VISIBLE);
                    }
                });
                toolbarHint = true;
            }
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            boolean returnStatus;

            if (request.getUrl().toString().startsWith("http://dfys6.com/")) {
                returnStatus = false;
            } else {
                returnStatus = true;
            }

            return returnStatus;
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
        getMenuInflater().inflate(R.menu.dfys6_dump_video, menu);
        return true;
    }

}
