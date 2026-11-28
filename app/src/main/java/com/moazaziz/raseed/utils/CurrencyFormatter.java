package com.moazaziz.raseed.utils;

import android.content.Context;

import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyFormatter {

    private static final NumberFormat formatter;
    private static final String HIDDEN_PLACEHOLDER = "••••";

    private static boolean hideBalances = false;

    static {
        formatter = NumberFormat.getNumberInstance(Locale.US);
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
    }

    private CurrencyFormatter() {}

    /** يُستدعى مرة عند بدء التطبيق لتحميل حالة الإخفاء المحفوظة */
    public static void init(Context context) {
        hideBalances = new PinManager(context).isHideBalancesEnabled();
    }

    /** يُستدعى فوراً عند تغيير السويتش من الإعدادات */
    public static void setHideBalances(boolean hide) {
        hideBalances = hide;
    }

    public static boolean isHideBalancesEnabled() {
        return hideBalances;
    }

    // format بيضيف رمز العملة تلقائياً
    public static String format(double amount) {
        String symbol = CurrencyManager.getCurrentSymbol();
        if (hideBalances) {
            return symbol + " " + HIDDEN_PLACEHOLDER;
        }
        return symbol + " " + formatter.format(Math.abs(amount));
    }

    public static String formatSigned(double amount) {
        if (hideBalances) {
            return format(amount);
        }
        String sign = amount >= 0 ? "+" : "-";
        return sign + format(Math.abs(amount));
    }

    public static String formatWithSymbol(Context context, double amount) {
        String symbol = CurrencyManager.getCurrencySymbol(context);
        if (hideBalances) {
            return symbol + " " + HIDDEN_PLACEHOLDER;
        }
        return symbol + " " + formatter.format(Math.abs(amount));
    }

    public static String formatSignedWithSymbol(Context context,
                                                double amount) {
        if (hideBalances) {
            return formatWithSymbol(context, amount);
        }
        String symbol = CurrencyManager.getCurrencySymbol(context);
        String sign = amount >= 0 ? "+" : "-";
        return sign + symbol + " " + formatter.format(Math.abs(amount));
    }
}
