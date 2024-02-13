package m20.bgm.downloader.v4;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;

import m20.bgm.downloader.v4.databinding.ActivityCalendarBinding;
import m20.bgm.downloader.v4.ui.calendar.MyPagerAdapter;

/**
 * 番剧日历：一周七天 Tab，每个 Tab 展示当天播出的动画条目。
 * 数据由主页提前抓取并缓存到 SettingsManager 的 calendar_json，这里只负责展示，不再发起网络请求。
 */
public class CalendarActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityCalendarBinding binding = ActivityCalendarBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewPager viewPager = binding.viewPager;
        viewPager.setAdapter(new MyPagerAdapter(getSupportFragmentManager()));
        binding.tabLayout.setupWithViewPager(viewPager);

        // 原工程在此处调用了 UIComponent.setMaterial3ActionBar，基线中不存在该类，直接省略。
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getString(R.string.bgm_calendar));
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
