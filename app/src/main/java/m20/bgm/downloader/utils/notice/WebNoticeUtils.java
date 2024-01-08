package m20.bgm.downloader.utils.notice;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.Gson;

import org.jsoup.Jsoup;

import java.io.IOException;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.MainActivity;
import m20.bgm.downloader.utils.ApplicationCheckJSONUtils;
import m20.bgm.downloader.utils.IntentUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class WebNoticeUtils {
    // 软件公告类
    public static int Notice_JSON_Version = 1; // 兼容的公告 JSON 版本

    // 请求显示公告，传参 Activity
    public static void showNotice(Activity activity) {
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(Config.appNoticeUrl).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    final String data = response.body().string(); // 获取的数据

                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                Gson gson = new Gson();
                                WebNoticeJSONUtils webNoticeJSONUtils = gson.fromJson(data, WebNoticeJSONUtils.class); // 解析 JSON

                                // 判断是否开启通知功能
                                if (webNoticeJSONUtils.getNotice_enabled()) {
                                    // 判断 JSON 版本
                                    if (webNoticeJSONUtils.getJson_version() == Notice_JSON_Version) {
                                        // 读取获取的通知是否已读
                                        SharedPreferences sharedPreferences = activity.getSharedPreferences("notice_sp", activity.MODE_PRIVATE);
                                        final boolean[] ifReaded = {sharedPreferences.getBoolean("read_" + webNoticeJSONUtils.getNotice_id(), false)}; // 搜索已读记录
                                        final boolean[] ifMustViewisOpened = {sharedPreferences.getBoolean("read_once_" + webNoticeJSONUtils.getNotice_id(), false)}; // 必须浏览一次是否浏览了

                                        // 通知未读
                                        if (!ifReaded[0]) {
                                            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                                            builder.setTitle(webNoticeJSONUtils.getNotice_title());
                                            if (webNoticeJSONUtils.getMust_view_once()) {
                                                builder.setMessage(webNoticeJSONUtils.getNotice_content() + "\n\n该通知要求您必须查看一次。");
                                            } else {
                                                builder.setMessage(webNoticeJSONUtils.getNotice_content());
                                            }
                                            // 是否必须查看一次
                                            if (webNoticeJSONUtils.getMust_view_once()) {
                                                builder.setCancelable(false);
                                            } else {
                                                builder.setCancelable(true);
                                            }
                                            if (webNoticeJSONUtils.getNotice_enabled_button()) {
                                                builder.setPositiveButton(webNoticeJSONUtils.getNotice_button_text(), new DialogInterface.OnClickListener() {
                                                    @Override
                                                    public void onClick(DialogInterface dialog, int which) {
                                                        if (webNoticeJSONUtils.getMust_view_once()) {
                                                            // 必须浏览一次设置已经浏览完毕
                                                            //步骤2： 实例化SharedPreferences.Editor对象
                                                            SharedPreferences.Editor editor = sharedPreferences.edit();
                                                            //步骤3：将获取过来的值放入文件
                                                            editor.putBoolean("read_once_" + webNoticeJSONUtils.getNotice_id(), true);
                                                            //步骤4：提交
                                                            editor.commit();

                                                            dialog.dismiss();
                                                        }
                                                        IntentUtils.openUrl(webNoticeJSONUtils.getNotice_button_link(), activity); // 打开链接
                                                    }
                                                });
                                            }
                                            if (webNoticeJSONUtils.getMust_view_once()) {
                                                if (ifMustViewisOpened[0]) {
                                                    builder.setNegativeButton("知道了", new DialogInterface.OnClickListener() {
                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {

                                                            //步骤2： 实例化SharedPreferences.Editor对象
                                                            SharedPreferences.Editor editor = sharedPreferences.edit();
                                                            //步骤3：将获取过来的值放入文件
                                                            editor.putBoolean("read_" + webNoticeJSONUtils.getNotice_id(), true);
                                                            //步骤4：提交
                                                            editor.commit();

                                                            dialog.dismiss();
                                                        }
                                                    });
                                                }
                                            } else {
                                                builder.setNegativeButton("知道了", new DialogInterface.OnClickListener() {
                                                    @Override
                                                    public void onClick(DialogInterface dialog, int which) {

                                                        //步骤2： 实例化SharedPreferences.Editor对象
                                                        SharedPreferences.Editor editor = sharedPreferences.edit();
                                                        //步骤3：将获取过来的值放入文件
                                                        editor.putBoolean("read_" + webNoticeJSONUtils.getNotice_id(), true);
                                                        //步骤4：提交
                                                        editor.commit();

                                                        dialog.dismiss();
                                                    }
                                                });
                                            }
                                            AlertDialog dialog = builder.create();
                                            dialog.show(); // 显示弹窗
                                        }
                                    }
                                }
                            } catch (Exception e) {

                            }

                        }
                    });
                } catch (Exception e) {
                    Log.e("notice_err", e.toString());
                }
            }
        });
    }

    public static void showBackupNotice(Activity activity) {
        OkHttpClient bakNoticeokHttpClient = new OkHttpClient();
        final Request bakNoticerequest = new Request.Builder()
                .url("https://docs.qq.com/doc/DTnp5TUJjS0VnZkNG").removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call bakNoticecall = bakNoticeokHttpClient.newCall(bakNoticerequest);
        bakNoticecall.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String data = response.body().string(); // 获取的数据
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (data.indexOf("<title>") < 0 || data.indexOf("</title>") < 0) return;
                                String info = Jsoup.parse("<p>" + data.substring(data.indexOf("<title>") + "<title>".length(), data.indexOf("</title>")) + "</p>").getElementsByTag("p").first().text();
                                if (!info.equals("备用通知关闭中...")) {
                                    Toast.makeText(activity, info, Toast.LENGTH_LONG).show();
                                }
                            } catch (Exception e) {
                                Log.e("bak_notice_err", e.toString());
                            }
                        }
                    });
                } catch (Exception e) {
                    Log.e("bak_notice_err", e.toString());
                }
            }
        });
    }

}
