package com.raspsu.app;

/* JADX INFO: loaded from: classes.dex */
public final class BuildInfo {
    public static final String APP_NAME = "RASPSU";
    public static final String NATIVE_ABI_LABEL = "arm64-v8a";
    public static final String PACKAGE = "com.raspsu.app";
    public static final String TAGLINE = "Kernel research suite for Meta Quest";
    public static final int VERSION_CODE = 18;
    public static final String VERSION_NAME = "1.7.0";

    private BuildInfo() {
    }

    public static String versionLine() {
        return "1.7.0 (18)";
    }
}
