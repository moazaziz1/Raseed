package com.moazaziz.raseed.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class PinManager {

    private static final String PREFS_FILE_NAME = "pin_prefs";
    private static final String KEY_PIN_CODE = "pin_code";
    private static final String KEY_LOCK_ENABLED = "lock_enabled";
    private static final String KEY_BIOMETRIC_ENABLED = "biometric_enabled";
    private static final String KEY_AUTO_LOCK_MINUTES = "auto_lock_minutes";
    private static final String KEY_LAST_BACKGROUND_TIME = "last_background_time";
    private static final String KEY_HIDE_BALANCES = "hide_balances";

    /** 0 يعني القفل فوري عند الخروج، -1 يعني معطّل */
    private static final int DEFAULT_AUTO_LOCK_MINUTES = 0;

    private final SharedPreferences encryptedPrefs;

    public PinManager(Context context) {
        SharedPreferences prefs;
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            prefs = EncryptedSharedPreferences.create(
                    context,
                    PREFS_FILE_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            prefs = context.getSharedPreferences(PREFS_FILE_NAME + "_fallback", Context.MODE_PRIVATE);
        }
        this.encryptedPrefs = prefs;
    }

    public boolean isLockEnabled() {
        return encryptedPrefs.getBoolean(KEY_LOCK_ENABLED, false);
    }

    public void setPin(String pin) {
        encryptedPrefs.edit()
                .putString(KEY_PIN_CODE, pin)
                .putBoolean(KEY_LOCK_ENABLED, true)
                .apply();
    }

    public boolean verifyPin(String enteredPin) {
        String savedPin = encryptedPrefs.getString(KEY_PIN_CODE, null);
        return savedPin != null && savedPin.equals(enteredPin);
    }

    public void disableLock() {
        encryptedPrefs.edit()
                .putBoolean(KEY_LOCK_ENABLED, false)
                .putBoolean(KEY_BIOMETRIC_ENABLED, false)
                .apply();
    }

    public void enableLockWithExistingPin() {
        if (hasPinSet()) {
            encryptedPrefs.edit()
                    .putBoolean(KEY_LOCK_ENABLED, true)
                    .apply();
        }
    }

    public void clearPin() {
        encryptedPrefs.edit()
                .remove(KEY_PIN_CODE)
                .putBoolean(KEY_LOCK_ENABLED, false)
                .putBoolean(KEY_BIOMETRIC_ENABLED, false)
                .apply();
    }

    public boolean hasPinSet() {
        return encryptedPrefs.getString(KEY_PIN_CODE, null) != null;
    }

    // ══════════ البصمة ══════════
    public boolean isBiometricEnabled() {
        return encryptedPrefs.getBoolean(KEY_BIOMETRIC_ENABLED, false);
    }

    public void setBiometricEnabled(boolean enabled) {
        encryptedPrefs.edit()
                .putBoolean(KEY_BIOMETRIC_ENABLED, enabled)
                .apply();
    }

    // ══════════ القفل التلقائي ══════════

    /** قيم مسموحة: 0 (فوري)، 1، 5، 15، -1 (معطّل تماماً) */
    public int getAutoLockMinutes() {
        return encryptedPrefs.getInt(KEY_AUTO_LOCK_MINUTES,
                DEFAULT_AUTO_LOCK_MINUTES);
    }

    public void setAutoLockMinutes(int minutes) {
        encryptedPrefs.edit()
                .putInt(KEY_AUTO_LOCK_MINUTES, minutes)
                .apply();
    }

    /** يُستدعى عند خروج التطبيق للخلفية (onPause بالـ Activity الرئيسية) */
    public void recordBackgroundTime() {
        encryptedPrefs.edit()
                .putLong(KEY_LAST_BACKGROUND_TIME, System.currentTimeMillis())
                .apply();
    }

    /**
     * يتحقق هل يجب طلب القفل الآن بناءً على وقت الخروج للخلفية
     * ومدة القفل التلقائي المحددة.
     */
    public boolean shouldLockNow() {
        if (!isLockEnabled()) return false;

        int autoLockMinutes = getAutoLockMinutes();
        if (autoLockMinutes < 0) return false; // معطّل تماماً

        long lastBackgroundTime = encryptedPrefs.getLong(
                KEY_LAST_BACKGROUND_TIME, 0);
        if (lastBackgroundTime == 0) return false;

        long elapsedMs = System.currentTimeMillis() - lastBackgroundTime;
        long thresholdMs = autoLockMinutes * 60L * 1000;

        boolean shouldLock = elapsedMs >= thresholdMs;

        // إعادة تصفير الوقت فوراً لمنع تكرار القفل بنفس الجلسة
        if (shouldLock) {
            encryptedPrefs.edit()
                    .putLong(KEY_LAST_BACKGROUND_TIME, 0)
                    .apply();
        }

        return shouldLock;
    }
    // ══════════ إخفاء الأرصدة ══════════
    public boolean isHideBalancesEnabled() {
        return encryptedPrefs.getBoolean(KEY_HIDE_BALANCES, false);
    }

    public void setHideBalancesEnabled(boolean enabled) {
        encryptedPrefs.edit()
                .putBoolean(KEY_HIDE_BALANCES, enabled)
                .apply();
    }
}
