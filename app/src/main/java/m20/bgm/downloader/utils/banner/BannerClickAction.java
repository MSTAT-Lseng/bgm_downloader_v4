package m20.bgm.downloader.utils.banner;

import android.app.Activity;
import android.widget.Toast;

public class BannerClickAction {

    public void taskAction(Activity activity, String taskparam) {
        if (taskparam.equals("hintTest")) {
            Toast.makeText(activity, "测试成功", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(activity, "当前版本不支持打开此Banner，请更新版本", Toast.LENGTH_SHORT).show();
        }
    }

}
