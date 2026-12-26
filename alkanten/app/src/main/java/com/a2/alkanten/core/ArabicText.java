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
     * توحيد الحروف اللي بتتكتب بأكتر من شكل (أ/إ/آ → ا، ة → ه، ى → ي)،
     * والتشكيل بيتشال، والأرقام العربية بتتحول لاتيني — عشان البحث يلاقي.
     */
    public static String normalize(String s) {
        if (s == null) return "";
        String t = toLatinDigits(s).trim();
        StringBuilder sb = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '\u0623' || c == '\u0625' || c == '\u0622' || c == '\u0671') c = '\u0627';
            else if (c == '\u0629') c = '\u0647';
            else if (c == '\u0649') c = '\u064A';
            else if (c == '\u0640') continue;
            else if (c >= '\u064B' && c <= '\u065F') continue;
            else if (c == '\u0670') continue;
            sb.append(c);
        }
        return sb.toString().toLowerCase();
    }

    /** بحث متسامح: بيلاقي «اسمع» لو كتبت «أسمع». */
    public static boolean matches(String text, String query) {
        if (query == null || query.trim().isEmpty()) return true;
        return normalize(text).contains(normalize(query));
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
