package m20.bgm.downloader.utils;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.util.Log;
import android.view.Gravity;

import org.xutils.common.util.DensityUtil;

public class WidgetUtils {
    // 获取番剧详情控件背景 BitmapDrawable，传参 byte[] imageData图像数据，Activity
    public static BitmapDrawable getBgmInfoBackground(byte[] imageData, Activity activity) {
        float scaleFactor = 1; // 采样值
        float blur = 75; // 模糊度
        Bitmap bitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.length);
        //创建一个长宽等比缩小的Bitmap
        int bitmap_width = bitmap.getWidth();
        int bitmap_hight = bitmap.getHeight();
        Bitmap overlay = Bitmap.createBitmap((int) (bitmap_width / scaleFactor), (int) (bitmap_hight / scaleFactor), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(overlay);
        //将canvas按照bitmap等量缩放，模糊处理的图片才能显示正常
        canvas.scale(1 / scaleFactor, 1 / scaleFactor);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(bitmap, 0, 0, paint);
        //对采样后的bitmap进行模糊处理，缩放采样后的图片处理比原图处理要省很多时间和内存开销
        overlay = FastBlur.doBlur(overlay, (int) blur, false);
        //模糊处理后的图片设置为头部布局背景图
        BitmapDrawable bitmapDrawable = new BitmapDrawable(activity.getResources(), overlay);
        // 判断图像的高度是否小于番剧详情范围的高度，如果小于则全部填充，如果大于则只填充宽度
        Log.i("bgmimage_px2dip", DensityUtil.px2dip(bitmapDrawable.getIntrinsicHeight()) + "");
        if (DensityUtil.px2dip(bitmapDrawable.getIntrinsicHeight()) < 130) {
            bitmapDrawable.setGravity(Gravity.FILL);
        } else {
            bitmapDrawable.setGravity(Gravity.FILL_HORIZONTAL);
        }
        bitmapDrawable.setDither(true);
        return bitmapDrawable;
    }
}
