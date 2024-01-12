package m20.bgm.downloader.v4.component;

import org.json.JSONException;
import org.json.JSONObject;

// 公告条目数据模型，内容由公告 JSON 反序列化而来
public class AnnouncementUtils {
    private String buttonLink;
    private String buttonText;
    private String content;
    private int id;
    private String title;

    public String getButtonLink() {
        return this.buttonLink;
    }

    public String getButtonText() {
        return this.buttonText;
    }

    public String getContent() {
        return this.content;
    }

    public int getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    // 反序列化失败时只打印堆栈，字段保持默认值，不向上抛异常
    public AnnouncementUtils(String json) {
        try {
            JSONObject jSONObject = new JSONObject(json);
            this.title = jSONObject.getString("title");
            this.id = jSONObject.getInt("id");
            this.content = jSONObject.getString("content");
            this.buttonText = jSONObject.getString("buttonText");
            this.buttonLink = jSONObject.getString("buttonLink");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
