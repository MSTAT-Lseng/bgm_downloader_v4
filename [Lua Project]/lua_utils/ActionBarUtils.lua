require "import"
import "android.graphics.drawable.ColorDrawable"

actionBar = activity.getActionBar()
actionBar.setBackgroundDrawable(ColorDrawable(0xff2196f3)) -- background color
actionBar.setDisplayHomeAsUpEnabled(true) -- back icon
activity.getWindow().setStatusBarColor(0xff1976D2); -- statusbar color

function onOptionsItemSelected(item) -- back icon click

  if item.getItemId() == android.R.id.home then
    activity.finish();
  end

  return true
end
