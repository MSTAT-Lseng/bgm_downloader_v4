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
        builder.setTitle("免广告搜索次数");
        builder.setMessage("每次搜索不用观看弹窗广告的搜索次数，如果剩余搜索次数为0，您可以完成一个广告任务来免费增加免广告搜索次数。");
        builder.setCancelable(true);
        if (getAvailableCount(activity) == 0) {
            builder.setPositiveButton("完成任务", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    AdvertiseShower.showRewardVideoADCountReward(activity, 10, 10); // 调用广告任务
                }
            });
        }
        builder.setNegativeButton("知道了", new DialogInterface.OnClickListener() {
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
        builder.setTitle("免广告搜索");
        builder.setMessage("您可以完成一个广告任务获得一定的免每次弹窗广告搜索次数。");
        builder.setCancelable(false);
        builder.setPositiveButton("完成任务", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                AdvertiseShower.showRewardVideoADCountReward(activity, 10, 10); // 调用广告任务

            }
        });
        builder.setNegativeButton("暂时不了", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                AdvertiseShower.showSuperHalfUnifiedInterstitialAD(activity);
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
