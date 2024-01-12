package m20.bgm.downloader.v4.component;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.util.Log;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import m20.bgm.downloader.v4.update.UpdateInfo;

public class UpdateChecker {
    private static final String JSON_URL = "https://chulisheng.gitee.io/bgm_downloader/config_v4.json";
    private static final String TAG = "UpdateChecker";
    private Context mContext;
    private UpdateListener mListener;

    public interface UpdateListener {
        void onCheckError();

        void onNoUpdateAvailable();

        void onUpdateAvailable(UpdateInfo updateInfo);
    }

    public UpdateChecker(Context context, UpdateListener listener) {
        this.mContext = context;
        this.mListener = listener;
    }

    public void checkForUpdates() {
        new CheckUpdatesTask().execute(new Void[0]);
    }

    // 容错：Gson 解析失败（如服务端误返回 HTML）、取包信息失败、结果为空均回调 onCheckError
    public void parseJsonResponse(String json) {
        UpdateInfo updateInfo;
        try {
            updateInfo = (UpdateInfo) new Gson().fromJson(json, UpdateInfo.class);
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse update info", e);
            this.mListener.onCheckError();
            return;
        }
        if (updateInfo != null) {
            try {
                // 字符串字典序比较版本：要求两段位数对齐（如 1.10 会小于 1.9）
                if (updateInfo.getVersion().compareTo(this.mContext.getPackageManager().getPackageInfo(this.mContext.getPackageName(), 0).versionName) > 0) {
                    this.mListener.onUpdateAvailable(updateInfo);
                } else {
                    this.mListener.onNoUpdateAvailable();
                }
                return;
            } catch (PackageManager.NameNotFoundException e) {
                Log.e(TAG, "Failed to get package info", e);
                this.mListener.onCheckError();
                return;
            }
        }
        this.mListener.onCheckError();
    }

    private class CheckUpdatesTask extends AsyncTask<Void, Void, String> {
        private CheckUpdatesTask() {
        }

        @Override
        public String doInBackground(Void... params) {
            HttpURLConnection httpURLConnection = null;
            BufferedReader bufferedReader = null;
            try {
                httpURLConnection = (HttpURLConnection) new java.net.URL(JSON_URL).openConnection();
                httpURLConnection.setRequestMethod("GET");
                httpURLConnection.setRequestProperty("User-Agent", URL.commonUA);
                int responseCode = httpURLConnection.getResponseCode();
                // 非 200 或网络异常均返回 null，onPostExecute 据此回调 onCheckError
                if (responseCode != 200) {
                    Log.e(TAG, "HTTP response code: " + responseCode);
                    return null;
                }
                bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            } catch (IOException e) {
                Log.e(TAG, "Error checking for updates", e);
                return null;
            } finally {
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (IOException e) {
                        Log.e(TAG, "Error closing reader", e);
                    }
                }
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
            }
        }

        @Override
        public void onPostExecute(String jsonResponse) {
            if (jsonResponse != null) {
                UpdateChecker.this.parseJsonResponse(jsonResponse);
            } else {
                UpdateChecker.this.mListener.onCheckError();
            }
        }
    }
}
