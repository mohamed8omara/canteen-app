package com.a2.canteen;

/** Version and update channel. build.sh reads these two constants. */
public final class BuildInfo {

    public static final String VERSION_NAME = "1.3.0";
    public static final int VERSION_CODE = 4;

    /** GitHub repo the updater checks. */
    public static final String REPO = "mohamed8omara/canteen-app";

    /** SHA-256 of the signing certificate; a downloaded update must match it. */
    public static final String SIGNING_SHA256 = "756f5b321f523001a6f75f565d5cf3cd5cfb7bf22d8eb757bc4c050478065133";

    private BuildInfo() {}
}
