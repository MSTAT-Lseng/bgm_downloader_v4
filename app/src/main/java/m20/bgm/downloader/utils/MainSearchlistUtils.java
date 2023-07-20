package m20.bgm.downloader.utils;

import android.app.Activity;
import android.graphics.Color;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Objects;

import m20.bgm.downloader.MainActivity;
import m20.bgm.downloader.R;

public class MainSearchlistUtils {

    public static String[] getSearchList() {
        // 搜索源列表信息
        String[] searchlist = new String[32];
        searchlist[0] = "蜜柑计划,https://mikanani.me/";
        searchlist[1] = "嘶哩嘶哩,https://www.silisilifun.com/";
        searchlist[2] = "樱花动漫,http://www.dm88.me/";
        searchlist[3] = "AGE动漫,https://www.agemys.net/";
        searchlist[4] = "布丁520,https://buding3.com/";
        searchlist[5] = "ACG.RIP,https://acg.rip/";
        searchlist[6] = "奇米奇米,http://www.qimiqimi.net/";
        searchlist[7] = "漫岛TV,https://www.mandaoo.com/";
        searchlist[8] = "动漫岛,http://www.dmd85.com/";
        searchlist[9] = "ZzzFun,http://www.zzzfun.one/";
        searchlist[10] = "AcFun 弹幕视频网,https://www.acfun.cn/";
        searchlist[11] = "MioBT,http://miobt.com/";
        searchlist[12] = "哈哩哈哩,http://halihali1.com/";
        searchlist[13] = "末日动漫库,https://share.acgnx.se/";
        searchlist[14] = "Dfys6,http://dfys6.com/";
        searchlist[15] = "Myself动漫,https://myself-bbs.com/";
        searchlist[16] = "动漫啦,http://www.dmla.cc/";
        searchlist[17] = "Gimy剧迷,https://gimytv.tv/";
        searchlist[18] = "Yhdmp,https://www.yhdmp.net/";
        searchlist[19] = "Omofun,https://omofun.tv/";
        searchlist[20] = "OCOC,https://ococ.me/";
        searchlist[21] = "异世界动漫,https://www.ysjdm.net/";
        searchlist[22] = "cokemv,http://cokemv.me/";
        searchlist[23] = "大米星球,https://www.dmxq.cc/";
        searchlist[24] = "gzb007,https://www.gzb007.com/";
        searchlist[25] = "樱花cd,http://www.yinghuacd.com/";
        searchlist[26] = "EDD动漫,http://www.edddh3.com/";
        searchlist[27] = "布米米影视,http://www.bumimi3.com/";
        searchlist[28] = "cykz,https://www.cykz.net/";
        searchlist[29] = "freeok,https://www.freeok.vip/";
        searchlist[30] = "MX动漫,http://www.mxdm8.com/";
        searchlist[31] = "提交搜索源,https://wj.qq.com/s2/10995725/92ad/";
        return searchlist;
    }

    public static void configSearchlist(Activity activity) {
        String[] searchlist = getSearchList();
        // 循环添加搜索源到侧边栏
        for (String s : searchlist) {
            // 初始化搜索源条目控件
            LinearLayout siLinear = new LinearLayout(activity); // 条目的容器
            siLinear.setPadding(50, 35, 50, 35);
            siLinear.setOrientation(LinearLayout.VERTICAL);
            siLinear.setBackground(UIUtils.getSelectableItemBackground(activity));
            TextView siName = new TextView(activity); // 搜索源名称
            siName.setTextSize(15);
            if (UIUtils.isDarkMode(activity)) {
                siName.setTextColor(activity.getResources().getColor(R.color.grey_400));
            } else {
                siName.setTextColor(Color.BLACK);
            }
            TextView siUrl = new TextView(activity); // 搜索源网址
            siUrl.setPadding(0, 5, 0, 0);
            siUrl.setTextSize(13);
            if (UIUtils.isDarkMode(activity)) {
                siUrl.setTextColor(activity.getResources().getColor(R.color.grey_600));
            }
            siLinear.addView(siName); // 将搜索源名称添加到容器
            siLinear.addView(siUrl); // 将搜索源网址添加到容器

            String[] siInfo = s.split(","); // 切割搜索源名称和搜索源网址
            siName.setText(siInfo[0]); // 设置搜索源名称
            if (Objects.equals(siInfo[0], "提交搜索源")) {
                siUrl.setText("可以提交网站让资源更丰富！");
            } else {
                siUrl.setText(siInfo[1]); // 设置搜索源网址
            }

            siLinear.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    IntentUtils.openUrl(siInfo[1], activity); // 打开网址
                }
            });
            ((LinearLayout) activity.findViewById(R.id.main_drawer_searchindex)).addView(siLinear); // 添加包装好的条目
        }
    }

}
