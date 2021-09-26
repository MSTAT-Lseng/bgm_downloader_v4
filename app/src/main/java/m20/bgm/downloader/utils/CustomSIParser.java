package m20.bgm.downloader.utils;

import android.content.Context;
import android.widget.Toast;

import java.util.Random;

import m20.bgm.downloader.customsi.AddCustomSearchIndexActivity;

public class CustomSIParser {
    // 自定义搜索源格式解析器

    // 获取搜索源名称
    public static String getSIName(String data) {
        return data.substring(data.indexOf("&bgd_pri_namestr=") + "&bgd_pri_namestr=".length(), data.indexOf("&bgd_pri_linkstr="));
    }

    // 获取搜索源入口网址
    public static String getSILink(String data) {
        return data.substring(data.indexOf("&bgd_pri_linkstr=") + "&bgd_pri_linkstr=".length(), data.indexOf("&bgd_pri_scriptstr="));
    }

    // 获取搜索源执行脚本
    public static String getSIScript(String data) {
        return data.substring(data.indexOf("&bgd_pri_scriptstr=") + "&bgd_pri_scriptstr=".length());
    }

    // 生成搜索源数据
    public static String genericSIData(String name, String link, String script, Context context) {
        String randomID = getRandomString(15);
        String dataPkg = "bgd_pri_idcode=" + randomID + "&bgd_pri_namestr=" + name + "&bgd_pri_linkstr=" + link + "&bgd_pri_scriptstr=" + script;
        return dataPkg;
    }

    // 随机字符串生成
    //length用户要求产生字符串的长度
    public static String getRandomString(int length){
        String str="abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random=new Random();
        StringBuffer sb=new StringBuffer();
        for(int i=0;i<length;i++){
            int number=random.nextInt(62);
            sb.append(str.charAt(number));
        }
        return sb.toString();
    }
}
