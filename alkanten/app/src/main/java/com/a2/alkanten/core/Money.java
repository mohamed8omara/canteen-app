package com.a2.alkanten.core;

/** Money is always stored as piastres (integer) to avoid rounding drift. */
public final class Money {

    public static final String CURRENCY = "ج.م";
    public static final long MAX_PIASTRES = 100000000L; // 1,000,000 pounds

    private Money() {}

    /** "١٢٣" or "١٢٣٫٥٠" — decimals only when needed. */
    public static String format(long piastres) {
        boolean negative = piastres < 0;
        long abs = Math.abs(piastres);
        long pounds = abs / 100;
        long cents = abs % 100;
        StringBuilder sb = new StringBuilder();
        if (negative) sb.append('-');
        sb.append(ArabicText.digits(pounds));
        if (cents != 0) {
            sb.append('\u066B');
            if (cents < 10) sb.append('\u0660');
            sb.append(ArabicText.digits(cents));
        }
        return sb.toString();
    }

    public static String withCurrency(long piastres) {
        return format(piastres) + " " + CURRENCY;
    }

    /** Quantities read the same way as money: Arabic-Indic digits. */
    public static String qty(int quantity) {
        return ArabicText.digits(quantity);
    }

    /** Signed amount for a list: "+١٢" / "-٧". */
    public static String signed(long piastres) {
        if (piastres > 0) return "+" + withCurrency(piastres);
        if (piastres < 0) return "-" + withCurrency(Math.abs(piastres));
        return withCurrency(0);
    }

    /**
     * Parses what a shopkeeper types: "5", "5.5", "٥٫٥٠", "5,50", "٥ ج.م".
     * Returns piastres, or null when the input is not a valid positive amount.
     */
    public static Long parse(String input) {
        if (input == null) return null;
        String s = ArabicText.toLatinDigits(input).trim();
        if (s.isEmpty()) return null;
        s = s.replace("\u00A0", " ").trim();
        s = s.replace(CURRENCY, "").replace("جنيه", "").replace(" ", "").trim();
        s = s.replace(',', '.');
        if (s.isEmpty()) return null;
        if (!s.matches("[0-9]*\\.?[0-9]*")) return null;
        if (s.equals(".")) return null;

        int dot = s.indexOf('.');
        String whole = dot < 0 ? s : s.substring(0, dot);
        String frac = dot < 0 ? "" : s.substring(dot + 1);
        if (whole.isEmpty()) whole = "0";
        if (whole.length() > 9) return null;

        long pounds;
        try {
            pounds = Long.parseLong(whole);
        } catch (NumberFormatException e) {
            return null;
        }
        long cents = 0;
        if (!frac.isEmpty()) {
            char first = frac.charAt(0);
            char second = frac.length() > 1 ? frac.charAt(1) : '0';
            char third = frac.length() > 2 ? frac.charAt(2) : '0';
            if (!Character.isDigit(first) || !Character.isDigit(second) || !Character.isDigit(third)) return null;
            cents = (first - '0') * 10 + (second - '0');
            if (third >= '5') cents += 1; // round half up
            if (cents >= 100) {
                cents -= 100;
                pounds += 1;
            }
        }
        long piastres = pounds * 100 + cents;
        if (piastres < 0 || piastres > MAX_PIASTRES) return null;
        return piastres;
    }
}
