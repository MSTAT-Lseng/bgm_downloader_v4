package m20.bgm.downloader.v4;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import java.io.IOException;
import m20.bgm.downloader.v4.component.AnnouncementUtils;
import m20.bgm.downloader.v4.component.UI;
import m20.bgm.downloader.v4.component.URL;
import m20.bgm.downloader.v4.component.UpdateChecker;
import m20.bgm.downloader.v4.databinding.ActivityMainBinding;
import m20.bgm.downloader.v4.manager.SettingsManager;
import m20.bgm.downloader.v4.update.UpdateInfo;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

// 主页面：底部导航 + 启动时异步检查更新与拉取公告，逻辑都放在 onCreate
public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding activityMainBindingInflate = ActivityMainBinding.inflate(getLayoutInflater());
        this.binding = activityMainBindingInflate;
        setContentView(activityMainBindingInflate.getRoot());
        AppBarConfiguration appBarConfigurationBuild = new AppBarConfiguration.Builder(R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_notifications).build();
        NavController navControllerFindNavController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupActionBarWithNavController(this, navControllerFindNavController, appBarConfigurationBuild);
        NavigationUI.setupWithNavController(this.binding.navView, navControllerFindNavController);
        // 使用底部导航，顶栏由各 Fragment 自己提供，这里整体隐藏默认 ActionBar
        // 空安全检查：MD3 主题默认无 ActionBar，直接 requireNonNull 会 NPE 闪退
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.hide();
        }
        if (!UI.isNightMode(this)) {
            getWindow().getDecorView().setSystemUiVisibility(8192);
        }
        // 状态栏/导航栏图标明暗随主题切换：深色主题用浅色图标，浅色主题用深色图标
        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (insetsController != null) {
            insetsController.setAppearanceLightStatusBars(!UI.isNightMode(this));
            insetsController.setAppearanceLightNavigationBars(!UI.isNightMode(this));
        }
        SettingsManager settingsManager = new SettingsManager(this);
        // 自动更新开关默认开；检查失败仅 Toast，不阻断进入应用
        if (settingsManager.getValue("auto_check_update", "true").equals("true")) {
            new UpdateChecker(this, new UpdateChecker.UpdateListener() {
                @Override
                public void onNoUpdateAvailable() {
                }

                @Override
                public void onUpdateAvailable(UpdateInfo updateInfo) {
                    String version = updateInfo.getVersion();
                    String changelog = updateInfo.getChangelog();
                    final String downloadUrl = updateInfo.getDownloadUrl();
                    final boolean zIsForceUpdate = updateInfo.isForceUpdate();
                    // 强制更新时禁止点外部/返回键取消，且不提供"稍后再说"
                    AlertDialog.Builder cancelable = new AlertDialog.Builder(MainActivity.this).setCancelable(!zIsForceUpdate);
                    cancelable.setTitle(((Object) MainActivity.this.getResources().getText(R.string.find_new_version)) + " " + version);
                    cancelable.setMessage(changelog);
                    cancelable.setPositiveButton(MainActivity.this.getResources().getText(R.string.download_current), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // 用系统浏览器打开下载链接；强制更新点下载即退出应用
                            MainActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(downloadUrl)));
                            if (zIsForceUpdate) {
                                MainActivity.this.finish();
                            }
                        }
                    });
                    cancelable.create().show();
                }

                @Override
                public void onCheckError() {
                    MainActivity mainActivity = MainActivity.this;
                    Toast.makeText(mainActivity, mainActivity.getResources().getText(R.string.check_update_error), 0).show();
                }
            }).checkForUpdates();
        }
        // 公告与更新检查并行发起；伪装成通用 UA，绕过服务端对默认 OkHttp UA 的拦截
        new OkHttpClient().newCall(new Request.Builder().url(URL.noticeV4).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new NoticeCallback(settingsManager));
    }

    // 公告回调：按 id 记录已读状态，同一公告只弹一次
    class NoticeCallback implements Callback {
        final SettingsManager val$settingsManager;

        @Override
        public void onFailure(Call call, IOException e) {
        }

        NoticeCallback(final SettingsManager val$settingsManager) {
            this.val$settingsManager = val$settingsManager;
        }

        @Override
        public void onResponse(Call call, Response response) throws IOException {
            try {
                final String strString = response.body().string();
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        AnnouncementUtils announcementUtils = new AnnouncementUtils(strString);
                        String title = announcementUtils.getTitle();
                        final int id = announcementUtils.getId();
                        String content = announcementUtils.getContent();
                        String buttonText = announcementUtils.getButtonText();
                        final String buttonLink = announcementUtils.getButtonLink();
                        // notice_<id> 标记已读，避免每次启动重复弹窗
                        if (NoticeCallback.this.val$settingsManager.getValue("notice_" + id, "").equals("read")) {
                            return;
                        }
                        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                        builder.setTitle(title);
                        builder.setMessage(content);
                        // 正/负按钮都标记已读，区别只是正按钮会打开公告链接
                        builder.setPositiveButton(buttonText, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                MainActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(buttonLink)));
                                NoticeCallback.this.val$settingsManager.saveValue("notice_" + id, "read");
                            }
                        });
                        builder.setNegativeButton(MainActivity.this.getResources().getText(R.string.i_know), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                NoticeCallback.this.val$settingsManager.saveValue("notice_" + id, "read");
                            }
                        });
                        builder.create().show();
                    }
                });
            } catch (Exception unused) {
            }
        }
    }
}
