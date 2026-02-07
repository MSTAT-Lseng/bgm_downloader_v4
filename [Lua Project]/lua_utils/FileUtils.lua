require "import"

import "java.io.File"
import "android.os.Environment"
import "android.text.TextUtils"

function getExternalCacheDirectory(context, type)
  appCacheDir = nil;
  if ((Environment.MEDIA_MOUNTED) == (Environment.getExternalStorageState())) then
    if (TextUtils.isEmpty(type)) then
      appCacheDir = context.getExternalCacheDir();
     else
      appCacheDir = context.getExternalFilesDir(type);
    end

    if (appCacheDir == nil) then
      appCacheDir = File(Environment.getExternalStorageDirectory(), "Android/data/" + context.getPackageName() + "/cache/" + type);
    end
  end
  return appCacheDir;
end


function getInternalCacheDirectory(context, type)
  appCacheDir = nil;
  if (TextUtils.isEmpty(type)) then
    appCacheDir = context.getCacheDir();
   else
    appCacheDir = File(context.getFilesDir(), type);
  end
  return appCacheDir;
end

-- 获取应用缓存目录
function getCacheDirectory(context, type)
  appCacheDir = getExternalCacheDirectory(context, type);
  if (appCacheDir == nil) then
    appCacheDir = getInternalCacheDirectory(context, type);
  end

  return appCacheDir.getPath() .. File.separator;
end

-- 获取 Java 层交换传参
function getJavaExchangeStr()
  return io.open(getCacheDirectory(activity, "") .. "java_lua_exchange/module.txt"):read("*a")
end
