package m20.bgm.downloader.v4.component;

import android.app.Activity;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import java.util.ArrayList;
import m20.bgm.downloader.v4.R;
import m20.bgm.downloader.v4.dashboard.acgrip.AcgRipSearch;
import m20.bgm.downloader.v4.dashboard.agefans.AgeFansSearch;
import m20.bgm.downloader.v4.dashboard.dmxq.DmxqSearch;
import m20.bgm.downloader.v4.dashboard.libvio.LibvioSearch;
import m20.bgm.downloader.v4.dashboard.mikan.MikanSearch;
import m20.bgm.downloader.v4.dashboard.qimiqmi.QimiqimiSearch;
import m20.bgm.downloader.v4.dashboard.ysjdm.YsjdmSearch;
import m20.bgm.downloader.v4.manager.SettingsManager;

public class Search {
    // dashboard 为站点标识（acgrip/agefans/mikan/dmxq/ysjdm/libvio），据此分发到对应搜索实现
    public static void loadSearch(Activity activity, String keyword, String dashboard, SettingsManager settingsManager, int page) {
        LinearLayout linearLayout = (LinearLayout) activity.findViewById(R.id.search_linear);
        linearLayout.removeAllViews();
        // 8 = GONE：搜索进行中先隐藏分页控件，等结果返回后再由 showPageSpinner 显示
        activity.findViewById(R.id.pageFrameLinear).setVisibility(8);
        ProgressBar progressBar = new ProgressBar(activity);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 17;
        layoutParams.topMargin = (int) activity.getResources().getDimension(R.dimen.margin_50dp);
        layoutParams.bottomMargin = (int) activity.getResources().getDimension(R.dimen.margin_50dp);
        progressBar.setLayoutParams(layoutParams);
        linearLayout.addView(progressBar);
        try {
            if (dashboard.equals("acgrip")) {
                AcgRipSearch.search(activity, keyword, page, settingsManager);
            } else if (dashboard.equals("agefans")) {
                AgeFansSearch.search(activity, keyword, page, settingsManager);
            } else if (dashboard.equals("mikan")) {
                MikanSearch.search(activity, keyword, page, settingsManager);
            } else if (dashboard.equals("dmxq")) {
                DmxqSearch.search(activity, keyword, page, settingsManager);
            } else if (dashboard.equals("ysjdm")) {
                YsjdmSearch.search(activity, keyword, page, settingsManager);
            } else if (dashboard.equals("libvio")) {
                LibvioSearch.search(activity, keyword, page, settingsManager);
            } else if (dashboard.equals("qimiqimi")) {
                QimiqimiSearch.search(activity, keyword, page, settingsManager);
            }
        // 各站点搜索抛出的异常一律吞掉，失败时界面只留下无结果的转圈
        } catch (Exception unused) {
        }
    }

    public static void loadSearchEmpty(Activity activity, String text) {
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(-1, -2);
        TextView textView = new TextView(activity);
        textView.setLayoutParams(layoutParams);
        textView.setText(text);
        textView.setPadding(35, 500, 35, 500);
        textView.setGravity(17);
        LinearLayout linearLayout = (LinearLayout) activity.findViewById(R.id.search_linear);
        linearLayout.removeAllViews();
        linearLayout.addView(textView);
    }

    public static Spinner showPageSpinner(Activity activity, int pageNumber, int page) {
        Spinner spinner = (Spinner) activity.findViewById(R.id.pageSpinner);
        ArrayList arrayList = new ArrayList();
        for (int i = 1; i <= pageNumber; i++) {
            arrayList.add(Integer.valueOf(i));
        }
        ArrayAdapter arrayAdapter = new ArrayAdapter(activity, android.R.layout.simple_spinner_item, arrayList);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter((SpinnerAdapter) arrayAdapter);
        // page 从 1 计，Spinner 下标从 0 计
        spinner.setSelection(page - 1);
        ((TextView) activity.findViewById(R.id.pageTotalText)).setText("/ " + pageNumber + " " + activity.getResources().getString(R.string.page_piker_end));
        activity.findViewById(R.id.pageFrameLinear).setVisibility(0);
        return spinner;
    }
}
