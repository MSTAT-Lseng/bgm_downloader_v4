package m20.bgm.downloader.v4.update;

import com.google.gson.annotations.SerializedName;

/** 更新检查接口的 JSON 模型，字段名经 @SerializedName 映射到服务端下划线命名。 */
public class UpdateInfo {

    @SerializedName("changelog")
    private String mChangelog;

    @SerializedName("download_url")
    private String mDownloadUrl;

    @SerializedName("force_update")
    private boolean mForceUpdate;

    @SerializedName("version")
    private String mVersion;

    public String getChangelog() {
        return this.mChangelog;
    }

    public String getDownloadUrl() {
        return this.mDownloadUrl;
    }

    public String getVersion() {
        return this.mVersion;
    }

    public boolean isForceUpdate() {
        return this.mForceUpdate;
    }
}
