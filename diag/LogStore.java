package com.raspsu.app.diag;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.raspsu.app.model.LogEntry;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class LogStore {
    public static final int CAPACITY = 128;
    public static final int LEVEL_DEBUG = 1;
    public static final int LEVEL_ERROR = 4;
    public static final int LEVEL_INFO = 2;
    public static final int LEVEL_WARN = 3;
    private static final String LOGCAT_PREFIX = "RASPSU/";
    private static final ArrayDeque<LogEntry> ENTRIES = new ArrayDeque<>();
    private static final List<Runnable> LISTENERS = new ArrayList();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable NOTIFY = new Runnable() { // from class: com.raspsu.app.diag.LogStore.1
        @Override // java.lang.Runnable
        public void run() {
            ArrayList arrayList;
            synchronized (LogStore.class) {
                arrayList = new ArrayList(LogStore.LISTENERS);
            }
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                ((Runnable) it.next()).run();
            }
        }
    };
    private static int sMinLevel = 2;
    private static int sNextSeq = 1;

    private LogStore() {
    }

    public static void setMinLevel(int i) {
        sMinLevel = Math.max(1, Math.min(4, i));
    }

    public static int minLevel() {
        return sMinLevel;
    }

    /* JADX INFO: renamed from: d */
    public static void m0d(String str, String str2) {
        add(1, str, str2);
    }

    /* JADX INFO: renamed from: i */
    public static void m2i(String str, String str2) {
        add(2, str, str2);
    }

    /* JADX INFO: renamed from: w */
    public static void m3w(String str, String str2) {
        add(3, str, str2);
    }

    /* JADX INFO: renamed from: e */
    public static void m1e(String str, String str2) {
        add(4, str, str2);
    }

    public static void add(int i, String str, String str2) {
        String str3;
        int iMax = Math.max(1, Math.min(4, i));
        if (str == null || str.isEmpty()) {
            str = "app";
        }
        String str4 = str;
        if (str2 == null) {
            str2 = "";
        }
        if (str2.length() <= 240) {
            str3 = str2;
        } else {
            str3 = str2.substring(0, 239) + "…";
        }
        synchronized (LogStore.class) {
            int i2 = sNextSeq;
            sNextSeq = i2 + 1;
            ENTRIES.addLast(new LogEntry(i2, System.currentTimeMillis(), iMax, str4, str3));
            while (ENTRIES.size() > 128) {
                ENTRIES.removeFirst();
            }
            DiagNative.log(iMax, str4, str3);
        }
        switch (iMax) {
            case 1:
                Log.d(LOGCAT_PREFIX + str4, str3);
                break;
            case 2:
            default:
                Log.i(LOGCAT_PREFIX + str4, str3);
                break;
            case 3:
                Log.w(LOGCAT_PREFIX + str4, str3);
                break;
            case 4:
                Log.e(LOGCAT_PREFIX + str4, str3);
                break;
        }
        MAIN.removeCallbacks(NOTIFY);
        MAIN.post(NOTIFY);
    }

    public static List<LogEntry> snapshot() {
        ArrayList arrayList;
        synchronized (LogStore.class) {
            arrayList = new ArrayList(ENTRIES);
        }
        return arrayList;
    }

    public static int size() {
        int size;
        synchronized (LogStore.class) {
            size = ENTRIES.size();
        }
        return size;
    }

    public static void clear() {
        synchronized (LogStore.class) {
            ENTRIES.clear();
            sNextSeq = 1;
            DiagNative.clear();
        }
        m2i("diag", "log cleared");
    }

    public static void addListener(Runnable runnable) {
        if (runnable == null) {
            return;
        }
        synchronized (LogStore.class) {
            if (!LISTENERS.contains(runnable)) {
                LISTENERS.add(runnable);
            }
        }
    }

    public static void removeListener(Runnable runnable) {
        synchronized (LogStore.class) {
            LISTENERS.remove(runnable);
        }
    }

    public static final class IntegrityResult {
        public final int entries;
        public final String note;

        /* JADX INFO: renamed from: ok */
        public final boolean f0ok;
        public final long recomputed;
        public final long reported;

        IntegrityResult(boolean z, long j, long j2, int i, String str) {
            this.f0ok = z;
            this.reported = j;
            this.recomputed = j2;
            this.entries = i;
            this.note = str;
        }
    }

    public static IntegrityResult verifyNativeRing() {
        if (!DiagNative.isReady()) {
            return new IntegrityResult(false, -1L, -1L, 0, "native diagnostics module is not available");
        }
        String[] strArrDump = DiagNative.dump();
        long jChecksum = DiagNative.checksum();
        long jDumpChecksum = Integrity.dumpChecksum(strArrDump);
        boolean z = jChecksum >= 0 && jChecksum == jDumpChecksum;
        return new IntegrityResult(z, jChecksum, jDumpChecksum, strArrDump.length, z ? "checksum verified" : "checksum mismatch");
    }
}
