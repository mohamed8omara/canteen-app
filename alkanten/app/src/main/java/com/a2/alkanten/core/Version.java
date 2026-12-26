package com.a2.alkanten.core;

/** Version tags like "v1.2.3". */
public final class Version {

    private Version() {}

    /** Parses "1.2.3" or "v1.2.3"; missing parts count as zero. Returns null when unreadable. */
    public static int[] parse(String tag) {
        if (tag == null) return null;
        String s = tag.trim();
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1);
        int dash = s.indexOf('-');
        if (dash > 0) s = s.substring(0, dash);
        if (s.isEmpty()) return null;
        String[] parts = s.split("\\.");
        int[] out = new int[3];
        for (int i = 0; i < 3; i++) {
            if (i >= parts.length) {
                out[i] = 0;
                continue;
            }
            String p = parts[i].trim();
            if (p.isEmpty() || !p.matches("[0-9]{1,6}")) return null;
            out[i] = Integer.parseInt(p);
        }
        return out;
    }

    /** True when remote is a newer version than local. Unreadable input means no update. */
    public static boolean isNewer(String remote, String local) {
        int[] r = parse(remote);
        int[] l = parse(local);
        if (r == null || l == null) return false;
        for (int i = 0; i < 3; i++) {
            if (r[i] != l[i]) return r[i] > l[i];
        }
        return false;
    }

    public static String normalize(String tag) {
        int[] p = parse(tag);
        if (p == null) return tag == null ? "" : tag.trim();
        return p[0] + "." + p[1] + "." + p[2];
    }
}
