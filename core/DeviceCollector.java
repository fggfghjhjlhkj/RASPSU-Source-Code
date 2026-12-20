package com.raspsu.app.core;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;
import com.raspsu.app.kernel.KernelNative;
import com.raspsu.app.model.DeviceSnapshot;
import java.util.Arrays;
import java.util.LinkedHashMap;

/* JADX INFO: loaded from: classes.dex */
public final class DeviceCollector {
    private static final String[] PROP_NAMES = {"ro.product.manufacturer", "ro.product.brand", "ro.product.model", "ro.product.device", "ro.product.name", "ro.product.board", "ro.hardware", "ro.boot.hardware", "ro.soc.manufacturer", "ro.soc.model", "ro.build.version.release", "ro.build.version.incremental", "ro.build.id", "ro.build.fingerprint", "ro.build.version.security_patch", "ro.build.type", "ro.build.tags", "ro.boot.verifiedbootstate", "ro.boot.flash.locked", "ro.boot.vbmeta.device_state", "ro.debuggable", "ro.secure", "ro.adb.secure", "ro.build.version.sdk", "ro.product.system.name", "ro.product.vendor.name", "ro.system.build.version.incremental", "ro.vendor.build.version.incremental"};
    private static int parsedMajor = -1;
    private static int parsedMinor = -1;

    private DeviceCollector() {
    }

