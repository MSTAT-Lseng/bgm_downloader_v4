require "import"
import "android.content.res.Configuration"
import "android.media.VolumeShaper$Configuration"

javastr_darkmode = javastr

function UINightMode()
  if string.match(javastr_darkmode, "<dark>true</dark>") != nil then
    return true
   else
    _, Re =
    xpcall(
    function()
      import "android.content.res.Configuration"
      local currentNightMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK
      return currentNightMode == Configuration.UI_MODE_NIGHT_YES
      -- night mode enabled
    end,
    function()
      return false
    end
    )
    return Re
  end
end

javastr = string.gsub(javastr, "<dark>true</dark>", "");
javastr = string.gsub(javastr, "<dark>false</dark>", "");
