package m20.bgm.downloader.utils.advertise;

import android.app.Activity;
import android.content.Context;

import java.io.File;

import m20.bgm.downloader.utils.FileUtils;

public class StartTimesCounter {

    public static int getStartTimes(Context context) {
        int times = 0;

        if (FileUtils.FileExists(FileUtils.getInternalFilesDirectory(context) + "static_files/start_times.txt")) {
            times = Integer.parseInt(FileUtils.getFileContent(new File(FileUtils.getInternalFilesDirectory(context) + "static_files/start_times.txt")).replace("\n", ""));
            writeStartTimes(context, times + 1); // 增加本次启动次数
            times = times + 1;
        } else {
            // 首次启动
            writeStartTimes(context, 1);
            times = 1;
        }

        return times;
    }

    private static void writeStartTimes(Context context, int times) {

        // delete exist times files.
        FileUtils.clearCacheFile(context, "static_files/start_times.txt", FileUtils.getInternalFilesDirectory(context));
        // write times files.
        FileUtils.writeDataToFile(times + "", FileUtils.getInternalFilesDirectory(context), "static_files/start_times.txt");
    }

}
