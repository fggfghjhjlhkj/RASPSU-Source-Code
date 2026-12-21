package com.raspsu.app.p000ui.page;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.raspsu.app.core.NativeHub;
import com.raspsu.app.core.SessionState;
import com.raspsu.app.diag.DiagNative;
import com.raspsu.app.diag.Integrity;
import com.raspsu.app.diag.LogStore;
import com.raspsu.app.model.LogEntry;
import com.raspsu.app.model.ModuleInfo;
import com.raspsu.app.model.ProfileInfo;
import com.raspsu.app.p000ui.C0035Ui;
import com.raspsu.app.p000ui.LogConsoleView;
import com.raspsu.app.p000ui.Palette;
import com.raspsu.app.p000ui.StatusPill;
import com.raspsu.app.research.ResearchNative;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class ModulesPage extends BasePage {
    private static final String AC_NOTES = "AC COMPATIBILITY RESEARCH — NOTES\n\nScope: how root and kernel-research tooling is typically observed by Quest integrity checks. This document is descriptive. RASPSU's own root workflow lives on the Root page and uses the bundled Tiramisu-derived payloads only when you trigger it.\n\n1. SURFACE CATEGORIES\n• Userspace artifacts: package name, signing certificate, installed module files, su binaries on PATH, manager processes.\n• Mount state: /proc/self/mountinfo, mount namespaces, overlay or tmpfs mounts visible to the target process.\n• Kernel state: loaded modules, kallsyms symbol visibility, syscall-table edits, kprobes and tracepoints, kernel text integrity.\n• SELinux: policy version, context transitions, denials in dmesg or logcat.\n• Runtime signals: abnormal syscalls, ptrace, seccomp filters, property or uname mismatches.\n\n2. HOW KERNELSU-DERIVED DESIGNS (TIRAMISU REFERENCE) APPROACH THIS\n• Kernel-resident su: elevation handled in-kernel through an allow-list instead of a setuid binary on disk.\n• Allow-list keyed by UID and manager APK signature; unlisted apps are denied.\n• Kernel-side umount and mount hiding: mounts filtered out of mount tables for non-su processes.\n• SELinux handling: dedicated su domain transitions, optional hiding of policy changes and AVC denials.\n• Extension layer (SUSFS-style): uname/version spoofing, path/kstat filtering, AVC-log spoofing, loadable kernel modules.\n• Manager hiding: renamed package identity, dynamic manager registration, per-app profiles.\n• KMI-matched kernel module loaded by a userspace daemon from the boot image or a late-load path.\n\n3. WHAT RASPSU REPORTS AGAINST THOSE CATEGORIES (READ-ONLY PROBES)\n• kptr_restrict, dmesg_restrict, perf_event_paranoid, unprivileged_bpf_disabled, randomize_va_space, yama_ptrace_scope.\n• SELinux enforce state and policy version.\n• Effective capability mask of the app process.\n• kallsyms readability and address masking, module listing, /proc/config.gz.\n• Boot state properties (verifiedbootstate, flash.locked, vbmeta.device_state) when exposed.\n\n4. RELATION TO THE ROOT PAGE\nThe probes above are unchanged and never load anything. The Root page is the only surface that stages payloads and asks the kernel module to load; nothing there runs until you pair, connect, stage and launch explicitly. The notes exist so a researcher can compare a headset's exposed state with the reference design before and after an explicit root attempt.";
    private static final String TIRAMISU_NOTES = "ROOT STACK — INTEGRATED ARCHITECTURE NOTES\n\nRASPSU's Root page drives the Tiramisu root stack and the DirtyFrag fugu chain for Meta Quest. The payload bytes are upstream artifacts repackaged inside RASPSU under RASPSU-branded native module names and staged at runtime to /data/local/tmp/.raspsu with the filenames the helper expects. In the APK the 10 root native libraries, fugu-root.sh, the 173-target fugu pack and its index are stored only as AES-256-GCM blobs in assets/vault, keyed to the installed APK signing certificate; they are decrypted on demand into app-private storage and never sit readable inside the archive. The engine and helper binaries were repointed from their old staging directory to /data/local/tmp/.raspsu. Nothing runs at boot or in the background: pairing, staging, exploit launch and every follow-up action are explicit taps on the Root page.\n\nBUNDLED COMPONENTS (NATIVE MODULE → STAGED NAME → ROLE)\n• libraspsu_root_engine.so → .raspsu/engine: loader that selects the panther (Quest 3S) or eureka (Quest 3) profile from the build incremental and spawns the root stage.\n• libraspsu_root_helper.so → .raspsu/raspsu-root: root stage that loads the kernel module via ksud late-load, brings up the su fallback and installs the manager APK.\n• libraspsu_root_ksu_ko.so → .raspsu/kernelsu-quest.ko: KernelSU kernel module (KMI android12-5.10, vermagic 5.10.252).\n• libraspsu_root_ksud.so → .raspsu/ksud.real: KernelSU userspace daemon and CLI; RASPSU writes a .raspsu/ksud shim that suppresses built-in Zygisk, blocks ksud soft-reboot and makes late-load skip module boot scripts, then forwards other subcommands to ksud.real.\n• libraspsu_root_manager.so → .raspsu/SukiSU_Nova.apk: SukiSU Nova manager (com.sukisu.nova).\n• libraspsu_root_susfs.so → .raspsu/susfs_module.zip: optional SUSFS module installed via ksud.\n• libraspsu_root_tmsvc.so → .raspsu/tmsvc and libraspsu_root_fridainject.so → .raspsu/inject: frida-server and injector used by Enable Bypass; both are stashed in /data/local/tmp/.rh, the server runs under a random daemon alias on a random loopback port and the injector implants rasp.js into com.oculus.appsafety with --eternalize.\n• libraspsu_root_fugu*.so → .raspsu/fugu, dfpoison, e2e.dex and fugu-root.sh: the Singularity v1.0.13 target pack (173 builds across Quest 2 / Pro / 3 / 3S / 3SX) is extracted app-side and only the device-matched target JSON and target dir are staged: DirtyFrag chain for merged single-carrier and non-merged two-carrier kernels.\n• libraspsu_root_adb.so: bundled adb client that drives the headset over Wireless Debugging with a private local server on port 5038; the only requested permission is INTERNET, which Android grants at install with no prompt.\n\nROUTING\n• panther 4183210024500610 and eureka 53145330037100520 use the engine profile loader.\n• All 173 bundled fugu targets (matched by ro.build.version.incremental and kernel series) use the fugu chain: non-merged Quest 3 targets flip SELinux via llcc_perfmon.ko and usbip-vudc.ko with a patched init.insmod.cfg; merged targets build a combined cred carrier (rdbg.ko or llcc_perfmon.ko), poison inject_lib/libeva and load the carrier via insmod_sh. Once adb is uid 0, the bundled helper runs as uid 0 with TIRAMISU_KMI=android12-5.10 to late-load kernelsu-quest.ko, install su and the manager (the 5.10 module does not load on 4.19 targets).\n\nKERNEL MODULE SURFACE (FUNCTION FAMILIES)\n• su compat: execve / execveat / faccessat / newfstatat hooks, setresuid handling, allow-list checks by UID.\n• SELinux: policy duplication, type and attribute rules, permissive hooks, optional hiding of policy changes and denials.\n• Mount handling: kernel umount, mount-hiding hooks over mountinfo/mounts/mountstats, module blacklist.\n• Feature flags: su compat, kernel umount, AVC spoof, SELinux hide, version spoof, sulog, adb-root, input hook.\n• Extensions: SUSFS bridge (path, kstat, uname, mount and AVC-log spoofing), KPM loadable modules, dynamic manager, sulog event queue.\n• Lifecycle: module init/cleanup, kprobe and syscall-table hook installation, tracepoint-based syscall interception.\n\nSECURITY-RELEVANT OBSERVATIONS\n• The module is tightly coupled to the vendor kernel build (5.10.252, aarch64, CFI, modversions); a KMI or config mismatch prevents loading.\n• Manager identity is verified by APK signature and UID allow-listing; the manager can be registered dynamically.\n• Hiding features are modular feature flags inside the module rather than separate userspace tricks.\n\nWHAT RASPSU TAKES FROM THIS\n• KMI-first gating: the Root page checks device codename (panther or eureka), the 5.10 kernel series and the exact build incremental before an exploit launch is allowed; the one-tap Root button probes su first, so an already-rooted boot completes without re-running the exploit.\n• Legible state reporting: every subsystem exposes an explicit signal that can be read without privilege.\n• Manual-only orchestration: no boot receiver, no wireless-ADB auto-toggle, no adb_keys injection, no background service. If a step is not a button on the Root page, RASPSU does not do it.";
    private long builtStamp;
    private LogConsoleView console;
    private TextView consoleStatus;

    public ModulesPage(Context context, PageHost pageHost) {
        super(context, pageHost);
        this.builtStamp = -1L;
    }

    @Override // com.raspsu.app.p000ui.page.BasePage
    public void refresh() {
        SessionState sessionStateState = this.host.state();
        long j = sessionStateState == null ? -2L : sessionStateState.timestampMs;
        if (j == this.builtStamp && this.content.getChildCount() > 0) {
            if (this.console != null) {
                this.console.refresh();
            }
            updateConsoleStatus();
        } else {
            this.builtStamp = j;
            rebuild(sessionStateState);
        }
    }

    private void rebuild(SessionState sessionState) {
        clearContent();
        addHeader("MODULES", "Research Modules", "Native components, compiled firmware profiles and the diagnostic console.");
        addModules(sessionState);
        addProfiles(sessionState);
        addSectionLabel("Reference notes", 20);
        addDoc("AC Compatibility Research", "How root and kernel-research tooling is observed by Quest integrity checks. Descriptive notes.", AC_NOTES);
        addDoc("Tiramisu / fugu Root Stack Notes", "Integrated architecture notes: bundled RASPSU-named payloads, staged only from the Root page.", TIRAMISU_NOTES);
        addDiagnostics();
        TextView textViewText = C0035Ui.text(this.context, "Probe output stays read-only. Root payloads are staged and launched only from the Root page.", 11.0f, Palette.alpha(Palette.TEXT_FAINT, 0.9f), C0035Ui.regular(this.context));
        textViewText.setGravity(17);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 16));
        this.content.addView(textViewText);
    }

    private void addModules(final SessionState sessionState) {
        addSectionLabel("Native modules", 20);
        for (final ModuleInfo moduleInfo : NativeHub.modules()) {
            LinearLayout linearLayoutCard = card(16);
            LinearLayout linearLayoutRow = C0035Ui.row(this.context);
            LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
            linearLayoutColumn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutColumn.addView(C0035Ui.text(this.context, moduleInfo.title, 15.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
            TextView textViewText = C0035Ui.text(this.context, moduleInfo.subtitle, 12.0f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
            textViewText.setLineSpacing(0.0f, 1.24f);
            textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 4));
            linearLayoutColumn.addView(textViewText);
            linearLayoutRow.addView(linearLayoutColumn);
            StatusPill statusPill = new StatusPill(this.context);
            if (moduleInfo.state == ModuleInfo.State.READY) {
                statusPill.set("READY", Palette.f8OK);
            } else if (moduleInfo.state == ModuleInfo.State.FAILED) {
                statusPill.set("FAILED", Palette.DANGER);
            } else {
                statusPill.set("PENDING", Palette.WARN);
            }
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.leftMargin = C0035Ui.dpi(this.context, 10.0f);
            statusPill.setLayoutParams(layoutParams);
            linearLayoutRow.addView(statusPill);
            linearLayoutCard.addView(linearLayoutRow);
            LinearLayout linearLayoutRow2 = C0035Ui.row(this.context);
            linearLayoutRow2.setLayoutParams(C0035Ui.m10ms(this.context, 10));
            TextView textViewText2 = C0035Ui.text(this.context, moduleInfo.f2id + " · " + moduleInfo.libFile, 10.5f, Palette.TEXT_FAINT, Typeface.MONOSPACE);
            textViewText2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutRow2.addView(textViewText2);
            linearLayoutRow2.addView(C0035Ui.text(this.context, "ABI " + moduleInfo.abiHex(), 10.5f, Palette.TEXT_FAINT, Typeface.MONOSPACE));
            linearLayoutCard.addView(linearLayoutRow2);
            TextView textViewText3 = C0035Ui.text(this.context, moduleInfo.detail, 12.5f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
            textViewText3.setLayoutParams(C0035Ui.m10ms(this.context, 8));
            linearLayoutCard.addView(textViewText3);
            if (!moduleInfo.error.isEmpty()) {
                TextView textViewText4 = C0035Ui.text(this.context, "Load error: " + moduleInfo.error, 12.0f, Palette.DANGER, C0035Ui.medium(this.context));
                textViewText4.setLineSpacing(0.0f, 1.22f);
                textViewText4.setLayoutParams(C0035Ui.m10ms(this.context, 6));
                linearLayoutCard.addView(textViewText4);
            }
            final TextView textView = new TextView(this.context);
            textView.setTypeface(Typeface.MONOSPACE);
            textView.setTextSize(2, 10.5f);
            textView.setLineSpacing(0.0f, 1.2f);
            textView.setTextColor(Palette.TEXT_DIM);
            textView.setIncludeFontPadding(false);
            textView.setBackground(C0035Ui.roundRect(Palette.alpha(Palette.CONSOLE_BG, 0.92f), C0035Ui.m6dp(this.context, 10.0f), Palette.alpha(Palette.STROKE_SOFT, 0.9f), C0035Ui.m6dp(this.context, 1.0f)));
            int iDpi = C0035Ui.dpi(this.context, 10.0f);
            textView.setPadding(iDpi, iDpi, iDpi, iDpi);
            textView.setVisibility(8);
            textView.setLayoutParams(C0035Ui.m10ms(this.context, 10));
            final TextView textViewCompactPillButton = C0035Ui.compactPillButton(this.context, "Show probe output", Palette.ACCENT, false);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams2.topMargin = C0035Ui.dpi(this.context, 12.0f);
            textViewCompactPillButton.setLayoutParams(layoutParams2);
            textViewCompactPillButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.ModulesPage.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    boolean z = textView.getVisibility() != 0;
                    if (z && textView.length() == 0) {
                        textView.setText(ModulesPage.this.moduleOutput(moduleInfo, sessionState));
                    }
                    textView.setVisibility(z ? 0 : 8);
                    textViewCompactPillButton.setText(z ? "Hide probe output" : "Show probe output");
                }
            });
            linearLayoutCard.addView(textView);
            linearLayoutCard.addView(textViewCompactPillButton);
            addCard(linearLayoutCard, 10, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String moduleOutput(ModuleInfo moduleInfo, SessionState sessionState) {
        StringBuilder sb = new StringBuilder();
        if ("core".equals(moduleInfo.f2id)) {
            if (sessionState != null && sessionState.snapshot != null) {
                appendLines(sb, sessionState.snapshot.coreProbeLines);
            }
        } else if ("kernel".equals(moduleInfo.f2id)) {
            if (sessionState != null && sessionState.snapshot != null) {
                appendLines(sb, sessionState.snapshot.kernelProbeLines);
            }
        } else if ("research".equals(moduleInfo.f2id)) {
            String strVersion = ResearchNative.version();
            if (!strVersion.isEmpty()) {
                sb.append("version=").append(strVersion).append('\n');
            }
            appendLines(sb, ResearchNative.profiles());
        } else if ("diag".equals(moduleInfo.f2id)) {
            appendLines(sb, DiagNative.selfTest());
        }
        if (sb.length() == 0) {
            return "(no output available — module not ready)";
        }
        return sb.toString().trim();
    }

    private static void appendLines(StringBuilder sb, String[] strArr) {
        if (strArr == null) {
            return;
        }
        for (String str : strArr) {
            if (str != null) {
                sb.append(str).append('\n');
            }
        }
    }

    private static void appendLines(StringBuilder sb, List<String> list) {
        if (list == null) {
            return;
        }
        for (String str : list) {
            if (str != null) {
                sb.append(str).append('\n');
            }
        }
    }

    private void addProfiles(SessionState sessionState) {
        addSectionLabel("Compiled profiles", 20);
        LinearLayout linearLayoutCard = card(16);
        List<ProfileInfo> list = sessionState == null ? null : sessionState.profiles;
        int i = 0;
        if (list == null || list.isEmpty()) {
            linearLayoutCard.addView(paragraph("Profile table unavailable — the compatibility module did not report any profiles.", 12.5f, Palette.TEXT_DIM, i));
            addCard(linearLayoutCard, 10, 0);
            return;
        }
        String str = sessionState.snapshot == null ? "" : sessionState.snapshot.device;
        int i2 = 0;
        while (i2 < list.size()) {
            ProfileInfo profileInfo = list.get(i2);
            if (i2 > 0) {
                linearLayoutCard.addView(hairline());
            }
            boolean zEqualsIgnoreCase = profileInfo.codename.equalsIgnoreCase(str);
            LinearLayout linearLayoutRow = C0035Ui.row(this.context);
            linearLayoutRow.setPadding(i, C0035Ui.dpi(this.context, 8.0f), i, C0035Ui.dpi(this.context, 2.0f));
            LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
            linearLayoutColumn.setLayoutParams(new LinearLayout.LayoutParams(i, -2, 1.0f));
            linearLayoutColumn.addView(C0035Ui.text(this.context, profileInfo.model, 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
            TextView textViewText = C0035Ui.text(this.context, profileInfo.codename + " · " + profileInfo.soc, 11.5f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
            textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 3));
            linearLayoutColumn.addView(textViewText);
            linearLayoutRow.addView(linearLayoutColumn);
            StatusPill statusPill = new StatusPill(this.context);
            if (zEqualsIgnoreCase) {
                statusPill.set("THIS DEVICE", Palette.f8OK);
            } else if (profileInfo.verified) {
                statusPill.set("VERIFIED", Palette.INFO);
            } else {
                statusPill.set("DOCUMENTED", Palette.NEUTRAL);
            }
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.leftMargin = C0035Ui.dpi(this.context, 8.0f);
            statusPill.setLayoutParams(layoutParams);
            linearLayoutRow.addView(statusPill);
            linearLayoutCard.addView(linearLayoutRow);
            TextView textViewText2 = C0035Ui.text(this.context, "kernel " + profileInfo.kernelPrefix + " · " + profileInfo.android + " (API " + profileInfo.api + ")", 11.5f, Palette.TEXT_DIM, Typeface.MONOSPACE);
            textViewText2.setLayoutParams(C0035Ui.m10ms(this.context, 6));
            linearLayoutCard.addView(textViewText2);
            TextView textViewText3 = C0035Ui.text(this.context, "incremental " + (profileInfo.incremental.isEmpty() ? "—" : profileInfo.incremental), 11.5f, Palette.TEXT_DIM, Typeface.MONOSPACE);
            textViewText3.setLayoutParams(C0035Ui.m10ms(this.context, 3));
            linearLayoutCard.addView(textViewText3);
            linearLayoutCard.addView(paragraph(profileInfo.note, 12.0f, Palette.TEXT_FAINT, 6));
            if (i2 == list.size() - 1) {
                linearLayoutCard.setPadding(linearLayoutCard.getPaddingLeft(), linearLayoutCard.getPaddingTop(), linearLayoutCard.getPaddingRight(), linearLayoutCard.getPaddingBottom());
            }
            i2++;
            i = 0;
        }
        addCard(linearLayoutCard, 10, 0);
    }

    private void addDoc(String str, String str2, String str3) {
        LinearLayout linearLayoutCard = card(16);
        linearLayoutCard.addView(C0035Ui.text(this.context, str, 15.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutCard.addView(paragraph(str2, 12.5f, Palette.TEXT_DIM, 6));
        final TextView textViewText = C0035Ui.text(this.context, str3, 12.0f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
        textViewText.setLineSpacing(0.0f, 1.34f);
        textViewText.setBackground(C0035Ui.roundRect(Palette.alpha(Palette.CONSOLE_BG, 0.9f), C0035Ui.m6dp(this.context, 12.0f), Palette.alpha(Palette.STROKE_SOFT, 0.9f), C0035Ui.m6dp(this.context, 1.0f)));
        int iDpi = C0035Ui.dpi(this.context, 12.0f);
        textViewText.setPadding(iDpi, iDpi, iDpi, iDpi);
        textViewText.setVisibility(8);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 10));
        linearLayoutCard.addView(textViewText);
        final TextView textViewCompactPillButton = C0035Ui.compactPillButton(this.context, "Read notes", Palette.ACCENT, false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = C0035Ui.dpi(this.context, 12.0f);
        textViewCompactPillButton.setLayoutParams(layoutParams);
        textViewCompactPillButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.ModulesPage.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                boolean z = textViewText.getVisibility() != 0;
                textViewText.setVisibility(z ? 0 : 8);
                textViewCompactPillButton.setText(z ? "Hide notes" : "Read notes");
            }
        });
        linearLayoutCard.addView(textViewCompactPillButton);
        addCard(linearLayoutCard, 10, 0);
    }

    private TextView weightedButton(String str, int i, boolean z, float f, int i2) {
        TextView textViewCompactPillButton = C0035Ui.compactPillButton(this.context, str, i, z);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, f);
        if (i2 > 0) {
            layoutParams.leftMargin = C0035Ui.dpi(this.context, i2);
        }
        textViewCompactPillButton.setLayoutParams(layoutParams);
        return textViewCompactPillButton;
    }

    private void addDiagnostics() {
        addSectionLabel("Diagnostics", 20);
        LinearLayout linearLayoutCard = card(18);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewText = C0035Ui.text(this.context, "Diagnostic console", 15.0f, Palette.TEXT, C0035Ui.semibold(this.context));
        textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewText);
        StatusPill statusPill = new StatusPill(this.context);
        boolean zIsReady = DiagNative.isReady();
        statusPill.set(zIsReady ? "NATIVE RING" : "RING OFF", zIsReady ? Palette.f8OK : Palette.WARN);
        linearLayoutRow.addView(statusPill);
        linearLayoutCard.addView(linearLayoutRow);
        this.consoleStatus = C0035Ui.text(this.context, "", 12.0f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
        this.consoleStatus.setLayoutParams(C0035Ui.m10ms(this.context, 8));
        linearLayoutCard.addView(this.consoleStatus);
        LinearLayout linearLayoutButtonRow = buttonRow();
        TextView textViewWeightedButton = weightedButton("Self-test", Palette.ACCENT, false, 1.0f, 0);
        TextView textViewWeightedButton2 = weightedButton(this.host.probesRunning() ? "Probing…" : "Re-run probes", Palette.ACCENT, true, 1.0f, 8);
        TextView textViewWeightedButton3 = weightedButton("Verify ring", Palette.ACCENT, false, 1.0f, 8);
        linearLayoutButtonRow.addView(textViewWeightedButton);
        linearLayoutButtonRow.addView(textViewWeightedButton2);
        linearLayoutButtonRow.addView(textViewWeightedButton3);
        linearLayoutCard.addView(linearLayoutButtonRow);
        LinearLayout linearLayoutButtonRow2 = buttonRow();
        linearLayoutButtonRow2.setPadding(0, 0, 0, 0);
        linearLayoutButtonRow2.setLayoutParams(C0035Ui.m10ms(this.context, 8));
        TextView textViewWeightedButton4 = weightedButton("Copy log", Palette.ACCENT, false, 1.0f, 0);
        TextView textViewWeightedButton5 = weightedButton("Clear log", Palette.WARN, false, 1.0f, 8);
        linearLayoutButtonRow2.addView(textViewWeightedButton4);
        linearLayoutButtonRow2.addView(textViewWeightedButton5);
        linearLayoutCard.addView(linearLayoutButtonRow2);
        this.console = new LogConsoleView(this.context);
        LinearLayout.LayoutParams layoutParamsM10ms = C0035Ui.m10ms(this.context, 12);
        layoutParamsM10ms.height = C0035Ui.dpi(this.context, 250.0f);
        this.console.setLayoutParams(layoutParamsM10ms);
        linearLayoutCard.addView(this.console);
        textViewWeightedButton2.setEnabled(!this.host.probesRunning());
        textViewWeightedButton2.setAlpha(this.host.probesRunning() ? 0.55f : 1.0f);
        textViewWeightedButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.ModulesPage.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!DiagNative.isReady()) {
                    LogStore.m3w("diag", "self-test skipped: native diagnostics module is not ready");
                    ModulesPage.this.setStatus("Native diagnostics module is not ready · see console", Palette.WARN);
                    return;
                }
                String[] strArrSelfTest = DiagNative.selfTest();
                boolean z = strArrSelfTest.length > 0 && strArrSelfTest[0].startsWith("selftest=pass");
                for (String str : strArrSelfTest) {
                    LogStore.add(z ? 2 : 4, "selftest", str);
                }
                if (!z) {
                    ModulesPage.this.setStatus("Self-test FAILED · see console · " + LogStore.size() + " entries", Palette.DANGER);
                    return;
                }
                ModulesPage.this.setStatus("Self-test passed · " + strArrSelfTest.length + " checks · " + LogStore.size() + " entries", Palette.f8OK);
            }
        });
        textViewWeightedButton2.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.ModulesPage.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (ModulesPage.this.host.probesRunning()) {
                    ModulesPage.this.setStatus("Probe pass is already running…", Palette.WARN);
                } else {
                    ModulesPage.this.host.rerunProbes();
                    ModulesPage.this.setStatus("Re-running read-only probe pass…", Palette.INFO);
                }
            }
        });
        textViewWeightedButton3.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.ModulesPage.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LogStore.IntegrityResult integrityResultVerifyNativeRing = LogStore.verifyNativeRing();
                if (integrityResultVerifyNativeRing.f0ok) {
                    LogStore.m2i("diag", "ring verified · " + integrityResultVerifyNativeRing.entries + " entries · checksum " + Integrity.hex(integrityResultVerifyNativeRing.reported));
                    ModulesPage.this.setStatus("Native ring verified · " + integrityResultVerifyNativeRing.entries + " entries · " + Integrity.hex(integrityResultVerifyNativeRing.reported) + " · " + LogStore.size() + " entries", Palette.f8OK);
                    return;
                }
                LogStore.m3w("diag", "ring verification failed (" + integrityResultVerifyNativeRing.note + ") · reported " + (integrityResultVerifyNativeRing.reported < 0 ? "n/a" : Integrity.hex(integrityResultVerifyNativeRing.reported)) + " · recomputed " + (integrityResultVerifyNativeRing.recomputed >= 0 ? Integrity.hex(integrityResultVerifyNativeRing.recomputed) : "n/a"));
                ModulesPage.this.setStatus("Ring verification failed · " + integrityResultVerifyNativeRing.note + " · see console", Palette.DANGER);
            }
        });
        textViewWeightedButton4.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.ModulesPage.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                List<LogEntry> listSnapshot = LogStore.snapshot();
                StringBuilder sb = new StringBuilder();
                Iterator<LogEntry> it = listSnapshot.iterator();
                while (it.hasNext()) {
                    sb.append(it.next().wireFormat()).append('\n');
                }
                ModulesPage.this.host.exportReport("RASPSU diagnostic log", sb.toString());
                ModulesPage.this.setStatus("Copied " + listSnapshot.size() + " log entries to clipboard", Palette.INFO);
            }
        });
        textViewWeightedButton5.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.ModulesPage.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LogStore.clear();
                ModulesPage.this.setStatus("Log cleared · " + LogStore.size() + " entry (log cleared)", Palette.INFO);
            }
        });
        addCard(linearLayoutCard, 10, 0);
        updateConsoleStatus();
    }

    private void updateConsoleStatus() {
        if (this.consoleStatus == null) {
            return;
        }
        this.consoleStatus.setText("Showing " + LogConsoleView.levelName(LogStore.minLevel()) + " and above · " + LogStore.size() + " / 128 entries");
        this.consoleStatus.setTextColor(Palette.TEXT_DIM);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setStatus(String str, int i) {
        if (this.consoleStatus == null) {
            return;
        }
        this.consoleStatus.setText(str);
        this.consoleStatus.setTextColor(i);
    }
}
