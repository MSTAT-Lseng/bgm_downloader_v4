package m20.bgm.downloader.v4;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.res.ResourcesCompat;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import java.util.Objects;
import m20.bgm.downloader.v4.component.Search;
import m20.bgm.downloader.v4.component.UI;
import m20.bgm.downloader.v4.databinding.ActivitySearchBinding;
import m20.bgm.downloader.v4.manager.FavoritesManager;
import m20.bgm.downloader.v4.manager.SettingsManager;

// 搜索结果页：关键字来自 Intent，站点选择决定由哪个 dashboard 实现来渲染结果
public class SearchActivity extends AppCompatActivity {
    private static String keyword;
    private ActivitySearchBinding binding;
    private FavoritesManager favoritesManager;
    private SettingsManager settingsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.favoritesManager = new FavoritesManager(this);
        // keyword 用 static 字段暂存，切换站点重建 Activity 时靠它传递搜索词
        String stringExtra = getIntent().getStringExtra("keyword");
        keyword = stringExtra;
        boolean zIsFavoriteKeywordExists = this.favoritesManager.isFavoriteKeywordExists(stringExtra);
        ActivitySearchBinding activitySearchBindingInflate = ActivitySearchBinding.inflate(getLayoutInflater());
        this.binding = activitySearchBindingInflate;
        setContentView(activitySearchBindingInflate.getRoot());
        Toolbar toolbar = this.binding.toolbar;
        setSupportActionBar(toolbar);
        setTitle(keyword);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Drawable navigationIcon = toolbar.getNavigationIcon();
        if (navigationIcon != null) {
            navigationIcon.setColorFilter(getResources().getColor(R.color.summary_textcolor), PorterDuff.Mode.SRC_ATOP);
            toolbar.setNavigationIcon(navigationIcon);
        }
        Drawable overflowIcon = toolbar.getOverflowIcon();
        if (overflowIcon != null) {
            overflowIcon.setColorFilter(getResources().getColor(R.color.summary_textcolor), PorterDuff.Mode.SRC_ATOP);
            toolbar.setOverflowIcon(overflowIcon);
        }
        final FloatingActionButton floatingActionButton = this.binding.fab;
        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // FAB 切换"收藏该搜索词"：图标用实心/空心星标反映当前状态
                if (SearchActivity.this.favoritesManager.isFavoriteKeywordExists(SearchActivity.keyword)) {
                    SearchActivity.this.favoritesManager.removeFavoriteKeyword(SearchActivity.keyword);
                    Snackbar.make(view, SearchActivity.this.getResources().getText(R.string.cancel_collect_success), 0).setAction("Action", (View.OnClickListener) null).show();
                    floatingActionButton.setImageDrawable(ResourcesCompat.getDrawable(SearchActivity.this.getResources(), R.drawable.star_24px, null));
                } else {
                    SearchActivity.this.favoritesManager.saveFavoriteKeyword(SearchActivity.keyword);
                    Snackbar.make(view, SearchActivity.this.getResources().getText(R.string.collect_success), 0).setAction("Action", (View.OnClickListener) null).show();
                    floatingActionButton.setImageDrawable(ResourcesCompat.getDrawable(SearchActivity.this.getResources(), R.drawable.star_24px_fill, null));
                }
            }
        });
        if (!UI.isNightMode(this)) {
            getWindow().getDecorView().setSystemUiVisibility(8192);
        }
        if (zIsFavoriteKeywordExists) {
            floatingActionButton.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.star_24px_fill, null));
        }
        SettingsManager settingsManager = new SettingsManager(this);
        this.settingsManager = settingsManager;
        // 首次使用（未选过站点）必须先弹选择框；选完才真正发起搜索
        if (Objects.equals(settingsManager.getValue("use_dashboard", ""), "")) {
            showSelectDashboardDialog(this);
        } else {
            startSearching(this);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            finish();
            return true;
        }
        // 菜单切换站点后保存选择并重启本 Activity，让结果按新站点重新加载
        if (itemId == R.id.action_item_agefans) {
            this.settingsManager.saveValue("use_dashboard", "agefans");
        } else if (itemId == R.id.action_item_dmxq) {
            this.settingsManager.saveValue("use_dashboard", "dmxq");
        } else if (itemId == R.id.action_item_ysjdm) {
            this.settingsManager.saveValue("use_dashboard", "ysjdm");
        } else if (itemId == R.id.action_item_libvio) {
            this.settingsManager.saveValue("use_dashboard", "libvio");
        } else if (itemId == R.id.action_item_mikan) {
            this.settingsManager.saveValue("use_dashboard", "mikan");
        } else if (itemId == R.id.action_item_acgrip) {
            this.settingsManager.saveValue("use_dashboard", "acgrip");
        } else if (itemId == R.id.action_item_qimiqimi) {
            this.settingsManager.saveValue("use_dashboard", "qimiqimi");
        }
        startActivity(new Intent(this, (Class<?>) SearchActivity.class).putExtra("keyword", keyword));
        finish();
        return super.onOptionsItemSelected(item);
    }

    // 强制选择站点（不可取消）：未选中任何项时递归弹窗，直到用户做出选择
    public void showSelectDashboardDialog(final Activity activity) {
        final View viewInflate = LayoutInflater.from(this).inflate(R.layout.select_dashboard_item, (ViewGroup) null);
        final RadioGroup radioGroup = (RadioGroup) viewInflate.findViewById(R.id.dialog_radio_group);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(viewInflate).setPositiveButton(getResources().getText(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                RadioButton radioButton = (RadioButton) viewInflate.findViewById(radioGroup.getCheckedRadioButtonId());
                if (radioButton != null) {
                    int id = radioButton.getId();
                    if (id == R.id.item_agefans) {
                        SearchActivity.this.settingsManager.saveValue("use_dashboard", "agefans");
                    } else if (id == R.id.item_dmxq) {
                        SearchActivity.this.settingsManager.saveValue("use_dashboard", "dmxq");
                    } else if (id == R.id.item_ysjdm) {
                        SearchActivity.this.settingsManager.saveValue("use_dashboard", "ysjdm");
                    } else if (id == R.id.item_libvio) {
                        SearchActivity.this.settingsManager.saveValue("use_dashboard", "libvio");
                    } else if (id == R.id.item_mikan) {
                        SearchActivity.this.settingsManager.saveValue("use_dashboard", "mikan");
                    } else if (id == R.id.item_acgrip) {
                        SearchActivity.this.settingsManager.saveValue("use_dashboard", "acgrip");
                    } else if (id == R.id.item_qimiqimi) {
                        SearchActivity.this.settingsManager.saveValue("use_dashboard", "qimiqimi");
                    }
                    SearchActivity searchActivity = SearchActivity.this;
                    Toast.makeText(searchActivity, searchActivity.getResources().getText(R.string.hint_change_dashboard_position), 0).show();
                    SearchActivity.this.startSearching(activity);
                    return;
                }
                SearchActivity searchActivity2 = SearchActivity.this;
                Toast.makeText(searchActivity2, searchActivity2.getResources().getText(R.string.require_select_dashboard), 0).show();
                SearchActivity.this.showSelectDashboardDialog(activity);
            }
        }).setCancelable(false);
        builder.create().show();
    }

    // 第 1 页开始搜索；分页加载由 Search 内部继续
    public void startSearching(Activity activity) {
        Search.loadSearch(activity, keyword, this.settingsManager.getValue("use_dashboard", ""), this.settingsManager, 1);
    }
}
