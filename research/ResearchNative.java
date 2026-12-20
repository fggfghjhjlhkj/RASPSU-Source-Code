package com.raspsu.app.research;

/* JADX INFO: loaded from: classes.dex */
public final class ResearchNative {
    public static final String LIB = "raspsu_research";
    public static final String LIB_FILE = "libraspsu_research.so";
    private static String sError = "";
    private static boolean sLoaded;
    private static boolean sReady;

    private static native int nativeAbi();

    private static native String[] nativeAssess(String str, String str2, String str3, String str4, int i, String str5);

    private static native int nativeInit();

    private static native String[] nativeProfiles();

    private static native String nativeVersion();

    private ResearchNative() {
    }

    public static synchronized boolean load() {
        if (sLoaded) {
            return true;
        }
        if (!sError.isEmpty()) {
            return false;
        }
        try {
            System.loadLibrary(LIB);
            sLoaded = true;
        } catch (Throwable th) {
            sError = describe(th);
            sLoaded = false;
        }
        return sLoaded;
    }

    public static synchronized int init() {
        if (!load()) {
            return -1;
        }
        boolean z = true;
        if (sReady) {
            return 1;
        }
        try {
            int iNativeInit = nativeInit();
            if (iNativeInit <= 0) {
                z = false;
            }
            sReady = z;
            if (!sReady) {
                sError = "nativeInit returned " + iNativeInit;
            }
            return iNativeInit;
        } catch (Throwable th) {
            sError = describe(th);
            sReady = false;
            return -1;
        }
    }

    public static boolean isReady() {
        return sReady;
    }

    public static String loadError() {
        return sError;
    }

    public static String version() {
        if (!sLoaded) {
            return "";
        }
        try {
            String strNativeVersion = nativeVersion();
            return strNativeVersion == null ? "" : strNativeVersion;
        } catch (Throwable th) {
            return "";
        }
    }

    public static String[] profiles() {
        if (!sLoaded) {
            return new String[0];
        }
        try {
            String[] strArrNativeProfiles = nativeProfiles();
            return strArrNativeProfiles == null ? new String[0] : strArrNativeProfiles;
        } catch (Throwable th) {
            return new String[0];
        }
    }

    public static String[] assess(String str, String str2, String str3, String str4, int i, String str5) {
        if (!sLoaded) {
            return new String[0];
        }
        try {
            String[] strArrNativeAssess = nativeAssess(safe(str), safe(str2), safe(str3), safe(str4), i, safe(str5));
            return strArrNativeAssess == null ? new String[0] : strArrNativeAssess;
        } catch (Throwable th) {
            return new String[0];
        }
    }

    private static String safe(String str) {
        return str == null ? "" : str;
    }

    private static String describe(Throwable th) {
        String message = th.getMessage();
        return th.getClass().getSimpleName() + ((message == null || message.isEmpty()) ? "" : ": " + message);
    }
}
