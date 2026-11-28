package com.moazaziz.raseed.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import java.io.File;

public class SecurityManager {

    // تحقق لو الجهاز Rooted
    public static boolean isDeviceRooted() {
        return checkRootFiles()
                || checkBuildTags()
                || checkSuperuserApk();
    }

    private static boolean checkRootFiles() {
        String[] rootPaths = {
                "/system/app/Superuser.apk",
                "/sbin/su",
                "/system/bin/su",
                "/system/xbin/su",
                "/data/local/xbin/su",
                "/data/local/bin/su",
                "/system/sd/xbin/su",
                "/system/bin/failsafe/su",
                "/data/local/su"
        };
        for (String path : rootPaths) {
            if (new File(path).exists()) return true;
        }
        return false;
    }

    private static boolean checkBuildTags() {
        String buildTags = Build.TAGS;
        return buildTags != null && buildTags.contains("test-keys");
    }

    private static boolean checkSuperuserApk() {
        try {
            Runtime.getRuntime().exec(new String[]{"/system/xbin/which", "su"});
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // تحقق لو التطبيق شغال على Emulator
    public static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.BRAND.startsWith("generic")
                || Build.DEVICE.startsWith("generic");
    }

    // تحقق لو التطبيق اتعدّل
    public static boolean isAppTampered(Context context) {
        try {
            context.getPackageManager()
                    .getPackageInfo(context.getPackageName(),
                            PackageManager.GET_SIGNATURES);
            return false;
        } catch (Exception e) {
            return true;
        }
    }
}
