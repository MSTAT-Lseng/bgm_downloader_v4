package m20.bgm.downloader.v4.calendar;

/**
 * 列表展示用条目：无 setter，由构造函数一次性赋值，字段通常由 Items 及其 rating / images 组装而来。
 * score 为评分，scorePeople 为参与评分的人数。
 */
public class ListItem {
    private String name;
    private String picture;
    private double score;
    private int scorePeople;

    public String getName() {
        return this.name;
    }

    public String getPicture() {
        return this.picture;
    }

    public double getScore() {
        return this.score;
    }

    public int getScorePeople() {
        return this.scorePeople;
    }

    public ListItem(String name, String picture, double score, int scorePeople) {
        this.name = name;
        this.picture = picture;
        this.score = score;
        this.scorePeople = scorePeople;
    }
}
