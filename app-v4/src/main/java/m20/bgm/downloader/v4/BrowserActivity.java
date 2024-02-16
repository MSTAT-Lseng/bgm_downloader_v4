package m20.bgm.downloader.v4;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.OrientationEventListener;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.InputDeviceCompat;
import androidx.navigation.ui.AppBarConfiguration;
import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import m20.bgm.downloader.v4.component.UI;
import m20.bgm.downloader.v4.databinding.ActivityBrowserBinding;
import m20.bgm.downloader.v4.manager.SettingsManager;

// 通用网页容器（AgentWeb）：站内链接与各 dashboard 官网共用，内容解析不在本页
public class BrowserActivity extends AppCompatActivity {
    public static final String KEY_ALLOW_REDIRECT = "allow_redirect";
    public static final String KEY_BUNDLE = "bundle";
    public static final String KEY_LIBVIO_COOKIE_CHECK = "libvio_cookie_check";
    public static final String KEY_PAIR_LIST = "pairList";
    public static final String KEY_TITLE = "title";
    public static final String KEY_URL = "url";

    private AppBarConfiguration appBarConfiguration;
    private ActivityBrowserBinding binding;
    private int currentOrientation;
    private int defaultSystemUiVisibility;
    private AgentWeb mAgentWeb;
    private boolean isAllowNewPageLoading = true;
    private boolean isLibvioCookieCheck = false;
    private boolean isHintedVideoCapture;
    private MenuItem videoMenuItem;
    // 捕获到的视频资源：(url, 捕获时间)。用可序列化的静态内部类代替 android.util.Pair，
    // 后者没有实现 Serializable，不能直接放进 Bundle.putSerializable。
    private final List<CapturedVideo> capturedVideoList = new ArrayList<>();
    // 需要直接吞掉的广告/追踪域名（4.0.3.1 的四个域名）
    private final List<String> urls = Arrays.asList(
            "xn--jvrp4x1zyfta.net", "g01.xn--qrq171dxpq.com",
            "4vgyjja.cn:8005", "p.sda1.dev");

    // Bundle 传输用的二元组，字段顺序与 4.0.3.1 的 kotlin.Pair(url, time) 一致
    public static final class CapturedVideo implements Serializable {
        private static final long serialVersionUID = 1L;
        public final String first;
        public final String second;

        public CapturedVideo(String first, String second) {
            this.first = first;
            this.second = second;
        }
    }

    // 三条拦截规则：吞掉广告请求、按需禁止跳新页、抓取 libvio cookie
    private WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView webView, WebResourceRequest webResourceRequest) {
            String url = webResourceRequest.getUrl().toString();
            // 广告/追踪域名：用空文本响应直接吞掉
            if (shouldInterceptUrl(url)) {
                return new WebResourceResponse("text/plain", "utf-8", null);
            }
            // 视频资源（含 toutiaovod 源）：记录 url + 捕获时间，首次捕获时提示用户
            if (isVideoUrl(url) || url.contains("toutiaovod.com")) {
                boolean captured = false;
                for (CapturedVideo item : capturedVideoList) {
                    if (url.equals(item.first)) {
                        captured = true;
                        break;
                    }
                }
                if (!captured) {
                    capturedVideoList.add(new CapturedVideo(url, getCurrentTime()));
                }
                if (!isHintedVideoCapture) {
                    isHintedVideoCapture = true;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (videoMenuItem != null) {
                                videoMenuItem.setVisible(true);
                            }
                            Toast.makeText(BrowserActivity.this, R.string.captured_video_hint, Toast.LENGTH_LONG).show();
                        }
                    });
                }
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

    // 是否命中需要吞掉的广告/追踪域名
    private boolean shouldInterceptUrl(String url) {
        for (String domain : urls) {
            if (url.contains(domain)) {
                return true;
            }
        }
        return false;
    }

    // 常见视频文件/流媒体后缀，忽略大小写
    private boolean isVideoUrl(String url) {
        String lower = url.toLowerCase(Locale.getDefault());
        String[] suffixes = {".mp4", ".avi", ".mov", ".wmv", ".flv", ".mkv", ".m3u8", ".m3u", ".ts"};
        for (String suffix : suffixes) {
            if (lower.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }

    private String getCurrentTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // url/标题为必传；后两个开关决定是否允许跳新页、是否抓取 libvio cookie
        String stringExtra = getIntent().getStringExtra(KEY_URL);
        String stringExtra2 = getIntent().getStringExtra(KEY_TITLE);
        // 保留 4.0.2.5 的 key 值 allow_new_page_loading，避免破坏已有调用方
        this.isAllowNewPageLoading = getIntent().getBooleanExtra("allow_new_page_loading", true);
        this.isLibvioCookieCheck = getIntent().getBooleanExtra(KEY_LIBVIO_COOKIE_CHECK, false);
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
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_browser, menu);
        videoMenuItem = menu.findItem(R.id.item_capture_video);
        // 捕获可能早于菜单创建：此时一次性提示已消费，图标仍需按已有结果置为可见
        if (!capturedVideoList.isEmpty()) {
            videoMenuItem.setVisible(true);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // 16908332 = android.R.id.home
        if (item.getItemId() == 16908332) {
            finish();
            return true;
        }
        if (item.getItemId() == R.id.item_open) {
            // 菜单里的“在浏览器中打开”与 FAB 等价；4.0.3.1 菜单已包含该项，补上处理避免点了没反应
            String currentUrl = mAgentWeb != null && mAgentWeb.getWebCreator() != null
                    && mAgentWeb.getWebCreator().getWebView() != null
                    ? mAgentWeb.getWebCreator().getWebView().getUrl() : null;
            if (currentUrl != null) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl)));
            }
            return true;
        }
        if (item.getItemId() == R.id.item_capture_video) {
            Intent intent = new Intent(this, VideoCapturedActivity.class);
            Bundle bundle = new Bundle();
            bundle.putSerializable(KEY_PAIR_LIST, new ArrayList<>(capturedVideoList));
            intent.putExtra(KEY_BUNDLE, bundle);
            startActivity(intent);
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
