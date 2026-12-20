package com.raspsu.app.p000ui.page;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.raspsu.app.BuildInfo;
import com.raspsu.app.C0005R;
import com.raspsu.app.core.NativeHub;
import com.raspsu.app.p000ui.C0035Ui;
import com.raspsu.app.p000ui.Palette;
import com.raspsu.app.p000ui.StatusPill;

/* JADX INFO: loaded from: classes.dex */
public final class AboutPage extends BasePage {
    public AboutPage(Context context, PageHost pageHost) {
        super(context, pageHost);
    }

    @Override // com.raspsu.app.p000ui.page.BasePage
    public void refresh() {
        clearContent();
        addHero();
        addScopeCard();
        addTargetsCard();
        addCreditsCard();
        addLicensingCard();
        addFooter();
    }

    private void addHero() {
        LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
        linearLayoutColumn.setGravity(1);
        linearLayoutColumn.setPadding(0, C0035Ui.dpi(this.context, 10.0f), 0, C0035Ui.dpi(this.context, 4.0f));
        ImageView imageView = new ImageView(this.context);
        imageView.setImageResource(C0005R.drawable.raspsu_mark);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int iDpi = C0035Ui.dpi(this.context, 112.0f);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(iDpi, iDpi));
        linearLayoutColumn.addView(imageView);
        TextView textViewText = C0035Ui.text(this.context, BuildInfo.APP_NAME, 32.0f, Palette.TEXT, C0035Ui.bold(this.context));
        textViewText.setLetterSpacing(0.04f);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 12));
        linearLayoutColumn.addView(textViewText);
        TextView textViewCaps = C0035Ui.caps(this.context, "Kernel research suite", Palette.ACCENT);
        textViewCaps.setLayoutParams(C0035Ui.m10ms(this.context, 8));
        linearLayoutColumn.addView(textViewCaps);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        linearLayoutRow.setGravity(17);
        linearLayoutRow.setLayoutParams(C0035Ui.m10ms(this.context, 14));
        StatusPill statusPill = new StatusPill(this.context);
        statusPill.set("VERSION " + BuildInfo.versionLine(), Palette.ACCENT);
        linearLayoutRow.addView(statusPill);
        StatusPill statusPill2 = new StatusPill(this.context);
        statusPill2.set("DIAG + ROOT", Palette.INFO);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = C0035Ui.dpi(this.context, 8.0f);
        statusPill2.setLayoutParams(layoutParams);
        linearLayoutRow.addView(statusPill2);
        linearLayoutColumn.addView(linearLayoutRow);
        TextView textViewText2 = C0035Ui.text(this.context, BuildInfo.TAGLINE, 13.0f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
        textViewText2.setGravity(17);
        textViewText2.setLayoutParams(C0035Ui.m10ms(this.context, 12));
        linearLayoutColumn.addView(textViewText2);
        this.content.addView(linearLayoutColumn);
    }

    private void addScopeCard() {
        addSectionLabel("About", 22);
        LinearLayout linearLayoutCard = card(18);
        linearLayoutCard.addView(paragraph("RASPSU inspects the firmware and kernel surface of a Meta Quest headset. It reports the build, the closest known profile, and what the kernel exposes to an unprivileged app.", 13.0f, Palette.TEXT_DIM, 0));
        linearLayoutCard.addView(hairlineWithTop(12));
        linearLayoutCard.addView(paragraph("Diagnostics are read-only: uname, /proc, sysctls, system properties and app-private storage. The Root page is separate and only runs when you tap it. It stages the bundled payloads in /data/local/tmp/.raspsu and drives the Tiramisu root stack or the fugu two-carrier chain over Wireless Debugging. The app requests INTERNET only, runs nothing at boot, and never stops or restarts a running game.", 13.0f, Palette.TEXT_DIM, 12));
        addCard(linearLayoutCard, 10, 0);
    }

    private void addTargetsCard() {
        addSectionLabel("Compatibility targets", 18);
        LinearLayout linearLayoutCard = card(18);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewText = C0035Ui.text(this.context, "Quest 3S and Quest 3", 15.0f, Palette.TEXT, C0035Ui.semibold(this.context));
        textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewText);
        StatusPill statusPill = new StatusPill(this.context);
        statusPill.set("PRIMARY TARGETS", Palette.f7OK);
        linearLayoutRow.addView(statusPill);
        linearLayoutCard.addView(linearLayoutRow);
        linearLayoutCard.addView(paragraph("The fugu route carries 174 target entries: 173 runnable targets from Singularity v1.0.13 across Quest 2, Quest Pro, Quest 3, Quest 3S and Quest 3SX (merged and non-merged kernels from 4.19 through 5.10.246) plus one PATCHED reference entry for Quest 2 build 52371960023100150, whose kernel fixes DirtyFrag and GhostLock. Quest 2 builds 52371960021400150 and 52371960023100150 are routed to the experimental ROOTBEER 1.3.9 Mochi UDP race instead, gated on the 4.19.325-cip132 kernel and minimum build. The target is matched by ro.build.version.incremental against the encrypted index and kernel series is checked before launch. panther build 4183210024500610 and eureka build 53145330037100520 keep their existing engine profiles. Every build is checked separately.", 12.5f, Palette.TEXT_DIM, 8));
        linearLayoutCard.addView(hairlineWithTop(12));
        linearLayoutCard.addView(paragraph("Fugu targets ship exactly as published in Singularity v1.0.13; none of the fugu routes has been exercised on hardware here yet, so every build is matched by exact incremental and kernel series but not claimed as device-tested. The PATCHED reference entry is never launched. The experimental Mochi route is bundled from ROOTBEER 1.3.9 and has not been verified to yield root on hardware. Any other firmware is reported as unsupported.", 12.5f, Palette.TEXT_DIM, 12));
        addCard(linearLayoutCard, 10, 0);
    }

    private void addCreditsCard() {
        addSectionLabel("Credits", 18);
        LinearLayout linearLayoutCard = card(16);
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.row("Project", "RASPSU, independent");
        c0036kv.mono("Diagnostics", NativeHub.readyCount() + " / " + NativeHub.modules().size() + " loaded · arm64-v8a");
        c0036kv.row("Root stack", "Tiramisu / KernelSU-derived payloads and the fugu chain, run only from the Root page");
        c0036kv.row("Artwork", "Procedural berry mark and sprites");
        c0036kv.row("Upstream", "Tiramisu · KernelSU · SukiSU Nova · SUSFS · Frida · adb · syte anti-root. Attribution in README");
        addCard(linearLayoutCard, 10, 0);
    }

    private void addLicensingCard() {
        addSectionLabel("Licensing & attribution", 18);
        LinearLayout linearLayoutCard = card(18);
        linearLayoutCard.addView(C0035Ui.text(this.context, "Independent application", 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutCard.addView(paragraph("RASPSU's package identity, Java sources, diagnostic C modules, resources, launcher art and UI were written for this project. The Root page bundles Tiramisu-derived root payloads unmodified under RASPSU-branded library names. They are not loaded at startup and run only when you trigger an action on the Root page.", 12.5f, Palette.TEXT_DIM, 6));
        linearLayoutCard.addView(hairlineWithTop(12));
        linearLayoutCard.addView(C0035Ui.text(this.context, "Third-party components", 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutCard.addView(paragraph("KernelSU / kernelsu-quest.ko, ksud, SukiSU Nova, the SUSFS module, the Tiramisu root stage and loader, the fugu chain (fugu, dfpoison, e2e.dex and the Singularity v1.0.13 target pack), the adb client, frida-server (tmsvc), frida-inject and the syte anti-root appsafety agent are upstream projects under their own licenses. See README.md for the attribution table. The Android SDK is used under the Android SDK license.", 12.5f, Palette.TEXT_DIM, 6));
        linearLayoutCard.addView(hairlineWithTop(12));
        linearLayoutCard.addView(C0035Ui.text(this.context, "Upstream acknowledgement", 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutCard.addView(paragraph("The Root page integrates Tiramisu's Meta Quest port of the KernelSU stack (exploit loader and root stage, kernelsu-quest.ko, ksud, the SukiSU Nova APK, the optional SUSFS module and tmsvc), the DirtyFrag fugu chain and target data for all 173 runnable Singularity v1.0.13 builds plus a PATCHED reference entry for Quest 2 build 52371960023100150, the ROOTBEER 1.3.9 Mochi binaries for the experimental Quest 2 route, and the syte anti-root cloak/implant flow with its appsafety agent. The workflow, compatibility gate and UI around those payloads are RASPSU's own.", 12.5f, Palette.TEXT_DIM, 6));
        linearLayoutCard.addView(hairlineWithTop(12));
        linearLayoutCard.addView(C0035Ui.text(this.context, "No affiliation", 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutCard.addView(paragraph("RASPSU is not affiliated with or endorsed by Meta Platforms, Inc. or the maintainers of any other root project. Meta, Quest, Meta Quest 3 and Meta Quest 3S are trademarks of their owners and are used only to name the hardware the app inspects.", 12.5f, Palette.TEXT_DIM, 6));
        addCard(linearLayoutCard, 10, 0);
    }

    private void addFooter() {
        TextView textViewText = C0035Ui.text(this.context, "RASPSU " + BuildInfo.versionLine() + " · com.raspsu.app · arm64-v8a", 11.0f, Palette.alpha(Palette.TEXT_FAINT, 0.9f), C0035Ui.regular(this.context));
        textViewText.setGravity(17);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 18));
        this.content.addView(textViewText);
    }

    private View hairlineWithTop(int i) {
        View viewHairline = hairline();
        ((LinearLayout.LayoutParams) viewHairline.getLayoutParams()).topMargin = C0035Ui.dpi(this.context, i);
        return viewHairline;
    }
}
