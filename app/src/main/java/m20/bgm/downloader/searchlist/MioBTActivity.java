package m20.bgm.downloader.searchlist;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.Nullable;

public class MioBTActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String keyword = getIntent().getStringExtra("keyword");
        String page = getIntent().getStringExtra("page");
    }
}
