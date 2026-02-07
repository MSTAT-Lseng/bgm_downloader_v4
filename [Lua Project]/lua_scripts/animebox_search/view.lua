require "import"
import "android.widget.LinearLayout"
import "android.view.WindowManager"
import "com.androlua.LuaWebView"

import "json"

import "../../framework"

import "../../lua_utils/UIUtils"
import "../../lua_utils/FileUtils"

-- 横屏
activity.setRequestedOrientation(0)
-- 全屏
activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
activity.setTheme(android.R.style.Theme_Material_Light_NoActionBar)

viewaly={
  LinearLayout;
  orientation="vertical";
  layout_width="fill";
  layout_height="fill";
  {
    LuaWebView;
    id="pl";
    layout_width="fill";
    layout_height="fill";
  };
};

activity.setContentView(loadlayout(viewaly));

function main(arg)
  pl.loadUrl("https://b.mstat.top/projects/anime_box/online_player.html?video=" .. arg);
end
