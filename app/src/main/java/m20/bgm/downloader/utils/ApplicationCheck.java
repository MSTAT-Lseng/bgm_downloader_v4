package m20.bgm.downloader.utils;

import android.app.Activity;
import android.content.DialogInterface;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.Gson;

import java.io.IOException;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.MainActivity;
import m20.bgm.downloader.settings.SettingsInfo;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ApplicationCheck {
    // 检查应用可用性、是否有更新，传参 Activity
    public static void check(Activity activity) {
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(Config.appCheckUrl).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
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
                            Gson gson = new Gson();
                            ApplicationCheckJSONUtils applicationCheckJSONUtils;
                            try {
                                applicationCheckJSONUtils = gson.fromJson(data, ApplicationCheckJSONUtils.class); // 解析 JSON
                            } catch (Exception e) {
                                Log.e("main_check_err", "配置解析失败，跳过检查: " + e);
                                return;
                            }
                            if (applicationCheckJSONUtils == null) {
                                Log.e("main_check_err", "配置为空，跳过检查");
                                return;
                            }

                            //判断应用是否可用
                            if (!applicationCheckJSONUtils.getAvailable()) {
                                Toast.makeText(activity, "软件已被禁用", Toast.LENGTH_LONG).show(); // 提示信息
                                AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                                builder.setTitle("提示");
                                builder.setMessage("软件已被禁用。获取详细信息，请前往 b.mstat.top/bgm_downloader");
                                builder.setCancelable(false);
                                builder.setPositiveButton("我知道了", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        activity.finish();
                                    }
                                });
                                AlertDialog dialog = builder.create();
                                dialog.show(); // 显示弹窗
                                activity.finish(); // 不可用退出应用
                            }

                            // 判断是否有更新
                            // 判断是否加入测试版计划
                            if (SettingsInfo.getJoinTestProgram(activity)) {
                                // 加入了测试版计划
                                OkHttpClient okHttpClient = new OkHttpClient();
                                final Request request = new Request.Builder()
                                        .url(Config.betaVersionUpdateChannel).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                                        .build();
                                Call call = okHttpClient.newCall(request);
                                call.enqueue(new Callback() {
                                    @Override
                                    public void onFailure(Call call, IOException e) {
                                    }

                                    @Override
                                    public void onResponse(Call call, Response response) throws IOException {
                                        final String data = response.body().string(); // 获取的数据

                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                Gson gson = new Gson();
                                                ApplicationCheckBetaJSONUtils applicationCheckBetaJSONUtils;
                                                try {
                                                    applicationCheckBetaJSONUtils = gson.fromJson(data, ApplicationCheckBetaJSONUtils.class); // 解析 JSON
                                                } catch (Exception e) {
                                                    Log.e("main_check_err", "配置解析失败，跳过检查: " + e);
                                                    return;
                                                }
                                                if (applicationCheckBetaJSONUtils == null) {
                                                    Log.e("main_check_err", "配置为空，跳过检查");
                                                    return;
                                                }

                                                // 判断是否有更新
                                                if (applicationCheckBetaJSONUtils.getVersion_code() != Config.appVersionCode) {
                                                    // 不是最新版本，可能是测试版或者正式版
                                                    // 判断测试版或者正式版
                                                    if (applicationCheckBetaJSONUtils.getIs_test_version()) {
                                                        // 测试版
                                                        showUpdate(activity, applicationCheckBetaJSONUtils.getVersion_based() + "（" + applicationCheckBetaJSONUtils.getVersion_name() + " 测试版）", applicationCheckBetaJSONUtils.getVersion_log(), applicationCheckBetaJSONUtils.getDownload_url(), false/* 测试版禁用强制更新 */); // 显示测试版更新信息
                                                    } else {
                                                        // 正式版，获取正式版信息
                                                        if (!applicationCheckJSONUtils.getLatest_version().equals(Config.appVersion)) {
                                                            showUpdate(activity, applicationCheckJSONUtils.getLatest_version(), applicationCheckJSONUtils.getUpdate_log(), applicationCheckJSONUtils.getDownload_url(), applicationCheckJSONUtils.getForce_update()); // 显示更新信息
                                                        }
                                                    }
                                                } else {
                                                }
                                            }
                                        });
                                    }
                                });
                            } else {
                                // 未加入测试版计划，直接检查稳定版更新
                                if (!applicationCheckJSONUtils.getLatest_version().equals(Config.appVersion)) {
                                    showUpdate(activity, applicationCheckJSONUtils.getLatest_version(), applicationCheckJSONUtils.getUpdate_log(), applicationCheckJSONUtils.getDownload_url(), applicationCheckJSONUtils.getForce_update()); // 显示更新信息
                                }
                            }
                        }
                    });
                } catch (Exception e) {
                    Log.e("main_check_err", e.toString());
                }
            }
        });
    }

    // 检查更新，传参 Activity
    public static void checkUpd(Activity activity) {
        if (SettingsInfo.getJoinTestProgram(activity)) {
            // 参加了测试版计划
            OkHttpClient okHttpClient = new OkHttpClient();
            final Request request = new Request.Builder()
                    .url(Config.betaVersionUpdateChannel).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                    .build();
            Call call = okHttpClient.newCall(request);
            call.enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    final String data = response.body().string(); // 获取的数据

                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Gson gson = new Gson();
                            ApplicationCheckBetaJSONUtils applicationCheckBetaJSONUtils;
                            try {
                                applicationCheckBetaJSONUtils = gson.fromJson(data, ApplicationCheckBetaJSONUtils.class); // 解析 JSON
                            } catch (Exception e) {
                                Log.e("main_check_err", "配置解析失败，跳过检查: " + e);
                                return;
                            }
                            if (applicationCheckBetaJSONUtils == null) {
                                Log.e("main_check_err", "配置为空，跳过检查");
                                return;
                            }

                            // 判断是否有更新
                            if (applicationCheckBetaJSONUtils.getVersion_code() != Config.appVersionCode) {
                                // 不是最新版本，可能是测试版或者正式版
                                // 判断测试版或者正式版
                                if (applicationCheckBetaJSONUtils.getIs_test_version()) {
                                    // 测试版
                                    showUpdate(activity, applicationCheckBetaJSONUtils.getVersion_based() + "（" + applicationCheckBetaJSONUtils.getVersion_name() + " 测试版）", applicationCheckBetaJSONUtils.getVersion_log(), applicationCheckBetaJSONUtils.getDownload_url(), false/* 测试版禁用强制更新 */); // 显示测试版更新信息
                                } else {
                                    // 正式版，获取正式版信息
                                    checkUpdStable(activity);
                                }
                            } else {
                                Toast.makeText(activity, "已经是最新版本了", Toast.LENGTH_SHORT).show(); // 显示没有更新
                            }
                        }
                    });
                }
            });
        } else {
            // 直接检查稳定版更新
            checkUpdStable(activity);
        }
    }

    // 检查稳定版更新
    public static void checkUpdStable(Activity activity) {
        OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url(Config.appCheckUrl).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String data = response.body().string(); // 获取的数据

                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Gson gson = new Gson();
                        ApplicationCheckJSONUtils applicationCheckJSONUtils;
                        try {
                            applicationCheckJSONUtils = gson.fromJson(data, ApplicationCheckJSONUtils.class); // 解析 JSON
                        } catch (Exception e) {
                            Log.e("main_check_err", "配置解析失败，跳过检查: " + e);
                            return;
                        }
                        if (applicationCheckJSONUtils == null) {
                            Log.e("main_check_err", "配置为空，跳过检查");
                            return;
                        }

                        // 判断是否有更新
                        if (!applicationCheckJSONUtils.getLatest_version().equals(Config.appVersion)) {
                            showUpdate(activity, applicationCheckJSONUtils.getLatest_version(), applicationCheckJSONUtils.getUpdate_log(), applicationCheckJSONUtils.getDownload_url(), applicationCheckJSONUtils.getForce_update()); // 显示更新信息
                        } else {
                            Toast.makeText(activity, "已经是最新版本了", Toast.LENGTH_SHORT).show(); // 显示没有更新
                        }
                    }
                });
            }
        });
    }

    // 应用更新提示框，传参 Activity、新版本号、更新日志、下载链接，是否强制更新
    private static void showUpdate(Activity activity, String version, String log, String url, boolean force) {
        // 有更新
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("发现新版本 " + version);
        builder.setMessage("更新日志：\n" + log);
        // 是否强制更新
        if (force) {
            builder.setCancelable(false);
        } else {
            builder.setCancelable(true);
        }
        builder.setPositiveButton("下载", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                IntentUtils.openUrl(url, activity); // 打开下载链接
                if (force) {
                    showUpdate(activity, version, log, url, force);
                }
            }
        });
        if (!force) {
            builder.setNegativeButton("取消", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
        }
        AlertDialog dialog = builder.create();
        dialog.show(); // 显示弹窗
        Toast.makeText(activity, "发现新版本", Toast.LENGTH_SHORT).show(); // 显示 Toast
    }
}
