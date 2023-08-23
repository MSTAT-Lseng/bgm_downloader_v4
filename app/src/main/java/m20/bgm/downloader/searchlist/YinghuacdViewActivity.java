package m20.bgm.downloader.searchlist;

import android.content.Intent;
import android.graphics.Bitmap;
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

import java.io.ByteArrayInputStream;
import java.util.Date;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.module_scriptor.ModuleOpener;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.ContentPlayerActivity;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.ResourceTrackerActivity;

public class YinghuacdViewActivity extends AppCompatActivity {

    private static String $url, $videoRecord;
    public static boolean $trackerHint = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        $url = getIntent().getStringExtra("url");

        setContentView(R.layout.activity_yinghuacd_view);
        setSupportActionBar(findViewById(R.id.main_toolbar));
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        }); // 标题栏返回按钮设置

        AgentWeb agentWeb = AgentWeb.with(YinghuacdViewActivity.this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go($url);

        // 开启调试，可选择关闭
        // 调试教程可前往 https://www.jianshu.com/p/f3606a1a1c87 查看。
        agentWeb.getWebCreator().getWebView().setWebContentsDebuggingEnabled(true);

        ((Toolbar) findViewById(R.id.main_toolbar)).setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.KITKAT)
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                // 视频抓取跳转
                if ($videoRecord.equals("")) {
                    Toast.makeText(YinghuacdViewActivity.this, "暂未抓取到视频资源", Toast.LENGTH_SHORT).show();
                } else {
                    startActivity(new Intent(YinghuacdViewActivity.this, ResourceTrackerActivity.class).putExtra("tracker_data", $videoRecord));
                }
                return true;
            }
        });

    }

    private WebViewClient mWebViewClient = new WebViewClient() {

        // 待完善内容：限制页面跳转次数，防止跳转到其他页面。（非只有两个页面组成的搜索源模块）

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);

            // 跳转到实际播放器
            if (url.contains("yinghua")) {
                view.loadUrl("javascript:window.location.href = document.getElementsByTagName('iframe')[0].src;");
            }

        }

        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {

            // 拦截视频资源
            String tasked_link = request.getUrl().toString();
            tasked_link = taskURL(tasked_link);

            String mediaTracker = "mp4,flv,f4v,webm,m4v,mov,rmvb,wmv,avi,mpeg,ts,mkv,flc,m3u8";
            String[] mediaTrackerList = mediaTracker.split(",");

            for (int i = 0; i < mediaTrackerList.length; i++) {
                if (tasked_link.endsWith("." + mediaTrackerList[i])) {
                    $videoRecord = $videoRecord + request.getUrl().toString() + "{bgd_mime_type}" + mediaTrackerList[i] + "{bgd_res_time}" + new Date() + "{bgd_tracker_split}";
                    if (!$trackerHint) {
                        YinghuacdViewActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(YinghuacdViewActivity.this, "截取到视频资源，点击右上角箭头图标查看详细链接", Toast.LENGTH_LONG).show();
                            }
                        });
                        $trackerHint = true;
                    }
                }
            }

            return super.shouldInterceptRequest(view, request);
        }
    };

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.common_onlinevideo_player_dump_video, menu);
        return true;
    }

    private static String taskURL(String url) {
        String tasked_link = url;
        if (tasked_link.contains("#")) {
            tasked_link = tasked_link.split("#")[0]; // 切掉锚点；
        }
        if (tasked_link.contains("?")) {
            tasked_link = tasked_link.split("\\?")[0]; // 切掉get；
        }
        return tasked_link;
    }

}
