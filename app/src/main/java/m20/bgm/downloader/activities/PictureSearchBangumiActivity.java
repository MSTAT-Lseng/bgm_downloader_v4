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

            /*agentWeb.getWebCreator().getWebView().evaluateJavascript("document.getElementsByClassName(\"search-bar_greet__dLVME\")[0].innerText = \"选择本地的一张图片，或者粘贴网络上的图片链接，然后开始查找。\";" +
                    "document.getElementsByClassName(\"search-bar_greet__dLVME\")[0].style.padding = \"20px\";" +
                    "document.getElementsByClassName(\"search-bar_searchBar__eQjuS\")[0].style.padding = \"15px\";" +
                    "document.getElementsByTagName(\"footer\")[0].style.display = \"none\";" +
                    "document.getElementsByClassName(\"search-bar_searchBarContent__jXDFp\")[0].style.background = \"0\";" +
                    "document.getElementsByClassName(\"search-bar_searchBarContent__jXDFp\")[0].style.boxShadow = \"0 0 0px #fff\";", new ValueCallback<String>() {
                @Override
                public void onReceiveValue(String s) {

                }
            });*/

        }
    };
}
