package m20.bgm.downloader.v4.calendar;

/**
 * 条目封面的多种尺寸图片 URL（large/common/medium/small/grid），按展示场景选用；grid 为最小网格缩略图。
 */
public class Images {
    private String common;
    private String grid;
    private String large;
    private String medium;
    private String small;

    public String getCommon() {
        return this.common;
    }

    public String getGrid() {
        return this.grid;
    }

    public String getLarge() {
        return this.large;
    }

    public String getMedium() {
        return this.medium;
    }

    public String getSmall() {
        return this.small;
    }

    public void setCommon(String common) {
        this.common = common;
    }

    public void setGrid(String grid) {
        this.grid = grid;
    }

    public void setLarge(String large) {
        this.large = large;
    }

    public void setMedium(String medium) {
        this.medium = medium;
    }

    public void setSmall(String small) {
        this.small = small;
    }
}
