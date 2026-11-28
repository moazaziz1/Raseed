package com.moazaziz.raseed.utils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class NotificationHelper {

    private static final String CHANNEL_DAILY = "daily_summary_channel";
    private static final String CHANNEL_DEBT = "debt_reminder_channel";
    private static final String CHANNEL_EXPENSE = "expense_reminder_channel";
    private static final String CHANNEL_STOCK = "stock_alert_channel";
    private static final String CHANNEL_PROFIT = "profit_summary_channel";

    private static final int ID_DAILY_SUMMARY = 1001;
    private static final int ID_STOCK_ALERT = 3001;
    private static final int ID_PROFIT_WEEKLY = 4001;
    private static final int ID_EXPENSE_REMINDER = 5001;

    public static void createNotificationChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;

        NotificationManager manager = context.getSystemService(
                NotificationManager.class);
        if (manager == null) return;

        manager.createNotificationChannel(new NotificationChannel(
                CHANNEL_DAILY, "الملخص اليومي",
                NotificationManager.IMPORTANCE_DEFAULT));

        manager.createNotificationChannel(new NotificationChannel(
                CHANNEL_DEBT, "تذكير الديون",
                NotificationManager.IMPORTANCE_HIGH));

        manager.createNotificationChannel(new NotificationChannel(
                CHANNEL_EXPENSE, "تذكير المصروفات",
                NotificationManager.IMPORTANCE_DEFAULT));

        manager.createNotificationChannel(new NotificationChannel(
                CHANNEL_STOCK, "تنبيهات المخزون",
                NotificationManager.IMPORTANCE_HIGH));

        manager.createNotificationChannel(new NotificationChannel(
                CHANNEL_PROFIT, "ملخص الأرباح",
                NotificationManager.IMPORTANCE_DEFAULT));
    }

    // ══════════ 1. الملخص اليومي الشامل (دخل/مصروف/ربح) ══════════
    public static void showDailySummary(Context context, int customersWithDebt,
                                        double totalDebt) {
        String title = "📊 ملخص حسابك اليوم";
        String message = customersWithDebt + " عميل عليهم دين — الإجمالي: "
                + CurrencyFormatter.format(totalDebt);

        showNotification(context, CHANNEL_DAILY, ID_DAILY_SUMMARY,
                title, message);
    }

    public static void showFullDailySummary(Context context, double income,
                                            double expenses, double netProfit) {
        String title = "📊 ملخص يومك المالي";
        String message = "دخلك: " + CurrencyFormatter.format(income)
                + " — مصروفك: " + CurrencyFormatter.format(expenses)
                + " — صافي ربحك: " + CurrencyFormatter.format(netProfit);

        showNotification(context, CHANNEL_DAILY, ID_DAILY_SUMMARY,
                title, message);
    }

    // ══════════ 2. تذكير الديون المتأخرة ══════════
    public static void showDebtReminder(Context context, String customerName,
                                        double balance, int daysSince) {
        String title = "⚠️ تذكير بدين متأخر";
        String message = customerName + " عليه "
                + CurrencyFormatter.format(balance)
                + " منذ " + daysSince + " يوم";

        int notificationId = ID_DAILY_SUMMARY + customerName.hashCode() % 1000;

        showNotification(context, CHANNEL_DEBT, notificationId,
                title, message);
    }

    // ══════════ 3. تذكير مصروف دوري ══════════
    public static void showExpenseReminder(Context context, String categoryName) {
        String title = "💸 تذكير بمصروف";
        String message = "هل دفعت \"" + categoryName + "\" هذا الشهر؟";

        showNotification(context, CHANNEL_EXPENSE, ID_EXPENSE_REMINDER,
                title, message);
    }

    // ══════════ 4. تنبيه مخزون منخفض ══════════
    public static void showLowStockAlert(Context context, String itemName,
                                         double quantity) {
        String title = "📦 مخزون منخفض";
        String message = itemName + " وصل لـ "
                + formatQuantity(quantity) + " قطعة فقط";

        int notificationId = ID_STOCK_ALERT + itemName.hashCode() % 1000;

        showNotification(context, CHANNEL_STOCK, notificationId,
                title, message);
    }

    // ══════════ 5. ملخص أسبوعي/شهري للأرباح ══════════
    public static void showWeeklyProfitSummary(Context context,
                                               double thisWeekProfit,
                                               double lastWeekProfit) {
        String title = "📈 ملخص أرباح الأسبوع";
        String message;

        if (lastWeekProfit > 0) {
            double diff = ((thisWeekProfit - lastWeekProfit) / lastWeekProfit) * 100;
            if (diff > 0) {
                message = "حققت " + CurrencyFormatter.format(thisWeekProfit)
                        + " — أعلى من الأسبوع الماضي بـ "
                        + String.format("%.0f", diff) + "%";
            } else if (diff < 0) {
                message = "حققت " + CurrencyFormatter.format(thisWeekProfit)
                        + " — أقل من الأسبوع الماضي بـ "
                        + String.format("%.0f", Math.abs(diff)) + "%";
            } else {
                message = "حققت " + CurrencyFormatter.format(thisWeekProfit)
                        + " — نفس الأسبوع الماضي";
            }
        } else {
            message = "حققت " + CurrencyFormatter.format(thisWeekProfit)
                    + " هذا الأسبوع";
        }

        showNotification(context, CHANNEL_PROFIT, ID_PROFIT_WEEKLY,
                title, message);
    }

    private static String formatQuantity(double quantity) {
        if (quantity == Math.floor(quantity)) {
            return String.valueOf((long) quantity);
        }
        return String.valueOf(quantity);
    }

    private static void showNotification(Context context, String channelId,
                                         int notificationId, String title,
                                         String message) {
        // Android 13+ (API 33): POST_NOTIFICATIONS is a runtime permission.
        // On older versions, ContextCompat reports whether notifications are enabled.
        // If the user has not granted it, skip silently instead of failing.
        if (ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context)
                .notify(notificationId, builder.build());
    }
}
