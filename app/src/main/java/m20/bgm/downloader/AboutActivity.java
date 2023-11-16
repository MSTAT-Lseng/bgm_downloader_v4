package m20.bgm.downloader;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.activities.UpdateLogActivity;
import m20.bgm.downloader.settings.SettingsInfo;
import m20.bgm.downloader.utils.ApplicationCheck;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.UIUtils;

public class AboutActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.black));
        } else {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.white));
            UIUtils.setStatusBarFontIconDark(this);
        }

        ((ImageView) findViewById(R.id.main_toolbar_back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        // 设置版本
        if (Config.isTestVersionType) {
            // 测试版
            ((TextView) findViewById(R.id.app_version)).setText("Version " + Config.appVersion + "（" + Config.testAppVersion + " 测试版）");
        } else {
            ((TextView) findViewById(R.id.app_version)).setText("Version " + Config.appVersion);
        }

        // 加入测试版计划状态：
        if (SettingsInfo.getJoinTestProgram(AboutActivity.this)) {
            ((TextView) findViewById(R.id.checkupd_en)).setText("Check for updates （已加入测试版体验计划）");
        } else {
            ((TextView) findViewById(R.id.checkupd_en)).setText("Check for updates （未加入测试版体验计划）");
        }

        // 设置版权
        ((TextView) findViewById(R.id.app_copyright)).setText(Config.copyright);
        // 显示包类型
        final int[] packageTypeShow = {0};
        ((TextView) findViewById(R.id.app_copyright)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 点击三次显示
                if (packageTypeShow[0] == 2) {
                    Toast.makeText(AboutActivity.this, "packageType: " + Config.packageType, Toast.LENGTH_SHORT).show(); // 显示包类型
                } else {
                    packageTypeShow[0] = packageTypeShow[0] + 1; // 增加次数
                }
            }
        });
        // 打开隐私声明
        ((TextView) findViewById(R.id.app_private_info)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String darkFlag = "";
                if (UIUtils.isDarkMode(AboutActivity.this)) {
                    darkFlag = "?style=dark";
                }
                startActivity(new Intent(AboutActivity.this, BrowserActivity.class).putExtra("title", "隐私声明").putExtra("url", "http://b.mstat.top/bgm_downloader/private" + darkFlag)); // 打开隐私声明
            }
        });

        // 当前版本更新日志
        ((LinearLayout) findViewById(R.id.update_log)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AboutActivity.this, UpdateLogActivity.class)); // 打开当前版本更新日志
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

        // 打开博客
        ((TextView) findViewById(R.id.app_open_website)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                IntentUtils.openUrl(Config.blogWebsite, AboutActivity.this);
            }
        });

        // 哔哩哔哩
        ((TextView) findViewById(R.id.app_open_bilibili)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                IntentUtils.openUrl(Config.bilibiliUserURL, AboutActivity.this);
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 背景颜色

            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));

            ((TextView) findViewById(R.id.app_name)).setTextColor(getResources().getColor(R.color.grey_300)); // App名称
            ((TextView) findViewById(R.id.app_version)).setTextColor(getResources().getColor(R.color.grey_500)); // App 版本

            ((TextView) findViewById(R.id.app_use_lib)).setTextColor(getResources().getColor(R.color.grey_400)); // App 使用的第三方库
            ((TextView) findViewById(R.id.app_use_lib_en)).setTextColor(getResources().getColor(R.color.grey_600)); // App 使用的第三方库英文

            ((TextView) findViewById(R.id.checkupd)).setTextColor(getResources().getColor(R.color.grey_400)); // 检查更新
            ((TextView) findViewById(R.id.checkupd_en)).setTextColor(getResources().getColor(R.color.grey_600)); // 检查更新英文

            ((TextView) findViewById(R.id.updlog)).setTextColor(getResources().getColor(R.color.grey_400)); // 当前版本更新日志

            ((LinearLayout) findViewById(R.id.main_hr_1)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线1
            ((LinearLayout) findViewById(R.id.main_hr_2)).setBackgroundColor(getResources().getColor(R.color.grey_800)); // 分割线2

            ((TextView) findViewById(R.id.app_private_info)).setTextColor(getResources().getColor(R.color.blue_grey_400)); // 隐私声明
            ((TextView) findViewById(R.id.app_open_website)).setTextColor(getResources().getColor(R.color.blue_grey_400)); // 隐私声明
            ((TextView) findViewById(R.id.app_open_bilibili)).setTextColor(getResources().getColor(R.color.blue_grey_400)); // 隐私声明
        }
    }

    public void ShowPackage(Context context) {
        AlertDialog.Builder builder;
        if (UIUtils.isDarkMode(AboutActivity.this)) {
            builder = new AlertDialog.Builder(AboutActivity.this, R.style.Theme_MaterialComponents_DayNight_Dialog_Alert);
        } else {
            builder = new AlertDialog.Builder(AboutActivity.this);
        }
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
        if (UIUtils.isDarkMode(AboutActivity.this)) {
            ((TextView) dialogView.findViewById(R.id.okhttp)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.okhttp_info)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) dialogView.findViewById(R.id.gson)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.gson_info)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) dialogView.findViewById(R.id.xutils)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.xutils_info)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) dialogView.findViewById(R.id.jsoup)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.jsoup_info)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) dialogView.findViewById(R.id.flexboxlayout)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.flexboxlayout_info)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) dialogView.findViewById(R.id.agentweb)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.agentweb_info)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) dialogView.findViewById(R.id.uapp)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.uapp_info)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) dialogView.findViewById(R.id.banner)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.banner_info)).setTextColor(getResources().getColor(R.color.grey_600));

            ((TextView) dialogView.findViewById(R.id.glide_img)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) dialogView.findViewById(R.id.glide_info)).setTextColor(getResources().getColor(R.color.grey_600));
        }
    }
}
