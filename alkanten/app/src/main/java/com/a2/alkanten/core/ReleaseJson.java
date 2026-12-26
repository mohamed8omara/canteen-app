package com.a2.alkanten.core;

/**
 * Reads the few fields the updater needs out of a GitHub "latest release"
 * response without pulling in a JSON library.
 */
public final class ReleaseJson {

    public static final class Release {
        public String tag;
        public String notes;
        public String apkUrl;
        public String htmlUrl;

        public boolean hasApk() {
            return apkUrl != null && !apkUrl.isEmpty();
        }
    }

    private ReleaseJson() {}

    public static Release parse(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        Release r = new Release();
        r.tag = string(json, "tag_name");
        r.notes = string(json, "body");
        r.htmlUrl = string(json, "html_url");
        r.apkUrl = firstApkUrl(json);
        if (r.tag == null && r.apkUrl == null) return null;
        return r;
    }

    private static String firstApkUrl(String json) {
        int from = 0;
        while (true) {
            int key = json.indexOf("\"browser_download_url\"", from);
            if (key < 0) return null;
            String value = stringAt(json, key + "\"browser_download_url\"".length());
            if (value != null && value.toLowerCase().endsWith(".apk")) return value;
            from = key + 1;
        }
    }

    /** Finds "key" and returns its string value. */
    static String string(String json, String key) {
        int idx = json.indexOf("\"" + key + "\"");
        if (idx < 0) return null;
        return stringAt(json, idx + key.length() + 2);
    }

    /** Parses a JSON string value starting at or after the colon following a key. */
    static String stringAt(String json, int from) {
        int i = from;
        while (i < json.length() && json.charAt(i) != ':') {
            char c = json.charAt(i);
            if (c == '"' || c == '}' || c == ']' || c == ',') return null;
            i++;
        }
        if (i >= json.length()) return null;
        i++;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (i >= json.length() || json.charAt(i) != '"') return null;
        i++;
        StringBuilder sb = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i++);
            if (c == '\\') {
                if (i >= json.length()) break;
                char esc = json.charAt(i++);
                switch (esc) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'u':
                        if (i + 4 <= json.length()) {
                            try {
                                sb.append((char) Integer.parseInt(json.substring(i, i + 4), 16));
                            } catch (NumberFormatException ignored) {
                                // keep going, the text just loses one character
                            }
                            i += 4;
                        }
                        break;
                    default: sb.append(esc);
                }
            } else if (c == '"') {
                return sb.toString();
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * يقرا قائمة الريلز (أحدث الأول) ويرجّع أول واحد فيه ملف APK اسمه
     * بيبدأ بالبادئة المطلوبة — عشان التطبيق ما ياخدش نسخة التطبيق القديم
     * اللي في نفس الريبو.
     */
    public static Release parseList(String json, String assetPrefix) {
        if (json == null) return null;
        int from = 0;
        while (true) {
            int tag = json.indexOf("\"tag_name\"", from);
            if (tag < 0) return null;
            int next = json.indexOf("\"tag_name\"", tag + 10);
            String slice = next < 0 ? json.substring(tag) : json.substring(tag, next);
            if (assetPrefix == null || slice.contains("/" + assetPrefix)) {
                Release r = parse(slice);
                if (r != null && r.hasApk()) return r;
            }
            from = tag + 10;
        }
    }
}
