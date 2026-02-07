package m20.bgm.downloader;

public class Config {
    // 以下项目在版本更新时必须适当更新
    public static final String appVersion = "3.1.2"; // 应用版本（内部定义）
    public static final int appVersionCode = 3120; // 应用版本代码（内部定义）
    public static final boolean isTestVersionType = false; // 是否是测试版
    public static final String testAppVersion = ""; // 测试版版本号

    // 以下项目在版本更新时选择更新
    public static final String bgmCalendarUrl = "http://chulisheng.gitee.io/bgm_downloader/cdn/calendar.json"; // 番剧日历网址（CDN）
    public static final String getBgmCalendarUrlNotCDN = "http://api.bgm.tv/calendar"; // 番剧日历地址（源站）
    public static final String copyright = "© 2017-2023 过气萌新."; // 应用版权
    public static final String appCheckUrl = "https://chulisheng.gitee.io/bgm_downloader/config.json"; // APP 检查信息 URL
    public static final String appNoticeUrl = "http://chulisheng.gitee.io/bgm_downloader/notice.json"; // APP 公告请求 URL
    public static final String appMainpageTopHintUrl = "http://chulisheng.gitee.io/bgm_downloader/mainpage_top_hint.json"; // APP 主页顶部提示 URL
    public static final String commonUA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0.4430.93 Safari/537.36"; // 通用 UserAgent
    public static final String commonMobileUA = "Mozilla/5.0 (Linux; Android 11; Redmi K20 Pro Build/RKQ1.200826.002) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/83.0.4103.106 Mobile Safari/537.36";
    public static final String betaVersionUpdateChannel = "http://chulisheng.gitee.io/bgm_downloader/beta_version_update.json"; // 测试版更新渠道
    public static final String bannerUrl = "http://chulisheng.gitee.io/bgm_downloader/banner_config.html";

    // 相关URL
    public static final String blogWebsite = "http://b.mstat.top/";
    public static final String bilibiliUserURL = "https://space.bilibili.com/110941471?spm_id_from=444.41.0.0";

    // 以下项目在更新时用户制作不同渠道的差分包
    public static final String packageType = "release";

    // 以下项目在更新时更新的可能性较低
    public static final String umeng_appkey = ""; // 友盟统计 APPKey
    public static final String umeng_channel = packageType; // 友盟渠道统计标识

}
