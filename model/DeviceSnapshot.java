package com.raspsu.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class DeviceSnapshot {
    public final String androidRelease;
    public final String board;
    public final String brand;
    public final String buildId;
    public final String buildTags;
    public final String buildType;
    public final String caps;
    public final long collectedAtMs;
    public final long collectionMillis;
    public final String configGz;
    public final List<String> coreProbeLines;
    public final int cpuCount;
    public final String cpuFeatures;
    public final String device;
    public final String displayDensity;
    public final String displayResolution;
    public final String dmesgRestrict;
    public final String fingerprint;
    public final String hardware;
    public final String incremental;
    public final boolean kallsymsMasked;
    public final boolean kallsymsReadable;
    public final int kallsymsSampleLines;
    public final String kernelMachine;
    public final int kernelMajor;
    public final int kernelMinor;
    public final List<String> kernelProbeLines;
    public final String kernelRelease;
    public final String kernelVersion;
    public final String kmi;
    public final String kptrRestrict;
    public final String manufacturer;
    public final long memAvailableKb;
    public final long memTotalKb;
    public final String model;
    public final int modulesListed;
    public final int pageSize;
    public final String perfEventParanoid;
    public final String primaryAbi;
    public final String product;
    public final Map<String, String> props;
    public final String randomizeVaSpace;
    public final int sdk;
    public final String securityPatch;
    public final int selinuxEnforce;
    public final int selinuxPolicyVers;
    public final String socManufacturer;
    public final String socModel;
    public final List<String> supportedAbis;
    public final String unprivilegedBpfDisabled;
    public final List<String> warnings;
    public final String yamaPtraceScope;

    private DeviceSnapshot(Builder builder) {
        this.manufacturer = builder.manufacturer;
        this.brand = builder.brand;
        this.model = builder.model;
        this.device = builder.device;
        this.product = builder.product;
        this.board = builder.board;
        this.hardware = builder.hardware;
        this.socManufacturer = builder.socManufacturer;
        this.socModel = builder.socModel;
        this.androidRelease = builder.androidRelease;
        this.buildId = builder.buildId;
        this.fingerprint = builder.fingerprint;
        this.incremental = builder.incremental;
        this.securityPatch = builder.securityPatch;
        this.buildType = builder.buildType;
        this.buildTags = builder.buildTags;
        this.sdk = builder.sdk;
        this.kernelRelease = builder.kernelRelease;
        this.kernelVersion = builder.kernelVersion;
        this.kernelMachine = builder.kernelMachine;
        this.kernelMajor = builder.kernelMajor;
        this.kernelMinor = builder.kernelMinor;
        this.kmi = builder.kmi;
        this.primaryAbi = builder.primaryAbi;
        this.supportedAbis = Collections.unmodifiableList(new ArrayList(builder.supportedAbis));
        this.cpuFeatures = builder.cpuFeatures;
        this.cpuCount = builder.cpuCount;
        this.pageSize = builder.pageSize;
        this.memTotalKb = builder.memTotalKb;
        this.memAvailableKb = builder.memAvailableKb;
        this.displayResolution = builder.displayResolution;
        this.displayDensity = builder.displayDensity;
        this.selinuxEnforce = builder.selinuxEnforce;
        this.selinuxPolicyVers = builder.selinuxPolicyVers;
        this.kallsymsReadable = builder.kallsymsReadable;
        this.kallsymsMasked = builder.kallsymsMasked;
        this.kallsymsSampleLines = builder.kallsymsSampleLines;
        this.modulesListed = builder.modulesListed;
        this.configGz = builder.configGz;
        this.caps = builder.caps;
        this.kptrRestrict = builder.kptrRestrict;
        this.dmesgRestrict = builder.dmesgRestrict;
        this.perfEventParanoid = builder.perfEventParanoid;
        this.unprivilegedBpfDisabled = builder.unprivilegedBpfDisabled;
        this.randomizeVaSpace = builder.randomizeVaSpace;
        this.yamaPtraceScope = builder.yamaPtraceScope;
        this.props = Collections.unmodifiableMap(new LinkedHashMap(builder.props));
        this.coreProbeLines = Collections.unmodifiableList(new ArrayList(builder.coreProbeLines));
        this.kernelProbeLines = Collections.unmodifiableList(new ArrayList(builder.kernelProbeLines));
        this.warnings = Collections.unmodifiableList(new ArrayList(builder.warnings));
        this.collectedAtMs = builder.collectedAtMs;
        this.collectionMillis = builder.collectionMillis;
    }

    public String friendlyModel() {
        if ("panther".equalsIgnoreCase(this.device)) {
            return "Meta Quest 3S";
        }
        if ("eureka".equalsIgnoreCase(this.device)) {
            return "Meta Quest 3";
        }
        if ("hollywood".equalsIgnoreCase(this.device)) {
            return "Meta Quest 2";
        }
        if ("seacliff".equalsIgnoreCase(this.device)) {
            return "Meta Quest Pro";
        }
        String str = this.model == null ? "" : this.model;
        if (str.isEmpty() || "unknown".equalsIgnoreCase(str)) {
            return "Unknown device";
        }
        return str;
    }

    public String androidLine() {
        return this.androidRelease + " · API " + this.sdk;
    }

    public String kernelShort() {
        return (this.kernelRelease == null || this.kernelRelease.isEmpty()) ? "unknown" : this.kernelRelease;
    }

    public static final class Builder {
        public String manufacturer = "";
        public String brand = "";
        public String model = "";
        public String device = "";
        public String product = "";
        public String board = "";
        public String hardware = "";
        public String socManufacturer = "";
        public String socModel = "";
        public String androidRelease = "";
        public String buildId = "";
        public String fingerprint = "";
        public String incremental = "";
        public String securityPatch = "";
        public String buildType = "";
        public String buildTags = "";
        public int sdk = 0;
        public String kernelRelease = "";
        public String kernelVersion = "";
        public String kernelMachine = "";
        public int kernelMajor = -1;
        public int kernelMinor = -1;
        public String kmi = "unknown";
        public String primaryAbi = "";
        public final List<String> supportedAbis = new ArrayList();
        public String cpuFeatures = "";
        public int cpuCount = -1;
        public int pageSize = -1;
        public long memTotalKb = -1;
        public long memAvailableKb = -1;
        public String displayResolution = "unknown";
        public String displayDensity = "unknown";
        public int selinuxEnforce = -1;
        public int selinuxPolicyVers = -1;
        public boolean kallsymsReadable = false;
        public boolean kallsymsMasked = true;
        public int kallsymsSampleLines = 0;
        public int modulesListed = -1;
        public String configGz = "unknown";
        public String caps = "unknown";
        public String kptrRestrict = "?";
        public String dmesgRestrict = "?";
        public String perfEventParanoid = "?";
        public String unprivilegedBpfDisabled = "?";
        public String randomizeVaSpace = "?";
        public String yamaPtraceScope = "?";
        public final Map<String, String> props = new LinkedHashMap();
        public final List<String> coreProbeLines = new ArrayList();
        public final List<String> kernelProbeLines = new ArrayList();
        public final List<String> warnings = new ArrayList();
        public long collectedAtMs = 0;
        public long collectionMillis = 0;

        public DeviceSnapshot build() {
            return new DeviceSnapshot(this);
        }
    }
}
