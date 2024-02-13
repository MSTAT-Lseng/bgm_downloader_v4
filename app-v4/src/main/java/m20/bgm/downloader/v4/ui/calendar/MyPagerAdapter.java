package m20.bgm.downloader.v4.ui.calendar;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.Locale;

/**
 * 日历七天分页适配器：周一到周日共 7 页。
 */
public class MyPagerAdapter extends FragmentPagerAdapter {

    public MyPagerAdapter(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int position) {
        // 原实现传入的 tab 编号从 1 开始，Fragment 内部再减 1 得到数组下标。
        return MyFragment.newInstance(position + 1);
    }

    @Override
    public int getCount() {
        return 7;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        boolean simplifiedChinese = isChineseSimplified();
        switch (position) {
            case 0:
                return simplifiedChinese ? "周一" : "Mon";
            case 1:
                return simplifiedChinese ? "周二" : "Tue";
            case 2:
                return simplifiedChinese ? "周三" : "Wed";
            case 3:
                return simplifiedChinese ? "周四" : "Thu";
            case 4:
                return simplifiedChinese ? "周五" : "Fri";
            case 5:
                return simplifiedChinese ? "周六" : "Sat";
            case 6:
                return simplifiedChinese ? "周日" : "Sun";
            default:
                return "";
        }
    }

    /** 仅中国大陆简体中文环境下显示“周一”这类标题，其余语言显示英文缩写。 */
    private boolean isChineseSimplified() {
        Locale locale = Locale.getDefault();
        return "zh".equals(locale.getLanguage()) && "CN".equals(locale.getCountry());
    }
}
