package m20.bgm.downloader.utils.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class CustomSIDatabaseHelper extends SQLiteOpenHelper {
    public static final String DBName = "customsi.db"; // 数据库名称
    public static final int DBVersion = 1; // 数据库版本

    public static final String KeywordTableName = "custom_si"; // 关键词数据表名称
    public static final String KeywordTableID = "ID"; // 关键词数据表ID字段名称
    public static final String KeywordTableBgmName = "SI_INFO"; // 关键词数据表SI_INFO字段名称

    public CustomSIDatabaseHelper(@Nullable Context context) {
        super(context, DBName, null, DBVersion);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 初始化数据库
        db.execSQL("create table " + KeywordTableName + "(" +
                KeywordTableID + " INT PRIMARY KEY," +
                KeywordTableBgmName + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 数据库升级操作，后续可更新使用
    }
}
