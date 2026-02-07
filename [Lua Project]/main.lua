require "import"

import "android.widget.*"
import "android.view.*"
import "android.app.*"

import "framework"
import "lua_utils/UIUtils"
import "lua_utils/ActionBarUtils"

if string.find(javastr, "<id>anime_box_search</id>") ~= nil then
  activity.newActivity("lua_scripts/animebox_search/main");
 else

end

activity.finish();
