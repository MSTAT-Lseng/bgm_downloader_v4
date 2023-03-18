package m20.bgm.downloader.utils.advertise;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import org.xutils.x;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.FileUtils;
import m20.bgm.downloader.utils.IntentUtils;
import m20.bgm.downloader.utils.StaticUUIDUtils;
import m20.bgm.downloader.utils.UIUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class SearchCountManager {

    public static int getAvailableCount(Context context) {
        int count = 0;

        if (FileUtils.FileExists(FileUtils.getInternalFilesDirectory(context) + "static_files/search_count_available.txt")) {
            count = Integer.parseInt(FileUtils.getFileContent(new File(FileUtils.getInternalFilesDirectory(context) + "static_files/search_count_available.txt")).replace("\n", ""));
        } else {
            // 首次免费的搜索次数
            writeAvailableCountFile(context, 15);
            count = 15;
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

                Toast.makeText(activity, "正在请求广告...", Toast.LENGTH_SHORT).show();

                String uuid = StaticUUIDUtils.getStaticUUID(activity);
                String config = "http://b.mstat.top/bgmdown_webapp/search_advertise_task_config.php?uuid=" + uuid;
                Log.d("advertise_request", "use uuid " + uuid + " request search_advertise config.");

                OkHttpClient okHttpClient = new OkHttpClient();
                final Request request = new Request.Builder()
                        .url(config).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                        .build();
                Call call = okHttpClient.newCall(request);
                call.enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {

                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {

                                        if (e.toString().contains("UnknownHostException")) {
                                            // 断网情况下打开软件，不增加次数
                                            Toast.makeText(activity, "请检查网络连接。", Toast.LENGTH_SHORT).show();
                                        } else {
                                            // 连接广告服务失败，增加5次。
                                            Toast.makeText(activity, "连接广告服务失败，临时增加5次搜索次数。", Toast.LENGTH_LONG).show();
                                            writeAvailableCount(activity, 15);
                                        }

                                    }
                                });

                            }
                        });
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        try {
                            final String data = response.body().string(); // 获取的数据

                            // 判断是否关闭广告功能
                            if (!data.equals("disable")) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        String taskedData = data.replace("[uuid]", uuid);
                                        ImageView adImageView = (ImageView) activity.findViewById(R.id.main_advertisement_image);

                                        String type = taskedData.substring(taskedData.indexOf("[type]") + "[type]".length(), taskedData.indexOf("[/type]"));
                                        String hint = taskedData.substring(taskedData.indexOf("[hint]") + "[hint]".length(), taskedData.indexOf("[/hint]"));
                                        String link = taskedData.substring(taskedData.indexOf("[url]") + "[url]".length(), taskedData.indexOf("[/url]"));
                                        String time = taskedData.substring(taskedData.indexOf("[time]") + "[time]".length(), taskedData.indexOf("[/time]"));
                                        String count = taskedData.substring(taskedData.indexOf("[count]") + "[count]".length(), taskedData.indexOf("[/count]"));

                                        if (type.equals("0")) {
                                            // 浏览器广告业务
                                            Toast.makeText(activity, hint, Toast.LENGTH_LONG).show();
                                            IntentUtils.openUrl(link, activity);
                                            writeAvailableCount(activity, Integer.parseInt(count));
                                        } else if (type.equals("1")) {
                                            // 应用内广告业务
                                        }

                                    }
                                });
                            } else {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {

                                        // 关闭广告功能，自动增加15次。
                                        Toast.makeText(activity, "广告渠道已关闭，已为您自动增加15次搜索次数，重新进入搜索页面生效。", Toast.LENGTH_LONG).show();
                                        writeAvailableCount(activity, 15);

                                    }
                                });

                            }

                        } catch (Exception e) {
                            Log.e("advertise_req", "ad_load_err");
                        }
                    }
                });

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
