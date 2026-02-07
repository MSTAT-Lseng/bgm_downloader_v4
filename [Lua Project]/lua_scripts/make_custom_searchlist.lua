require "import"
import "json"
import "android.widget.*"
import "android.view.*"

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
    orientation="vertical";
    padding="10dp";
    {
      TextView;
      layout_marginTop="15dp";
      text="搜索源名称：";
    };
    {
      EditText;
      layout_width="fill";
      singleLine="true";
      hint="XX动漫",
      id="l_name",
    };
    {
      TextView;
      layout_marginTop="15dp";
      text="搜索源域名：";
    };
    {
      EditText;
      layout_width="fill";
      singleLine="true";
      hint="example.com",
      id="l_domain"
    };
    {
      TextView;
      layout_marginTop="15dp";
      text="搜索源协议：";
    };
    {
      EditText;
      layout_width="fill";
      singleLine="true";
      hint="http or https",
      id="l_protocol",
    };
    {
      TextView;
      layout_marginTop="15dp";
      text="搜索源ID：";
    };
    {
      EditText;
      layout_width="fill";
      singleLine="true";
      hint="xx_anime",
      id="l_id",
    },
    {
      Button,
      text="进入下一步",
      layout_gravity="right",
      layout_marginTop="10dp",
      id="l_nextstep",
    },
    {
      LinearLayout;
      orientation="horizontal";
      layout_marginTop="15dp",
      id="l_step2",
      Visibility="gone",
      {
        LinearLayout;
        gravity="center";
        orientation="vertical";
        layout_weight="1";
        padding="5dp";
        id="l_type1",
        -- 水波纹
        style="?android:attr/buttonBarButtonStyle",
        {
          CardView,
          layout_margin="5dp",
          {
            ImageView;
            src="lua_images/custom_sl_type_1.jpg";
            adjustViewBounds=true,

          },
        };
        {
          TextView;
          text="模板1";
          layout_marginTop="10dp",
          textColor="#424242",
        };
      };
      {
        LinearLayout;
        gravity="center";
        layout_weight="1";
        padding="5dp";
        orientation="vertical";
        id="l_type2",
        -- 水波纹
        style="?android:attr/buttonBarButtonStyle",
        {
          CardView,
          layout_margin="5dp",
          {
            ImageView;
            src="lua_images/custom_sl_type_2.jpg";
            adjustViewBounds=true,
          },
        };
        {
          TextView;
          text="模板2";
          layout_marginTop="10dp",
          textColor="#424242",
        };
      };
    };
    {
      LinearLayout;
      orientation="horizontal";
      id="l_type1_details",
      Visibility="gone",
      {
        CardView,
        layout_margin="5dp",
        {
          ImageView;
          src="lua_images/custom_sl_type1_details.jpg";
          layout_width="150dp";
          adjustViewBounds=true
        }
      };
      {
        LinearLayout,
        orientation="vertical",
        {
          CheckBox;
          text="包含详细信息页面";
          id="l_type1_details_check",
        },
        {
          TextView,
          layout_marginLeft="5dp",
          text="如果不勾选此选项，则搜索结果页面解析的链接将直接用浏览器打开，不经过详细信息页面。",
        },
      };
    };
    {
      Button,
      text="创建项目",
      layout_width="fill",
      enabled=false,
      Visibility="gone",
      layout_marginTop="15dp",
      id="l_submit",
    }
  }
};

activity.setTitle('新建项目')
activity.setContentView(loadlayout(layout))

l_nextstep.onClick=function()

  -- none input
  if tostring(l_name.Text) == "" then
    hintInput("搜索源名称")
   elseif tostring(l_domain.Text) == "" then
    hintInput("搜索源域名")
   elseif tostring(l_protocol.Text) == "" then
    hintInput("搜索源协议")
   elseif tostring(l_id.Text) == "" then
    hintInput("搜索源ID")

    -- format error
   elseif tostring(l_protocol.Text) != "http" and tostring(l_protocol.Text) != "https" then
    Toast.makeText(activity, "搜索源协议只能是小写的 http 或 https", Toast.LENGTH_SHORT).show()
   elseif string.find(tostring(l_domain.Text), ".", 1, true) == nil then
    Toast.makeText(activity, "搜索源域名不正确" , Toast.LENGTH_SHORT).show()
   elseif string.find(tostring(l_id.Text), "/") != nil then
    Toast.makeText(activity, "搜索源ID不能包含 / 字符", Toast.LENGTH_SHORT).show()
   elseif string.find(tostring(l_id.Text), "\n") != nil then
    Toast.makeText(activity, "搜索源ID不能包含换行字符", Toast.LENGTH_SHORT).show()
   else

    l_name.enabled = false
    l_domain.enabled = false
    l_protocol.enabled = false
    l_id.enabled = false
    l_nextstep.setVisibility(View.GONE)
    l_step2.setVisibility(View.VISIBLE)
    l_submit.setVisibility(View.VISIBLE)
  end

end

type_select = 0
type_details = false

l_type1.onClick=function()
  type_select = 1
  l_type1_details.setVisibility(View.VISIBLE)
  l_submit.setEnabled(true)
end

l_type2.onClick=function()
  type_select=2
  l_type1_details.setVisibility(View.GONE)
  l_submit.setEnabled(true)
end

l_type1_details_check.onClick=function()
  if l_type1_details_check.isChecked() then
    type_details = true
   else
    type_details = false
  end
end

l_submit.onClick=function()

  manifestJsonTable = {}
  manifestJsonTable["name"] = tostring(l_name.Text)
  manifestJsonTable["domain"] = tostring(l_domain.Text)
  manifestJsonTable["protocol"] = tostring(l_protocol.Text)
  manifestJsonTable["id"] = tostring(l_id.Text)
  if type_select == 1 then
    if type_details then
      manifestJsonTable["type"] = "common_video_details"
     else
      manifestJsonTable["type"] = "common_video"
    end
   else
    manifestJsonTable["type"] = "common_list"
  end

  if workspaceFileExists(tostring(l_id.Text)) then
    Toast.makeText(activity, "搜索源ID在当前设备已存在", Toast.LENGTH_LONG).show()
   else
    manifestJson = json.encode(manifestJsonTable)

    makeWorkspace();

    makeWorkspaceDir(tostring(l_id.Text))
    makeWorkspaceFile(tostring(l_id.Text) .. "/manifest.json")
    writeWorkspaceFile(tostring(l_id.Text) .. "/manifest.json", manifestJson)

    if workspaceFileExists("list.txt") then
      updateWorkspaceFile("list.txt", tostring(l_id.Text) .. "\n")
     else
      makeWorkspaceFile("list.txt")
      writeWorkspaceFile("list.txt", tostring(l_id.Text) .. "\n")
    end

    activity.newActivity("lua_scripts/edit_custom_searchlist", {tostring(l_id.Text)})
    activity.finish()
  end
end

function hintInput(arg)
  Toast.makeText(activity, "请填写" .. arg .. "字段", Toast.LENGTH_SHORT).show()
end
