package m20.bgm.downloader.searchlist;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import m20.bgm.downloader.R;

public class FengchedmViewActivity extends AppCompatActivity {

    boolean toolbarHint = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fengchedm_view);

        setSupportActionBar((Toolbar) findViewById(R.id.main_toolbar));
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String url = getIntent().getStringExtra("url"); // 获取 URL

        AgentWeb agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.view_agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go(url);
    }

    private WebViewClient mWebViewClient = new WebViewClient() {
        @RequiresApi(api = Build.VERSION_CODES.KITKAT)
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            if (!toolbarHint) {
                view.evaluateJavascript("hidden_element(0,document.getElementsByTagName(\"body\")[0].childNodes.length);function hidden_element(numb,totaln){if(totaln==numb){}else{try{document.getElementsByTagName(\"body\")[0].childNodes[numb].style.display='none';hidden_element((numb+1),totaln)}catch(exp){console.log(\"err_hidden_element_task, NUMB=\"+numb+\";TOTALN=\"+totaln);hidden_element((numb+1),totaln)}}}" +
                        "document.getElementsByClassName(\"myui-player\")[0].style.display = '';" +
                        "document.getElementsByClassName(\"embed-responsive\")[0].style.position = 'absolute';" +
                        "document.getElementsByClassName(\"embed-responsive\")[0].style.width = '100%';" +
                        "document.getElementsByClassName(\"embed-responsive\")[0].style.zIndex = '9999';" +
                        "document.getElementsByClassName(\"embed-responsive\")[0].style.top = '0';" +
                        "document.getElementsByTagName(\"body\")[0].style.padding = '0';" +
                        "document.getElementsByTagName('body')[0].innerHTML+=\"<div style=\\\"position: absolute; width: 100%; height: 100%; background: #fff; top:0; left:0; z-index: 9998\\\"></div>\";", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {

                    }
                });
                toolbarHint = true;
            }
        }
    };

}
