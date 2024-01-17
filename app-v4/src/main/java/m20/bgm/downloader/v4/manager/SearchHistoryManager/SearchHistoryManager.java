package m20.bgm.downloader.v4.manager.SearchHistoryManager;

import android.content.Context;
import androidx.room.Room;
import java.util.List;

// 搜索历史管理：基于 Room 数据库 "search-history-db"
public class SearchHistoryManager {
    private AppDatabase db;

    public SearchHistoryManager(Context context) {
        this.db = (AppDatabase) Room.databaseBuilder(context, AppDatabase.class, "search-history-db").build();
    }

    public void saveSearchHistory(String searchText) {
        this.db.searchHistoryDao().insert(new SearchHistory(searchText, System.currentTimeMillis()));
    }

    public List<SearchHistory> getAllSearchHistory() {
        return this.db.searchHistoryDao().getAll();
    }

    public void clearSearchHistory() {
        this.db.searchHistoryDao().deleteAll();
    }
}
