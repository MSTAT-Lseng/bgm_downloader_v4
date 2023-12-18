package m20.bgm.downloader.searchlist.buding520;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import java.io.IOException;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.ContentPlayerActivity;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.SearchTaskerActivity;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.scriptor.SearchTaskerInterpreter;
import m20.bgm.downloader.utils.UIUtils;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class BrowseActivity extends Activity {

    AgentWeb agentWeb;

    private static String $modulePath, $configProtocol, $configDomain, $itemIntroduce, $itemName;

    String paramUrl, paramImage, paramInfo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.browser_container);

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

        $modulePath = getIntent().getStringExtra("path");
        $configProtocol = getIntent().getStringExtra("protocol");
        $configDomain = getIntent().getStringExtra("domain");
        $itemName = getIntent().getStringExtra("item_name");
        paramInfo = getIntent().getStringExtra("item_introduce");
        paramImage = getIntent().getStringExtra("item_image");
        paramUrl = getIntent().getStringExtra("info_link");

        agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go("file:///android_asset/search_list_modules/buding520/browse.html");

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_toolbar_hr)).setBackgroundColor(getResources().getColor(R.color.grey_900));

            ((TextView) findViewById(R.id.main_toolbar_title)).setTextColor(getResources().getColor(R.color.white));
            ((ImageView) findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.black));


            ((LinearLayout) findViewById(R.id.agentweb)).setBackgroundColor(getResources().getColor(R.color.grey_900));
        }
    }

    private WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);

            if (UIUtils.isDarkMode(BrowseActivity.this)) {
                agentWeb.getJsAccessEntrace().quickCallJs("configUIMode", "dark");
            } else {
                agentWeb.getJsAccessEntrace().quickCallJs("configUIMode", "light");
            }

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url(paramUrl)
                    .build();

            Thread gfgThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try (Response response = client.newCall(request).execute()) {
                        if (response.isSuccessful()) {
                            String responseBody = response.body().string();
                            // Process the response body as needed
                            agentWeb.getJsAccessEntrace().quickCallJs("unmountLoading");
                            agentWeb.getJsAccessEntrace().quickCallJs("configImageUrl", argumentTasker(paramImage));
                            agentWeb.getJsAccessEntrace().quickCallJs("configAnimeName", argumentTasker($itemName));
                            agentWeb.getJsAccessEntrace().quickCallJs("configAnimeInfo", argumentTasker(paramInfo));

                            String animeIntroduce = responseBody.substring(responseBody.indexOf("<div class=\"des2\"><b>剧情：</b>") + "<div class=\"des2\"><b>剧情：</b>".length());
                            animeIntroduce = animeIntroduce.substring(0, animeIntroduce.indexOf("</div>"));
                            agentWeb.getJsAccessEntrace().quickCallJs("configAnimeIntroduce", argumentTasker(animeIntroduce));

                            String animeId = paramUrl.split("/")[paramUrl.split("/").length - 1];
                            agentWeb.getJsAccessEntrace().quickCallJs("pushId", animeId);

                        } else {
                            // Handle unsuccessful response
                            System.out.println("Unexpected code " + response);
                        }
                    } catch (IOException e) {
                        // Handle IO exception
                        e.printStackTrace();
                    }
                }
            });

            gfgThread.start();

        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (request.getUrl().toString().contains("bgm_jump://")) {
                String urlCut = "http://" + request.getUrl().toString().substring(request.getUrl().toString().indexOf("bgm_jump://") + "bgm_jump://".length());
                startActivity(new Intent(BrowseActivity.this, ContentPlayerActivity.class)
                        .putExtra("play_url", urlCut)
                        .putExtra("path", $modulePath)); // 打开剧集页面
                return true;
            } else {
                return false;
            }
        }
    };

    public static String argumentTasker(String argument) {
        argument = argument.replace("\r", "");
        argument = argument.replace("\n", "<bgm_br>");
        argument = argument.replace("\"", "<bgm_quote>");

        return argument;
    }

}
