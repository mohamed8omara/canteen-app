package com.a2.alkanten.core;

import java.util.Calendar;
import java.util.TimeZone;

/** Arabic (Egyptian) dates and times, with Arabic-Indic digits. */
public final class ArabicDate {

    private static final String[] MONTHS = {
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    };

    private static final String[] WEEKDAYS = {
            "", "الأحد", "الاتنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"
    };

    private ArabicDate() {}

    private static Calendar cal(long millis, TimeZone tz) {
        Calendar c = Calendar.getInstance(tz == null ? TimeZone.getDefault() : tz);
        c.setTimeInMillis(millis);
        return c;
    }

    public static String weekday(long millis, TimeZone tz) {
        return WEEKDAYS[cal(millis, tz).get(Calendar.DAY_OF_WEEK)];
    }

    public static String monthName(int monthIndex) {
        if (monthIndex < 0 || monthIndex > 11) return "";
        return MONTHS[monthIndex];
    }

    /** "الجمعة ٢٥ ديسمبر ٢٠٢٦" */
    public static String full(long millis, TimeZone tz) {
        Calendar c = cal(millis, tz);
        return WEEKDAYS[c.get(Calendar.DAY_OF_WEEK)] + " "
                + ArabicText.digits(c.get(Calendar.DAY_OF_MONTH)) + " "
                + MONTHS[c.get(Calendar.MONTH)] + " "
                + ArabicText.digits(c.get(Calendar.YEAR));
    }

    /** "٢٥ ديسمبر" */
    public static String shortDate(long millis, TimeZone tz) {
        Calendar c = cal(millis, tz);
        return ArabicText.digits(c.get(Calendar.DAY_OF_MONTH)) + " " + MONTHS[c.get(Calendar.MONTH)];
    }

    /** "٢٥ ديسمبر ٢٠٢٦" */
    public static String dayMonthYear(long millis, TimeZone tz) {
        Calendar c = cal(millis, tz);
        return ArabicText.digits(c.get(Calendar.DAY_OF_MONTH)) + " "
                + MONTHS[c.get(Calendar.MONTH)] + " "
                + ArabicText.digits(c.get(Calendar.YEAR));
    }

    /** "١:٠٥ م" */
    public static String time(long millis, TimeZone tz) {
        Calendar c = cal(millis, tz);
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);
        String suffix = hour < 12 ? "ص" : "م";
        int hour12 = hour % 12;
        if (hour12 == 0) hour12 = 12;
        String minuteText = minute < 10 ? "٠" + ArabicText.digits(minute) : ArabicText.digits(minute);
        return ArabicText.digits(hour12) + ":" + minuteText + " " + suffix;
    }

    public static long startOfDay(long millis, TimeZone tz) {
        Calendar c = cal(millis, tz);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** Last millisecond of the day. */
    public static long endOfDay(long millis, TimeZone tz) {
        return startOfDay(millis, tz) + 24L * 60 * 60 * 1000 - 1;
    }

    public static long startOfMonth(long millis, TimeZone tz) {
        Calendar c = cal(millis, tz);
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long endOfMonth(long millis, TimeZone tz) {
        Calendar c = cal(millis, tz);
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        return endOfDay(c.getTimeInMillis(), tz);
    }

    public static long addDays(long millis, int days, TimeZone tz) {
        Calendar c = cal(millis, tz);
        c.add(Calendar.DAY_OF_MONTH, days);
        return c.getTimeInMillis();
    }

    /** Days from a to b (both counted by calendar day), b - a. */
    public static int daysBetween(long a, long b, TimeZone tz) {
        long sa = startOfDay(a, tz);
        long sb = startOfDay(b, tz);
        return (int) Math.round((sb - sa) / (double) (24L * 60 * 60 * 1000));
    }

    public static boolean sameDay(long a, long b, TimeZone tz) {
        return startOfDay(a, tz) == startOfDay(b, tz);
    }
}
