require "import"

import "android.widget.ImageView"
import "android.widget.TextView"
import "android.widget.LinearLayout"
import "java.net.URLEncoder"
import "com.androlua.Http"
import "android.widget.ScrollView"
import "android.widget.CardView"

import "json"

import "framework"

import "../../lua_utils/UIUtils"
import "../../lua_utils/ActionBarUtils"

activity.setTitle("番剧屋");

lay={
  LinearLayout;
  orientation="vertical";
  {
    ScrollView;
    layout_height="fill";
    layout_width="fill";
    {
      LinearLayout;
      layout_width="fill";
      {
        TextView;
        layout_margin="10dp";
        text="正在加载...";
        id="loading_text";
      };
    };
  };
};

laynight={
  LinearLayout;
  orientation="vertical";
  {
    ScrollView;
    layout_height="fill";
    background="#222222";
    layout_width="fill";
    {
      LinearLayout;
      layout_width="fill";
      {
        TextView;
        layout_margin="10dp";
        text="正在加载...";
        textColor="#ffffff";
        id="loading_text";
      };
    };
  };
};

if UINightMode() then
  activity.setContentView(loadlayout(laynight));
 else
  activity.setContentView(loadlayout(lay));
end

tasked_arg = string.gsub(javastr, "<id>anime_box_search</id>", "");

Http.get("https://b.mstat.top/projects/anime_box/api/get_search.php?keyword=" .. URLEncoder.encode(tasked_arg), function(code, content)
  -- decode results.
  tasked_content = string.gsub(content, "\\/", "/");
  results = json.decode(tasked_content);

  -- load status.
  if results["code"] == 404 then
    errorlay = {
      LinearLayout;
      gravity="center";
      orientation="vertical";
      {
        TextView;
        text="啊哦，萌新暂未收录你搜索的动漫";
        textColor="#222222";
        textSize="20sp";
      };
      {
        TextView;
        layout_marginTop="5dp";
        text="目前仅支持2023年7月及以后的热门新番";
      };
    };

    errorlaynight = {
      LinearLayout;
      gravity="center";
      orientation="vertical";
      background="#222222";
      {
        TextView;
        text="啊哦，萌新暂未收录你搜索的动漫";
        textColor="#ffffff";
        textSize="20sp";
      };
      {
        TextView;
        layout_marginTop="5dp";
        text="目前仅支持3023年7月及以后的热门新番";
        textColor="#cccccc";
      };
    };

    if UINightMode() then
      activity.setContentView(loadlayout(errorlaynight))
     else
      activity.setContentView(loadlayout(errorlay))
    end

   else

    -- have searched anime.
    resultlay={
      LinearLayout;
      orientation="vertical";
      {
        ScrollView;
        layout_height="fill";
        layout_width="fill";
        {
          LinearLayout;
          orientation="vertical";
          layout_width="fill";
          {
            TextView;
            text="搜索结果";
            layout_marginLeft="15dp";
            layout_marginRight="15dp";
            layout_marginTop="15dp";
            layout_marginBottom="5dp";
            textColor="#333";
            textSize="18sp";
          };
          {
            LinearLayout;
            id="result_container";
            layout_width="fill";
            orientation="horizontal";
            paddingLeft="15dp";
            paddingRight="15dp";
            paddingBottom="15dp";
          };
        };
      };
    };

    resultlaynight={
      LinearLayout;
      orientation="vertical";
      background="#222222";
      {
        ScrollView;
        layout_height="fill";
        layout_width="fill";
        {
          LinearLayout;
          orientation="vertical";
          layout_width="fill";
          {
            TextView;
            text="搜索结果";
            layout_marginLeft="15dp";
            layout_marginRight="15dp";
            layout_marginTop="15dp";
            layout_marginBottom="5dp";
            textColor="#ffffff";
            textSize="18sp";
          };
          {
            LinearLayout;
            id="result_container";
            layout_width="fill";
            orientation="horizontal";
            paddingLeft="15dp";
            paddingRight="15dp";
            paddingBottom="15dp";
          };
        };
      };
    };

    if UINightMode() then
      activity.setContentView(loadlayout(resultlaynight))
     else
      activity.setContentView(loadlayout(resultlay))
    end

    for i=1,#results["0"] do

      itemaly={
        LinearLayout;
        orientation="vertical";
        {
          CardView;
          layout_margin="3dp";
          {
            LinearLayout;
            orientation="vertical";
            onClick=function()
              activity.newActivity("lua_scripts/animebox_search/details", { results["0"][i]["id"] });
            end;
            {
              ImageView;
              id="itemimg";
              layout_width="125dp";
              adjustViewBounds=true;
            };
            {
              TextView;
              text = results["0"][i]["name"];
              padding="5dp";
              layout_width="110dp";
              textColor="#333";
              textSize="13sp";

            };
          };
        };
      };

      result_container.addView(loadlayout(itemaly));
      itemimg.setImageBitmap(loadbitmap(results["0"][i]["picture"]))

    end


  end
end)
