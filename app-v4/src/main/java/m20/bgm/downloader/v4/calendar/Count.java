package m20.bgm.downloader.v4.calendar;

/**
 * 评分星级分布：c1~c10 对应 1~10 星各档人数（bgm 为 10 分制）。
 * 坑：getter 固定返回常量 1~10，setter 忽略入参写死常量，并未真正保存/反序列化星级人数。
 */
public class Count {
    private int c1;
    private int c10;
    private int c2;
    private int c3;
    private int c4;
    private int c5;
    private int c6;
    private int c7;
    private int c8;
    private int c9;

    public int get1() {
        return 1;
    }

    public int get10() {
        return 10;
    }

    public int get2() {
        return 2;
    }

    public int get3() {
        return 3;
    }

    public int get4() {
        return 4;
    }

    public int get5() {
        return 5;
    }

    public int get6() {
        return 6;
    }

    public int get7() {
        return 7;
    }

    public int get8() {
        return 8;
    }

    public int get9() {
        return 9;
    }

    public void set1(int c1) {
        this.c1 = 1;
    }

    public void set10(int c10) {
        this.c10 = 10;
    }

    public void set2(int c2) {
        this.c2 = 2;
    }

    public void set3(int c3) {
        this.c3 = 3;
    }

    public void set4(int c4) {
        this.c4 = 4;
    }

    public void set5(int c5) {
        this.c5 = 5;
    }

    public void set6(int c6) {
        this.c6 = 6;
    }

    public void set7(int c7) {
        this.c7 = 7;
    }

    public void set8(int c8) {
        this.c8 = 8;
    }

    public void set9(int c9) {
        this.c9 = 9;
    }
}
