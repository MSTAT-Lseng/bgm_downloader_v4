package m20.bgm.downloader.searchlist.bumimi3;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import m20.bgm.downloader.R;
import m20.bgm.downloader.searchlist.buding520.BrowseActivity;
import m20.bgm.downloader.searchlist.module_scriptor.common_onlinevideo.ContentPlayerActivity;
import m20.bgm.downloader.utils.UIUtils;
import m20.bgm.downloader.utils.UrlUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class Bumimi3Activity extends Activity {

    AgentWeb agentWeb;
    private final InputStream nullInputStream = new ByteArrayInputStream("".getBytes());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String keyword = getIntent().getStringExtra("keyword");
        String url = "http://m.bumimi3.com/search/" + URLEncoder.encode(keyword);
        setContentView(R.layout.activity_common_webview);
        ((TextView) findViewById(R.id.main_toolbar_title)).setText("布米米影视");
        configToolbar(this);

        agentWeb = AgentWeb.with(this)
                .setAgentWebParent((LinearLayout) findViewById(R.id.agentweb), new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()
                .setWebViewClient(mWebViewClient)
                .createAgentWeb()
                .ready()
                .go(url);

    }

    private final WebViewClient mWebViewClient = new WebViewClient() {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return false;
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            WebResourceResponse response = null;
            OkHttpClient okHttpClient = new OkHttpClient();

            // 拦截广告等
            if (request.getUrl().toString().contains("huimi-p88-ms.js")
                    || request.getUrl().toString().contains("wap2-jm-ms.js")) {
                return new WebResourceResponse("text/html", "UTF-8", nullInputStream);
            } else if (request.getUrl().toString().startsWith("http://m.bumimi3.com/search/")) {
                try {
                    final PipedOutputStream out = new PipedOutputStream();
                    PipedInputStream in = new PipedInputStream(out);

                    Request request1 = new Request.Builder()
                            .url(request.getUrl().toString())
                            .build();
                    Call call = okHttpClient.newCall(request1);
                    call.enqueue(new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            try {
                                byte[] bytes = ("加载失败啦：" + e.toString() + "，请检查网络连接。").getBytes(StandardCharsets.UTF_8);
                                out.write(bytes);
                                out.close();
                            } catch (IOException ignored) {
                            }
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            String tasked = response.body().string();
                            tasked = tasked + "<style>.search_top, footer { display: none !important; } li .intro { padding-right: 5px !important; } li img { border-radius: 5px; }</style>";
                            byte[] bytes = tasked.getBytes();
                            out.write(bytes);
                            out.close();
                        }
                    });

                    response = new WebResourceResponse("text/html", "UTF-8", in);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return response;
            } else if (request.getUrl().toString().startsWith("http://100fyy.online/mov/") &&
                    (request.getUrl().toString().endsWith("/")
                            || request.getUrl().toString().contains(".html"))) {
                try {
                    final PipedOutputStream out = new PipedOutputStream();
                    PipedInputStream in = new PipedInputStream(out);

                    Request request1 = new Request.Builder()
                            .url(request.getUrl().toString())
                            .build();
                    Call call = okHttpClient.newCall(request1);
                    call.enqueue(new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            try {
                                byte[] bytes = ("加载失败啦：" + e.toString() + "，请检查网络连接。").getBytes(StandardCharsets.UTF_8);
                                out.write(bytes);
                                out.close();
                            } catch (IOException ignored) {
                            }
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            String tasked = response.body().string();
                            tasked = tasked + "<style>.topall, .index-tj, .xgxw { display: none !important; } .wrap { padding-top: 0 !important; margin-top: -10px; } .h2 { border-bottom: 0 !important; }</style>";
                            tasked = tasked + "<script>document.getElementsByClassName('pfrom ncu mb clearfix')[0].style.display = 'none'; document.getElementsByClassName('taba-down mb clearfix')[1].style.display = 'none';</script>";
                            byte[] bytes = tasked.getBytes();
                            out.write(bytes);
                            out.close();
                        }
                    });

                    response = new WebResourceResponse("text/html", "UTF-8", in);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return response;
            } else if ((request.getUrl().toString().startsWith("http://m.bumimi3.com/acg/")
                    || request.getUrl().toString().startsWith("http://m.bumimi3.com/tv/")) && (
                    request.getUrl().toString().endsWith("/")
                            || request.getUrl().toString().contains(".html")
            )) {
                try {
                    final PipedOutputStream out = new PipedOutputStream();
                    PipedInputStream in = new PipedInputStream(out);

                    Request request1 = new Request.Builder()
                            .url(request.getUrl().toString())
                            .build();
                    Call call = okHttpClient.newCall(request1);
                    call.enqueue(new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            try {
                                byte[] bytes = ("加载失败啦：" + e.toString() + "，请检查网络连接。").getBytes(StandardCharsets.UTF_8);
                                out.write(bytes);
                                out.close();
                            } catch (IOException ignored) {
                            }
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            String tasked = response.body().string();
                            tasked = tasked + "<style>.headerbar, .type-title, footer { display: none !important; } .detailPosterIntro { padding-top: 20px; padding-bottom: 20px; } #LastJia { display: none !important; }</style>";
                            tasked = tasked + "<script>document.getElementsByClassName('zui-action-back zui-icon iconfont icon-fanhui pull-left')[0].style.display = 'none';</script>";
                            byte[] bytes = tasked.getBytes();
                            out.write(bytes);
                            out.close();
                        }
                    });

                    response = new WebResourceResponse("text/html", "UTF-8", in);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return response;
            }
            return super.shouldInterceptRequest(view, request);
        }
    };

    private static void configToolbar(Activity activity) {
        ((ImageView) activity.findViewById(R.id.main_toolbar_back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity.finish();
            }
        });

        if (UIUtils.isDarkMode(activity)) {
            UIUtils.setStatusBarColor(activity, activity.getResources().getColor(R.color.black));
        } else {
            UIUtils.setStatusBarColor(activity, activity.getResources().getColor(R.color.white));
            UIUtils.setStatusBarFontIconDark(activity);
        }


        // 深色模式适配
        if (UIUtils.isDarkMode(activity)) {
            ((LinearLayout) activity.findViewById(R.id.agentweb)).setBackgroundColor(activity.getResources().getColor(R.color.grey_900));

            ((LinearLayout) activity.findViewById(R.id.main_toolbar_hr)).setBackgroundColor(activity.getResources().getColor(R.color.grey_900));

            ((TextView) activity.findViewById(R.id.main_toolbar_title)).setTextColor(activity.getResources().getColor(R.color.white));
            ((ImageView) activity.findViewById(R.id.main_toolbar_back)).setImageResource(R.drawable.baseline_arrow_back_ios_24_light);
            ((RelativeLayout) activity.findViewById(R.id.main_toolbar)).setBackgroundColor(activity.getResources().getColor(R.color.black));

        }
    }

    // 返回等事件处理
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        if (agentWeb.handleKeyEvent(keyCode, event)) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

}
