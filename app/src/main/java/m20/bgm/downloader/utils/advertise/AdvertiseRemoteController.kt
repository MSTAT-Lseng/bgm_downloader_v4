package m20.bgm.downloader.utils.advertise

import android.content.Context
import m20.bgm.downloader.utils.FileUtils
import java.io.File

object AdvertiseRemoteController {

    fun setRemoteShowerStatus(context: Context, status_arg: Boolean) {
        if (status_arg) {
            writeRemoteStatus(context, "true")
        } else {
            writeRemoteStatus(context, "false")
        }
    }

    fun getRemoteShowerStatus(context: Context): Boolean {
        if (FileUtils.FileExists(
                FileUtils.getInternalFilesDirectory(
                    context
                ) + "static_files/ad_remote_status.txt"
            )
        ) {
            val file_status = FileUtils.getFileContent(
                File(
                    FileUtils.getInternalFilesDirectory(context) + "static_files/ad_remote_status.txt"
                )
            ).replace("\n", "")

            return file_status == "true"
        } else {
            return false
        }
    }

    private fun writeRemoteStatus(context: Context, status: String) {

        // delete exist times files.
        FileUtils.clearCacheFile(
            context,
            "static_files/ad_remote_status.txt",
            FileUtils.getInternalFilesDirectory(context)
        )
        // write times files.
        FileUtils.writeDataToFile(
            status + "",
            FileUtils.getInternalFilesDirectory(context),
            "static_files/ad_remote_status.txt"
        )

    }

}