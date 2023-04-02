package m20.bgm.downloader.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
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
import androidx.appcompat.app.AlertDialog;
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
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.StaticUUIDUtils;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.advertise.SearchCountManager;

public class AdvertiseTaskShowerActivity extends AppCompatActivity {

    private static AgentWeb agentWeb;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_advertise_task_shower);
        setSupportActionBar(findViewById(R.id.main_toolbar));
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

         agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go("http://b.mstat.top/bgmdown_webapp/advertise/index.php?uuid=" + StaticUUIDUtils.getStaticUUID(this));

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏
            ((LinearLayout) findViewById(R.id.agentweb)).setBackgroundColor(getResources().getColor(R.color.grey_900));
        }

        ((Toolbar) findViewById(R.id.main_toolbar)).setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.KITKAT)
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                AlertDialog.Builder builder;
                if (UIUtils.isDarkMode(AdvertiseTaskShowerActivity.this)) {
                    builder = new AlertDialog.Builder(AdvertiseTaskShowerActivity.this, R.style.Theme_MaterialComponents_DayNight_Dialog_Alert);
                } else {
                    builder = new AlertDialog.Builder(AdvertiseTaskShowerActivity.this);
                }
                builder.setTitle("如果您无法加载广告任务页面");
                builder.setMessage("请先点击下面的“解决方法”按钮以获取解决方案。\n\n您的UUID：" + StaticUUIDUtils.getStaticUUID(AdvertiseTaskShowerActivity.this));
                builder.setCancelable(true);
                builder.setPositiveButton("解决方法", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        IntentUtils.openUrl("https://docs.qq.com/doc/DTmtZUWxtb0dpaXlU", AdvertiseTaskShowerActivity.this);
                    }
                });
                builder.setNegativeButton("输入奖励码", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        agentWeb.getUrlLoader().loadUrl("file:///android_asset/advertise_code_cert.html?uuid=" + StaticUUIDUtils.getStaticUUID(AdvertiseTaskShowerActivity.this));
                    }
                });
                builder.setNeutralButton("复制UUID", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        ClipboardManager  cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        // 创建普通字符型ClipData
                        ClipData mClipData = ClipData.newPlainText("Label", StaticUUIDUtils.getStaticUUID(AdvertiseTaskShowerActivity.this));
                        // 将ClipData内容放到系统剪贴板里。
                        cm.setPrimaryClip(mClipData);
                        Toast.makeText(AdvertiseTaskShowerActivity.this, "UUID复制完毕", Toast.LENGTH_SHORT).show();
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show(); // 显示弹窗
                return true;
            }
        });

    }

    private WebViewClient mWebViewClient = new WebViewClient() {

        // 待完善内容：限制页面跳转次数，防止跳转到其他页面。（非只有两个页面组成的搜索源模块）

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);

            if (url.startsWith("http://example.com/")) {
                if (url.contains("get_task_count")) {
                    String count = url.substring(url.indexOf("?count_num=") + "?count_num=".length());
                    int count_int = Integer.parseInt(count);
                    SearchCountManager.writeAvailableCount(AdvertiseTaskShowerActivity.this, count_int);
                    Toast.makeText(AdvertiseTaskShowerActivity.this, "已经获得" + count_int + "次搜索次数", Toast.LENGTH_SHORT).show();
                } else if (url.contains("get_free_count")) {
                    String count = url.substring(url.indexOf("?count=") + "?count=".length(), url.indexOf("&times="));
                    int count_int = Integer.parseInt(count);
                    SearchCountManager.writeAvailableCount(AdvertiseTaskShowerActivity.this, count_int);
                    Toast.makeText(AdvertiseTaskShowerActivity.this, "已经获得" + count_int + "次搜索次数", Toast.LENGTH_SHORT).show();
                }
                finish();
            }

        }

    };

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.advertise_task_hint, menu);
        return super.onCreateOptionsMenu(menu);
    }
}
