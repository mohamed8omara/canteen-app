package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

class ArabicDateTest {

    private static final TimeZone CAIRO = TimeZone.getTimeZone("Africa/Cairo");

    private static long at(int year, int month, int day, int hour, int minute) {
        Calendar c = Calendar.getInstance(CAIRO);
        c.clear();
        c.set(year, month - 1, day, hour, minute, 0);
        return c.getTimeInMillis();
    }

    @Test
    void fullDateUsesArabicNamesAndDigits() {
        assertEquals("الجمعة ٢٥ ديسمبر ٢٠٢٦", ArabicDate.full(at(2026, 12, 25, 13, 5), CAIRO));
        assertEquals("الثلاثاء ١ ديسمبر ٢٠٢٦", ArabicDate.full(at(2026, 12, 1, 9, 0), CAIRO));
    }

    @Test
    void shortDates() {
        assertEquals("٢٥ ديسمبر", ArabicDate.shortDate(at(2026, 12, 25, 13, 5), CAIRO));
        assertEquals("٢٥ ديسمبر ٢٠٢٦", ArabicDate.dayMonthYear(at(2026, 12, 25, 13, 5), CAIRO));
    }

    @Test
    void timeUsesTwelveHourClock() {
        assertEquals("١:٠٥ م", ArabicDate.time(at(2026, 12, 25, 13, 5), CAIRO));
        assertEquals("١٢:٠٥ ص", ArabicDate.time(at(2026, 12, 25, 0, 5), CAIRO));
        assertEquals("١٢:٣٠ م", ArabicDate.time(at(2026, 12, 25, 12, 30), CAIRO));
        assertEquals("٩:٠٠ ص", ArabicDate.time(at(2026, 12, 25, 9, 0), CAIRO));
    }

    @Test
    void dayBoundaries() {
        long noon = at(2026, 12, 25, 13, 5);
        long start = ArabicDate.startOfDay(noon, CAIRO);
        assertTrue(ArabicDate.sameDay(start, noon, CAIRO));
        assertTrue(ArabicDate.endOfDay(noon, CAIRO) - start == 24L * 60 * 60 * 1000 - 1);
        assertEquals(start, ArabicDate.startOfMonth(noon, CAIRO) + 24L * 24 * 60 * 60 * 1000);
    }

    @Test
    void countsDaysBetween() {
        assertEquals(0, ArabicDate.daysBetween(at(2026, 12, 25, 1, 0), at(2026, 12, 25, 23, 0), CAIRO));
        assertEquals(1, ArabicDate.daysBetween(at(2026, 12, 24, 23, 0), at(2026, 12, 25, 1, 0), CAIRO));
        assertEquals(30, ArabicDate.daysBetween(at(2026, 12, 1, 9, 0), at(2026, 12, 31, 9, 0), CAIRO));
    }
}
