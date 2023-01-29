package com.androlua;

import android.app.Application;
import android.content.Context;
import android.content.FileProvider;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.os.Build.VERSION;
import android.preference.PreferenceManager;
import android.widget.Toast;

import com.luajava.LuaState;
import com.luajava.LuaTable;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

import org.xutils.x;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import m20.bgm.downloader.Config;
import m20.bgm.downloader.MainApplication;

public class LuaApplication extends Application implements LuaContext {
    private static LuaApplication a;
    private static HashMap b = new HashMap();
    protected String c;
    protected String d;
    protected String e;
    protected String f;
    protected String g;
    protected String h;
    protected String i;
    private SharedPreferences j;

    private static SharedPreferences a(Context var0) {
        if (VERSION.SDK_INT >= 24) {
            Context var1 = var0.createDeviceProtectedStorageContext();
            return var1 != null ? PreferenceManager.getDefaultSharedPreferences(var1) : PreferenceManager.getDefaultSharedPreferences(var0);
        } else {
            return PreferenceManager.getDefaultSharedPreferences(var0);
        }
    }

    public static LuaApplication getInstance() {
        return a;
    }

    public void call(String var1, Object[] var2) {
    }

    public Object doFile(String var1, Object[] var2) {
        return null;
    }

    public Object get(String var1) {
        return b.get(var1);
    }

    public ArrayList getClassLoaders() {
        return null;
    }

    public Context getContext() {
        return this;
    }

    public Map getGlobalData() {
        return b;
    }

    public int getHeight() {
        return this.getResources().getDisplayMetrics().heightPixels;
    }

    public String getLibDir() {
        return this.e;
    }

    public String getLocalDir() {
        return this.c;
    }

    public String getLuaCpath() {
        return this.g;
    }

    public String getLuaDir() {
        return this.c;
    }

    public String getLuaDir(String var1) {
        return this.c;
    }

    public String getLuaExtDir() {
        return this.i;
    }

    public String getLuaExtDir(String var1) {
        File var2 = new File(this.getLuaExtDir(), var1);
        return !var2.exists() && !var2.mkdirs() ? var2.getAbsolutePath() : var2.getAbsolutePath();
    }

    public String getLuaExtPath(String var1) {
        return (new File(this.getLuaExtDir(), var1)).getAbsolutePath();
    }

    public String getLuaExtPath(String var1, String var2) {
        return (new File(this.getLuaExtDir(var1), var2)).getAbsolutePath();
    }

    public String getLuaLpath() {
        return this.h;
    }

    public String getLuaPath() {
        return null;
    }

    public String getLuaPath(String var1) {
        return (new File(this.getLuaDir(), var1)).getAbsolutePath();
    }

    public String getLuaPath(String var1, String var2) {
        return (new File(this.getLuaDir(var1), var2)).getAbsolutePath();
    }

    public LuaState getLuaState() {
        return null;
    }

    public String getMdDir() {
        return this.f;
    }

    public String getOdexDir() {
        return this.d;
    }

    public String getPathFromUri(Uri var1) {
        String var6;
        if (var1 != null) {
            String var2;
            int var3;
            label33:
            {
                var2 = this.getPackageName();
                var3 = 0;
                String var4 = var1.getScheme();
                int var5 = var4.hashCode();
                if (var5 != 3143036) {
                    if (var5 == 0x38b73479 && var4.equals("content")) {
                        break label33;
                    }
                } else if (var4.equals("file")) {
                    var3 = 1;
                    break label33;
                }

                var3 = -1;
            }

            if (var3 != 0) {
                if (var3 == 1) {
                    var6 = var1.getPath();
                    return var6;
                }
            } else {
                Cursor var7 = this.getContentResolver().query(var1, new String[]{var2}, (String) null, (String[]) null, (String) null);
                if (var7 != null) {
                    var3 = var7.getColumnIndexOrThrow(this.getPackageName());
                    if (var3 >= 0) {
                        var6 = var7.getString(var3);
                        var7.moveToFirst();
                        var7.close();
                        return var6;
                    }
                }
            }
        }

        var6 = null;
        return var6;
    }

    public Object getSharedData() {
        return this.j.getAll();
    }

    public Object getSharedData(String var1) {
        return this.j.getAll().get(var1);
    }

    public Object getSharedData(String var1, Object var2) {
        Object var3 = this.j.getAll().get(var1);
        return var3 == null ? var2 : var3;
    }

