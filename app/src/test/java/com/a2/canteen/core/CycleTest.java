package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Calendar;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

class CycleTest {

    private static final TimeZone CAIRO = TimeZone.getTimeZone("Africa/Cairo");

    private static long at(int y, int m, int d, int h) {
        Calendar c = Calendar.getInstance(CAIRO);
        c.clear();
        c.set(y, m - 1, d, h, 0, 0);
        return c.getTimeInMillis();
    }

    @Test
    void cycleStartsOnTheChosenDay() {
        long start = Cycle.startOfCycle(at(2026, 12, 26, 12), 18, CAIRO);
        Calendar c = Calendar.getInstance(CAIRO);
        c.setTimeInMillis(start);
        assertEquals(2026, c.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, c.get(Calendar.MONTH));
        assertEquals(18, c.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, c.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    void beforeTheStartDayBelongsToThePreviousCycle() {
        Calendar c = Calendar.getInstance(CAIRO);
        c.setTimeInMillis(Cycle.startOfCycle(at(2026, 12, 17, 9), 18, CAIRO));
        assertEquals(Calendar.NOVEMBER, c.get(Calendar.MONTH));
        assertEquals(18, c.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    void theStartDayItselfOpensANewCycle() {
        Calendar c = Calendar.getInstance(CAIRO);
        c.setTimeInMillis(Cycle.startOfCycle(at(2026, 12, 18, 0), 18, CAIRO));
        assertEquals(Calendar.DECEMBER, c.get(Calendar.MONTH));
        assertEquals(18, c.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    void cycleEndsTheDayBeforeTheNextStart() {
        long end = Cycle.endOfCycle(at(2026, 12, 26, 12), 18, CAIRO);
        Calendar c = Calendar.getInstance(CAIRO);
        c.setTimeInMillis(end);
        assertEquals(2027, c.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, c.get(Calendar.MONTH));
        assertEquals(17, c.get(Calendar.DAY_OF_MONTH));
        assertEquals(23, c.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    void anyStartDayWorks() {
        Calendar c = Calendar.getInstance(CAIRO);
        c.setTimeInMillis(Cycle.startOfCycle(at(2026, 12, 5, 12), 1, CAIRO));
        assertEquals(Calendar.DECEMBER, c.get(Calendar.MONTH));
        assertEquals(1, c.get(Calendar.DAY_OF_MONTH));

        c.setTimeInMillis(Cycle.startOfCycle(at(2026, 12, 5, 12), 20, CAIRO));
        assertEquals(Calendar.NOVEMBER, c.get(Calendar.MONTH));
        assertEquals(20, c.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    void shortMonthsClampToTheirLastDay() {
        Calendar c = Calendar.getInstance(CAIRO);
        // 31st does not exist in February: the cycle starts on the 28th
        c.setTimeInMillis(Cycle.startOfCycle(at(2027, 2, 10, 12), 31, CAIRO));
        assertEquals(Calendar.JANUARY, c.get(Calendar.MONTH));
        assertEquals(31, c.get(Calendar.DAY_OF_MONTH));
        c.setTimeInMillis(Cycle.startOfCycle(at(2027, 2, 28, 12), 31, CAIRO));
        assertEquals(Calendar.FEBRUARY, c.get(Calendar.MONTH));
        assertEquals(28, c.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    void countsTheDaysLeft() {
        assertEquals(23, Cycle.daysLeft(at(2026, 12, 26, 12), 18, CAIRO));
        assertEquals(1, Cycle.daysLeft(at(2027, 1, 17, 12), 18, CAIRO));
    }
}
