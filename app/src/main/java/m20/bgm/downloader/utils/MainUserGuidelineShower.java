package m20.bgm.downloader.utils;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.appcompat.app.AlertDialog;

import m20.bgm.downloader.BrowserActivity;

public class MainUserGuidelineShower {

    public static void showUserGuideline(Activity activity) {
        // 获取是否是第一次打开软件
        SharedPreferences sharedPreferences = activity.getSharedPreferences("app_flags", activity.MODE_PRIVATE);
        final boolean[] isFirstOpenApplication = {sharedPreferences.getBoolean("first_open", true)};
        if (isFirstOpenApplication[0]) {
            // 打开新手指引
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            builder.setTitle("新手指引");
            builder.setMessage("是否查看新手指引，帮助您更快上手软件");
            builder.setPositiveButton("查看", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    activity.startActivity(new Intent(activity, BrowserActivity.class).putExtra("url", "file:///android_asset/user_guideline.htm").putExtra("title", "新手指引"));
                }
            });
            builder.setNegativeButton("不用了", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            AlertDialog dialog = builder.create();
            dialog.show(); // 显示弹窗

            // 设置不是第一次打开了
            SharedPreferences.Editor editor = sharedPreferences.edit();
            //步骤3：将获取过来的值放入文件
            editor.putBoolean("first_open", false);
            //步骤4：提交
            editor.commit();
        }
    }

    public static boolean isFirstActionSearch(Activity activity) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("app_flags", activity.MODE_PRIVATE);
        final boolean[] isFirstOpenApplication = {sharedPreferences.getBoolean("first_search", true)};
        return isFirstOpenApplication[0];
    }

    public static void showSearchNetworkHint(Activity activity) {
        // 获取是否是第一次进行搜索
        SharedPreferences sharedPreferences = activity.getSharedPreferences("app_flags", activity.MODE_PRIVATE);
        // 打开新手指引
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("搜索提示");
        builder.setMessage("由于国内网络环境不一，某些搜索源可能使用国内网络无法访问，此时建议尝试使用魔法上网来进行搜索。");
        builder.setNegativeButton("知道了", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show(); // 显示弹窗

        // 设置不是第一次打开了
        SharedPreferences.Editor editor = sharedPreferences.edit();
        //步骤3：将获取过来的值放入文件
        editor.putBoolean("first_search", false);
        //步骤4：提交
        editor.commit();
    }
}


