package m20.bgm.downloader.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import m20.bgm.downloader.utils.db.CollectionDatabaseHelper;
import m20.bgm.downloader.utils.db.CustomSIDatabaseHelper;

public class CustomSIUtils {
    CustomSIDatabaseHelper customSIDatabaseHelper; // 数据库链接
    SQLiteDatabase sqLiteDatabase; // 获取数据库相关权限
    ContentValues contentValues = new ContentValues(); // 存储的键值对容器

    // 插入关键词收藏，传参收藏的关键词、Context
    public void insertKeyword(String name, Context context) {
        customSIDatabaseHelper = new CustomSIDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = customSIDatabaseHelper.getWritableDatabase(); // 获取可写权限
        contentValues.put(customSIDatabaseHelper.KeywordTableBgmName, name); // 存储关键词
        sqLiteDatabase.insert(customSIDatabaseHelper.KeywordTableName, null, contentValues); // 插入数据
    }

    // 读取关键词收藏，传参 Context
    public Cursor queryKeyword(Context context) {
        customSIDatabaseHelper = new CustomSIDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = customSIDatabaseHelper.getReadableDatabase(); // 获取可读权限
        // 创建游标对象
        Cursor cursor = sqLiteDatabase.query(customSIDatabaseHelper.KeywordTableName, new String[]{customSIDatabaseHelper.KeywordTableBgmName}, null,null,null,null,null);
        return cursor;
    }

    // 修改自定义搜索源，传参 Context，新数据，旧数据
    public void editCustomSI(Context context, String newdata, String olddata) {
        customSIDatabaseHelper = new CustomSIDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = customSIDatabaseHelper.getReadableDatabase(); // 获取可读权限

        ContentValues cv = new ContentValues();
        cv.put(customSIDatabaseHelper.KeywordTableBgmName, newdata);
        int i = sqLiteDatabase.update(customSIDatabaseHelper.KeywordTableName, cv, customSIDatabaseHelper.KeywordTableBgmName + " = ?", new String[]{olddata});
    }

    // 删除关键词收藏（所有同名条目），传参关键词，Context
    public void removeKeyword(String keyword, Context context) {
        customSIDatabaseHelper = new CustomSIDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = customSIDatabaseHelper.getWritableDatabase(); // 获取可写权限
        sqLiteDatabase.delete(customSIDatabaseHelper.KeywordTableName, customSIDatabaseHelper.KeywordTableBgmName + " = ?", new String[]{keyword}); // 删除数据
    }
}
