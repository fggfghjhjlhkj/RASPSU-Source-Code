package com.raspsu.app.research;

import com.raspsu.app.model.Assessment;
import com.raspsu.app.model.DeviceSnapshot;
import com.raspsu.app.model.ProfileInfo;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class CompatibilityEngine {
    private static final String PROFILE_PREFIX = "profile=";

    private CompatibilityEngine() {
    }

    public static Assessment assess(DeviceSnapshot deviceSnapshot) {
        if (deviceSnapshot == null) {
            return Assessment.error("No device snapshot available.");
        }
        if (!ResearchNative.isReady()) {
            String strLoadError = ResearchNative.loadError();
            return Assessment.error("Compatibility engine unavailable" + (strLoadError.isEmpty() ? "." : " (" + strLoadError + ")."));
        }
        String[] strArrAssess = ResearchNative.assess(deviceSnapshot.device, deviceSnapshot.model, deviceSnapshot.kernelRelease, deviceSnapshot.incremental, deviceSnapshot.sdk, deviceSnapshot.fingerprint);
        if (strArrAssess.length == 0) {
            return Assessment.error("Compatibility engine returned no data.");
        }
        return Assessment.fromLines(strArrAssess);
    }

    public static List<ProfileInfo> profiles() {
        int i;
        ArrayList arrayList = new ArrayList();
        if (!ResearchNative.isReady()) {
            return arrayList;
        }
        for (String str : ResearchNative.profiles()) {
            if (str != null && str.startsWith(PROFILE_PREFIX)) {
                String[] strArrSplit = str.substring(PROFILE_PREFIX.length()).split("\\|", 9);
                if (strArrSplit.length >= 9) {
                    try {
                        i = Integer.parseInt(strArrSplit[5]);
                    } catch (NumberFormatException e) {
                        i = -1;
                    }
                    arrayList.add(new ProfileInfo(strArrSplit[0], strArrSplit[1], strArrSplit[2], strArrSplit[3], strArrSplit[4], i, "none".equals(strArrSplit[6]) ? "" : strArrSplit[6], "verified".equals(strArrSplit[7]), strArrSplit[8]));
                }
            }
        }
        return arrayList;
    }
}
