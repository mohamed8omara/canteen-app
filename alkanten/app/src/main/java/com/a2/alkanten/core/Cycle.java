package com.a2.alkanten.core;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * The shop month ("الدورة") starts on a chosen day — 18 by default — and runs to
 * the day before it next month. Everything a customer takes or pays counts
 * inside the cycle it happened in.
 */
public final class Cycle {

    public static final int DEFAULT_START_DAY = 18;

    private Cycle() {}

    private static Calendar cal(long millis, TimeZone tz) {
        Calendar c = Calendar.getInstance(tz == null ? TimeZone.getDefault() : tz);
        c.setTimeInMillis(millis);
        return c;
    }

    private static void zeroTime(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }

    public static int clampStartDay(int day) {
        if (day < 1) return 1;
        if (day > 31) return 31;
        return day;
    }

    /** First millisecond of the cycle that contains ts. */
    public static long startOfCycle(long ts, int startDay, TimeZone tz) {
        int day = clampStartDay(startDay);
        Calendar c = cal(ts, tz);
        int dom = c.get(Calendar.DAY_OF_MONTH);
        int effThisMonth = Math.min(day, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        if (dom < effThisMonth) {
            c.set(Calendar.DAY_OF_MONTH, 1);
            c.add(Calendar.MONTH, -1);
        }
        int eff = Math.min(day, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        c.set(Calendar.DAY_OF_MONTH, eff);
        zeroTime(c);
        return c.getTimeInMillis();
    }

    public static long startOfNextCycle(long ts, int startDay, TimeZone tz) {
        int day = clampStartDay(startDay);
        Calendar c = cal(startOfCycle(ts, startDay, tz), tz);
        c.add(Calendar.MONTH, 1);
        int eff = Math.min(day, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        c.set(Calendar.DAY_OF_MONTH, eff);
        zeroTime(c);
        return c.getTimeInMillis();
    }

    /** Last millisecond of the cycle that contains ts. */
    public static long endOfCycle(long ts, int startDay, TimeZone tz) {
        return startOfNextCycle(ts, startDay, tz) - 1;
    }

    public static long startOfPreviousCycle(long ts, int startDay, TimeZone tz) {
        Calendar c = cal(startOfCycle(ts, startDay, tz), tz);
        c.add(Calendar.DAY_OF_MONTH, -1);
        return startOfCycle(c.getTimeInMillis(), startDay, tz);
    }

    /** Days left until the cycle closes, counting today. */
    public static int daysLeft(long ts, int startDay, TimeZone tz) {
        long end = endOfCycle(ts, startDay, tz);
        long diff = end - ts;
        if (diff < 0) return 0;
        return (int) (diff / (24L * 60 * 60 * 1000)) + 1;
    }
}
