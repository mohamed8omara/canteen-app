package com.a2.alkanten;

/**
 * مصدر واحد للنسخة. build.sh بيقرأ القيمتين دول ويبعتهم لـ aapt2،
 * والمحدّث بيقارن تاج الريلز بـ VERSION_NAME.
 */
public final class BuildInfo {
    public static final String VERSION_NAME = "0.3";
    public static final int VERSION_CODE = 12;

    /** owner/repo على GitHub؛ الريلز هناك. */
    public static final String REPO = "mohamed8omara/canteen-app";

    /** بصمة شهادة التوقيع — المحدّث يتأكد إن الـAPK اللي بينزّله موقّع بنفس المفتاح. */
    public static final String SIGNING_SHA256 =
            "756f5b321f523001a6f75f565d5cf3cd5cfb7bf22d8eb757bc4c050478065133";

    private BuildInfo() {}
}
