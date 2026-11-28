package com.moazaziz.raseed.utils;

import android.content.Context;

public class OverdueSettings {

    private static final String PREFS_NAME = "overdue_prefs";
    private static final String KEY_OVERDUE_DAYS = "overdue_days";
    private static final int DEFAULT_DAYS = 20;

    public static int getOverdueDays(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_OVERDUE_DAYS, DEFAULT_DAYS);
    }

    public static void setOverdueDays(Context context, int days) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_OVERDUE_DAYS, days)
                .apply();
    }

    /** يتحقق هل عميل معيّن يعتبر متأخراً حسب الإعداد الحالي */
    public static boolean isOverdue(Context context, double balance,
                                    long lastTransactionDate) {
        if (balance <= 0) return false;
        if (lastTransactionDate <= 0) return false;

        int overdueDays = getOverdueDays(context);
        long daysSince = (System.currentTimeMillis() - lastTransactionDate)
                / (1000L * 60 * 60 * 24);

        return daysSince >= overdueDays;
    }

    public static long getDaysSince(long lastTransactionDate) {
        if (lastTransactionDate <= 0) return 0;
        return (System.currentTimeMillis() - lastTransactionDate)
                / (1000L * 60 * 60 * 24);
    }
}
