package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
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

public class SilisiliViewActivity extends AppCompatActivity {

    boolean toolBarHint = false;
    AgentWeb agentWeb;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_silisili_view);

        String url = getIntent().getStringExtra("url"); // 获取剧集 URL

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
                try {
                    agentWeb.getWebCreator().getWebView().evaluateJavascript("javascript:document.getElementById(\"video\").src", new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {
                            String video_url = value.substring(1, value.length() - 1); // 视频链接截取
                            ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                            ClipData clipData = ClipData.newPlainText("silisili_videourl", video_url);
                            clipboardManager.setPrimaryClip(clipData); // 复制到剪贴板
                            Toast.makeText(SilisiliViewActivity.this, "已复制视频链接到剪贴板", Toast.LENGTH_SHORT).show(); // 提示
                        }
                    });
                } catch (Exception e) {
                    Toast.makeText(SilisiliViewActivity.this, "提取视频链接失败，请联系开发者解决问题", Toast.LENGTH_SHORT).show();
                    Log.e("dump_videourl", e.toString());
                }
                return true;
            }
        });

    }

    private WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            agentWeb.getWebCreator().getWebView().evaluateJavascript("document.getElementsByTagName(\"header\")[0].style.display = 'none';" +
                    "document.getElementById(\"leo-info-tip\").style.display = 'none';" +
                    "document.getElementsByClassName(\"leo-gonggao-body\")[0].style.display = 'none';" +
                    "document.getElementsByClassName(\"leo-mod-title\")[2].style.display = 'none';" +
                    "document.getElementsByClassName(\"leo-po-re leo-bg-a leo-left leo-col-12\")[0].style.display = 'none';" +
                    "document.getElementsByClassName(\"leo-mod leo-left leo-col-12\")[2].style.display = 'none';" +
                    "document.getElementsByClassName(\"leo-mod  leo-col-12\")[3].style.display = 'none';" +
                    "document.getElementsByClassName(\"leo-foot-txt leo-col-12 leo-mt-30 leo-color-e leo-left leo-fs-s\")[0].style.display = 'none';" +
                    "document.getElementsByClassName(\"leo-foot-wrap leo-bg-a leo-po-fi\")[0].style.display = 'none';", new ValueCallback<String>() {
                @Override
                public void onReceiveValue(String value) {
                    // 显示加载好的播放器
                    ((LinearLayout) findViewById(R.id.view_agentweb)).setVisibility(View.VISIBLE);
                }
            });
            if (!toolBarHint) {
                Toast.makeText(SilisiliViewActivity.this, "点击页面右上角图标可以复制可供下载的视频链接", Toast.LENGTH_LONG).show();
                toolBarHint = true;
            }
        }
    };

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.silisili_dump_video, menu);
        return true;
    }
}
