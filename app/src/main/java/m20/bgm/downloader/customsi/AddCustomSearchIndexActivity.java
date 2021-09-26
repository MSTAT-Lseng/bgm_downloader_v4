package m20.bgm.downloader.customsi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import java.util.Random;

import m20.bgm.downloader.BrowserActivity;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.CustomSIParser;
import m20.bgm.downloader.utils.CustomSIUtils;

public class AddCustomSearchIndexActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_custom_si);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭当前页面
            }
        });

        // 使用方法
        ((TextView) findViewById(R.id.add_customsi_tutorial)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AddCustomSearchIndexActivity.this, BrowserActivity.class).putExtra("url", "http://b.mstat.top/index.php/archives/400").putExtra("title", "自定义搜索源使用指引"));
            }
        });

        // 确认提交
        ((Button) findViewById(R.id.add_customsi_ok)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 判断字符是否为空
                if (((EditText) findViewById(R.id.add_customsi_name)).getText().toString().equals("")) {
                    Toast.makeText(AddCustomSearchIndexActivity.this, "搜索源名称不能为空", Toast.LENGTH_SHORT).show();
                } else if (((EditText) findViewById(R.id.add_customsi_link)).getText().toString().equals("")) {
                    Toast.makeText(AddCustomSearchIndexActivity.this, "搜索源网址不能为空", Toast.LENGTH_SHORT).show();
                } else {
                    // 添加条目
                    String name = ((EditText) findViewById(R.id.add_customsi_name)).getText().toString();
                    String link = ((EditText) findViewById(R.id.add_customsi_link)).getText().toString();
                    String script = ((EditText) findViewById(R.id.add_customsi_script)).getText().toString();

                    String pkgdata = CustomSIParser.genericSIData(name, link, script, AddCustomSearchIndexActivity.this);
                    new CustomSIUtils().insertKeyword(pkgdata, AddCustomSearchIndexActivity.this);
                    Toast.makeText(AddCustomSearchIndexActivity.this, "添加成功", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
