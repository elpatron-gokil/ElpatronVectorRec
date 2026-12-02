package com.transsion.xos.recorder;

import android.content.*;
import android.provider.Settings;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class SystemHook implements IXposedHookLoadPackage {
    private static Process recProcess = null;
    private static boolean scActive = false;

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if ("android".equals(lpparam.packageName)) {
            Class<?> ams = XposedHelpers.findClass("com.android.server.am.ActivityManagerService", lpparam.classLoader);
            XposedBridge.hookAllMethods(ams, "systemReady", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    final Context ctx = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
                    IntentFilter f = new IntentFilter();
                    f.addAction("com.transsion.xos.recorder.ACTION_TOGGLE");
                    f.addAction("com.transsion.xos.recorder.ACTION_SYNC_120");
                    ctx.registerReceiver(new BroadcastReceiver() {
                        @Override
                        public void onReceive(Context c, Intent i) {
                            if ("com.transsion.xos.recorder.ACTION_TOGGLE".equals(i.getAction())) toggleRec(c);
                            else set120Hz(c.getContentResolver(), true);
                        }
                    }, f, Context.RECEIVER_EXPORTED);
                }
            });

            Class<?> mp = XposedHelpers.findClass("com.android.server.media.projection.MediaProjectionManagerService", lpparam.classLoader);
            XposedBridge.hookAllMethods(mp, "createProjection", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Context ctx = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
                    scActive = true;
                    set120Hz(ctx.getContentResolver(), true);
                }
            });
            XposedBridge.hookAllMethods(mp, "stop", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Context ctx = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
                    scActive = false;
                    if (recProcess == null) set120Hz(ctx.getContentResolver(), false);
                }
            });
        }

        if ("com.transsion.screenrecorder".equals(lpparam.packageName)) {
            XposedBridge.hookAllMethods(android.app.Service.class, "onStartCommand", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    ((android.app.Service) param.thisObject).sendBroadcast(new Intent("com.transsion.xos.recorder.ACTION_TOGGLE"));
                    param.setResult(2);
                }
            });
        }
    }

    private static void set120Hz(ContentResolver cr, boolean lock) {
        try {
            Settings.System.putFloat(cr, "min_refresh_rate", lock ? 120.00001f : 60.0f);
            Settings.System.putFloat(cr, "peak_refresh_rate", 120.00001f);
            Settings.System.putInt(cr, "tran_refresh_mode", lock ? 120 : 10000);
            Settings.System.putInt(cr, "tran_need_recovery_refresh_mode", lock ? 120 : 10000);
        } catch (Throwable ignored) {}
    }

    private static synchronized void toggleRec(Context ctx) {
        try {
            File flag = new File("/sdcard/Movies/.xos_rec_state");
            if (recProcess != null) {
                recProcess.destroy();
                recProcess = null;
                if (flag.exists()) flag.delete();
                if (!scActive) set120Hz(ctx.getContentResolver(), false);
            } else {
                File dir = new File("/sdcard/Movies/ScreenRecorder");
                if (!dir.exists()) dir.mkdirs();
                String out = new File(dir, "ScreenRecord_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".mp4").getAbsolutePath();
                set120Hz(ctx.getContentResolver(), true);
                flag.createNewFile();
                recProcess = new ProcessBuilder("nice", "-n", "19", "screenrecord", "--size", "720x1624", "--bit-rate", "6000000", out).start();
            }
        } catch (Throwable ignored) {}
    }
}
