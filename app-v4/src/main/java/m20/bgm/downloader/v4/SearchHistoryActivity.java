package m20.bgm.downloader.v4;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.drawable.DrawableCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import m20.bgm.downloader.v4.component.UI;
import m20.bgm.downloader.v4.manager.SearchHistoryManager.SearchHistory;
import m20.bgm.downloader.v4.manager.SearchHistoryManager.SearchHistoryManager;

// 搜索历史页：历史读写放子线程，UI 更新回主线程；点条目跳搜索页并带关键词
public class SearchHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_history);
        ((ActionBar) Objects.requireNonNull(getSupportActionBar())).setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.background_color)));
        ActionBar supportActionBar = getSupportActionBar();
        SpannableString spannableString = new SpannableString(getResources().getString(R.string.search_history));
        spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.title_textcolor)), 0, spannableString.length(), 18);
        supportActionBar.setTitle(spannableString);
        Drawable drawableWrap = DrawableCompat.wrap(getResources().getDrawable(R.drawable.arrow_back_24px));
        DrawableCompat.setTint(drawableWrap, getResources().getColor(R.color.summary_textcolor));
        DrawableCompat.setTintMode(drawableWrap, PorterDuff.Mode.SRC_IN);
        supportActionBar.setHomeAsUpIndicator(drawableWrap);
        supportActionBar.setDisplayHomeAsUpEnabled(true);
        supportActionBar.setHomeButtonEnabled(true);
        if (!UI.isNightMode(this)) {
            getWindow().getDecorView().setSystemUiVisibility(8192);
        }
        // 数据库读取放子线程，避免阻塞 UI
        new Thread(new SearchHistoryLoadRunnable()).start();
    }

    // 子线程读取全部历史->抽取 searchText->主线程填充 ListView
    class SearchHistoryLoadRunnable implements Runnable {
        SearchHistoryLoadRunnable() {
        }

        @Override
        public void run() {
            SearchHistoryManager searchHistoryManager = new SearchHistoryManager(SearchHistoryActivity.this);
            final ArrayList arrayList = new ArrayList();
            List<SearchHistory> allSearchHistory = searchHistoryManager.getAllSearchHistory();
            for (int i = 0; i < allSearchHistory.size(); i++) {
                arrayList.add(allSearchHistory.get(i).getSearchText());
            }
            SearchHistoryActivity.this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    final ArrayAdapter arrayAdapter = new ArrayAdapter(SearchHistoryActivity.this, android.R.layout.simple_list_item_1, arrayList);
                    ListView listView = (ListView) SearchHistoryActivity.this.findViewById(R.id.listView);
                    listView.setAdapter((ListAdapter) arrayAdapter);
                    listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                        @Override
                        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                            // 点历史项直接以该关键词进入搜索结果页
                            SearchHistoryActivity.this.startActivity(new Intent(SearchHistoryActivity.this, (Class<?>) SearchActivity.class).putExtra("keyword", (String) arrayAdapter.getItem(position)));
                        }
                    });
                }
            });
        }
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem menuItemFindItem = menu.findItem(R.id.action_delete);
        Drawable drawableWrap = DrawableCompat.wrap(menuItemFindItem.getIcon());
        DrawableCompat.setTint(drawableWrap, getResources().getColor(R.color.summary_textcolor));
        menuItemFindItem.setIcon(drawableWrap);
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            finish();
            return true;
        }
        // 清空历史放子线程；完成后重启本页以刷新列表
        if (item.getItemId() == R.id.action_delete) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    new SearchHistoryManager(SearchHistoryActivity.this).clearSearchHistory();
                    SearchHistoryActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            SearchHistoryActivity.this.startActivity(new Intent(SearchHistoryActivity.this, (Class<?>) SearchHistoryActivity.class));
                            SearchHistoryActivity.this.finish();
                        }
                    });
                }
            }).start();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
