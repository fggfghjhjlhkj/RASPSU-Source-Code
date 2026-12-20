package com.raspsu.app.root;

/* JADX INFO: loaded from: classes.dex */
public final class RootState {
    public final boolean adbConnected;
    public final String bootNote;
    public final String bypassNote;
    public final boolean bypassOn;
    public final String message;
    public final Phase phase;
    public final String serial;
    public final boolean staged;
    public final String step;
    public final boolean suVerified;
    public final long updatedAtMs;

    public enum Phase {
        IDLE,
        WORKING,
        READY,
        SU_READY,
        FAILED
    }

    RootState(Phase phase, String str, String str2, String str3, String str4, boolean z, boolean z2, boolean z3, String str5, long j) {
        this.phase = phase;
        this.step = str;
        this.message = str2;
        this.serial = str3;
        this.bootNote = str4;
        this.adbConnected = (str3 == null || str3.isEmpty()) ? false : true;
        this.staged = z;
        this.suVerified = z2;
        this.bypassOn = z3;
        this.bypassNote = str5;
        this.updatedAtMs = j;
    }
}
