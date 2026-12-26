package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ArabicTextTest {

    @Test
    void convertsDigits() {
        assertEquals("٠١٢٣٤٥٦٧٨٩", ArabicText.digits("0123456789"));
        assertEquals("٥ ج.م", ArabicText.digits("5 ج.م"));
        assertEquals("٢٠٢٦", ArabicText.digits(2026));
    }

    @Test
    void convertsBackToLatin() {
        assertEquals("5.50", ArabicText.toLatinDigits("٥٫٥٠"));
        assertEquals("123", ArabicText.toLatinDigits("١٢٣"));
    }

    @Test
    void countsInEgyptianArabic() {
        assertEquals("صنف", ArabicText.plural(1, "صنف", "صنفين", "أصناف", "صنف"));
        assertEquals("صنفين", ArabicText.plural(2, "صنف", "صنفين", "أصناف", "صنف"));
        assertEquals("أصناف", ArabicText.plural(3, "صنف", "صنفين", "أصناف", "صنف"));
        assertEquals("أصناف", ArabicText.plural(10, "صنف", "صنفين", "أصناف", "صنف"));
        assertEquals("صنف", ArabicText.plural(11, "صنف", "صنفين", "أصناف", "صنف"));
        assertEquals("صنف", ArabicText.plural(0, "صنف", "صنفين", "أصناف", "صنف"));
    }
}
