package m20.bgm.downloader.utils.mainpage_top_hint;

import android.app.Activity;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.Objects;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.ApplicationCheckJSONUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainpageTopHintInfoGet {

    public static void getInfo(Activity activity) {
        try {
            OkHttpClient okHttpClient = new OkHttpClient();
            final Request request = new Request.Builder()
                    .url(Config.appMainpageTopHintUrl).removeHeader("User-Agent").addHeader("User-Agent", Config.commonUA)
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
                                    MainpageTopHintJSONUtils mainpageTopHintJSONUtils = gson.fromJson(data, MainpageTopHintJSONUtils.class); // 解析 JSON
                                    String hintId = mainpageTopHintJSONUtils.getHint_id();
                                    String hintMsg = mainpageTopHintJSONUtils.getHint_msg();
                                    if (!Objects.equals(hintMsg, "")) {
                                        // 读取获取的通知是否已读
                                        SharedPreferences sharedPreferences = activity.getSharedPreferences("mainpage_tophint_sp", activity.MODE_PRIVATE);
                                        final boolean[] ifReaded = {sharedPreferences.getBoolean("read_" + hintId, false)}; // 搜索已读记录

                                        // 通知未读
                                        if (!ifReaded[0]) {
                                            ((TextView) activity.findViewById(R.id.mainpage_top_hint_msg_id)).setText(hintId);
                                            ((TextView) activity.findViewById(R.id.mainpage_top_hint_msg)).setText(hintMsg);
                                            ((LinearLayout) activity.findViewById(R.id.mainpage_top_hint_msg_frame)).setVisibility(View.VISIBLE);
                                        }
                                    }
                                } catch (Exception e) {

                                }
                            }
                        });
                    } catch (Exception e) {
                        Log.e("info_get_err", e.toString());
                    }
                }
            });
        } catch (Exception e) {
            Log.e("mainpage_top_hint_error", e.toString());
        }
    }

    public static void setCancelInfo(Activity activity) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("mainpage_tophint_sp", activity.MODE_PRIVATE);
        //步骤2： 实例化SharedPreferences.Editor对象
        SharedPreferences.Editor editor = sharedPreferences.edit();
        //步骤3：将获取过来的值放入文件
        editor.putBoolean("read_" + ((TextView) activity.findViewById(R.id.mainpage_top_hint_msg_id)).getText(), true);
        //步骤4：提交
        editor.commit();
    }

}
