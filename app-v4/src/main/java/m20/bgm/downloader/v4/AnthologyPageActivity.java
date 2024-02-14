package m20.bgm.downloader.v4;

import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.MenuItem;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.drawable.DrawableCompat;
import java.util.Objects;
import m20.bgm.downloader.v4.component.UI;
import m20.bgm.downloader.v4.dashboard.agefans.AgeFansAnthology;
import m20.bgm.downloader.v4.dashboard.dmxq.DmxqAnthology;
import m20.bgm.downloader.v4.dashboard.libvio.LibvioAnthology;
import m20.bgm.downloader.v4.dashboard.qimiqmi.QimiqimiAnthology;
import m20.bgm.downloader.v4.dashboard.ysjdm.YsjdmAnthology;

// 合集/剧集列表页容器：本页不解析网页，只按来源站点把加载交给对应 dashboard
public class AnthologyPageActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_anthology_page);
        ((ActionBar) Objects.requireNonNull(getSupportActionBar())).setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.background_color)));
        ActionBar supportActionBar = getSupportActionBar();
        SpannableString spannableString = new SpannableString(getResources().getString(R.string.play_online));
        spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.title_textcolor)), 0, spannableString.length(), 18);
        supportActionBar.setTitle(spannableString);
        // use_dashboard=站点标识，url=合集地址，均由搜索/首页列表传入
        String stringExtra = getIntent().getStringExtra("use_dashboard");
        String stringExtra2 = getIntent().getStringExtra("url");
        Drawable drawableWrap = DrawableCompat.wrap(getResources().getDrawable(R.drawable.arrow_back_24px));
        DrawableCompat.setTint(drawableWrap, getResources().getColor(R.color.summary_textcolor));
        DrawableCompat.setTintMode(drawableWrap, PorterDuff.Mode.SRC_IN);
        supportActionBar.setHomeAsUpIndicator(drawableWrap);
        supportActionBar.setDisplayHomeAsUpEnabled(true);
        supportActionBar.setHomeButtonEnabled(true);
        // 四个站点共用本页，仅在此分流到各自的 loadAnthology；未知站点会停在空页
        if (stringExtra.equals("agefans")) {
            AgeFansAnthology.loadAnthology(this, stringExtra2);
        } else if (stringExtra.equals("dmxq")) {
            DmxqAnthology.loadAnthology(this, stringExtra2);
        } else if (stringExtra.equals("ysjdm")) {
            YsjdmAnthology.loadAnthology(this, stringExtra2);
        } else if (stringExtra.equals("libvio")) {
            LibvioAnthology.loadAnthology(this, stringExtra2);
        } else if (stringExtra.equals("qimiqimi")) {
            QimiqimiAnthology.loadAnthology(this, stringExtra2);
        }
        // 8192 = LIGHT_STATUS_BAR，仅日间模式设置，让状态栏图标变深色
        if (UI.isNightMode(this)) {
            return;
        }
        getWindow().getDecorView().setSystemUiVisibility(8192);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // 16908332 = android.R.id.home
        if (item.getItemId() == 16908332) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
