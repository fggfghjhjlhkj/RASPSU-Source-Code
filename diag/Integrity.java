package com.raspsu.app.diag;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class Integrity {
    private static final long OFFSET_BASIS = 2166136261L;
    private static final long PRIME = 16777619;

    private Integrity() {
    }

    public static long fnv1a(String str) {
        long j = OFFSET_BASIS;
        if (str == null) {
            return OFFSET_BASIS;
        }
        for (byte b : str.getBytes(StandardCharsets.UTF_8)) {
            j = ((j ^ ((long) (b & 255))) * PRIME) & 4294967295L;
        }
        return j;
    }

    public static long dumpChecksum(String[] strArr) {
        long jFnvUpdate = OFFSET_BASIS;
        if (strArr == null) {
            return OFFSET_BASIS;
        }
        for (String str : strArr) {
            if (str != null) {
                jFnvUpdate = fnvUpdate(fnvUpdate(jFnvUpdate, str.getBytes(StandardCharsets.UTF_8)), new byte[]{10});
            }
        }
        return jFnvUpdate;
    }

    private static long fnvUpdate(long j, byte[] bArr) {
        for (byte b : bArr) {
            j = ((j ^ ((long) (b & 255))) * PRIME) & 4294967295L;
        }
        return j;
    }

    public static String hex(long j) {
        return String.format(Locale.US, "0x%08x", Long.valueOf(j & 4294967295L));
    }
}
