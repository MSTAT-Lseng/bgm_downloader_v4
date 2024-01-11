package m20.bgm.downloader.v4.calendar;

/**
 * 条目评分信息：score 为平均分，total 为评分总人数，count 为 1~10 星各档人数分布。
 */
public class Rating {
    private Count count;
    private double score;
    private int total;

    public Count getCount() {
        return this.count;
    }

    public double getScore() {
        return this.score;
    }

    public int getTotal() {
        return this.total;
    }

    public void setCount(Count count) {
        this.count = count;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
