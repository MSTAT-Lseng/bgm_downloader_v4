package m20.bgm.downloader.utils.banner;

import android.app.Activity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import m20.bgm.downloader.R;
import m20.bgm.downloader.utils.UIUtils;

public class BannerDataBean {

    public Integer imageRes;
    public String imageUrl;
    public String title;
    public int viewType;

    public BannerDataBean(Integer imageRes, String title, int viewType) {
        this.imageRes = imageRes;
        this.title = title;
        this.viewType = viewType;
    }

    public BannerDataBean(String imageUrl, String title, int viewType) {
        this.imageUrl = imageUrl;
        this.title = title;
        this.viewType = viewType;
    }

    public static List<BannerDataBean> getTestData3(String data, Activity activity) {
        List<BannerDataBean> list = new ArrayList<>();

        String[] configList = data.split("\n");
        for (int l2 = 0; l2 < configList.length; l2++) {
            if (UIUtils.isDarkMode(activity)) {
                // 深色模式
                list.add(new BannerDataBean(configList[l2].split(":m2bg_split:")[1], null, 1));
            } else {
                // 非深色模式
                list.add(new BannerDataBean(configList[l2].split(":m2bg_split:")[0], null, 1));
            }
        }

        return list;
    }

    public static List<String> getColors(int size) {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add(getRandColor());
        }
        return list;
    }

    /**
     * 获取十六进制的颜色代码.例如  "#5A6677"
     * 分别取R、G、B的随机值，然后加起来即可
     *
     * @return String
     */
    public static String getRandColor() {
        String R, G, B;
        Random random = new Random();
        R = Integer.toHexString(random.nextInt(256)).toUpperCase();
        G = Integer.toHexString(random.nextInt(256)).toUpperCase();
        B = Integer.toHexString(random.nextInt(256)).toUpperCase();

        R = R.length() == 1 ? "0" + R : R;
        G = G.length() == 1 ? "0" + G : G;
        B = B.length() == 1 ? "0" + B : B;

        return "#" + R + G + B;
    }

}
