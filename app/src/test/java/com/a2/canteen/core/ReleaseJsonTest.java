package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ReleaseJsonTest {

    private static final String SAMPLE = "{"
            + "\"url\":\"https://api.github.com/repos/mohamed8omara/canteen-app/releases/1\","
            + "\"html_url\":\"https://github.com/mohamed8omara/canteen-app/releases/tag/v1.0.1\","
            + "\"tag_name\":\"v1.0.1\","
            + "\"body\":\"## الجديد\\n- شاشة التقارير\\n- إصلاح المصروفات\","
            + "\"assets\":["
            + "{\"name\":\"notes.txt\",\"browser_download_url\":\"https://example.com/notes.txt\"},"
            + "{\"name\":\"canteen-1.0.1.apk\",\"browser_download_url\":\"https://example.com/canteen-1.0.1.apk\"}"
            + "]}";

    @Test
    void readsTheFieldsTheUpdaterNeeds() {
        ReleaseJson.Release r = ReleaseJson.parse(SAMPLE);
        assertEquals("v1.0.1", r.tag);
        assertEquals("https://example.com/canteen-1.0.1.apk", r.apkUrl);
        assertEquals("https://github.com/mohamed8omara/canteen-app/releases/tag/v1.0.1", r.htmlUrl);
        assertTrue(r.notes.contains("شاشة التقارير"));
        assertTrue(r.notes.contains("\n"));
        assertTrue(r.hasApk());
    }

    @Test
    void picksTheApkAmongOtherAssets() {
        ReleaseJson.Release r = ReleaseJson.parse(SAMPLE);
        assertFalse(r.apkUrl.endsWith("notes.txt"));
    }

    @Test
    void missingApkIsReported() {
        String noAssets = "{\"tag_name\":\"v1.0.1\",\"body\":\"x\",\"assets\":[]}";
        ReleaseJson.Release r = ReleaseJson.parse(noAssets);
        assertFalse(r.hasApk());
        assertEquals("v1.0.1", r.tag);
    }

    @Test
    void emptyOrBrokenInput() {
        assertNull(ReleaseJson.parse(null));
        assertNull(ReleaseJson.parse("   "));
        assertNull(ReleaseJson.parse("not json"));
    }
}
