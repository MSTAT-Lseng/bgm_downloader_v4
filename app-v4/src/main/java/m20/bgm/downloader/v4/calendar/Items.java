package m20.bgm.downloader.v4.calendar;

import java.util.Date;

/**
 * 日历条目，对应 bgm 的一个动画条目（subject）。
 * air_weekday 为 1~7（1 表示周一）；type 为条目类型（bgm 中 2 表示动画）。
 * name 为原名、name_cn 为中文名；images / rating / collection 为嵌套的图片与统计对象。
 */
public class Items {
    private Date air_date;
    private int air_weekday;
    private Collection collection;
    private long id;
    private Images images;
    private String name;
    private String name_cn;
    private int rank;
    private Rating rating;
    private String summary;
    private int type;
    private String url;

    public Date getAir_date() {
        return this.air_date;
    }

    public int getAir_weekday() {
        return this.air_weekday;
    }

    public Collection getCollection() {
        return this.collection;
    }

    public long getId() {
        return this.id;
    }

    public Images getImages() {
        return this.images;
    }

    public String getName() {
        return this.name;
    }

    public String getName_cn() {
        return this.name_cn;
    }

    public int getRank() {
        return this.rank;
    }

    public Rating getRating() {
        return this.rating;
    }

    public String getSummary() {
        return this.summary;
    }

    public int getType() {
        return this.type;
    }

    public String getUrl() {
        return this.url;
    }

    public void setAir_date(Date air_date) {
        this.air_date = air_date;
    }

    public void setAir_weekday(int air_weekday) {
        this.air_weekday = air_weekday;
    }

    public void setCollection(Collection collection) {
        this.collection = collection;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setImages(Images images) {
        this.images = images;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setName_cn(String name_cn) {
        this.name_cn = name_cn;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public void setRating(Rating rating) {
        this.rating = rating;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
