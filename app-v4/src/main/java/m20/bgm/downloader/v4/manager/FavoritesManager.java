package m20.bgm.downloader.v4.manager;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

// 收藏关键词管理：用 SharedPreferences 以 "favoriteKeyword<索引>" 逐条存储，favoriteCount 记录条数
public class FavoritesManager {
    private static final String KEY_FAVORITE_COUNT = "favoriteCount";
    private static final String KEY_FAVORITE_KEYWORD = "favoriteKeyword";
    private static final String PREF_NAME = "MyPrefs";
    private SharedPreferences sharedPreferences;

    public FavoritesManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, 0);
    }

    public void saveFavoriteKeyword(String keyword) {
        int favoriteCount = getFavoriteCount();
        SharedPreferences.Editor editorEdit = this.sharedPreferences.edit();
        editorEdit.putString(KEY_FAVORITE_KEYWORD + favoriteCount, keyword);
        editorEdit.putInt(KEY_FAVORITE_COUNT, favoriteCount + 1);
        editorEdit.apply();
    }

    // 注意：读取的是不带索引的原始 key，而 saveFavoriteKeyword 写入的是带索引的 key
    public String getFavoriteKeyword() {
        return this.sharedPreferences.getString(KEY_FAVORITE_KEYWORD, "");
    }

    public List<String> getAllFavoriteKeywords() {
        int favoriteCount = getFavoriteCount();
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < favoriteCount; i++) {
            String string = this.sharedPreferences.getString(KEY_FAVORITE_KEYWORD + i, "");
            if (!string.isEmpty()) {
                arrayList.add(string);
            }
        }
        return arrayList;
    }

    // 删除指定关键词：先定位索引，再把后面的项依次前移填补空位，最后总数减一
    public void removeFavoriteKeyword(String keyword) {
        int favoriteCount = getFavoriteCount();
        int i = 0;
        while (true) {
            if (i >= favoriteCount) {
                i = -1;
                break;
            } else if (this.sharedPreferences.getString(KEY_FAVORITE_KEYWORD + i, "").equals(keyword)) {
                break;
            } else {
                i++;
            }
        }
        if (i == -1) {
            return;
        }
        SharedPreferences.Editor editorEdit = this.sharedPreferences.edit();
        editorEdit.remove(KEY_FAVORITE_KEYWORD + i);
        while (true) {
            i++;
            if (i < favoriteCount) {
                editorEdit.putString(KEY_FAVORITE_KEYWORD + (i - 1), this.sharedPreferences.getString(KEY_FAVORITE_KEYWORD + i, ""));
                editorEdit.remove(KEY_FAVORITE_KEYWORD + i);
            } else {
                updateFavoriteCount(favoriteCount - 1);
                editorEdit.apply();
                return;
            }
        }
    }

    public boolean isFavoriteKeywordExists(String keyword) {
        int favoriteCount = getFavoriteCount();
        for (int i = 0; i < favoriteCount; i++) {
            if (this.sharedPreferences.getString(KEY_FAVORITE_KEYWORD + i, "").equals(keyword)) {
                return true;
            }
        }
        return false;
    }

    private void updateFavoriteCount(int count) {
        SharedPreferences.Editor editorEdit = this.sharedPreferences.edit();
        editorEdit.putInt(KEY_FAVORITE_COUNT, count);
        editorEdit.apply();
    }

    private int getFavoriteCount() {
        return this.sharedPreferences.getInt(KEY_FAVORITE_COUNT, 0);
    }
}
