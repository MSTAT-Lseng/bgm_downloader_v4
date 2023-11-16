package m20.bgm.downloader.activities;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.Toolbar;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.UIUtils;

public class PicBgmFinderActivity extends Activity {

    AgentWeb agentWeb;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_picture_search_bangumi);

        if (UIUtils.isDarkMode(this)) {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.black));
        } else {
            UIUtils.setStatusBarColor(this, getResources().getColor(R.color.white));
            UIUtils.setStatusBarFontIconDark(this);
        }

        ((ImageView) findViewById(R.id.main_toolbar_back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go("https://trace.moe/");

        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));
        }

    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);

            agentWeb.getWebCreator().getWebView().evaluateJavascript("document.getElementsByTagName('footer')[0].style.display = 'none';" +
                    "", new ValueCallback<String>() {
                @Override
                public void onReceiveValue(String s) {

                }
            });

        }
    };
}
