package com.moazaziz.raseed.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    private DateUtils() {}

    public static String formatFull(long timestamp) {
        return new SimpleDateFormat("EEEE، dd MMMM yyyy - hh:mm a",
                Locale.getDefault()).format(new Date(timestamp));
    }

    public static String formatDateOnly(long timestamp) {
        return new SimpleDateFormat("dd/MM/yyyy",
                Locale.getDefault()).format(new Date(timestamp));
    }

    public static String formatTimeOnly(long timestamp) {
        return new SimpleDateFormat("hh:mm a",
                Locale.getDefault()).format(new Date(timestamp));
    }

    public static String formatTime(long timestamp) {
        return new SimpleDateFormat("hh:mm a",
                new Locale("ar")).format(new Date(timestamp));
    }

    public static String formatDayLabel(long timestamp) {
        return new SimpleDateFormat("EEEE، dd MMMM yyyy",
                Locale.getDefault()).format(new Date(timestamp));
    }

    public static long startOfDay(long timestamp) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    public static long endOfDay(long timestamp) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 23);
        calendar.set(java.util.Calendar.MINUTE, 59);
        calendar.set(java.util.Calendar.SECOND, 59);
        calendar.set(java.util.Calendar.MILLISECOND, 999);
        return calendar.getTimeInMillis();
    }
}
