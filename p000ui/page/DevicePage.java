package com.raspsu.app.p000ui.page;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.raspsu.app.core.ReportBuilder;
import com.raspsu.app.core.SessionState;
import com.raspsu.app.model.DeviceSnapshot;
import com.raspsu.app.p000ui.C0035Ui;
import com.raspsu.app.p000ui.Palette;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class DevicePage extends BasePage {
    private long builtStamp;

    public DevicePage(Context context, PageHost pageHost) {
        super(context, pageHost);
        this.builtStamp = -1L;
    }

    @Override // com.raspsu.app.p000ui.page.BasePage
    public void refresh() {
        SessionState sessionStateState = this.host.state();
        long j = sessionStateState == null ? -2L : sessionStateState.timestampMs;
        if (j == this.builtStamp && this.content.getChildCount() > 0) {
            return;
        }
        this.builtStamp = j;
        clearContent();
        addHeader("DEVICE", "Device Information", "Read-only snapshot from native probes with framework fallback.");
        if (sessionStateState == null || !sessionStateState.complete()) {
            LinearLayout linearLayoutCard = card(18);
            linearLayoutCard.addView(paragraph("No device snapshot has been collected yet.", 13.0f, Palette.TEXT_DIM, 0));
            addCard(linearLayoutCard, 18, 0);
            return;
        }
        DeviceSnapshot deviceSnapshot = sessionStateState.snapshot;
        addIdentity(deviceSnapshot);
        addFirmware(deviceSnapshot);
        addKernel(deviceSnapshot);
        addCpu(deviceSnapshot);
        addSurface(deviceSnapshot);
        addProperties(deviceSnapshot);
        addWarnings(deviceSnapshot);
        addFooter(deviceSnapshot);
    }

    private void addIdentity(DeviceSnapshot deviceSnapshot) {
        addSectionLabel("Identity", 20);
        LinearLayout linearLayoutCard = card(16);
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.row("Headset", deviceSnapshot.friendlyModel());
        c0036kv.row("Model", deviceSnapshot.model);
        c0036kv.row("Codename", deviceSnapshot.device);
        c0036kv.row("Product", deviceSnapshot.product);
        c0036kv.row("Manufacturer", deviceSnapshot.manufacturer);
        c0036kv.row("Brand", deviceSnapshot.brand);
        c0036kv.row("Board", deviceSnapshot.board);
        c0036kv.row("Hardware", deviceSnapshot.hardware);
        String strTrim = (safe(deviceSnapshot.socManufacturer, "") + " " + safe(deviceSnapshot.socModel, "")).trim();
        if (strTrim.isEmpty()) {
            strTrim = "—";
        }
        c0036kv.row("SoC", strTrim);
        addCard(linearLayoutCard, 10, 0);
    }

    private void addFirmware(DeviceSnapshot deviceSnapshot) {
        addSectionLabel("Firmware", 18);
        LinearLayout linearLayoutCard = card(16);
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.row("Android", deviceSnapshot.androidLine());
        c0036kv.row("Build ID", deviceSnapshot.buildId);
        c0036kv.mono("Incremental", deviceSnapshot.incremental);
        c0036kv.row("Security patch", deviceSnapshot.securityPatch);
        c0036kv.row("Build type", deviceSnapshot.buildType);
        c0036kv.row("Build tags", deviceSnapshot.buildTags);
        c0036kv.mono("Fingerprint", deviceSnapshot.fingerprint);
        addCard(linearLayoutCard, 10, 0);
    }

    private void addKernel(DeviceSnapshot deviceSnapshot) {
        String str;
        String str2;
        addSectionLabel("Kernel", 18);
        LinearLayout linearLayoutCard = card(16);
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.mono("Release", deviceSnapshot.kernelRelease);
        c0036kv.mono("Version", deviceSnapshot.kernelVersion);
        c0036kv.row("Machine", deviceSnapshot.kernelMachine);
        if (deviceSnapshot.kernelMajor < 0) {
            str = "unknown";
        } else {
            str = deviceSnapshot.kernelMajor + "." + deviceSnapshot.kernelMinor;
        }
        c0036kv.mono("Series", str);
        c0036kv.mono("KMI", deviceSnapshot.kmi);
        if (deviceSnapshot.selinuxEnforce == 1) {
            str2 = "Enforcing (1)";
        } else if (deviceSnapshot.selinuxEnforce == 0) {
            str2 = "Permissive (0)";
        } else {
            str2 = "—";
        }
        c0036kv.row("SELinux", str2);
        c0036kv.row("Policy version", deviceSnapshot.selinuxPolicyVers >= 0 ? String.valueOf(deviceSnapshot.selinuxPolicyVers) : "—");
        addCard(linearLayoutCard, 10, 0);
    }

    private void addCpu(DeviceSnapshot deviceSnapshot) {
        addSectionLabel("CPU & memory", 18);
        LinearLayout linearLayoutCard = card(16);
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.row("Primary ABI", deviceSnapshot.primaryAbi);
        c0036kv.mono("Supported ABIs", join(deviceSnapshot.supportedAbis));
        String str = "—";
        c0036kv.row("CPU cores", deviceSnapshot.cpuCount < 0 ? "—" : String.valueOf(deviceSnapshot.cpuCount));
        c0036kv.mono("CPU features", deviceSnapshot.cpuFeatures);
        if (deviceSnapshot.pageSize >= 0) {
            str = deviceSnapshot.pageSize + " bytes";
        }
        c0036kv.row("Page size", str);
        c0036kv.row("Memory total", ReportBuilder.formatKb(deviceSnapshot.memTotalKb));
        c0036kv.row("Memory available", ReportBuilder.formatKb(deviceSnapshot.memAvailableKb));
        c0036kv.row("Display", deviceSnapshot.displayResolution);
        c0036kv.row("Density", deviceSnapshot.displayDensity);
        addCard(linearLayoutCard, 10, 0);
    }

    private void addSurface(DeviceSnapshot deviceSnapshot) {
        addSectionLabel("Kernel surface (read-only)", 18);
        LinearLayout linearLayoutCard = card(16);
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.mono("kptr_restrict", deviceSnapshot.kptrRestrict);
        c0036kv.mono("dmesg_restrict", deviceSnapshot.dmesgRestrict);
        c0036kv.mono("perf_event_paranoid", deviceSnapshot.perfEventParanoid);
        c0036kv.mono("unprivileged_bpf_disabled", deviceSnapshot.unprivilegedBpfDisabled);
        c0036kv.mono("randomize_va_space", deviceSnapshot.randomizeVaSpace);
        c0036kv.mono("yama_ptrace_scope", deviceSnapshot.yamaPtraceScope);
        c0036kv.row("kallsyms", (deviceSnapshot.kallsymsReadable ? "readable" : "not readable") + " · " + (deviceSnapshot.kallsymsMasked ? "addresses masked" : "addresses visible") + " · " + deviceSnapshot.kallsymsSampleLines + " sample lines");
        c0036kv.row("Modules listed", deviceSnapshot.modulesListed < 0 ? "—" : String.valueOf(deviceSnapshot.modulesListed));
        c0036kv.mono("config.gz", deviceSnapshot.configGz);
        c0036kv.mono("Capabilities", deviceSnapshot.caps);
        addCard(linearLayoutCard, 10, 0);
    }

    private void addProperties(DeviceSnapshot deviceSnapshot) {
        if (deviceSnapshot.props.isEmpty()) {
            return;
        }
        addSectionLabel("Selected properties", 18);
        LinearLayout linearLayoutCard = card(16);
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        for (Map.Entry<String, String> entry : deviceSnapshot.props.entrySet()) {
            c0036kv.mono(entry.getKey(), entry.getValue());
        }
        addCard(linearLayoutCard, 10, 0);
    }

    private void addWarnings(DeviceSnapshot deviceSnapshot) {
        if (deviceSnapshot.warnings.isEmpty()) {
            return;
        }
        addSectionLabel("Collection warnings", 18);
        LinearLayout linearLayoutCard = card(16);
        int i = 0;
        while (i < deviceSnapshot.warnings.size()) {
            if (i > 0) {
                linearLayoutCard.addView(hairline());
            }
            linearLayoutCard.addView(paragraph("•  " + deviceSnapshot.warnings.get(i), 12.5f, Palette.WARN, i == 0 ? 0 : 8));
            i++;
        }
        addCard(linearLayoutCard, 10, 0);
    }

    private void addFooter(DeviceSnapshot deviceSnapshot) {
        TextView textViewParagraph = paragraph("Snapshot collected in " + deviceSnapshot.collectionMillis + " ms · " + deviceSnapshot.coreProbeLines.size() + " core probe lines · " + deviceSnapshot.kernelProbeLines.size() + " kernel probe lines", 11.5f, Palette.TEXT_FAINT, 0);
        textViewParagraph.setGravity(17);
        textViewParagraph.setLayoutParams(C0035Ui.m10ms(this.context, 16));
        this.content.addView(textViewParagraph);
    }

    private static String join(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "—";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(list.get(i));
        }
        return sb.toString();
    }
}
