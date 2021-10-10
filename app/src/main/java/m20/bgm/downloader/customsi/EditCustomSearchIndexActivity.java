package m20.bgm.downloader.customsi;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import m20.bgm.downloader.BrowserActivity;
import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.CustomSIParser;
import m20.bgm.downloader.utils.CustomSIUtils;
import m20.bgm.downloader.utils.UIUtils;

public class EditCustomSearchIndexActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_customsi);

        ((Toolbar) findViewById(R.id.main_toolbar)).setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭页面
            }
        });

        String siData = getIntent().getStringExtra("data"); // 获取自定义搜索源数据

        String siName = CustomSIParser.getSIName(siData); // 搜索源名称
        String siLink = CustomSIParser.getSILink(siData); // 搜索源链接
        String siScript = CustomSIParser.getSIScript(siData); //搜索源脚本

        // 设置到编辑框
        ((EditText) findViewById(R.id.add_customsi_name)).setText(siName);
        ((EditText) findViewById(R.id.add_customsi_link)).setText(siLink);
        ((EditText) findViewById(R.id.add_customsi_script)).setText(siScript);

        // 使用方法
        ((TextView) findViewById(R.id.add_customsi_tutorial)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(EditCustomSearchIndexActivity.this, BrowserActivity.class).putExtra("url", "http://b.mstat.top/index.php/archives/400").putExtra("title", "自定义搜索源使用指引"));
            }
        });

        // 确认提交
        ((Button) findViewById(R.id.add_customsi_ok)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 判断字符是否为空
                if (((EditText) findViewById(R.id.add_customsi_name)).getText().toString().equals("")) {
                    Toast.makeText(EditCustomSearchIndexActivity.this, "搜索源名称不能为空", Toast.LENGTH_SHORT).show();
                } else if (((EditText) findViewById(R.id.add_customsi_link)).getText().toString().equals("")) {
                    Toast.makeText(EditCustomSearchIndexActivity.this, "搜索源网址不能为空", Toast.LENGTH_SHORT).show();
                } else {
                    // 添加条目
                    String name = siName;
                    String link = ((EditText) findViewById(R.id.add_customsi_link)).getText().toString();
                    String script = ((EditText) findViewById(R.id.add_customsi_script)).getText().toString();

                    String pkgdata = CustomSIParser.genericSIData(name, link, script, EditCustomSearchIndexActivity.this);
                    new CustomSIUtils().editCustomSI(EditCustomSearchIndexActivity.this, pkgdata, siData);

                    // 标记更改了自定义搜索源内容
                    //步骤1：创建一个SharedPreferences对象
                    SharedPreferences sharedPreferences= getSharedPreferences("customsi", Context.MODE_PRIVATE);
                    //步骤2： 实例化SharedPreferences.Editor对象
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    //步骤3：将获取过来的值放入文件
                    editor.putBoolean("have_si_edit", true);
                    //步骤4：提交
                    editor.commit();

                    Toast.makeText(EditCustomSearchIndexActivity.this, "更改完成。回到搜索页重新点击自定义搜索页使改动生效。", Toast.LENGTH_LONG).show();
                    finish();
                }
            }
        });

        // 深色模式适配
        if (UIUtils.isDarkMode(this)) {
            ((LinearLayout) findViewById(R.id.main_frame)).setBackgroundColor(getResources().getColor(R.color.grey_900)); // 背景颜色
            ((Toolbar) findViewById(R.id.main_toolbar)).setBackgroundColor(getResources().getColor(R.color.blue_600)); // 标题栏

            ((TextView) findViewById(R.id.siname)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.siurl)).setTextColor(getResources().getColor(R.color.grey_400));
            ((TextView) findViewById(R.id.siscr)).setTextColor(getResources().getColor(R.color.grey_400));


            ((EditText) findViewById(R.id.add_customsi_name)).setTextColor(getResources().getColor(R.color.grey_300)); // 搜索输入框
            ((EditText) findViewById(R.id.add_customsi_name)).setHintTextColor(getResources().getColor(R.color.grey_600)); // 搜索输入框提示文本

            ((EditText) findViewById(R.id.add_customsi_link)).setTextColor(getResources().getColor(R.color.grey_300)); // 搜索输入框
            ((EditText) findViewById(R.id.add_customsi_link)).setHintTextColor(getResources().getColor(R.color.grey_600)); // 搜索输入框提示文本

            ((EditText) findViewById(R.id.add_customsi_script)).setTextColor(getResources().getColor(R.color.grey_300)); // 搜索输入框
            ((EditText) findViewById(R.id.add_customsi_script)).setHintTextColor(getResources().getColor(R.color.grey_600)); // 搜索输入框提示文本

            ((TextView) findViewById(R.id.add_customsi_tutorial)).setTextColor(getResources().getColor(R.color.blue_600));

            ((Button) findViewById(R.id.add_customsi_ok)).setBackgroundColor(getResources().getColor(R.color.grey_800));
            ((Button) findViewById(R.id.add_customsi_ok)).setTextColor(getResources().getColor(R.color.grey_400));
        }
    }
}
