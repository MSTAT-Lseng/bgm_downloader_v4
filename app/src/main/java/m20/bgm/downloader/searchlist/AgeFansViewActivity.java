package m20.bgm.downloader.searchlist;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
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
import m20.bgm.downloader.settings.MainSettingsActivity;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UrlUtils;

public class AgeFansViewActivity extends AppCompatActivity {

    boolean toolbarHint = false;
    String videoUrl = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agefans_view);

        setSupportActionBar((Toolbar) findViewById(R.id.main_toolbar));
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String url = getIntent().getStringExtra("url"); // 获取 URL 传参

        SharedPreferences sharedPreferences= getSharedPreferences(MainSettingsActivity.settings_sharedPreferences, this.MODE_PRIVATE);
        final boolean[] showWebPagePlayer = {sharedPreferences.getBoolean(MainSettingsActivity.show_webpage_player, false)}; // 是否显示原网页

        if (!showWebPagePlayer[0]) {
            ((LinearLayout) findViewById(R.id.view_agentweb)).setVisibility(View.GONE); // 先隐藏原始页面
        }
        Toast.makeText(this, "正在加载中...", Toast.LENGTH_SHORT).show();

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
                    Toast.makeText(AgeFansViewActivity.this, "请先播放视频后再试", Toast.LENGTH_SHORT).show();
                } else {
                    ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clipData = ClipData.newPlainText("agefans_videourl", videoUrl);
                    clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                    Toast.makeText(AgeFansViewActivity.this, "已复制视频链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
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
            if (!toolbarHint) {
                Toast.makeText(AgeFansViewActivity.this, "播放视频后立即点击页面右上角可复制视频链接", Toast.LENGTH_LONG).show();
                // 解除版权限制，优化播放器
                view.evaluateJavascript("document.getElementById(\"cpraid\").style.display = 'none';" +
                        "document.getElementById(\"age_playfram\").style.display = 'block';" +
                        "document.getElementById(\"root\").style.width = '100%';" +
                        "document.getElementById(\"top\").style.display = 'none';" +
                        "document.getElementById(\"nav\").style.display = 'none';" +
                        "document.getElementById(\"new_tip1\").style.display = 'none';" +
                        "document.getElementsByClassName(\"app-dl-m\")[0].style.display = 'none';" +
                        "document.getElementById(\"playlist-div\").style.display = 'none';" +
                        "document.getElementsByTagName(\"body\")[0].style.background = '#202020';" +
                        "document.getElementById(\"container\").style.border = '0';" +
                        "document.getElementById(\"footer\").style.display = 'none';" +
                        "document.getElementsByClassName(\"baseblock\")[0].style.display = 'none';" +
                        "document.getElementsByClassName(\"baseblock\")[2].style.display = 'none';" +
                        "document.getElementsByClassName(\"baseblock\")[3].style.display = 'none';" +
                        "document.getElementsByClassName(\"baseblock\")[4].style.display = 'none';" +
                        "document.getElementsByClassName(\"baseblock\")[5].style.display = 'none';" +
                        "document.getElementsByClassName(\"baseblock\")[6].style.display = 'none';" +
                        "document.getElementsByClassName(\"baseblock\")[7].style.display = 'none';" +
                        "document.getElementsByClassName(\"baseblock\")[8].style.display = 'none';", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        // 显示加载好的播放器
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
        getMenuInflater().inflate(R.menu.agefans_dump_video, menu);
        return true;
    }
}
