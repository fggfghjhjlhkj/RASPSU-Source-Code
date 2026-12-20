package com.raspsu.app.core;

import com.raspsu.app.BuildInfo;
import com.raspsu.app.model.Assessment;
import com.raspsu.app.model.DeviceSnapshot;
import com.raspsu.app.model.LogEntry;
import com.raspsu.app.model.ModuleInfo;
import com.raspsu.app.model.ProfileInfo;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class ReportBuilder {
    private ReportBuilder() {
    }

    public static String build(SessionState sessionState, List<ModuleInfo> list, List<LogEntry> list2) {
        String str;
        String str2;
        String str3;
        StringBuilder sb = new StringBuilder(8192);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        line(sb, "RASPSU " + BuildInfo.versionLine() + " — research report");
        line(sb, "generated: " + simpleDateFormat.format(new Date()));
        line(sb, "package: com.raspsu.app · native abi: arm64-v8a");
        line(sb, "");
        String str4 = ")";
        if (sessionState != null && sessionState.complete()) {
            DeviceSnapshot deviceSnapshot = sessionState.snapshot;
            Assessment assessment = sessionState.assessment;
            section(sb, "DEVICE");
            key(sb, "headset", deviceSnapshot.friendlyModel() + " (" + deviceSnapshot.device + ")");
            key(sb, "manufacturer", deviceSnapshot.manufacturer + " / " + deviceSnapshot.brand);
            key(sb, "model", deviceSnapshot.model);
            key(sb, "product", deviceSnapshot.product);
            key(sb, "board / hardware", deviceSnapshot.board + " / " + deviceSnapshot.hardware);
            key(sb, "soc", deviceSnapshot.socManufacturer + " " + deviceSnapshot.socModel);
            key(sb, "android", deviceSnapshot.androidRelease + " (API " + deviceSnapshot.sdk + ")");
            key(sb, "build id", deviceSnapshot.buildId);
            key(sb, "incremental", deviceSnapshot.incremental);
            key(sb, "security patch", deviceSnapshot.securityPatch);
            key(sb, "build type / tags", deviceSnapshot.buildType + " / " + deviceSnapshot.buildTags);
            key(sb, "fingerprint", deviceSnapshot.fingerprint);
            key(sb, "kernel release", deviceSnapshot.kernelRelease);
            key(sb, "kernel version", deviceSnapshot.kernelVersion);
            key(sb, "kmi", deviceSnapshot.kmi);
            key(sb, "cpu", deviceSnapshot.primaryAbi + " · " + deviceSnapshot.cpuCount + " cores · " + deviceSnapshot.cpuFeatures);
            key(sb, "memory", formatKb(deviceSnapshot.memTotalKb) + " total · " + formatKb(deviceSnapshot.memAvailableKb) + " available");
            key(sb, "page size", deviceSnapshot.pageSize + " bytes");
            key(sb, "display", deviceSnapshot.displayResolution + " @ " + deviceSnapshot.displayDensity);
            key(sb, "selinux enforce", deviceSnapshot.selinuxEnforce < 0 ? "unknown" : String.valueOf(deviceSnapshot.selinuxEnforce));
            key(sb, "sysctls", "kptr_restrict=" + deviceSnapshot.kptrRestrict + " dmesg_restrict=" + deviceSnapshot.dmesgRestrict + " perf_event_paranoid=" + deviceSnapshot.perfEventParanoid + " unprivileged_bpf_disabled=" + deviceSnapshot.unprivilegedBpfDisabled + " yama_ptrace_scope=" + deviceSnapshot.yamaPtraceScope);
            key(sb, "kallsyms", (deviceSnapshot.kallsymsReadable ? "readable" : "not readable") + " · " + (deviceSnapshot.kallsymsMasked ? "addresses masked" : "addresses visible") + " · " + deviceSnapshot.kallsymsSampleLines + " sample lines");
            key(sb, "config.gz", deviceSnapshot.configGz);
            key(sb, "modules listed", String.valueOf(deviceSnapshot.modulesListed));
            key(sb, "capabilities", deviceSnapshot.caps);
            key(sb, "probe time", deviceSnapshot.collectedAtMs + " (" + deviceSnapshot.collectionMillis + " ms)");
            Iterator<String> it = deviceSnapshot.warnings.iterator();
            while (it.hasNext()) {
                line(sb, "warning: " + it.next());
            }
            line(sb, "");
            section(sb, "COMPATIBILITY");
            key(sb, "verdict", String.valueOf(assessment.verdict) + " — " + assessment.title);
            key(sb, "confidence", assessment.confidence + "%");
            key(sb, "profile", assessment.model + " / " + assessment.codename + " / " + assessment.profileAndroid + " (API " + assessment.profileApi + ") / kernel " + assessment.profileKernel + " / incremental " + assessment.profileIncremental + " / " + assessment.referenceStatus);
            key(sb, "checks", "series=" + yesNo(assessment.seriesMatch) + " prefix=" + yesNo(assessment.prefixMatch) + " api=" + yesNo(assessment.apiMatch) + " build=" + yesNo(assessment.buildTested));
            Iterator<String> it2 = assessment.notes.iterator();
            while (it2.hasNext()) {
                line(sb, "note: " + it2.next());
            }
            line(sb, "");
            section(sb, "PROFILES");
            for (ProfileInfo profileInfo : sessionState.profiles) {
                line(sb, profileInfo.model + " | " + profileInfo.codename + " | " + profileInfo.soc + " | kernel " + profileInfo.kernelPrefix + " | " + profileInfo.android + " (API " + profileInfo.api + ") | incremental " + (profileInfo.incremental.isEmpty() ? "none" : profileInfo.incremental) + " | " + profileInfo.referenceLabel());
            }
            str = " | ";
            line(sb, "");
        } else {
            str = " | ";
            line(sb, "(no device snapshot collected)");
            line(sb, "");
        }
        section(sb, "NATIVE MODULES");
        for (ModuleInfo moduleInfo : list) {
            if (moduleInfo.state == ModuleInfo.State.READY) {
                str3 = "READY abi=" + moduleInfo.abiHex();
                str2 = str4;
            } else if (moduleInfo.state == ModuleInfo.State.FAILED) {
                str2 = str4;
                str3 = "FAILED (" + moduleInfo.error + str2;
            } else {
                str2 = str4;
                str3 = "PENDING";
            }
            line(sb, moduleInfo.f2id + str + moduleInfo.libFile + str + str3 + str + moduleInfo.detail);
            str4 = str2;
        }
        line(sb, "");
        if (sessionState != null && sessionState.snapshot != null) {
            section(sb, "CORE PROBE");
            Iterator<String> it3 = sessionState.snapshot.coreProbeLines.iterator();
            while (it3.hasNext()) {
                line(sb, it3.next());
            }
            line(sb, "");
            section(sb, "KERNEL PROBE");
            Iterator<String> it4 = sessionState.snapshot.kernelProbeLines.iterator();
            while (it4.hasNext()) {
                line(sb, it4.next());
            }
            line(sb, "");
            section(sb, "SELECTED PROPERTIES");
            for (Map.Entry<String, String> entry : sessionState.snapshot.props.entrySet()) {
                line(sb, entry.getKey() + "=" + entry.getValue());
            }
            line(sb, "");
        }
        section(sb, "LOG (" + list2.size() + " entries)");
        Iterator<LogEntry> it5 = list2.iterator();
        while (it5.hasNext()) {
            line(sb, it5.next().wireFormat());
        }
        return sb.toString();
    }

    public static String formatKb(long j) {
        if (j <= 0) {
            return "unknown";
        }
        if (j >= 1048576) {
            return String.format(Locale.US, "%.1f GB", Double.valueOf(j / 1048576.0d));
        }
        if (j >= 1024) {
            return String.format(Locale.US, "%.0f MB", Double.valueOf(j / 1024.0d));
        }
        return j + " KB";
    }

    private static String yesNo(boolean z) {
        return z ? "yes" : "no";
    }

    private static void section(StringBuilder sb, String str) {
        sb.append('[').append(str).append("]\n");
    }

    private static void key(StringBuilder sb, String str, String str2) {
        StringBuilder sbAppend = sb.append(str).append(": ");
        if (str2 == null) {
            str2 = "";
        }
        sbAppend.append(str2).append('\n');
    }

    private static void line(StringBuilder sb, String str) {
        sb.append(str).append('\n');
    }
}
