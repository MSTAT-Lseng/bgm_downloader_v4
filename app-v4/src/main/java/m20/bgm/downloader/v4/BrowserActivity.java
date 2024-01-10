package m20.bgm.downloader.v4;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.view.OrientationEventListener;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.LinearLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.InputDeviceCompat;
import androidx.navigation.ui.AppBarConfiguration;
import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;
import java.util.Objects;
import m20.bgm.downloader.v4.component.UI;
import m20.bgm.downloader.v4.databinding.ActivityBrowserBinding;
import m20.bgm.downloader.v4.manager.SettingsManager;

// 通用网页容器（AgentWeb）：站内链接与各 dashboard 官网共用，内容解析不在本页
public class BrowserActivity extends AppCompatActivity {
    private AppBarConfiguration appBarConfiguration;
    private ActivityBrowserBinding binding;
    private int currentOrientation;
    private int defaultSystemUiVisibility;
    private AgentWeb mAgentWeb;
    private boolean isAllowNewPageLoading = true;
    private boolean isLibvioCookieCheck = false;
    // 三条拦截规则：吞掉广告请求、按需禁止跳新页、抓取 libvio cookie
    private WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView webView, WebResourceRequest webResourceRequest) {
            // punycode 域名的广告/追踪请求，用空文本响应直接吞掉
            if (webResourceRequest.getUrl().toString().contains("xn--jvrp4x1zyfta.net")) {
                return new WebResourceResponse("text/plain", "utf-8", null);
            }
            return super.shouldInterceptRequest(webView, webResourceRequest);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest webResourceRequest) {
            // 调用方可关闭跨页跳转，防止跳到站外或广告页
            if (BrowserActivity.this.isAllowNewPageLoading) {
                return super.shouldOverrideUrlLoading(webView, webResourceRequest);
            }
            return true;
        }

        @Override
        public void onPageFinished(WebView webView, String s) {
            super.onPageFinished(webView, s);
            // libvio 登录态抓取模式：仅此时读取并保存 cookie
            if (BrowserActivity.this.isLibvioCookieCheck) {
                final String cookie = CookieManager.getInstance().getCookie(s);
                // 延后 3 秒，等页面 JS 写完 cookie 再读，否则可能取空
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        String str = cookie;
                        if (str != null) {
                            // 调试日志会打印完整 cookie（含登录态），上线应移除
                            Log.e("Cookie", str);
                            new SettingsManager(BrowserActivity.this).saveValue("libvio_cookie", cookie);
                            BrowserActivity.this.finish();
                        }
                    }
                }, 3000L);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // url/标题为必传；后两个开关决定是否允许跳新页、是否抓取 libvio cookie
        String stringExtra = getIntent().getStringExtra("url");
        String stringExtra2 = getIntent().getStringExtra("title");
        this.isAllowNewPageLoading = getIntent().getBooleanExtra("allow_new_page_loading", true);
        this.isLibvioCookieCheck = getIntent().getBooleanExtra("libvio_cookie_check", false);
        this.defaultSystemUiVisibility = getWindow().getDecorView().getSystemUiVisibility();
        ActivityBrowserBinding activityBrowserBindingInflate = ActivityBrowserBinding.inflate(getLayoutInflater());
        this.binding = activityBrowserBindingInflate;
        setContentView(activityBrowserBindingInflate.getRoot());
        setSupportActionBar(this.binding.toolbar);
        ((ActionBar) Objects.requireNonNull(getSupportActionBar())).setTitle(stringExtra2);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        this.binding.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // FAB：把当前网页交给系统浏览器打开，绕开 WebView 的能力限制
                BrowserActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(BrowserActivity.this.mAgentWeb.getWebCreator().getWebView().getUrl().toString())));
            }
        });
        if (!UI.isNightMode(this)) {
            getWindow().getDecorView().setSystemUiVisibility(8192);
        }
        AgentWeb agentWebGo = AgentWeb.with(this).setAgentWebParent((LinearLayout) findViewById(R.id.include_view).findViewById(R.id.agentweb_webview_id), new LinearLayout.LayoutParams(-1, -1)).useDefaultIndicator().setWebViewClient(this.mWebViewClient).createAgentWeb().ready().go(stringExtra);
        this.mAgentWeb = agentWebGo;
        agentWebGo.getWebCreator().getWebView();
        // 全局开启 WebView 远程调试，方便 PC 端 inspect；生产环境有暴露风险
        WebView.setWebContentsDebuggingEnabled(true);
        this.currentOrientation = getResources().getConfiguration().orientation;
        // 方向变化时横屏全屏、竖屏恢复；只在真正旋转时切换，避免抖动
        new OrientationEventListener(this) {
            @Override
            public void onOrientationChanged(int orientation) {
                int i = BrowserActivity.this.getResources().getConfiguration().orientation;
                if (i != BrowserActivity.this.currentOrientation) {
                    BrowserActivity.this.currentOrientation = i;
                    // 2 = ORIENTATION_LANDSCAPE
                    if (BrowserActivity.this.currentOrientation == 2) {
                        BrowserActivity.this.setFullScreen();
                    } else {
                        BrowserActivity.this.setUnFullScreen();
                    }
                }
            }
        }.enable();
    }

    // 生命周期必须转给 AgentWeb，否则后台音频/JS 不停或页面状态丢失
    @Override
    protected void onPause() {
        this.mAgentWeb.getWebLifeCycle().onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        this.mAgentWeb.getWebLifeCycle().onResume();
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        this.mAgentWeb.getWebLifeCycle().onDestroy();
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // 16908332 = android.R.id.home
        if (item.getItemId() == 16908332) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void setFullScreen() {
        // 1024 = FLAG_FULLSCREEN
        getWindow().setFlags(1024, 1024);
        getWindow().getDecorView().setSystemUiVisibility(InputDeviceCompat.SOURCE_TOUCHSCREEN);
    }

    public void setUnFullScreen() {
        getWindow().clearFlags(1024);
        getWindow().getDecorView().setSystemUiVisibility(this.defaultSystemUiVisibility);
        // 恢复后日间模式要重设 LIGHT_STATUS_BAR，否则浅色背景下状态栏图标看不清
        if (UI.isNightMode(this)) {
            return;
        }
        getWindow().getDecorView().setSystemUiVisibility(8192);
    }
}
