require "import"

import "android.widget.LinearLayout"
import "android.widget.ImageView"
import "android.widget.CardView"
import "android.widget.ScrollView"
import "android.widget.TextView"
import "android.widget.HorizontalScrollView"
import "android.widget.Toast"
import "com.androlua.Http"

import "json"

import "../../framework"

import "../../lua_utils/UIUtils"
import "../../lua_utils/ActionBarUtils"

loadaly = {
  LinearLayout;
  padding="15dp";
  orientation="vertical";
  {
    TextView;
    text="加载中...";
  };
};

loadalynight = {
  LinearLayout;
  padding="15dp";
  orientation="vertical";
  background="#222222";
  {
    TextView;
    text="加载中...";
    textColor="#ffffff";
  };
};

if UINightMode() then
  activity.setContentView(loadlayout(loadalynight));
 else
  activity.setContentView(loadlayout(loadaly));
end

function main(arg)

  Http.get("https://b.mstat.top/projects/anime_box/api/get_item.php?id=" .. arg, function(code, content)

    tasked_content = string.gsub(content, "\\/", "/")
    result = json.decode(tasked_content)

    if (result["code"] == 200) then

      pg_aly={
        LinearLayout;
        orientation="vertical";
        {
          LinearLayout;
          orientation="horizontal";
          background="#ffffff";
          layout_width="fill";
          {
            LinearLayout;
            padding="10dp";
            orientation="vertical";
            layout_weight="1";
            {
              ImageView;
              layout_width="85dp";
              adjustViewBounds=true;
              id="anime_picture";
            };
          };
          {
            LinearLayout;
            paddingTop="10dp";
            paddingRight="10dp";
            layout_weight="9999";
            orientation="vertical";
            paddingBottom="10dp";
            {
              TextView;
              textSize="16sp";
              textColor="#333333";
              text=result["name"];
            };
            {
              LinearLayout;
              layout_marginTop="10dp";
              layout_width="fill";
              orientation="horizontal";
              {
                LinearLayout;
                layout_weight="9999";
                {
                  TextView;
                  layout_marginRight="10dp";
                  textColor="#555555";
                  text=result["date"] .. " 上映\n标签：" .. result["tag"] .. "\n名称：" .. result["name_jp"];
                  textSize="12sp";
                };
              };
              {
                LinearLayout;
                orientation="vertical";
                gravity="right";
                {
                  TextView;
                  id="rating_score";
                  textColor="#ff9800";
                  textSize="18sp";
                };
                {
                  TextView;
                  textSize="12sp";
                  id="rating_person";
                };
              };
            };
          };
        };
        {
          LinearLayout;
          layout_width="fill";
          layout_height="1px";
          background="#cccccc";
        };
        {
          ScrollView;
          layout_width="fill";
          layout_height="fill";
          {
            LinearLayout;
            padding="10dp";
            layout_width="fill";
            orientation="vertical";
            {
              TextView;
              textSize="14sp";
              textColor="#333333";
              text="番剧介绍";
            };
            {
              TextView;
              text=result["introduce"];
              textSize="12sp";
              layout_marginTop="5dp";
            };
            {
              TextView;
              layout_marginTop="15dp";
              textSize="14sp";
              textColor="#333333";
              text="选集";
            };
            {
              HorizontalScrollView;
              layout_width="fill";
              {
                LinearLayout;
                id="epcontainer";
                orientation="horizontal";
              };
            };
          };
        };
      };

      pg_alynight={
        LinearLayout;
        orientation="vertical";
        background="#222222";
        {
          LinearLayout;
          orientation="horizontal";
          background="#333333";
          layout_width="fill";
          {
            LinearLayout;
            padding="10dp";
            orientation="vertical";
            layout_weight="1";
            {
              ImageView;
              layout_width="85dp";
              adjustViewBounds=true;
              id="anime_picture";
            };
          };
          {
            LinearLayout;
            paddingTop="10dp";
            paddingRight="10dp";
            layout_weight="9999";
            orientation="vertical";
            paddingBottom="10dp";
            {
              TextView;
              textSize="16sp";
              textColor="#ffffff";
              text=result["name"];
            };
            {
              LinearLayout;
              layout_marginTop="10dp";
              layout_width="fill";
              orientation="horizontal";
              {
                LinearLayout;
                layout_weight="9999";
                {
                  TextView;
                  layout_marginRight="10dp";
                  textColor="#cccccc";
                  text=result["date"] .. " 上映\n标签：" .. result["tag"] .. "\n名称：" .. result["name_jp"];
                  textSize="12sp";
                };
              };
              {
                LinearLayout;
                orientation="vertical";
                gravity="right";
                {
                  TextView;
                  id="rating_score";
                  textColor="#ff9800";
                  textSize="18sp";
                };
                {
                  TextView;
                  textSize="12sp";
                  textColor="#cccccc";
                  id="rating_person";
                };
              };
            };
          };
        };
        {
          LinearLayout;
          layout_width="fill";
          layout_height="1px";
          background="#555555";
        };
        {
          ScrollView;
          layout_width="fill";
          layout_height="fill";
          {
            LinearLayout;
            padding="10dp";
            layout_width="fill";
            orientation="vertical";
            {
              TextView;
              textSize="14sp";
              textColor="#ffffff";
              text="番剧介绍";
            };
            {
              TextView;
              text=result["introduce"];
              textSize="12sp";
              layout_marginTop="5dp";
              textColor="#cccccc";
            };
            {
              TextView;
              layout_marginTop="15dp";
              textSize="14sp";
              textColor="#ffffff";
              text="选集";
            };
            {
              HorizontalScrollView;
              layout_width="fill";
              {
                LinearLayout;
                id="epcontainer";
                orientation="horizontal";
              };
            };
          };
        };
      };

      if UINightMode() then
        activity.setContentView(loadlayout(pg_alynight));
       else
        activity.setContentView(loadlayout(pg_aly));
      end
      anime_picture.setImageBitmap(loadbitmap(result["picture"]))

      -- load rank info.
      Http.get("https://api.bgm.tv/v0/subjects/" .. result["bgm_id"], function(code, content)

        if (code == 200) then
          rankinfo = json.decode(content)
          rating_score.setText(rankinfo["rating"]["score"] .. "")
          rating_person.setText(rankinfo["rating"]["total"] .. " 人评分")
         else
        end

      end)

      -- load eplist info.
      Http.get("https://b.mstat.top/projects/anime_box/api/get_list.php?id=" .. result["id"], function(code, content)

        if (code == 200) then

          tasked_contents = string.gsub(content, "\\/", "/")
          eplists = json.decode(tasked_contents)

          for i = 1, #eplists["0"] do
            laytxt = {
              LinearLayout;
              orientation="vertical";
              {
                CardView;
                layout_margin="5dp";
                layout_width="fill";
                background="#2196f3";
                onClick=function()
                  activity.newActivity("lua_scripts/animebox_search/view", { eplists["0"][i]["id"] });
                end;
                {
                  LinearLayout;
                  paddingRight="10dp";
                  paddingLeft="10dp";
                  paddingTop="5dp";
                  paddingBottom="5dp";
                  layout_width="fill";
                  {
                    TextView;
                    text=eplists["0"][i]["name"];
                    textColor="#ffffff";
                    textSize="12sp";
                  };
                };
              };
            };
            epcontainer.addView(loadlayout(laytxt));
          end

         else
          Toast.makeText(activity, "加载剧集列表出错", Toast.LENGTH_LONG).show()
        end

      end)

     else
      erraly={
        LinearLayout;
        padding="10dp";
        orientation="vertical";
        {
          TextView;
          text="发生错误：未找到相关资源。";
          textColor="#333333";
        };
      };

      activity.setContentView(loadlayout(erraly))
    end

  end)

end
