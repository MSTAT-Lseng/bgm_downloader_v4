package m20.bgm.downloader.utils;

import java.util.Map;

import okhttp3.HttpUrl;

public class UrlUtils {

    // 带参数的 Get 网址生成，传参网址、GET参数
    public static String getParamUrl(String url, Map<String, Object> params) {
        HttpUrl.Builder builder = HttpUrl.parse(url).newBuilder();

        if (params != null && params.size() > 0) {
            for (String key : params.keySet()) {
                builder.addQueryParameter(key, (String) params.get(key));
            }
        }
        String newUrl = builder.build().toString();

        return newUrl;
    }

    // 相对网址转绝对网址，传参 相对网址/绝对网址，网站根域名（例：www.baidu.com），网站协议类别（http、https）自动判断路径类别，输出为绝对网址
    public static String pathConvert(String path, String domain, String domainType) {
        String outputUrl; // 定义输出字符
        if (path.startsWith("//")) {
            outputUrl = domainType + ":" + path; // 网站协议拼接
        } else if (path.startsWith("/")) {
            outputUrl = domainType + "://" + domain + path; // 网站根目录拼接
        } else {
            outputUrl = path; // 已经是绝对网址
        }
        return outputUrl; // 返回处理过的链接
    }

}
