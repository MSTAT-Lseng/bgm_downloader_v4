package m20.bgm.downloader.activities;

import android.annotation.TargetApi;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.Toolbar;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.Buding520ViewActivity;

public class PictureSearchBangumiActivity extends Activity {

    AgentWeb agentWeb;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_picture_search_bangumi);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish(); // 关闭页面
            }
        });

        agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go("https://trace.moe/");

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
