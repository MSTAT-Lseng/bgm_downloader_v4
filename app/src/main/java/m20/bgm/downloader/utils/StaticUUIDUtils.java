package m20.bgm.downloader.utils;

import android.app.Activity;
import android.content.Context;

import java.io.File;
import java.util.UUID;

public class StaticUUIDUtils {

    public static String getStaticUUID(Context context) {
        String uuid = "";

        if (FileUtils.FileExists(FileUtils.getInternalFilesDirectory(context) + "static_files/uuid.txt")) {
            uuid = FileUtils.getFileContent(new File(FileUtils.getInternalFilesDirectory(context) + "static_files/uuid.txt")).replace("\n", "");
        } else {
            uuid = makeStaticUUID(context);
        }

        return uuid;
    }

    private static String makeStaticUUID(Context context) {
        // use java.util.UUID make UUID String.
        UUID randomUUID = UUID.randomUUID();

        // delete exist UUID String files.
        FileUtils.clearCacheFile(context, "static_files/uuid.txt", FileUtils.getInternalFilesDirectory(context));
        // write UUID String files.
        FileUtils.writeDataToFile(randomUUID.toString(), FileUtils.getInternalFilesDirectory(context), "static_files/uuid.txt");


        // return UUID String.
        return randomUUID.toString();
    }

}
