package m20.bgm.downloader.v4.calendar;

/**
 * 条目的收藏统计；只保留 doing（当前在看/追番人数），bgm 的 wish、collect 等其余计数未使用。
 */
public class Collection {
    private int doing;

    public int getDoing() {
        return this.doing;
    }

    public void setDoing(int doing) {
        this.doing = doing;
    }
}
