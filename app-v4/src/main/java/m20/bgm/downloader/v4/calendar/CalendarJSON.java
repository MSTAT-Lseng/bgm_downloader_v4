package m20.bgm.downloader.v4.calendar;

import java.util.List;

/**
 * 日历接口响应的根对象：weekday 为星期信息，items 为该日播出的动画条目列表。
 */
public class CalendarJSON {
    private List<Items> items;
    private Weekday weekday;

    public List<Items> getItems() {
        return this.items;
    }

    public Weekday getWeekday() {
        return this.weekday;
    }

    public void setItems(List<Items> items) {
        this.items = items;
    }

    public void setWeekday(Weekday weekday) {
        this.weekday = weekday;
    }
}
