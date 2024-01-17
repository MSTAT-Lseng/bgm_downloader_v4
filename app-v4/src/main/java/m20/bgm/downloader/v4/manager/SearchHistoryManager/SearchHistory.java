package m20.bgm.downloader.v4.manager.SearchHistoryManager;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

// 搜索历史实体：id 自增主键，timestamp 为搜索时间戳
@Entity(tableName = "search_history")
public class SearchHistory {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "searchText")
    private String searchText;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    public int getId() {
        return this.id;
    }

    public String getSearchText() {
        return this.searchText;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public SearchHistory() {
    }

    // @Ignore：此便捷构造不参与 Room 的字段映射，避免与空构造冲突
    @Ignore
    public SearchHistory(String searchText, long timestamp) {
        this.searchText = searchText;
        this.timestamp = timestamp;
    }
}
