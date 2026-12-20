package com.raspsu.app.model;

import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class ModuleInfo {
    public final int abi;
    public final String detail;
    public final String error;

    /* JADX INFO: renamed from: id */
    public final String f2id;
    public final String libFile;
    public final State state;
    public final String subtitle;
    public final String title;

    public enum State {
        READY,
        FAILED,
        PENDING
    }

    public ModuleInfo(String str, String str2, String str3, String str4, State state, int i, String str5, String str6) {
        this.f2id = str;
        this.title = str2;
        this.subtitle = str3;
        this.libFile = str4;
        this.state = state;
        this.abi = i;
        this.detail = str5;
        this.error = str6 == null ? "" : str6;
    }

    public String abiHex() {
        return this.abi == 0 ? "—" : String.format(Locale.US, "0x%08x", Integer.valueOf(this.abi));
    }
}
