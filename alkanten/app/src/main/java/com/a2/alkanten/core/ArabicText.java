package com.a2.alkanten.core;

/** Helpers for Arabic-Indic digits and Arabic plural forms. */
public final class ArabicText {

    private static final char[] ARABIC = {'\u0660','\u0661','\u0662','\u0663','\u0664','\u0665','\u0666','\u0667','\u0668','\u0669'};

    private ArabicText() {}

    /** Latin digits to Arabic-Indic digits. */
    public static String digits(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') sb.append(ARABIC[c - '0']);
            else sb.append(c);
        }
        return sb.toString();
    }

    public static String digits(long v) {
        return digits(Long.toString(v));
    }

    public static String digits(int v) {
        return digits(Integer.toString(v));
    }

    /** Arabic-Indic (and Persian) digits back to Latin, plus Arabic separators. */
    public static String toLatinDigits(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0660' && c <= '\u0669') sb.append((char) ('0' + (c - '\u0660')));
            else if (c >= '\u06F0' && c <= '\u06F9') sb.append((char) ('0' + (c - '\u06F0')));
            else if (c == '\u066B') sb.append('.');
            else if (c == '\u066C') sb.append(',');
            else sb.append(c);
        }
        return sb.toString();
    }

    /**
     * Egyptian Arabic counting: 1 واحد، 2 اتنين، 3-10 جمع، 11+ مفرد.
     * Example: plural(3, "صنف", "صنفين", "أصناف", "صنف") -> "أصناف".
     */
    public static String plural(int n, String one, String two, String few, String many) {
        int abs = Math.abs(n);
        if (abs == 1) return one;
        if (abs == 2) return two;
        if (abs >= 3 && abs <= 10) return few;
        return many;
    }
}
