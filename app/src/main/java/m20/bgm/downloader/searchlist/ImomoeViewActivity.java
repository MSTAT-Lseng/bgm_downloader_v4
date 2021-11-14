package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.ValueCallback;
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

public class ImomoeViewActivity extends AppCompatActivity {

    boolean toolbarHint = false;
    AgentWeb agentWeb;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imomoe_view);

        setSupportActionBar((Toolbar) findViewById(R.id.main_toolbar));
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String url = getIntent().getStringExtra("url"); // 获取 URL 传参

        agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go("about:blank");
        agentWeb.getWebCreator().getWebView().getSettings().setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0.4430.212 Safari/537.36");
        agentWeb.getUrlLoader().loadUrl(url);

        ((Toolbar) findViewById(R.id.main_toolbar)).setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.KITKAT)
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.toolbar_dump_player) {
                    if (agentWeb.getWebCreator().getWebView().getUrl().startsWith("http://www.imomoe.live/player/")) {
                        try {
                            agentWeb.getWebCreator().getWebView().evaluateJavascript("javascript:document.getElementById(\"play2\").src;", new ValueCallback<String>() {
                                @Override
                                public void onReceiveValue(String value) {
                                    String player_url = value.substring(1, value.length() - 1); // 播放器链接截取
                                    agentWeb.getUrlLoader().loadUrl(player_url); // 设置链接到 WebView
                                    Toast.makeText(ImomoeViewActivity.this, "已在页面中加载播放器，可提取视频直链", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } catch (Exception e) {
                            Toast.makeText(ImomoeViewActivity.this, "提取播放器失败", Toast.LENGTH_SHORT).show();
                            Log.e("imomoe_dump_player", e.toString());
                        }
                    } else {
                        Toast.makeText(ImomoeViewActivity.this, "已经自动提取播放器或当前页面不支持提取播放器", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (agentWeb.getWebCreator().getWebView().getUrl().startsWith("https://api.xiaomingming.org/")) {
                        try {
                            agentWeb.getWebCreator().getWebView().evaluateJavascript("video", new ValueCallback<String>() {
                                @Override
                                public void onReceiveValue(String value) {
                                    String video_url = value.substring(1, value.length() - 1); // 视频链接截取
                                    ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                                    ClipData clipData = ClipData.newPlainText("imomoe_videourl", video_url);
                                    clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                                    Toast.makeText(ImomoeViewActivity.this, "已复制视频链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
                                }
                            });
                        } catch (Exception e) {
                            Toast.makeText(ImomoeViewActivity.this, "提取视频链接失败", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(ImomoeViewActivity.this, "请先提取播放器", Toast.LENGTH_SHORT).show();
                    }
                }
                return true;
            }
        });

    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            if (!toolbarHint) {
                Toast.makeText(ImomoeViewActivity.this, "点击页面右上角图标可以执行更多操作，包括复制视频直链等。", Toast.LENGTH_LONG).show();
                if (agentWeb.getWebCreator().getWebView().getUrl().startsWith("http://www.imomoe.live/player/")) {
                    try {
                        agentWeb.getWebCreator().getWebView().evaluateJavascript("javascript:document.getElementById(\"play2\").src;", new ValueCallback<String>() {
                            @Override
                            public void onReceiveValue(String value) {
                                String player_url = value.substring(1, value.length() - 1); // 播放器链接截取
                                agentWeb.getUrlLoader().loadUrl(player_url); // 设置链接到 WebView
                            }
                        });
                    } catch (Exception e) {
                        Toast.makeText(ImomoeViewActivity.this, "提取播放器失败", Toast.LENGTH_SHORT).show();
                        Log.e("imomoe_dump_player", e.toString());
                    }
                }
                toolbarHint = true;
            }
        }
    };

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.imomoe_dump_video, menu);
        return true;
    }

}
