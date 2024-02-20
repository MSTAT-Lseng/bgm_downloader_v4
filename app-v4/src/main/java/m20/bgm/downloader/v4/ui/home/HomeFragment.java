package m20.bgm.downloader.v4.ui.home;

import android.R;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.widget.SearchView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import m20.bgm.downloader.v4.BrowserActivity;
import m20.bgm.downloader.v4.SearchActivity;
import m20.bgm.downloader.v4.SettingsActivity;
import m20.bgm.downloader.v4.CalendarActivity;
import m20.bgm.downloader.v4.calendar.CalendarJSON;
import m20.bgm.downloader.v4.calendar.Items;
import m20.bgm.downloader.v4.calendar.ListItem;
import m20.bgm.downloader.v4.component.URL;
import m20.bgm.downloader.v4.databinding.FragmentHomeBinding;
import m20.bgm.downloader.v4.manager.FavoritesManager;
import m20.bgm.downloader.v4.manager.SearchHistoryManager.SearchHistoryManager;
import m20.bgm.downloader.v4.manager.SettingsManager;
import m20.bgm.downloader.v4.widget.LinearListView;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.xutils.common.util.DensityUtil;
import org.xutils.image.ImageOptions;
import org.xutils.x;

/** 首页：收藏关键词快捷入口 + “今日上映”番剧列表，数据来自 bangumi 日历接口。 */
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private ArrayAdapter<String> collectionAdapter;
    private FavoritesManager favoritesManager;
    private View fragmentView;
    private SearchView searchView;
    // 日历 JSON 的内存缓存，null 表示本页生命周期内尚未拉取成功
    private String anime_calendar_data = null;
    AdapterView.OnItemLongClickListener onItemLongClickListener = new AdapterView.OnItemLongClickListener() {
        @Override
        public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
            // 长按收藏项 = 删除该收藏关键词，随后重新加载列表
            HomeFragment.this.favoritesManager.removeFavoriteKeyword((String) ((TextView) view.findViewById(R.id.text1)).getText());
            HomeFragment homeFragment = HomeFragment.this;
            homeFragment.loadCollection(homeFragment.fragmentView);
            return true;
        }
    };
    SearchView.OnQueryTextListener onQueryTextListener = new SearchView.OnQueryTextListener() {
        @Override
        public boolean onQueryTextChange(String newText) {
            return true;
        }

        @Override
        public boolean onQueryTextSubmit(final String query) {
            // 提交即跳 SearchActivity；是否记录历史由 save_history 开关决定，写入放子线程
            HomeFragment.this.startActivity(new Intent(HomeFragment.this.getActivity(), (Class<?>) SearchActivity.class).putExtra("keyword", query));
            if (!new SettingsManager(HomeFragment.this.getActivity()).getValue("save_history", "true").equals("true")) {
                return true;
            }
            new Thread(new Runnable() {
                @Override
                public void run() {
                    new SearchHistoryManager(HomeFragment.this.getActivity()).saveSearchHistory(query);
                }
            }).start();
            return true;
        }
    };
    AdapterView.OnItemClickListener collectionItemClickListener = new AdapterView.OnItemClickListener() {
        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            // 点收藏项：把关键词填入搜索框并触发一次搜索提交
            HomeFragment.this.searchView.setQuery((CharSequence) HomeFragment.this.collectionAdapter.getItem(position), true);
        }
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FragmentHomeBinding fragmentHomeBindingInflate = FragmentHomeBinding.inflate(inflater, container, false);
        this.binding = fragmentHomeBindingInflate;
        ConstraintLayout root = fragmentHomeBindingInflate.getRoot();
        SearchView searchView = (SearchView) root.findViewById(m20.bgm.downloader.v4.R.id.search_view);
        this.searchView = searchView;
        searchView.setOnQueryTextListener(this.onQueryTextListener);
        return root;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.favoritesManager = new FavoritesManager(getActivity());
        this.fragmentView = view;
        loadCollection(view);
        ((ImageView) view.findViewById(m20.bgm.downloader.v4.R.id.settings_button)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HomeFragment.this.startActivity(new Intent(HomeFragment.this.getActivity(), (Class<?>) SettingsActivity.class));
            }
        });
        // 以图搜番入口：选择 trace.moe / ai.animedb.cn 后在浏览器打开
        ((LinearLayout) view.findViewById(m20.bgm.downloader.v4.R.id.image_search_anime)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HomeFragment.this.selectImageSearchAnime();
            }
        });
        // 番剧日历入口：把已抓取的日历 JSON 写入缓存，CalendarActivity 只从缓存读取展示
        ((LinearLayout) view.findViewById(m20.bgm.downloader.v4.R.id.anime_calendar)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (HomeFragment.this.anime_calendar_data != null) {
                    new SettingsManager(HomeFragment.this.getActivity()).saveValue("calendar_json", HomeFragment.this.anime_calendar_data);
                }
                HomeFragment.this.startActivity(new Intent(HomeFragment.this.getActivity(), (Class<?>) CalendarActivity.class));
            }
        });
        loadReleasedToday(view);
    }

    /** 以图搜番：弹出站点选择，选定后在浏览器打开对应站点。 */
    private void selectImageSearchAnime() {
        String[] arr = {"trace.moe", "ai.animedb.cn"};
        new MaterialAlertDialogBuilder(getActivity())
                .setTitle(getText(m20.bgm.downloader.v4.R.string.image_search_anime))
                .setItems(arr, (dialog, which) -> {
                    String url = which == 0 ? "https://trace.moe/" : "https://ai.animedb.cn/";
                    Intent intent = new Intent(getActivity(), BrowserActivity.class);
                    intent.putExtra("url", url);
                    intent.putExtra("title", getText(m20.bgm.downloader.v4.R.string.image_search_anime));
                    intent.putExtra("allow_new_page_loading", true);
                    startActivity(intent);
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        this.binding = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        // 从搜索/设置页返回时收藏可能已变，回到前台即刷新
        loadCollection(this.fragmentView);
    }

    public void loadCollection(View view) {
        GridView gridView = (GridView) view.findViewById(m20.bgm.downloader.v4.R.id.collection_gridview);
        List<String> allFavoriteKeywords = this.favoritesManager.getAllFavoriteKeywords();
        if (allFavoriteKeywords.size() > 0) {
            // 有收藏才显示标题与网格；无收藏整体隐藏（setVisibility 0/8 即 VISIBLE/GONE）
            view.findViewById(m20.bgm.downloader.v4.R.id.collection_title).setVisibility(0);
            view.findViewById(m20.bgm.downloader.v4.R.id.collection_gridview).setVisibility(0);
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(getActivity(), m20.bgm.downloader.v4.R.layout.collection_list_item, allFavoriteKeywords);
            gridView.setAdapter((ListAdapter) arrayAdapter);
            this.collectionAdapter = arrayAdapter;
            gridView.setOnItemLongClickListener(this.onItemLongClickListener);
            gridView.setOnItemClickListener(this.collectionItemClickListener);
            freshCollectionViewHeight(gridView, allFavoriteKeywords.toArray().length);
            return;
        }
        view.findViewById(m20.bgm.downloader.v4.R.id.collection_title).setVisibility(8);
        view.findViewById(m20.bgm.downloader.v4.R.id.collection_gridview).setVisibility(8);
    }

    private void freshCollectionViewHeight(GridView view, int length) {
        // 收藏区固定 3 列，按 (项数+2)/3 行数 × 60dp 手动算高度，避免 GridView 自适应高度异常
        int iApplyDimension = (int) TypedValue.applyDimension(1, ((int) Math.ceil(((double) length) / 3.0d)) * 60, getResources().getDisplayMetrics());
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = iApplyDimension;
        view.setLayoutParams(layoutParams);
    }

    public void loadReleasedToday(final View view) {
        // 有缓存直接铺数据并做淡入淡出；无缓存则先异步请求，回调里再次进入本方法
        if (this.anime_calendar_data == null) {
            loadReleasedTodayRequireData(view);
        } else {
            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    HomeFragment.this.loadReleasedTodayListData(view);
                    AlphaAnimation alphaAnimation = new AlphaAnimation(1.0f, 0.0f);
                    alphaAnimation.setDuration(150L);
                    alphaAnimation.setFillAfter(true);
                    final AlphaAnimation alphaAnimation2 = new AlphaAnimation(0.0f, 1.0f);
                    alphaAnimation2.setDuration(150L);
                    alphaAnimation2.setFillAfter(true);
                    final ProgressBar progressBar = (ProgressBar) view.findViewById(m20.bgm.downloader.v4.R.id.released_today_progress);
                    final TextView textView = (TextView) view.findViewById(m20.bgm.downloader.v4.R.id.released_today);
                    final LinearListView linearListView = (LinearListView) view.findViewById(m20.bgm.downloader.v4.R.id.released_today_list);
                    progressBar.startAnimation(alphaAnimation);
                    progressBar.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        progressBar.setVisibility(8);
                            textView.startAnimation(alphaAnimation2);
                            textView.setVisibility(0);
                            linearListView.startAnimation(alphaAnimation2);
                            linearListView.setVisibility(0);
                        }
                    }, 150L);
                }
            });
        }
    }

    private void loadReleasedTodayRequireData(final View view) {
        // 去掉默认 UA 换成站点通用 UA，避免日历接口按 UA 拦截
        new OkHttpClient().newCall(new Request.Builder().url(URL.bgmCalendarUrl).removeHeader("User-Agent").addHeader("User-Agent", URL.commonUA).build()).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                HomeFragment.this.getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ((ProgressBar) view.findViewById(m20.bgm.downloader.v4.R.id.released_today_progress)).setVisibility(8);
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    if (response.body() == null) {
                        return;
                    }
                    // 先原样缓存响应再走列表加载；接口异常时可能返回 HTML，解析容错在 loadReleasedTodayListData
                    HomeFragment.this.anime_calendar_data = response.body().string();
                    HomeFragment.this.loadReleasedToday(view);
                } catch (Exception unused) {
                    // 读响应体失败静默跳过，避免回调线程异常
                }
            }
        });
    }

    public void loadReleasedTodayListData(View view) {
        int total;
        CalendarJSON[] calendarJSONArr;
        // Gson 解析必须 try/catch：日历接口 404 时会返回 HTML，直接解析抛异常会导致线程崩溃
        try {
            calendarJSONArr = (CalendarJSON[]) new Gson().fromJson(this.anime_calendar_data, CalendarJSON[].class);
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Failed to parse calendar data", e);
            return;
        }
        if (calendarJSONArr == null || calendarJSONArr.length == 0) {
            return;
        }
        // Calendar.get(7) 周日=1..周六=7，映射成 JSON 数组下标（周日=5、周一=6、周二=0…周六=4），写死需与接口顺序一致
        int i = Calendar.getInstance().get(7);
        char c = 5;
        if (i != 1) {
            if (i == 2) {
                c = 6;
            } else if (i == 4) {
                c = 1;
            } else if (i == 5) {
                c = 2;
            } else if (i != 6) {
                c = i != 7 ? (char) 0 : (char) 4;
            } else {
                c = 3;
            }
        }
        // 越界、当天无数据或 items 为空均直接返回，避免首页列表渲染中断
        if (c >= calendarJSONArr.length || calendarJSONArr[c] == null || calendarJSONArr[c].getItems() == null) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        final int size = calendarJSONArr[c].getItems().size();
        for (int i2 = 0; i2 < size; i2++) {
            Items items = calendarJSONArr[c].getItems().get(i2);
            String name_cn = items.getName_cn();
            String common = "";
            // 中文名为空回退原名；封面、评分字段可能缺失，各自 try/catch 兜底为空串/0
            if (name_cn.equals("")) {
                name_cn = items.getName();
            }
            String str = name_cn;
            try {
                common = items.getImages().getCommon();
            } catch (Exception unused) {
            }
            String str2 = common;
            double score = 0.0d;
            try {
                score = items.getRating().getScore();
                total = items.getRating().getTotal();
            } catch (Exception unused2) {
                total = 0;
            }
            arrayList.add(new ListItem(str, str2, score, total));
        }
        try {
            ((LinearListView) view.findViewById(m20.bgm.downloader.v4.R.id.released_today_list)).setAdapter(new ArrayAdapter<ListItem>(getActivity(), m20.bgm.downloader.v4.R.layout.calendar_anime_item, arrayList) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    if (convertView == null) {
                        convertView = LayoutInflater.from(getContext()).inflate(m20.bgm.downloader.v4.R.layout.calendar_anime_item, parent, false);
                    }
                    TextView textView = (TextView) convertView.findViewById(m20.bgm.downloader.v4.R.id.anime_title);
                    TextView textView2 = (TextView) convertView.findViewById(m20.bgm.downloader.v4.R.id.anime_score);
                    TextView textView3 = (TextView) convertView.findViewById(m20.bgm.downloader.v4.R.id.anime_score_people);
                    final ListItem item = getItem(position);
                    if (item != null) {
                        textView.setText(item.getName());
                        textView2.setText(item.getScore() + "");
                        textView3.setText(item.getScorePeople() + "");
                        x.image().bind((ImageView) convertView.findViewById(m20.bgm.downloader.v4.R.id.anime_picture), item.getPicture(), new ImageOptions.Builder().setRadius(DensityUtil.dip2px(5.0f)).build());
                        ((LinearLayout) convertView.findViewById(m20.bgm.downloader.v4.R.id.item_linear)).setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                HomeFragment.this.searchView.setQuery(item.getName(), true);
                            }
                        });
                        if (position == size - 1) {
                            // 最后一项隐藏分割线
                            convertView.findViewById(m20.bgm.downloader.v4.R.id.dividing_line).setVisibility(8);
                        }
                    }
                    return convertView;
                }
            });
        } catch (Exception unused3) {
            // 适配器构造/设置失败静默容错，首页其余功能不受影响
        }
        // 日历数据加载完成后才显示“番剧日历 / 以图搜番”两个入口（与 4.0.3.1 一致）
        view.findViewById(m20.bgm.downloader.v4.R.id.anime_calendar).setVisibility(View.VISIBLE);
        view.findViewById(m20.bgm.downloader.v4.R.id.image_search_anime).setVisibility(View.VISIBLE);
    }
}
