/**
 * Copyright 2021 bejson.com
 */
package m20.bgm.downloader.utils;

import java.util.Date;

/**
 * Auto-generated: 2021-09-26 8:2:4
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
public class ApplicationCheckJSONUtils {

    private String latest_version;
    private String latest_version_ios;
    private String update_log;
    private String update_log_ios;
    private String download_url;
    private String download_url_ios;
    private boolean available;
    private boolean force_update;
    private boolean new_304_force_update;
    private boolean advertise_enabled;

    public void setLatest_version(String latest_version) {
        this.latest_version = latest_version;
    }

    public String getLatest_version() {
        return latest_version;
    }

    public void setLatest_version_ios(String latest_version_ios) {
        this.latest_version_ios = latest_version_ios;
    }

    public String getLatest_version_ios() {
        return latest_version_ios;
    }

    public void setUpdate_log(String update_log) {
        this.update_log = update_log;
    }

    public String getUpdate_log() {
        return update_log;
    }

    public void setUpdate_log_ios(String update_log_ios) {
        this.update_log_ios = update_log_ios;
    }

    public String getUpdate_log_ios() {
        return update_log_ios;
    }

    public void setDownload_url(String download_url) {
        this.download_url = download_url;
    }

    public String getDownload_url() {
        return download_url;
    }

    public void setDownload_url_ios(String download_url_ios) {
        this.download_url_ios = download_url_ios;
    }

    public String getDownload_url_ios() {
        return download_url_ios;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean getAvailable() {
        return available;
    }

    public void setForce_update(boolean force_update) {
        this.force_update = force_update;
    }

    public boolean getForce_update() {
        // return force_update;
        return new_304_force_update;
    }

    public void setNew_304_force_update(boolean new_304_force_update) {
        this.new_304_force_update = new_304_force_update;
    }

    public boolean getNew_304_force_update() {
        return new_304_force_update;
    }

    public void setAdvertise_enabled(boolean advertise_enabled) {
        this.advertise_enabled = advertise_enabled;
    }

    public boolean getAdvertise_enabled() {
        return advertise_enabled;
    }

}