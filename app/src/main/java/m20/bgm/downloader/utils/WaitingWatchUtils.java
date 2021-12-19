package m20.bgm.downloader.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import m20.bgm.downloader.utils.db.WaitingWatchDatabaseHelper;

public class WaitingWatchUtils {

    WaitingWatchDatabaseHelper waitingWatchDatabaseHelper; // 数据库链接
    SQLiteDatabase sqLiteDatabase; // 获取数据库相关权限
    ContentValues contentValues = new ContentValues(); // 存储的键值对容器

    // 插入稍后再看，传参收藏的关键词、Context
    public void insertKeyword(String name, Context context) {
        waitingWatchDatabaseHelper = new WaitingWatchDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = waitingWatchDatabaseHelper.getWritableDatabase(); // 获取可写权限
        contentValues.put(waitingWatchDatabaseHelper.KeywordTableBgmName, name); // 存储关键词
        sqLiteDatabase.insert(waitingWatchDatabaseHelper.KeywordTableName, null, contentValues); // 插入数据
    }

    // 读取稍后再看，传参 Context
    public Cursor queryKeyword(Context context) {
        waitingWatchDatabaseHelper = new WaitingWatchDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = waitingWatchDatabaseHelper.getReadableDatabase(); // 获取可读权限
        // 创建游标对象
        Cursor cursor = sqLiteDatabase.query(waitingWatchDatabaseHelper.KeywordTableName, new String[]{waitingWatchDatabaseHelper.KeywordTableBgmName}, null,null,null,null,null);
        return cursor;
    }

    // 删除稍后再看，传参关键词，Context
    public void removeKeyword(String keyword, Context context) {
        waitingWatchDatabaseHelper = new WaitingWatchDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = waitingWatchDatabaseHelper.getWritableDatabase(); // 获取可写权限
        sqLiteDatabase.delete(waitingWatchDatabaseHelper.KeywordTableName, waitingWatchDatabaseHelper.KeywordTableBgmName + " = ?", new String[]{keyword}); // 删除数据
    }

    // 生成稍后再看格式
    public String createWWCFormat(double id, String si, String name, String link) {
        return "m20_bgmdown_wwc_id=" + id + "|m20_bgmdown_wwc_si=" + si + "|m20_bgmdown_wwc_name=" + name + "|m20_bgmdown_wwc_link=" + link;
    }

    // 获取格式解析后数据，传参原始数据，请求类型
    public static String getWWCFormatResult(String data, String reuType) {
        String dataContainer = "";
        switch (reuType) {
            case "id":
                dataContainer = data.substring(data.indexOf("m20_bgmdown_wwc_id=") + "m20_bgmdown_wwc_id=".length(), data.indexOf("|m20_bgmdown_wwc_si="));
                break;
            case "si":
                dataContainer = data.substring(data.indexOf("|m20_bgmdown_wwc_si=") + "|m20_bgmdown_wwc_si=".length(), data.indexOf("|m20_bgmdown_wwc_name="));
                break;
            case "name":
                dataContainer = data.substring(data.indexOf("|m20_bgmdown_wwc_name=") + "|m20_bgmdown_wwc_name=".length(), data.indexOf("|m20_bgmdown_wwc_link="));
                break;
            case "link":
                dataContainer = data.substring(data.indexOf("|m20_bgmdown_wwc_link=") + "|m20_bgmdown_wwc_link=".length());
                break;
        }
        return dataContainer;
    }

}
