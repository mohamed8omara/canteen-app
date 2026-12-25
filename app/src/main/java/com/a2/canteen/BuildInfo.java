package com.a2.canteen;

/**
 * Single source of truth for the version. build.sh reads these two values and
 * passes them to aapt2, and the updater compares the GitHub release tag with
 * VERSION_NAME.
 */
public final class BuildInfo {
    public static final String VERSION_NAME = "1.0.0";
    public static final int VERSION_CODE = 1;

    /** owner/repo on GitHub; releases live there. */
    public static final String REPO = "mohamed8omara/canteen-app";

    private BuildInfo() {}
}
