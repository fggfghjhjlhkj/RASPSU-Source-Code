package com.raspsu.app.diag;

/* JADX INFO: loaded from: classes.dex */
public final class DiagNative {
    public static final String LIB = "raspsu_diag";
    public static final String LIB_FILE = "libraspsu_diag.so";
    private static String sError = "";
    private static boolean sLoaded;
    private static boolean sReady;

    private static native int nativeAbi();

    private static native long nativeChecksum();

    private static native int nativeClear();

    private static native int nativeCount();

    private static native String[] nativeDump();

    private static native int nativeInit();

    private static native int nativeLog(int i, String str, String str2);

    private static native String[] nativeSelfTest();

    private DiagNative() {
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

    public static int log(int i, String str, String str2) {
        if (!sReady) {
            return -1;
        }
        if (str == null) {
            str = "";
        }
        if (str2 == null) {
            str2 = "";
        }
        try {
            return nativeLog(i, str, str2);
        } catch (Throwable th) {
            return -1;
        }
    }

    public static int count() {
        if (!sReady) {
            return -1;
        }
        try {
            return nativeCount();
        } catch (Throwable th) {
            return -1;
        }
    }

    public static String[] dump() {
        if (!sReady) {
            return new String[0];
        }
        try {
            String[] strArrNativeDump = nativeDump();
            return strArrNativeDump == null ? new String[0] : strArrNativeDump;
        } catch (Throwable th) {
            return new String[0];
        }
    }

    public static long checksum() {
        if (!sReady) {
            return -1L;
        }
        try {
            return nativeChecksum();
        } catch (Throwable th) {
            return -1L;
        }
    }

    public static int clear() {
        if (!sReady) {
            return -1;
        }
        try {
            return nativeClear();
        } catch (Throwable th) {
            return -1;
        }
    }

    public static String[] selfTest() {
        if (!sReady) {
            return new String[0];
        }
        try {
            String[] strArrNativeSelfTest = nativeSelfTest();
            return strArrNativeSelfTest == null ? new String[0] : strArrNativeSelfTest;
        } catch (Throwable th) {
            return new String[0];
        }
    }

    private static String describe(Throwable th) {
        String message = th.getMessage();
        return th.getClass().getSimpleName() + ((message == null || message.isEmpty()) ? "" : ": " + message);
    }
}
