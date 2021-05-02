package m20.bgm.downloader.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import m20.bgm.downloader.utils.db.CollectionDatabaseHelper;

public class CollectionUtils {

    CollectionDatabaseHelper collectionDatabaseHelper; // 数据库链接
    SQLiteDatabase sqLiteDatabase; // 获取数据库相关权限
    ContentValues contentValues = new ContentValues(); // 存储的键值对容器

    // 插入关键词收藏，传参收藏的关键词、Context
    public void insertKeyword(String name, Context context) {
        collectionDatabaseHelper = new CollectionDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = collectionDatabaseHelper.getWritableDatabase(); // 获取可写权限
        contentValues.put(collectionDatabaseHelper.KeywordTableBgmName, name); // 存储关键词
        sqLiteDatabase.insert(collectionDatabaseHelper.KeywordTableName, null, contentValues); // 插入数据
    }

    // 读取关键词收藏，传参 Context
    public Cursor queryKeyword(Context context) {
        collectionDatabaseHelper = new CollectionDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = collectionDatabaseHelper.getReadableDatabase(); // 获取可读权限
        // 创建游标对象
        Cursor cursor = sqLiteDatabase.query(collectionDatabaseHelper.KeywordTableName, new String[]{collectionDatabaseHelper.KeywordTableBgmName}, null,null,null,null,null);
        return cursor;
    }

    // 删除关键词收藏（所有同名条目），传参关键词，Context
    public void removeKeyword(String keyword, Context context) {
        collectionDatabaseHelper = new CollectionDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = collectionDatabaseHelper.getWritableDatabase(); // 获取可写权限
        sqLiteDatabase.delete(collectionDatabaseHelper.KeywordTableName, collectionDatabaseHelper.KeywordTableBgmName + " = ?", new String[]{keyword}); // 删除数据
    }

}
