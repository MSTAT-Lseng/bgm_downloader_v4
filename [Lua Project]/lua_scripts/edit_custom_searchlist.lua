require "import"
import "android.widget.*"
import "android.view.*"

import "json"

import "../lua_utils/UIUtils"
import "../lua_utils/ActionBarUtils"
import "../lua_utils/FileUtils"

layout={
  ScrollView;
  layout_width="fill",
  layout_height="fill",
  {
    LinearLayout,
    layout_width="fill",
    orientation="vertical",
    padding="15dp";
    {
      TextView,
      text="项目信息",
      textColor="#22222",
      textSize="15sp",
      layout_marginBottom="5dp",
    },
    {
      TextView,
      id="l_info",
    },
    {
      TextView,
      text="搜索源操作",
      textColor="#22222",
      textSize="15sp",
      layout_marginTop="15dp",
      layout_marginBottom="10dp",
    },
    {
      LinearLayout,
      orientation="horizontal",
      layout_width="fill",
      id="type1_frame",
      {
        CardView;
        layout_weight="1";
        layout_margin="5dp";
        background="#ffffff",
        {
          LinearLayout;
          orientation="vertical";
          {
            ImageView;
            src="lua_images/custom_sl_type_1.jpg";
            adjustViewBounds=true,
          };
          {
            TextView;
            text="编辑搜索结果页";
            padding="5dp",
          };
        };
      };
      {
        CardView;
        layout_weight="1";
        layout_margin="5dp";
        background="#ffffff",
        id="type1_card_details",
        {
          LinearLayout;
          orientation="vertical";
          {
            ImageView;
            src="lua_images/custom_sl_type1_details.jpg";
            adjustViewBounds=true,
          };
          {
            TextView;
            text="编辑详细信息页";
            padding="5dp",
          };
        };
      };
    },
    {
      LinearLayout,
      orientation="horizontal",
      layout_width="fill",
      id="type2_frame",
      {
        CardView;
        layout_weight="1";
        layout_margin="5dp";
        background="#ffffff",
        {
          LinearLayout;
          orientation="vertical";
          {
            ImageView;
            src="lua_images/custom_sl_type_2.jpg";
            adjustViewBounds=true,
          };
          {
            TextView;
            text="编辑搜索结果页";
            padding="5dp",
          };
        };
      };
      {
        CardView;
        layout_weight="1";
        layout_margin="5dp";
        background="#ffffff",
        visibility="invisible",
        {
          LinearLayout;
          orientation="vertical";
          {
            ImageView;
            src="lua_images/custom_sl_type_2.jpg";
            adjustViewBounds=true,
          };
          {
            TextView;
            text="编辑搜索结果页";
            padding="5dp",
          };
        };
      };
    },
    {
      Button,
      text="编辑在线预览脚本",
      layout_width="fill",
      layout_marginTop="10dp",
    },
    {
      Button,
      text="删除搜索源",
      layout_width="fill",
      textColor="#C62828",
    },
  }
}

activity.setTitle('编辑自定义搜索源')
activity.setContentView(loadlayout(layout))

-- reading searchlist argument
function main(arg)

  if workspaceFileExists(arg .. "/manifest.json") then
    manifestJson = readWorkspaceFile(arg .. "/manifest.json")

    manifest = json.decode(manifestJson)
    l_info.setText("名称：" .. manifest["name"]
    .. " ；  域名：" .. manifest["domain"]
    .. "\n协议：" .. manifest["protocol"]
    .. " ；  搜索源ID：" .. manifest["id"])

    if manifest["type"] == "common_video_details" then
      type2_frame.setVisibility(View.GONE)
     elseif manifest["type"] == "common_video" then
      type2_frame.setVisibility(View.GONE)
      type1_card_details.setVisibility(View.INVISIBLE)
     else
      type1_frame.setVisibility(View.GONE)
    end

   else
    Toast.makeText(activity, "搜索源配置不存在", Toast.LENGTH_SHORT).show()
  end

end
