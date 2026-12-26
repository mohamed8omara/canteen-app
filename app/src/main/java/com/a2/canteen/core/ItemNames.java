package com.a2.canteen.core;

import java.util.ArrayList;
import java.util.List;

/**
 * تطبيع أسماء الأصناف ومطابقتها.
 *
 * «شاى» و«شاي» و« الشاي » و«شَاي» كلهم نفس الصنف: بنشيل التشكيل والتطويل،
 * نوحّد الألف والهمزة والياء والتاء المربوطة، نخلّي الأرقام لاتينية، ونشيل
 * «ال» من أول الاسم. كل المقارنة بتحصل على الصيغة دي.
 */
public final class ItemNames {

    private ItemNames() {}

    /** الصيغة الموحّدة اللي بنقارن بيها الأسماء. */
    public static String key(String name) {
        if (name == null) return "";
        String s = ArabicText.toLatinDigits(name);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u0640') continue;                                        // تطويل
            if (c >= '\u064B' && c <= '\u065F') continue;                       // تشكيل
            if (c == '\u0670') continue;                                        // ألف خنجرية
            if (c == '\u0623' || c == '\u0625' || c == '\u0622' || c == '\u0671') {
                c = '\u0627';                                                   // أ إ آ ٱ → ا
            } else if (c == '\u0649') {
                c = '\u064A';                                                   // ى → ي
            } else if (c == '\u0629') {
                c = '\u0647';                                                   // ة → ه
            } else if (c == '\u0624') {
                c = '\u0648';                                                   // ؤ → و
            } else if (c == '\u0626') {
                c = '\u064A';                                                   // ئ → ي
            }
            if (c == ',' || c == '.' || c == '-' || c == '_' || c == '\u060C' || c == '\u061B') {
                c = ' ';
            }
            if (c >= 'A' && c <= 'Z') c = (char) (c + ('a' - 'A'));
            sb.append(c);
        }
        String[] parts = sb.toString().trim().split("\\s+");
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (out.length() > 0) out.append(' ');
            out.append(part);
        }
        String k = out.toString();
        if (k.startsWith("ال") && k.length() > 4) k = k.substring(2);           // «الشاي» = «شاي»
        return k;
    }

    /** هل الاسمين لنفس الصنف؟ */
    public static boolean same(String a, String b) {
        return key(a).equals(key(b));
    }

    /**
     * أول صنف اسمه مطابق تمامًا للاسم اللي اتكتب، مع استبعاد صنف واحد
     * (الصنف نفسه وقت التعديل). بيرجّع null لو مفيش.
     */
    public static Item exact(List<Item> items, String name, long exceptId) {
        String k = key(name);
        if (k.isEmpty() || items == null) return null;
        for (Item it : items) {
            if (it == null || it.id == exceptId) continue;
            if (k.equals(key(it.name))) return it;
        }
        return null;
    }

    /**
     * الأصناف اللي تظهر في القايمة المنسدلة وانت بتكتب: اللي اسمها بيبدأ
     * باللي كتبته الأول، وبعده اللي اسمها فيه اللي كتبته.
     */
    public static List<Item> suggest(List<Item> items, String typed) {
        List<Item> out = new ArrayList<>();
        String q = key(typed);
        if (q.isEmpty() || items == null) return out;
        List<Item> starts = new ArrayList<>();
        List<Item> inside = new ArrayList<>();
        for (Item it : items) {
            if (it == null) continue;
            String k = key(it.name);
            if (k.startsWith(q)) starts.add(it);
            else if (k.contains(q)) inside.add(it);
        }
        out.addAll(starts);
        out.addAll(inside);
        return out;
    }
}
