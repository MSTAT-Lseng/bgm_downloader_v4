package m20.bgm.downloader.activities;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.UIUtils;

public class WaitingWatchActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wating_watch);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_content_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 主页背景
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏

            ((TextView) findViewById(R.id.wating_watch_nolist)).setTextColor(getResources().getColor(R.color.grey_400)); // 没有添加稍后再看提示
            ((TextView) findViewById(R.id.waiting_watch_guide_text)).setTextColor(getResources().getColor(R.color.grey_600)); // 添加指引1
            ((TextView) findViewById(R.id.waiting_watch_guide_text2)).setTextColor(getResources().getColor(R.color.grey_600)); // 添加指引2
        }

    }
}
