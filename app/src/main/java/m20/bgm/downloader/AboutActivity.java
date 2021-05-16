package m20.bgm.downloader;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.google.gson.Gson;

import java.io.IOException;

import m20.bgm.downloader.utils.ApplicationCheck;
import m20.bgm.downloader.utils.ApplicationCheckJSONUtils;
import m20.bgm.downloader.utils.IntentUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class AboutActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 返回主页面
            }
        });

        // 设置版本
        ((TextView) findViewById(R.id.app_version)).setText("Version " + Config.appVersion);
        // 设置版权
        ((TextView) findViewById(R.id.app_copyright)).setText(Config.copyright);
        // 打开隐私声明
        ((TextView) findViewById(R.id.app_private_info)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AboutActivity.this, BrowserActivity.class).putExtra("title", "隐私声明").putExtra("url", "http://b.mstat.top/bgm_downloader/private")); // 打开隐私声明
            }
        });

        // 提示第三方库
        ((LinearLayout) findViewById(R.id.about_use_package)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ShowPackage(AboutActivity.this);
            }
        });

        // 检查更新
        ((LinearLayout) findViewById(R.id.check_update)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AboutActivity.this, "正在检查更新...", Toast.LENGTH_SHORT).show(); // 提示正在加载
                ApplicationCheck.checkUpd(AboutActivity.this); // 检查更新
            }
        });
    }

    public void ShowPackage(Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = View.inflate(context, R.layout.dialog_package_use, null);
        builder.setTitle("使用的第三方库");
        builder.setView(dialogView);
        builder.setCancelable(true);
        builder.setPositiveButton("关闭", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }
}
