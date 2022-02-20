package m20.bgm.downloader.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.navigation.NavigationView;
import com.yzq.zxinglibrary.android.CaptureActivity;
import com.yzq.zxinglibrary.bean.ZxingConfig;
import com.yzq.zxinglibrary.common.Constant;

import java.io.IOException;
import java.net.SocketException;

import m20.bgm.downloader.R;
import m20.bgm.downloader.tvclient.ConClientTasker;
import m20.bgm.downloader.tvclient.ConServerTasker;
import m20.bgm.downloader.tvclient.NetworkUtils;
import m20.bgm.downloader.utils.UIUtils;

public class TVConnectActivity extends Activity {

    private String TVBoxIPAddress = "";
    private Handler handlerTimer;
    private String shellCommand = "";

    @SuppressLint("HandlerLeak")
    Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case ConServerTasker.SERVER_TAG:
                    Bundle bundle = msg.getData();
                    String getData = bundle.getString(ConServerTasker.MSG_KEY);

                    if (getData.equals("[bgmTV_ActionCallbackSuccess]")) {
                        ((Button) findViewById(R.id.scan_qrcode)).setText("连接成功");
                        Toast.makeText(TVConnectActivity.this, "连接电视 " + TVBoxIPAddress + " 成功", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(TVConnectActivity.this, TVConnectSuccessActivity.class));
                    }

                    break;
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_tv_connect);
        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String shellCmd = getIntent().getStringExtra("shell");
        shellCommand = shellCmd;
        if (shellCmd.equals("[bgmTV_tryConnectAction][bgmTV_IPINFO]")) {
            ((TextView) findViewById(R.id.connect_hint)).setText("测试电视设备能否正常连接及通信，请点击下方");
        } else {
            ((TextView) findViewById(R.id.connect_hint)).setText("扫描二维码以发送指令到电视");
        }

        launchServer();

        ((Button) findViewById(R.id.scan_qrcode)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 打开扫一扫
                if (Build.VERSION.SDK_INT >= 23) {
                    int checkCallPhonePermission = ContextCompat.checkSelfPermission(TVConnectActivity.this,
                            Manifest.permission.CAMERA);
                    if(checkCallPhonePermission != PackageManager.PERMISSION_GRANTED){
                        ActivityCompat.requestPermissions(TVConnectActivity.this,new String[]{Manifest.permission.CAMERA},222);
                        Toast.makeText(TVConnectActivity.this, "请授权相机权限哦~", Toast.LENGTH_SHORT).show();
                        return;
                    }else{
                        startQRCodeScanner();
                    }
                } else {
                    startQRCodeScanner();
                }
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_content_frame)).setBackgroundColor(getResources().getColor(R.color.black)); // 主页背景
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏

            ((TextView) findViewById(R.id.connect_hint)).setTextColor(getResources().getColor(R.color.grey_600));

        }

    }

    private void startQRCodeScanner() {
        Intent intent = new Intent(TVConnectActivity.this, CaptureActivity.class);
        ZxingConfig config = new ZxingConfig();
        config.setPlayBeep(true);//是否播放扫描声音 默认为true
        config.setShake(true);//是否震动  默认为true
        config.setDecodeBarCode(false);//是否扫描条形码 默认为true
        config.setFullScreenScan(false);//是否全屏扫描  默认为true  设为false则只会在扫描框中扫描
        intent.putExtra(Constant.INTENT_ZXING_CONFIG, config);
        startActivityForResult(intent, 114515);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // 扫描二维码/条码回传
        if (requestCode == 114515 && resultCode == RESULT_OK) {
            if (data != null) {
                String content = data.getStringExtra(Constant.CODED_CONTENT);

                if (content.contains("[bgmTV_connectHost]")) {
                    if (!content.contains("null")) {
                        String ipAddress = content.substring(content.indexOf("[bgmTV_connectHost]") + "[bgmTV_connectHost]".length());

                        String thisIp = "";
                        try {
                            thisIp = NetworkUtils.getLocalIPAddress();
                        } catch (SocketException e) {
                            thisIp = "null";
                        }

                        TVBoxIPAddress = ipAddress;

                        String taskedShellCmd = shellCommand.replace("[bgmTV_IPINFO]", thisIp);

                        // 禁用扫码按钮
                        ((Button) findViewById(R.id.scan_qrcode)).setEnabled(false);
                        ((Button) findViewById(R.id.scan_qrcode)).setText("连接中...");
                        Toast.makeText(TVConnectActivity.this, "正在连接中", Toast.LENGTH_SHORT).show();
                        launchClient(ipAddress, taskedShellCmd);

                        // 计时器
                        handlerTimer = new Handler();
                        Runnable runnable = new Runnable() {
                            @Override
                            public void run() {
                                if (!(((Button) findViewById(R.id.scan_qrcode)).getText() == "连接成功")) {
                                    Toast.makeText(TVConnectActivity.this, "连接失败，请确认电视端应用处在运行状态", Toast.LENGTH_LONG).show();

                                    ((Button) findViewById(R.id.scan_qrcode)).setText("扫描二维码");
                                } else {
                                    ((Button) findViewById(R.id.scan_qrcode)).setText("扫描二维码");
                                }
                                // 恢复扫码按钮
                                ((Button) findViewById(R.id.scan_qrcode)).setEnabled(true);
                            }
                        };
                        handlerTimer.postDelayed(runnable, 3000);

                    } else {
                        Toast.makeText(TVConnectActivity.this, "获取电视IP失败，请确保电视盒子正常连接局域网", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(TVConnectActivity.this, "二维码格式错误", Toast.LENGTH_SHORT).show();
                }

            }
        }
    }

    private void launchServer() {
        //启动服务器端
        try {
            ConServerTasker conServerTasker = new ConServerTasker(handler);
            conServerTasker.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 启动客户端
    private void launchClient(String ipaddress, String message) {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                ConClientTasker client = null;
                try {
                    client = new ConClientTasker(ipaddress, 42536);
                    client.sendMsg(message);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
        thread.start();
    }

}
