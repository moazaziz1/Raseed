package com.moazaziz.raseed.data.model;

public class ExpenseCategory {

    public static final String[] CATEGORIES = {
            "كهرباء", "إيجار", "رواتب", "مشتريات",
            "مواصلات", "صيانة", "اتصالات", "أخرى"
    };

    public static final String[] CATEGORY_ICONS = {
            "⚡", "🏠", "👥", "📦", "🚗", "🔧", "📱", "📌"
    };

    public static String getIconFor(String category) {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(category)) {
                return CATEGORY_ICONS[i];
            }
        }
        return "📌";
    }
}
