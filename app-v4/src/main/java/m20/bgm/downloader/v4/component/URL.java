package m20.bgm.downloader.v4.component;

// 接口地址与 User-Agent 常量集中地，供各模块共用
public class URL {
    public static final String bgmCalendarUrl = "http://chulisheng.gitee.io/bgm_downloader/cdn/calendar.json";
    public static final String commonMobileUA = "Mozilla/5.0 (Linux; Android 11; Redmi K20 Pro Build/RKQ1.200826.002) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/83.0.4103.106 Mobile Safari/537.36";
    public static final String commonUA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0.4430.93 Safari/537.36";
    // 注意：configV4 与 UpdateChecker.JSON_URL 指向同一地址，此处改动不会同步到检查器
    public static final String configV4 = "https://chulisheng.gitee.io/bgm_downloader/config_v4.json";
    public static final String noticeV4 = "https://chulisheng.gitee.io/bgm_downloader/notice_v4.json";
}
