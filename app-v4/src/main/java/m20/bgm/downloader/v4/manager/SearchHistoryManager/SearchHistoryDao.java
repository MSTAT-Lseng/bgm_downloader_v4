package m20.bgm.downloader.v4.manager.SearchHistoryManager;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface SearchHistoryDao {
    @Query("DELETE FROM search_history")
    void deleteAll();

    // 按时间倒序返回（最近搜索在前）
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC")
    List<SearchHistory> getAll();

    @Insert
    void insert(SearchHistory searchHistory);
}
