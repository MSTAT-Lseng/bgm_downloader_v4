package m20.bgm.downloader.v4.manager.SearchHistoryManager;

import androidx.room.Database;
import androidx.room.RoomDatabase;

// Room 数据库：版本 1，仅含 search_history 表；exportSchema=false 不导出 schema，也未定义迁移
@Database(entities = {SearchHistory.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract SearchHistoryDao searchHistoryDao();
}
