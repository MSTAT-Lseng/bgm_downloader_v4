package m20.bgm.downloader.v4.ui.calendar;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;

import com.google.gson.Gson;

import java.util.List;

import m20.bgm.downloader.v4.SearchActivity;
import m20.bgm.downloader.v4.calendar.CalendarJSON;
import m20.bgm.downloader.v4.calendar.Images;
import m20.bgm.downloader.v4.calendar.Items;
import m20.bgm.downloader.v4.databinding.CollectionItemBinding;
import m20.bgm.downloader.v4.databinding.FragmentCalendarBinding;
import m20.bgm.downloader.v4.manager.SettingsManager;

import org.xutils.x;

/**
 * 日历中某一天的 Fragment，通过 tab_number 参数决定展示缓存数组里的哪一天。
 * 所有 Gson 解析都包裹 try/catch 并逐层判空，避免缓存被污染（例如 404 HTML）时崩溃。
 */
public class MyFragment extends Fragment {

    private static final String ARG_TAB_NUMBER = "tab_number";
    private static final String TAG = "MyFragment";

    public static MyFragment newInstance(int tabNumber) {
        MyFragment fragment = new MyFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TAB_NUMBER, tabNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FragmentCalendarBinding binding = FragmentCalendarBinding.inflate(inflater, container, false);
        LinearLayout content = binding.content;

        Bundle args = getArguments();
        int tabNumber = args != null ? args.getInt(ARG_TAB_NUMBER, 0) : 0;
        int index = tabNumber - 1;

        try {
            String json = new SettingsManager(requireActivity()).getValue("calendar_json", "");
            if (TextUtils.isEmpty(json)) {
                return binding.getRoot();
            }
            // 与 4.0.2.5 一致：解析的是主页已缓存的字符串，不在本页发起 HTTP 请求。
            CalendarJSON[] days = new Gson().fromJson(json, CalendarJSON[].class);
            if (days == null || index < 0 || index >= days.length) {
                return binding.getRoot();
            }
            CalendarJSON day = days[index];
            if (day == null) {
                return binding.getRoot();
            }
            List<Items> items = day.getItems();
            if (items == null) {
                return binding.getRoot();
            }

            for (Items item : items) {
                if (item == null) {
                    continue;
                }
                String title = item.getName_cn();
                if (TextUtils.isEmpty(title)) {
                    title = item.getName();
                }
                final String keyword = TextUtils.isEmpty(title) ? "" : title;
                String name = item.getName();
                String subtitle = name == null ? "" : name;

                String imageUrl = "";
                try {
                    Images images = item.getImages();
                    if (images != null && !TextUtils.isEmpty(images.getCommon())) {
                        imageUrl = images.getCommon();
                    }
                } catch (Exception ignored) {
                    imageUrl = "";
                }

                CollectionItemBinding row = CollectionItemBinding.inflate(inflater, content, false);
                row.title.setText(keyword);
                row.subtitle.setText(subtitle);
                if (!TextUtils.isEmpty(imageUrl)) {
                    try {
                        x.image().bind(row.picture, imageUrl);
                    } catch (Exception ignored) {
                        // 封面加载失败不影响列表其余内容展示。
                    }
                }
                row.content.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(getActivity(), SearchActivity.class);
                        intent.putExtra("keyword", keyword);
                        startActivity(intent);
                    }
                });
                content.addView(row.getRoot());
            }
        } catch (Exception e) {
            // 缓存数据损坏或格式异常时只记录日志，保证页面不崩溃。
            Log.e(TAG, "番剧日历数据解析失败", e);
        }
        return binding.getRoot();
    }
}
