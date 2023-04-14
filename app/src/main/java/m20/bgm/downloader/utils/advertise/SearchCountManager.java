package m20.bgm.downloader.utils.advertise;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;

import androidx.appcompat.app.AlertDialog;

import java.io.File;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.FileUtils;
import m20.bgm.downloader.utils.UIUtils;

public class SearchCountManager {

    public static int getAvailableCount(Context context) {
        int count = 0;

        if (FileUtils.FileExists(FileUtils.getInternalFilesDirectory(context) + "static_files/search_count_available.txt")) {
            count = Integer.parseInt(FileUtils.getFileContent(new File(FileUtils.getInternalFilesDirectory(context) + "static_files/search_count_available.txt")).replace("\n", ""));
        } else {
            // 首次免费的搜索次数
            writeAvailableCountFile(context, 10);
            count = 10;
        }

        return count;
    }

    public static boolean writeAvailableCount(Context context, int count) {
        writeAvailableCountFile(context, count);
        return true;
    }

    public static void showHintDialog(Activity activity) {
        AlertDialog.Builder builder;
        if (UIUtils.isDarkMode(activity)) {
            builder = new AlertDialog.Builder(activity, R.style.Theme_MaterialComponents_DayNight_Dialog_Alert);
        } else {
            builder = new AlertDialog.Builder(activity);
        }
        builder.setTitle("剩余搜索次数");
        builder.setMessage("当前可用的剩余搜索次数，如果剩余搜索次数为0，那么您需要完成一个广告任务来免费增加搜索次数。");
        builder.setCancelable(true);
        builder.setPositiveButton("知道了", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        AlertDialog dialog = builder.create();
        dialog.show(); // 显示弹窗
    }

    public static void advertiseTask(Activity activity) {
        AlertDialog.Builder builder;
        if (UIUtils.isDarkMode(activity)) {
            builder = new AlertDialog.Builder(activity, R.style.Theme_MaterialComponents_DayNight_Dialog_Alert);
        } else {
            builder = new AlertDialog.Builder(activity);
        }
        builder.setTitle("增加搜索次数");
        builder.setMessage("当前的搜索次数已用光，完成一个广告任务即可免费增加搜索次数。");
        builder.setCancelable(true);
        builder.setPositiveButton("完成任务", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                AdvertiseShower.showRewardVideoAD(activity);

            }
        });
        builder.setNegativeButton("取消", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show(); // 显示弹窗
    }


    private static void writeAvailableCountFile(Context context, int count) {
        // delete exist count files.
        FileUtils.clearCacheFile(context, "static_files/search_count_available.txt", FileUtils.getInternalFilesDirectory(context));
        // write count files.
        FileUtils.writeDataToFile(count + "", FileUtils.getInternalFilesDirectory(context), "static_files/search_count_available.txt");
    }
}