    public Uri getUriForFile(File var1) {
        return FileProvider.getUriForFile(this, this.getPackageName(), var1);
    }

    public Uri getUriForPath(String var1) {
        return FileProvider.getUriForFile(this, this.getPackageName(), new File(var1));
    }

    public int getWidth() {
        return this.getResources().getDisplayMetrics().widthPixels;
    }

    public void onCreate() {
        StringBuilder var2;
        label34:
        {
            super.onCreate();

            new MainApplication().onCreateConfig(this);

            a = this;
            CrashHandler.getInstance().init(this.getApplicationContext());
            this.j = a(this);
            String var7;
            if (Environment.getExternalStorageState().equals("mounted")) {
                String var1 = Environment.getExternalStorageDirectory().getAbsolutePath();
                var2 = new StringBuilder();
                var2.append(var1);
                var2.append("/AndroLua");
                var7 = var2.toString();
            } else {
                File[] var8 = (new File("/storage")).listFiles();
                int var3 = var8.length;

                for (int var4 = 0; var4 < var3; ++var4) {
                    File var6 = var8[var4];
                    String[] var5 = var6.list();
                    if (var5 != null && var5.length > 5) {
                        StringBuilder var10 = new StringBuilder();
                        var10.append(var6.getAbsolutePath());
                        var10.append("/AndroLua");
                        this.i = var10.toString();
                    }
                }

                if (this.i != null) {
                    break label34;
                }

                var7 = this.getDir("AndroLua", 0).getAbsolutePath();
            }

            this.i = var7;
        }

        File var9 = new File(this.i);
        if (!var9.exists()) {
            var9.mkdirs();
        }

        this.c = this.getFilesDir().getAbsolutePath();
        this.d = this.getDir("odex", 0).getAbsolutePath();
        this.e = this.getDir("lib", 0).getAbsolutePath();
        this.f = this.getDir("lua", 0).getAbsolutePath();
        var2 = new StringBuilder();
        var2.append(this.getApplicationInfo().nativeLibraryDir);
        var2.append("/lib?.so;");
        var2.append(this.e);
        var2.append("/lib?.so");
        this.g = var2.toString();
        var2 = new StringBuilder();
        var2.append(this.f);
        var2.append("/?.lua;");
        var2.append(this.f);
        var2.append("/lua/?.lua;");
        var2.append(this.f);
        var2.append("/?/init.lua;");
        this.h = var2.toString();
    }

    public void regGc(LuaGcable var1) {
    }

    public void sendError(String var1, Exception var2) {
    }

    public void sendMsg(String var1) {
        Toast.makeText(this, var1, Toast.LENGTH_SHORT).show();
    }

    public void set(String var1, Object var2) {
        b.put(var1, var2);
    }

    public void setLuaExtDir(String var1) {
        if (Environment.getExternalStorageState().equals("mounted")) {
            var1 = (new File(Environment.getExternalStorageDirectory().getAbsolutePath(), var1)).getAbsolutePath();
        } else {
            File[] var2 = (new File("/storage")).listFiles();
            int var3 = var2.length;

            for (int var4 = 0; var4 < var3; ++var4) {
                File var5 = var2[var4];
                String[] var6 = var5.list();
                if (var6 != null && var6.length > 5) {
                    this.i = (new File(var5, var1)).getAbsolutePath();
                }
            }

            if (this.i != null) {
                return;
            }

            var1 = this.getDir(var1, 0).getAbsolutePath();
        }

        this.i = var1;
    }

    public boolean setSharedData(String var1, Object var2) {
        SharedPreferences.Editor var3 = this.j.edit();
        if (var2 == null) {
            var3.remove(var1);
        } else if (var2 instanceof String) {
            var3.putString(var1, var2.toString());
        } else if (var2 instanceof Long) {
            var3.putLong(var1, (Long) var2);
        } else if (var2 instanceof Integer) {
            var3.putInt(var1, (Integer) var2);
        } else if (var2 instanceof Float) {
            var3.putFloat(var1, (Float) var2);
        } else {
            label29:
            {
                if (var2 instanceof Set) {
                    var2 = (Set) var2;
                } else {
                    if (!(var2 instanceof LuaTable)) {
                        if (!(var2 instanceof Boolean)) {
                            return false;
                        }

                        var3.putBoolean(var1, (Boolean) var2);
                        break label29;
                    }

                    var2 = (HashSet) ((LuaTable) var2).values();
                }

                var3.putStringSet(var1, (Set) var2);
            }
        }

        var3.apply();
        return true;
    }
}

