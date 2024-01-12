package m20.bgm.downloader.v4.component;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;

public class Download {
    public static void downloadFile(Context context, String fileUrl, String fileName, String description) {
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(fileUrl));
        // 3 = NETWORK_WIFI | NETWORK_MOBILE：Wi-Fi 与移动数据均允许下载
        request.setAllowedNetworkTypes(3);
        request.setTitle(removeSpecialCharacters(fileName));
        request.setDescription(description);
        // 1 = VISIBILITY_VISIBLE_NOTIFY_COMPLETED：下载中显示、完成后发通知
        request.setNotificationVisibility(1);
        // 落到公共 Download 目录；文件名与标题都先经 removeSpecialCharacters 清洗
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, removeSpecialCharacters(fileName));
        ((DownloadManager) context.getSystemService("download")).enqueue(request);
    }

    // 文件名清洗：仅保留字母、数字、空白、点号、中日韩汉字与方括号，避免非法文件名
    public static String removeSpecialCharacters(String str) {
        return str.replaceAll("[^a-zA-Z0-9\\s.\\u4e00-\\u9fa5\\[\\]]", "");
    }
}
