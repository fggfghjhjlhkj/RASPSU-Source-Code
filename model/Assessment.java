package com.raspsu.app.model;

import com.raspsu.app.core.KeyValues;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class Assessment {
    public final boolean apiMatch;
    public final boolean buildTested;
    public final String codename;
    public final int confidence;
    public final String error;
    public final String kernelDetected;
    public final String model;
    public final List<String> notes;
    public final boolean prefixMatch;
    public final String profileAndroid;
    public final int profileApi;
    public final String profileIncremental;
    public final String profileKernel;
    public final List<String> rawLines;
    public final String referenceStatus;
    public final boolean seriesMatch;
    public final String soc;
    public final long timestampMs;
    public final String title;
    public final Verdict verdict;
    public final boolean verifiedProfile;

    public enum Tone {
        OK,
        WARN,
        INFO,
        DANGER,
        NEUTRAL
    }

    public enum Verdict {
        PROFILE_MATCH("Documented profile match", Tone.OK),
        UNTESTED_BUILD("Untested firmware build", Tone.WARN),
        RESEARCH_ONLY("Research profile only", Tone.INFO),
        UNSUPPORTED_KERNEL("Unsupported kernel release", Tone.DANGER),
        UNSUPPORTED("Unsupported firmware", Tone.DANGER),
        NON_QUEST("Non-Quest device", Tone.NEUTRAL),
        ERROR("Assessment unavailable", Tone.WARN);

        public final String defaultTitle;
        public final Tone tone;

        Verdict(String str, Tone tone) {
            this.defaultTitle = str;
            this.tone = tone;
        }
    }

    private Assessment(Verdict verdict, String str, String str2, String str3, String str4, String str5, String str6, String str7, int i, String str8, boolean z, boolean z2, boolean z3, boolean z4, boolean z5, String str9, int i2, List<String> list, List<String> list2, String str10, long j) {
        this.verdict = verdict;
        this.title = str;
        this.codename = str2;
        this.model = str3;
        this.soc = str4;
        this.profileKernel = str5;
        this.profileAndroid = str6;
        this.profileIncremental = str7;
        this.profileApi = i;
        this.kernelDetected = str8;
        this.seriesMatch = z;
        this.prefixMatch = z2;
        this.apiMatch = z3;
        this.buildTested = z4;
        this.verifiedProfile = z5;
        this.referenceStatus = str9;
        this.confidence = i2;
        this.notes = list;
        this.rawLines = list2;
        this.error = str10;
        this.timestampMs = j;
    }

    public static Assessment error(String str) {
        ArrayList arrayList = new ArrayList();
        arrayList.add((str == null || str.isEmpty()) ? "Compatibility engine did not respond." : str);
        arrayList.add("Read-only device information is still available on the Device page.");
        return new Assessment(Verdict.ERROR, Verdict.ERROR.defaultTitle, "unknown", "unknown", "unknown", "none", "none", "none", -1, "unknown", false, false, false, false, false, "none", 0, arrayList, new ArrayList(), (String) arrayList.get(0), System.currentTimeMillis());
    }

    public static Assessment fromLines(String[] strArr) {
        Verdict verdictValueOf;
        int i;
        if (strArr == null || strArr.length == 0) {
            return error("Compatibility engine returned no data.");
        }
        KeyValues keyValues = KeyValues.parse(strArr);
        try {
            verdictValueOf = Verdict.valueOf(keyValues.get("verdict", "ERROR"));
        } catch (IllegalArgumentException e) {
            verdictValueOf = Verdict.ERROR;
        }
        String str = keyValues.get("verdict_title");
        String str2 = (str == null || str.isEmpty()) ? verdictValueOf.defaultTitle : str;
        int iIntValue = keyValues.intValue("confidence", 0);
        int i2 = iIntValue >= 0 ? iIntValue : 0;
        if (i2 <= 100) {
            i = i2;
        } else {
            i = 100;
        }
        return new Assessment(verdictValueOf, str2, keyValues.get("device_codename", "unknown"), keyValues.get("device_model", "unknown"), keyValues.get("profile_soc", "unknown"), keyValues.get("profile_kernel", "none"), keyValues.get("profile_android", "none"), keyValues.get("profile_incremental", "none"), keyValues.intValue("profile_api", -1), keyValues.get("kernel_detected", "unknown"), keyValues.flag("kernel_series_match"), keyValues.flag("kernel_prefix_match"), keyValues.flag("api_match"), keyValues.flag("build_tested"), "verified".equals(keyValues.get("reference_status")), keyValues.get("reference_status", "none"), i, keyValues.allValues("note"), keyValues.lines(), "", System.currentTimeMillis());
    }
}
