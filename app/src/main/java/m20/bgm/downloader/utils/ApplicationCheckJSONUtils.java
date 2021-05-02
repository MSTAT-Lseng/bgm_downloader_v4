package m20.bgm.downloader.utils;

public class ApplicationCheckJSONUtils {

    private String latest_version;
    private String update_log;
    private String download_url;
    private boolean available;

    public void setLatest_version(String latest_version) {
        this.latest_version = latest_version;
    }

    public String getLatest_version() {
        return latest_version;
    }

    public void setUpdate_log(String update_log) {
        this.update_log = update_log;
    }

    public String getUpdate_log() {
        return update_log;
    }

    public void setDownload_url(String download_url) {
        this.download_url = download_url;
    }

    public String getDownload_url() {
        return download_url;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean getAvailable() {
        return available;
    }

}
