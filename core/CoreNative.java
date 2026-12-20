package com.raspsu.app.core;

/* JADX INFO: loaded from: classes.dex */
public final class CoreNative {
    public static final String LIB = "raspsu_core";
    public static final String LIB_FILE = "libraspsu_core.so";
    private static String sError = "";
    private static boolean sLoaded;
    private static boolean sReady;

    private static native int nativeAbi();

    private static native String nativeGetProperty(String str);

    private static native int nativeInit();

    private static native String[] nativeProbe();

    private static native String nativeStatus();

    private CoreNative() {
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

    public static int abi() {
        if (!sLoaded) {
            return 0;
        }
        try {
            return nativeAbi();
        } catch (Throwable th) {
            return 0;
        }
    }

    public static String status() {
        if (!sLoaded) {
            return "UNAVAILABLE";
        }
        try {
            return nativeStatus();
        } catch (Throwable th) {
            return "ERROR";
        }
    }

    public static String prop(String str) {
        if (!sLoaded || str == null) {
            return "";
        }
        try {
            String strNativeGetProperty = nativeGetProperty(str);
            return strNativeGetProperty == null ? "" : strNativeGetProperty;
        } catch (Throwable th) {
            return "";
        }
    }

    public static String[] probe() {
        if (!sLoaded) {
            return new String[0];
        }
        try {
            String[] strArrNativeProbe = nativeProbe();
            return strArrNativeProbe == null ? new String[0] : strArrNativeProbe;
        } catch (Throwable th) {
            return new String[0];
        }
    }

    private static String describe(Throwable th) {
        String message = th.getMessage();
        return th.getClass().getSimpleName() + ((message == null || message.isEmpty()) ? "" : ": " + message);
    }
}
