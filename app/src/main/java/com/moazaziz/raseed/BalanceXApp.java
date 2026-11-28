package com.moazaziz.raseed;

import android.app.Application;
import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;

import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.ui.OnboardingActivity;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.CurrencyManager;
import com.moazaziz.raseed.utils.NotificationHelper;
import com.moazaziz.raseed.utils.NotificationReceiver;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

public class BalanceXApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO);

        AppDatabase.getInstance(this);

        CurrencyManager.init(this);
        CurrencyFormatter.init(this);

        NotificationHelper.createNotificationChannels(this);
        NotificationReceiver.scheduleDaily(this);

        setupFirestore();
    }

    /** تفعيل التخزين المحلي التلقائي — يشتغل أوفلاين وأونلاين */
    private void setupFirestore() {
        FirebaseFirestoreSettings settings =
                new FirebaseFirestoreSettings.Builder()
                        .setPersistenceEnabled(true)
                        .build();
        FirebaseFirestore.getInstance().setFirestoreSettings(settings);
    }

    public static String getShopName(Context context) {
        return context.getSharedPreferences(
                        OnboardingActivity.PREFS_NAME,
                        Context.MODE_PRIVATE)
                .getString(OnboardingActivity.KEY_SHOP_NAME,
                        context.getString(R.string.shop_name));
    }

    public static String getAdminName(Context context) {
        return context.getSharedPreferences(
                        OnboardingActivity.PREFS_NAME,
                        Context.MODE_PRIVATE)
                .getString(OnboardingActivity.KEY_ADMIN_NAME, "");
    }

    public static String getAdminPhone(Context context) {
        return context.getSharedPreferences(
                        OnboardingActivity.PREFS_NAME,
                        Context.MODE_PRIVATE)
                .getString(OnboardingActivity.KEY_ADMIN_PHONE, "");
    }
}
