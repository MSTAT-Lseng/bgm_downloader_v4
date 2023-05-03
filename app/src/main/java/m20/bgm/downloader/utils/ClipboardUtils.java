package m20.bgm.downloader.utils;

import android.content.ClipboardManager;
import android.content.Context;
import android.text.TextUtils;

public class ClipboardUtils {

    /**
     * 获取剪切板内容
     *
     * @return
     */
    public static String getClipboardContent(Context context) {
        ClipboardManager manager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);

        if (manager != null) {
            if (manager.hasPrimaryClip() && manager.getPrimaryClip().getItemCount() > 0) {
                CharSequence addedText = manager.getPrimaryClip().getItemAt(0).getText();

                String addedTextString = String.valueOf(addedText);

                if (!TextUtils.isEmpty(addedTextString)) {
                    return addedTextString;
                }
            }
        }

        return "";
    }

}
