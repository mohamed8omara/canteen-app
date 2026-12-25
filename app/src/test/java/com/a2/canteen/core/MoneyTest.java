package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void formatsWholePoundsWithoutDecimals() {
        assertEquals("٠", Money.format(0));
        assertEquals("٥", Money.format(500));
        assertEquals("١٢٣", Money.format(12300));
    }

    @Test
    void formatsCentsWithTwoDigits() {
        assertEquals("٥٫٥٠", Money.format(550));
        assertEquals("٠٫٠٥", Money.format(5));
        assertEquals("١٢٣٫٤٥", Money.format(12345));
    }

    @Test
    void formatsNegativeAmounts() {
        assertEquals("-٧", Money.format(-700));
        assertEquals("-٧٫٢٥", Money.format(-725));
    }

    @Test
    void withCurrencyAddsThePoundSign() {
        assertEquals("٥ ج.م", Money.withCurrency(500));
        assertEquals("٥٫٢٥ ج.م", Money.withCurrency(525));
    }

    @Test
    void signedShowsDirection() {
        assertEquals("+٥ ج.م", Money.signed(500));
        assertEquals("-٥ ج.م", Money.signed(-500));
        assertEquals("٠ ج.م", Money.signed(0));
    }

    @Test
    void parsesLatinAndArabicDigits() {
        assertEquals(Long.valueOf(500), Money.parse("5"));
        assertEquals(Long.valueOf(550), Money.parse("5.5"));
        assertEquals(Long.valueOf(550), Money.parse("5.50"));
        assertEquals(Long.valueOf(550), Money.parse("٥٫٥٠"));
        assertEquals(Long.valueOf(550), Money.parse("٥,٥"));
        assertEquals(Long.valueOf(550), Money.parse(" 5.5 ج.م "));
        assertEquals(Long.valueOf(0), Money.parse("0"));
    }

    @Test
    void roundsTheThirdDecimalHalfUp() {
        assertEquals(Long.valueOf(555), Money.parse("5.545"));
        assertEquals(Long.valueOf(554), Money.parse("5.544"));
        assertEquals(Long.valueOf(600), Money.parse("5.999"));
    }

    @Test
    void rejectsGarbage() {
        assertNull(Money.parse(""));
        assertNull(Money.parse(null));
        assertNull(Money.parse("abc"));
        assertNull(Money.parse("."));
        assertNull(Money.parse("5.5.5"));
        assertNull(Money.parse("-5"));
        assertNull(Money.parse("999999999999"));
    }
}
