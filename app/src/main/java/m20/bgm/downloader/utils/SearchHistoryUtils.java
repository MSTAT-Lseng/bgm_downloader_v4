package m20.bgm.downloader.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import m20.bgm.downloader.utils.db.SearchHistoryDatabaseHelper;

public class SearchHistoryUtils {

    SearchHistoryDatabaseHelper searchHistoryDatabaseHelper; // 数据库链接
    SQLiteDatabase sqLiteDatabase; // 获取数据库相关权限
    ContentValues contentValues = new ContentValues(); // 存储的键值对容器

    // 插入搜索历史记录，传参收藏的关键词、Context
    public void insertKeyword(String name, Context context) {
        searchHistoryDatabaseHelper = new SearchHistoryDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = searchHistoryDatabaseHelper.getWritableDatabase(); // 获取可写权限
        contentValues.put(searchHistoryDatabaseHelper.KeywordTableBgmName, name); // 存储关键词
        sqLiteDatabase.insert(searchHistoryDatabaseHelper.KeywordTableName, null, contentValues); // 插入数据
    }

    // 读取搜索历史记录，传参 Context
    public Cursor queryKeyword(Context context) {
        searchHistoryDatabaseHelper = new SearchHistoryDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = searchHistoryDatabaseHelper.getReadableDatabase(); // 获取可读权限
        // 创建游标对象
        Cursor cursor = sqLiteDatabase.query(searchHistoryDatabaseHelper.KeywordTableName, new String[]{searchHistoryDatabaseHelper.KeywordTableBgmName}, null,null,null,null,null);
        return cursor;
    }

    // 删除历史搜索关键词（所有相同条目），传参关键词，Context
    public void removeKeyword(String keyword, Context context) {
        searchHistoryDatabaseHelper = new SearchHistoryDatabaseHelper(context); // 初始化数据库
        sqLiteDatabase = searchHistoryDatabaseHelper.getWritableDatabase(); // 获取可写权限
        sqLiteDatabase.delete(searchHistoryDatabaseHelper.KeywordTableName, searchHistoryDatabaseHelper.KeywordTableBgmName + " = ?", new String[]{keyword}); // 删除数据
    }

    // 清空数据表，传参 Context
    public void clearTable(Context context) {
        searchHistoryDatabaseHelper = new SearchHistoryDatabaseHelper(context); // 初始化数据库
        SQLiteDatabase database = searchHistoryDatabaseHelper.getWritableDatabase();
        database.execSQL("delete from " + searchHistoryDatabaseHelper.KeywordTableName);
    }

}