    public static DeviceSnapshot collect(Context context) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        DeviceSnapshot.Builder builder = new DeviceSnapshot.Builder();
        Context applicationContext = context.getApplicationContext();
        boolean zIsReady = CoreNative.isReady();
        boolean zIsReady2 = KernelNative.isReady();
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (zIsReady) {
            for (String str : PROP_NAMES) {
                String strProp = CoreNative.prop(str);
                if (!strProp.isEmpty()) {
                    linkedHashMap.put(str, strProp);
                }
            }
        } else {
            builder.warnings.add("libraspsu_core.so is not active; identity falls back to android.os.Build.");
        }
        builder.props.putAll(linkedHashMap);
        KeyValues keyValues = KeyValues.parse(zIsReady ? CoreNative.probe() : new String[0]);
        builder.coreProbeLines.addAll(keyValues.lines());
        builder.manufacturer = pick((String) linkedHashMap.get("ro.product.manufacturer"), Build.MANUFACTURER);
        builder.brand = pick((String) linkedHashMap.get("ro.product.brand"), Build.BRAND);
        builder.model = pick((String) linkedHashMap.get("ro.product.model"), Build.MODEL);
        builder.device = pick((String) linkedHashMap.get("ro.product.device"), Build.DEVICE);
        builder.product = pick((String) linkedHashMap.get("ro.product.name"), Build.PRODUCT);
        builder.board = pick((String) linkedHashMap.get("ro.product.board"), Build.BOARD);
        builder.hardware = pick(firstNonEmpty((String) linkedHashMap.get("ro.boot.hardware"), (String) linkedHashMap.get("ro.hardware")), Build.HARDWARE);
        if (Build.VERSION.SDK_INT >= 31) {
            builder.socManufacturer = pick((String) linkedHashMap.get("ro.soc.manufacturer"), Build.SOC_MANUFACTURER);
            builder.socModel = pick((String) linkedHashMap.get("ro.soc.model"), Build.SOC_MODEL);
        } else {
            builder.socManufacturer = pick((String) linkedHashMap.get("ro.soc.manufacturer"), "");
            builder.socModel = pick((String) linkedHashMap.get("ro.soc.model"), "");
        }
        builder.androidRelease = pick((String) linkedHashMap.get("ro.build.version.release"), Build.VERSION.RELEASE);
        builder.buildId = pick((String) linkedHashMap.get("ro.build.id"), Build.ID);
        builder.fingerprint = pick((String) linkedHashMap.get("ro.build.fingerprint"), Build.FINGERPRINT);
        builder.incremental = pick(firstNonEmpty((String) linkedHashMap.get("ro.build.version.incremental"), (String) linkedHashMap.get("ro.system.build.version.incremental")), Build.VERSION.INCREMENTAL);
        builder.securityPatch = pick((String) linkedHashMap.get("ro.build.version.security_patch"), Build.VERSION.SECURITY_PATCH);
        builder.buildType = pick((String) linkedHashMap.get("ro.build.type"), Build.TYPE);
        builder.buildTags = pick((String) linkedHashMap.get("ro.build.tags"), Build.TAGS);
        builder.sdk = Build.VERSION.SDK_INT;
        builder.primaryAbi = Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "";
        builder.supportedAbis.addAll(Arrays.asList(Build.SUPPORTED_ABIS));
        builder.pageSize = keyValues.intValue("page_size", -1);
        builder.cpuCount = keyValues.intValue("cpu_count", Runtime.getRuntime().availableProcessors());
        builder.cpuFeatures = keyValues.get("cpu_features", "unknown");
        builder.memTotalKb = keyValues.longValue("mem_total_kb", -1L);
        builder.memAvailableKb = keyValues.longValue("mem_available_kb", -1L);
        builder.selinuxEnforce = keyValues.intValue("selinux_enforce", -1);
        builder.kernelVersion = keyValues.get("uname_version", "");
        builder.kernelMachine = keyValues.get("uname_machine", "");
        KeyValues keyValues2 = KeyValues.parse(zIsReady2 ? KernelNative.probe() : new String[0]);
        builder.kernelProbeLines.addAll(keyValues2.lines());
        if (!zIsReady2) {
            builder.warnings.add("libraspsu_kernel.so is not active; kernel surface values are limited.");
        }
        String property = keyValues2.get("uname_release");
        if (property.isEmpty() || "unavailable".equals(property)) {
            property = System.getProperty("os.version", "");
        }
        if (property.isEmpty()) {
            property = "unknown";
        }
        builder.kernelRelease = property;
        builder.kernelMajor = keyValues2.intValue("kernel_major", -1);
        builder.kernelMinor = keyValues2.intValue("kernel_minor", -1);
        if (builder.kernelMajor < 0) {
            parseMajorMinor(builder.kernelRelease);
            builder.kernelMajor = parsedMajor;
            builder.kernelMinor = parsedMinor;
        }
        builder.kmi = keyValues2.get("kmi", "");
        if (builder.kmi.isEmpty() || "unknown".equals(builder.kmi)) {
            builder.kmi = kmiFor(builder.kernelMajor, builder.kernelMinor);
        }
        builder.kptrRestrict = keyValues2.get("kptr_restrict", "?");
        builder.dmesgRestrict = keyValues2.get("dmesg_restrict", "?");
        builder.perfEventParanoid = keyValues2.get("perf_event_paranoid", "?");
        builder.unprivilegedBpfDisabled = keyValues2.get("unprivileged_bpf_disabled", "?");
        builder.randomizeVaSpace = keyValues2.get("randomize_va_space", "?");
        builder.yamaPtraceScope = keyValues2.get("yama_ptrace_scope", "?");
        builder.kallsymsReadable = keyValues2.flag("kallsyms_readable");
        builder.kallsymsMasked = !"visible".equals(keyValues2.get("kallsyms_addresses"));
        builder.kallsymsSampleLines = keyValues2.intValue("kallsyms_sample_lines", 0);
        builder.modulesListed = keyValues2.intValue("modules_listed", -1);
        builder.configGz = keyValues2.get("config_gz", "unknown");
        builder.selinuxPolicyVers = keyValues2.intValue("selinux_policyvers", -1);
        builder.caps = "SYS_MODULE=" + keyValues2.get("cap_sys_module", "unknown") + " SYS_ADMIN=" + keyValues2.get("cap_sys_admin", "unknown") + " SYS_PTRACE=" + keyValues2.get("cap_sys_ptrace", "unknown") + " DAC_OVERRIDE=" + keyValues2.get("cap_dac_override", "unknown");
        collectDisplay(applicationContext, builder);
        builder.collectionMillis = SystemClock.elapsedRealtime() - jElapsedRealtime;
        builder.collectedAtMs = System.currentTimeMillis();
        return builder.build();
    }

    private static void parseMajorMinor(String str) {
        parsedMajor = -1;
        parsedMinor = -1;
        String[] strArrSplit = str.split("[.-]");
        if (strArrSplit.length < 2) {
            return;
        }
        try {
            parsedMajor = Integer.parseInt(strArrSplit[0]);
            parsedMinor = Integer.parseInt(strArrSplit[1]);
        } catch (NumberFormatException e) {
            parsedMajor = -1;
            parsedMinor = -1;
        }
    }

    private static String kmiFor(int i, int i2) {
        if (i == 5 && i2 == 10) {
            return "android12-5.10";
        }
        if (i == 5 && i2 == 15) {
            return "android13-5.15";
        }
        if (i == 6 && i2 == 1) {
            return "android14-6.1";
        }
        if (i == 6 && i2 == 6) {
            return "android15-6.6";
        }
        if (i == 6 && i2 == 12) {
            return "android16-6.12";
        }
        if (i == 6 && i2 == 18) {
            return "android17-6.18";
        }
        if (i == 4 && i2 == 19) {
            return "legacy-4.19";
        }
        return "unknown";
    }

    private static void collectDisplay(Context context, DeviceSnapshot.Builder builder) {
        int iWidth;
        int iHeight;
        int i;
        try {
            WindowManager windowManager = (WindowManager) context.getSystemService("window");
            if (windowManager == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 30) {
                Rect bounds = windowManager.getMaximumWindowMetrics().getBounds();
                iWidth = bounds.width();
                iHeight = bounds.height();
                i = context.getResources().getConfiguration().densityDpi;
            } else {
                Display defaultDisplay = windowManager.getDefaultDisplay();
                DisplayMetrics displayMetrics = new DisplayMetrics();
                defaultDisplay.getRealMetrics(displayMetrics);
                iWidth = displayMetrics.widthPixels;
                int i2 = displayMetrics.heightPixels;
                int i3 = displayMetrics.densityDpi;
                iHeight = i2;
                i = i3;
            }
            builder.displayResolution = iWidth + " × " + iHeight;
            builder.displayDensity = i + " dpi";
        } catch (Throwable th) {
            builder.warnings.add("Display metrics unavailable: " + th.getClass().getSimpleName());
        }
    }

    private static String pick(String str, String str2) {
        String strClean = clean(str);
        if (!strClean.isEmpty()) {
            return strClean;
        }
        return clean(str2);
    }

    private static String firstNonEmpty(String str, String str2) {
        String strClean = clean(str);
        return !strClean.isEmpty() ? strClean : clean(str2);
    }

    private static String clean(String str) {
        return str == null ? "" : str.trim();
    }
}
