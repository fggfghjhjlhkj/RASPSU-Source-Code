package com.raspsu.app.core;

import android.os.SystemClock;
import com.raspsu.app.diag.DiagNative;
import com.raspsu.app.diag.LogStore;
import com.raspsu.app.kernel.KernelNative;
import com.raspsu.app.model.ModuleInfo;
import com.raspsu.app.research.ResearchNative;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class NativeHub {
    private static final Map<String, ModuleInfo> MODULES = new LinkedHashMap();
    public static final String TAG = "native";
    private static boolean sInitialised;

    static {
        put(new ModuleInfo("core", "Core Environment", "Runtime, ABI, memory, SELinux state and property access", CoreNative.LIB_FILE, ModuleInfo.State.PENDING, 0, "", ""));
        put(new ModuleInfo("kernel", "Kernel Surface", "Release, KMI, hardening sysctls, capabilities, kallsyms and config.gz", KernelNative.LIB_FILE, ModuleInfo.State.PENDING, 0, "", ""));
        put(new ModuleInfo("research", "Compatibility Engine", "Compiled Quest profile database and firmware verdict engine", ResearchNative.LIB_FILE, ModuleInfo.State.PENDING, 0, "", ""));
        put(new ModuleInfo("diag", "Native Diagnostics", "Thread-safe ring buffer, FNV-1a checksum and self-test vectors", DiagNative.LIB_FILE, ModuleInfo.State.PENDING, 0, "", ""));
    }

    private NativeHub() {
    }

    private static void put(ModuleInfo moduleInfo) {
        MODULES.put(moduleInfo.f2id, moduleInfo);
    }

    public static synchronized boolean initAll() {
        if (sInitialised) {
            return allReady();
        }
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        record("diag", DiagNative.init(), "ring capacity 128 · FNV-1a checksum", DiagNative.loadError());
        record("core", CoreNative.init(), "uname · /proc · __system_property_get", CoreNative.loadError());
        record("kernel", KernelNative.init(), "sysctls · caps · kallsyms · config.gz", KernelNative.loadError());
        int iInit = ResearchNative.init();
        int i = 0;
        if (iInit > 0) {
            String[] strArrProfiles = ResearchNative.profiles();
            int length = strArrProfiles.length;
            int i2 = 0;
            while (i < length) {
                String str = strArrProfiles[i];
                if (str != null && str.startsWith("profile=")) {
                    i2++;
                }
                i++;
            }
            i = i2;
        }
        record("research", iInit, i + " compiled Quest profiles", ResearchNative.loadError());
        sInitialised = true;
        boolean zAllReady = allReady();
        LogStore.m2i(TAG, "native init " + (zAllReady ? "complete" : "degraded") + " in " + (SystemClock.elapsedRealtime() - jElapsedRealtime) + " ms");
        return zAllReady;
    }

    private static void record(String str, int i, String str2, String str3) {
        ModuleInfo moduleInfo = MODULES.get(str);
        if (moduleInfo == null) {
            return;
        }
        boolean z = i > 0;
        String str4 = str3 == null ? "" : str3;
        ModuleInfo moduleInfo2 = new ModuleInfo(moduleInfo.f2id, moduleInfo.title, moduleInfo.subtitle, moduleInfo.libFile, z ? ModuleInfo.State.READY : ModuleInfo.State.FAILED, Math.max(i, 0), str2, z ? "" : str4);
        MODULES.put(str, moduleInfo2);
        if (z) {
            LogStore.m2i(str, moduleInfo.libFile + " ready · abi=" + moduleInfo2.abiHex());
        } else {
            LogStore.m1e(str, moduleInfo.libFile + " unavailable" + (str4.isEmpty() ? "" : ": " + str4));
        }
    }

    public static boolean allReady() {
        Iterator<ModuleInfo> it = MODULES.values().iterator();
        while (it.hasNext()) {
            if (it.next().state != ModuleInfo.State.READY) {
                return false;
            }
        }
        return true;
    }

    public static int readyCount() {
        Iterator<ModuleInfo> it = MODULES.values().iterator();
        int i = 0;
        while (it.hasNext()) {
            if (it.next().state == ModuleInfo.State.READY) {
                i++;
            }
        }
        return i;
    }

    public static synchronized List<ModuleInfo> modules() {
        return new ArrayList(MODULES.values());
    }

    public static synchronized ModuleInfo module(String str) {
        return MODULES.get(str);
    }
}
