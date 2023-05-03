package m20.bgm.downloader.utils.advertise

import android.content.Context
import m20.bgm.downloader.utils.FileUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

object AdvertiseShowerManager {
    // 获取是否显示广告
    // true 显示广告，false 不显示广告
    fun getADShowerStatus(context: Context?): Boolean {
        return if (FileUtils.FileExists(
                FileUtils.getInternalFilesDirectory(
                    context
                ) + "static_files/ad_disabled_date.txt"
            )
        ) {

            //SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            val dataDate = getDisabledADDate(context)
            val currentDate = Date()

            // 检查免广告时间是否是当前时间之后
            if (dataDate.year < currentDate.year) {
                // 年份过期
                true
            } else  // 日期过期
                if (dataDate.month < currentDate.month) {
                    // 月份过期
                    true
                } else dataDate.day <= currentDate.day
        } else {
            true
        }
    }

    // 获取免广告截止日期
    fun getDisabledADDate(context: Context?): Date {
        return if (FileUtils.FileExists(
                FileUtils.getInternalFilesDirectory(
                    context
                ) + "static_files/ad_disabled_date.txt"
            )
        ) {
            val dateMillis = FileUtils.getFileContent(
                File(
                    FileUtils.getInternalFilesDirectory(context) + "static_files/ad_disabled_date.txt"
                )
            ).replace("\n", "").toLong()
            Date(dateMillis)
        } else {
            Date(System.currentTimeMillis() - 86400000L)
        }
    }

    // 添加免广告截止日期，传入增加的天数
    fun addDisabledADDate(context: Context, addDays: Int): Boolean {
        if (FileUtils.FileExists(FileUtils.getInternalFilesDirectory(context) + "static_files/ad_disabled_date.txt")) {
            val dateMillis =
                FileUtils.getFileContent(File(FileUtils.getInternalFilesDirectory(context) + "static_files/ad_disabled_date.txt"))
                    .replace("\n", "").toLong()

            val dataDate = Date(dateMillis)
            val currentDate = Date()

            // 检查免广告时间是否是当前时间之后
            if (dataDate.year < currentDate.year) {
                // 年份过期
                writeCurrentAvailableDate(context, addDays)
            } else if (dataDate.month < currentDate.month) {
                // 月份过期
                writeCurrentAvailableDate(context, addDays)
            } else if (dataDate.day < currentDate.day) {
                // 日期过期
                writeCurrentAvailableDate(context, addDays)
            } else {
                writeAvailableADStatusDate(
                    context,
                    (dateMillis + addDays * 86400000L).toString() + ""
                )
            }
        } else {
            // 以当前时间为基准
            writeCurrentAvailableDate(context, addDays)
        }
        return true
    }

    // 以当前时间为基准写入免广告时间
    private fun writeCurrentAvailableDate(context: Context, addDays: Int) {
        writeAvailableADStatusDate(
            context,
            (System.currentTimeMillis() + addDays * 86400000L).toString() + ""
        ) // 写入时间
    }

    private fun writeAvailableADStatusDate(context: Context, data: String) {
        // delete exist data files.
        FileUtils.clearCacheFile(
            context,
            "static_files/ad_disabled_date.txt",
            FileUtils.getInternalFilesDirectory(context)
        )
        // write data files.
        FileUtils.writeDataToFile(
            data,
            FileUtils.getInternalFilesDirectory(context),
            "static_files/ad_disabled_date.txt"
        )
    }
}