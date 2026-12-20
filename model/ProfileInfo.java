package com.raspsu.app.model;

/* JADX INFO: loaded from: classes.dex */
public final class ProfileInfo {
    public final String android;
    public final int api;
    public final String codename;
    public final String incremental;
    public final String kernelPrefix;
    public final String model;
    public final String note;
    public final String soc;
    public final boolean verified;

    public ProfileInfo(String str, String str2, String str3, String str4, String str5, int i, String str6, boolean z, String str7) {
        this.codename = str;
        this.model = str2;
        this.soc = str3;
        this.kernelPrefix = str4;
        this.android = str5;
        this.api = i;
        this.incremental = str6;
        this.verified = z;
        this.note = str7;
    }

    public String referenceLabel() {
        return this.verified ? "verified profile" : "documented only";
    }
}
