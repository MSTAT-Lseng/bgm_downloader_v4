package m20.bgm.downloader.v4;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import java.io.Serializable;
import java.util.ArrayList;

// 视频资源列表：展示 BrowserActivity 在网页里捕获到的视频链接，点击用系统播放器打开
public class VideoCapturedActivity extends AppCompatActivity {

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_captured);

        Bundle bundle = getIntent().getBundleExtra(BrowserActivity.KEY_BUNDLE);
        Serializable serializable = bundle != null ? bundle.getSerializable(BrowserActivity.KEY_PAIR_LIST) : null;
        ArrayList<BrowserActivity.CapturedVideo> capturedVideos;
        if (serializable instanceof ArrayList) {
            capturedVideos = (ArrayList<BrowserActivity.CapturedVideo>) serializable;
        } else {
            capturedVideos = new ArrayList<>();
        }

        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setTitle(getText(R.string.video_resources));
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }

        LinearLayout content = findViewById(R.id.content);
        LayoutInflater inflater = getLayoutInflater();
        for (final BrowserActivity.CapturedVideo capturedVideo : capturedVideos) {
            final String url = capturedVideo.first;
            View itemView = inflater.inflate(R.layout.dashboard_simple_item, null);

            TextView title = itemView.findViewById(R.id.title);
            title.setText(url);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);

            TextView subtitle = itemView.findViewById(R.id.subtitle);
            subtitle.setText("Capture Time: " + capturedVideo.second);

            itemView.findViewById(R.id.content).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                }
            });
            content.addView(itemView);
        }
    }
}
