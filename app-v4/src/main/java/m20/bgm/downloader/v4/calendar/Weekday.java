package m20.bgm.downloader.v4.calendar;

/**
 * 星期信息（日历接口中的 weekday）：id 为 1~7，1 表示周一；cn / en / ja 为中 / 英 / 日三种语言名称。
 */
public class Weekday {
    private String cn;
    private String en;
    private int id;
    private String ja;

    public String getCn() {
        return this.cn;
    }

    public String getEn() {
        return this.en;
    }

    public int getId() {
        return this.id;
    }

    public String getJa() {
        return this.ja;
    }

    public void setCn(String cn) {
        this.cn = cn;
    }

    public void setEn(String en) {
        this.en = en;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setJa(String ja) {
        this.ja = ja;
    }
}
