package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VersionTest {

    @Test
    void parsesTags() {
        assertArrayEquals(new int[]{1, 0, 0}, Version.parse("v1.0.0"));
        assertArrayEquals(new int[]{2, 2, 6}, Version.parse("2.2.6"));
        assertArrayEquals(new int[]{1, 2, 0}, Version.parse("1.2"));
        assertEquals("1.2.0", Version.normalize("v1.2"));
    }

    @Test
    void comparesVersions() {
        assertTrue(Version.isNewer("v1.0.1", "1.0.0"));
        assertFalse(Version.isNewer("v1.0.0", "1.0.0"));
        assertFalse(Version.isNewer("v0.9.9", "1.0.0"));
        assertTrue(Version.isNewer("2.0.0", "1.9.9"));
        assertTrue(Version.isNewer("1.10.0", "1.9.9"));
        assertFalse(Version.isNewer("1.0", "1.0.0"));
    }

    @Test
    void unreadableTagsNeverLookLikeAnUpdate() {
        assertFalse(Version.isNewer(null, "1.0.0"));
        assertFalse(Version.isNewer("", "1.0.0"));
        assertFalse(Version.isNewer("latest", "1.0.0"));
        assertFalse(Version.isNewer("1.0.0", null));
    }
}
