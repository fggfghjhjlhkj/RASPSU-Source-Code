package com.raspsu.app.core;

import com.raspsu.app.model.Assessment;
import com.raspsu.app.model.DeviceSnapshot;
import com.raspsu.app.model.ProfileInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class SessionState {
    public final Assessment assessment;
    public final long initMillis;
    public final List<ProfileInfo> profiles;
    public final DeviceSnapshot snapshot;
    public final long timestampMs = System.currentTimeMillis();

    public SessionState(DeviceSnapshot deviceSnapshot, Assessment assessment, List<ProfileInfo> list, long j) {
        this.snapshot = deviceSnapshot;
        this.assessment = assessment;
        this.profiles = Collections.unmodifiableList(new ArrayList(list));
        this.initMillis = j;
    }

    public boolean complete() {
        return (this.snapshot == null || this.assessment == null) ? false : true;
    }
}
