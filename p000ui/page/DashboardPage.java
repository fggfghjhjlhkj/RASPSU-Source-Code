package com.raspsu.app.p000ui.page;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.raspsu.app.BuildInfo;
import com.raspsu.app.C0005R;
import com.raspsu.app.core.NativeHub;
import com.raspsu.app.core.ReportBuilder;
import com.raspsu.app.core.SessionState;
import com.raspsu.app.diag.LogStore;
import com.raspsu.app.model.Assessment;
import com.raspsu.app.model.DeviceSnapshot;
import com.raspsu.app.model.ModuleInfo;
import com.raspsu.app.p000ui.C0035Ui;
import com.raspsu.app.p000ui.GaugeView;
import com.raspsu.app.p000ui.Palette;
import com.raspsu.app.p000ui.StatusPill;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class DashboardPage extends BasePage {
    private long builtStamp;

    public DashboardPage(Context context, PageHost pageHost) {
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
        rebuild(sessionStateState);
    }

    private void rebuild(SessionState sessionState) {
        clearContent();
        addHero();
        if (sessionState == null || !sessionState.complete()) {
            addEmptyNotice();
            return;
        }
        DeviceSnapshot deviceSnapshot = sessionState.snapshot;
        addCompatibilityCard(sessionState.assessment, deviceSnapshot);
        addDeviceCard(deviceSnapshot);
        addModulesCard();
        addActions(sessionState);
        addFooter();
    }

    private void addHero() {
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        linearLayoutRow.setPadding(0, C0035Ui.dpi(this.context, 4.0f), 0, C0035Ui.dpi(this.context, 2.0f));
        ImageView imageView = new ImageView(this.context);
        imageView.setImageResource(C0005R.drawable.raspsu_mark);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int iDpi = C0035Ui.dpi(this.context, 62.0f);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(iDpi, iDpi));
        linearLayoutRow.addView(imageView);
        LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = C0035Ui.dpi(this.context, 14.0f);
        linearLayoutColumn.setLayoutParams(layoutParams);
        TextView textViewText = C0035Ui.text(this.context, BuildInfo.APP_NAME, 28.0f, Palette.TEXT, C0035Ui.bold(this.context));
        textViewText.setLetterSpacing(0.03f);
        linearLayoutColumn.addView(textViewText);
        TextView textViewCaps = C0035Ui.caps(this.context, "Kernel research suite", Palette.ACCENT);
        textViewCaps.setLayoutParams(C0035Ui.m10ms(this.context, 6));
        linearLayoutColumn.addView(textViewCaps);
        TextView textViewText2 = C0035Ui.text(this.context, "Kernel diagnostics and manual root workflow for Quest 3S and Quest 3", 12.0f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
        textViewText2.setLayoutParams(C0035Ui.m10ms(this.context, 5));
        linearLayoutColumn.addView(textViewText2);
        linearLayoutRow.addView(linearLayoutColumn);
        this.content.addView(linearLayoutRow);
    }

    private void addEmptyNotice() {
        LinearLayout linearLayoutCard = card(18);
        linearLayoutCard.addView(C0035Ui.caps(this.context, "Probe pass", Palette.TEXT_FAINT));
        TextView textViewText = C0035Ui.text(this.context, "No device snapshot available yet.", 15.0f, Palette.TEXT, C0035Ui.semibold(this.context));
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 8));
        linearLayoutCard.addView(textViewText);
        linearLayoutCard.addView(paragraph("The read-only probe pass has not completed. Use Re-run probes to collect a snapshot.", 12.5f, Palette.TEXT_DIM, 6));
        addCard(linearLayoutCard, 18, 0);
    }

    private void addCompatibilityCard(Assessment assessment, DeviceSnapshot deviceSnapshot) {
        addSectionLabel("Compatibility", 20);
        LinearLayout linearLayoutCard = card(18);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewCaps = C0035Ui.caps(this.context, "Firmware assessment", Palette.TEXT_FAINT);
        textViewCaps.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewCaps);
        StatusPill statusPill = new StatusPill(this.context);
        statusPill.set(badge(assessment.verdict), Palette.tone(assessment.verdict.tone));
        linearLayoutRow.addView(statusPill);
        linearLayoutCard.addView(linearLayoutRow);
        TextView textViewText = C0035Ui.text(this.context, assessment.title, 20.0f, Palette.TEXT, C0035Ui.bold(this.context));
        textViewText.setLineSpacing(0.0f, 1.15f);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 12));
        linearLayoutCard.addView(textViewText);
        TextView textViewText2 = C0035Ui.text(this.context, deviceSnapshot.friendlyModel() + " · " + safe(assessment.codename, "unknown") + " · kernel " + safe(assessment.kernelDetected, "unknown"), 12.5f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
        textViewText2.setLayoutParams(C0035Ui.m10ms(this.context, 6));
        linearLayoutCard.addView(textViewText2);
        LinearLayout linearLayoutRow2 = C0035Ui.row(this.context);
        linearLayoutRow2.setLayoutParams(C0035Ui.m10ms(this.context, 14));
        TextView textViewCaps2 = C0035Ui.caps(this.context, "Confidence", Palette.TEXT_FAINT);
        textViewCaps2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow2.addView(textViewCaps2);
        linearLayoutRow2.addView(C0035Ui.text(this.context, assessment.confidence + "%", 13.0f, Palette.tone(assessment.verdict.tone), C0035Ui.bold(this.context)));
        linearLayoutCard.addView(linearLayoutRow2);
        GaugeView gaugeView = new GaugeView(this.context);
        gaugeView.setFraction(assessment.confidence / 100.0f);
        LinearLayout.LayoutParams layoutParamsM10ms = C0035Ui.m10ms(this.context, 8);
        layoutParamsM10ms.height = C0035Ui.dpi(this.context, 10.0f);
        gaugeView.setLayoutParams(layoutParamsM10ms);
        linearLayoutCard.addView(gaugeView);
        int iMin = Math.min(2, assessment.notes.size());
        int i = 0;
        while (i < iMin) {
            TextView textViewText3 = C0035Ui.text(this.context, "•  " + assessment.notes.get(i), 12.5f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
            textViewText3.setLineSpacing(0.0f, 1.28f);
            textViewText3.setLayoutParams(C0035Ui.m10ms(this.context, i == 0 ? 12 : 6));
            linearLayoutCard.addView(textViewText3);
            i++;
        }
        if (assessment.notes.size() > iMin) {
            TextView textViewText4 = C0035Ui.text(this.context, "+" + (assessment.notes.size() - iMin) + " more note(s) in Research Modules", 11.5f, Palette.TEXT_FAINT, C0035Ui.medium(this.context));
            textViewText4.setLayoutParams(C0035Ui.m10ms(this.context, 6));
            linearLayoutCard.addView(textViewText4);
        }
        LinearLayout linearLayoutButtonRow = buttonRow();
        TextView textViewActionButton = actionButton("Open compatibility detail", Palette.ACCENT, true, 1.0f);
        textViewActionButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.DashboardPage.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DashboardPage.this.host.navigate(2);
            }
        });
        linearLayoutButtonRow.addView(textViewActionButton);
        linearLayoutCard.addView(linearLayoutButtonRow);
        addCard(linearLayoutCard, 10, 0);
    }

    private void addDeviceCard(DeviceSnapshot deviceSnapshot) {
        addSectionLabel("Headset", 18);
        LinearLayout linearLayoutCard = card(18);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewText = C0035Ui.text(this.context, deviceSnapshot.friendlyModel(), 20.0f, Palette.TEXT, C0035Ui.bold(this.context));
        textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewText);
        StatusPill statusPill = new StatusPill(this.context);
        boolean z = "panther".equalsIgnoreCase(deviceSnapshot.device) || "eureka".equalsIgnoreCase(deviceSnapshot.device);
        statusPill.set(z ? "TARGET" : "UNKNOWN", z ? Palette.f7OK : Palette.NEUTRAL);
        linearLayoutRow.addView(statusPill);
        linearLayoutCard.addView(linearLayoutRow);
        TextView textViewText2 = C0035Ui.text(this.context, "model " + safe(deviceSnapshot.model) + " · device " + safe(deviceSnapshot.device) + " · " + safe(deviceSnapshot.socManufacturer, "") + " " + safe(deviceSnapshot.socModel, ""), 12.0f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
        textViewText2.setLayoutParams(C0035Ui.m10ms(this.context, 6));
        linearLayoutCard.addView(textViewText2);
        linearLayoutCard.addView(hairlineWithSpace(12));
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.row("Android", deviceSnapshot.androidLine());
        c0036kv.mono("Kernel", deviceSnapshot.kernelShort());
        c0036kv.mono("KMI", safe(deviceSnapshot.kmi));
        c0036kv.mono("Incremental", safe(deviceSnapshot.incremental));
        c0036kv.mono("Build ID", safe(deviceSnapshot.buildId));
        LinearLayout linearLayoutButtonRow = buttonRow();
        linearLayoutButtonRow.setPadding(0, C0035Ui.dpi(this.context, 4.0f), 0, 0);
        TextView textViewActionButton = actionButton("Device information", Palette.ACCENT, false, 1.0f);
        textViewActionButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.DashboardPage.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DashboardPage.this.host.navigate(1);
            }
        });
        linearLayoutButtonRow.addView(textViewActionButton);
        linearLayoutCard.addView(linearLayoutButtonRow);
        addCard(linearLayoutCard, 10, 0);
    }

    private View hairlineWithSpace(int i) {
        View viewHairline = hairline();
        ((LinearLayout.LayoutParams) viewHairline.getLayoutParams()).topMargin = C0035Ui.dpi(this.context, i);
        return viewHairline;
    }

    private void addModulesCard() {
        int i;
        int i2;
        String str;
        addSectionLabel("Native components", 18);
        LinearLayout linearLayoutCard = card(18);
        List<ModuleInfo> listModules = NativeHub.modules();
        int i3 = NativeHub.readyCount();
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewCaps = C0035Ui.caps(this.context, "Compiled modules", Palette.TEXT_FAINT);
        textViewCaps.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewCaps);
        StatusPill statusPill = new StatusPill(this.context);
        if (i3 == listModules.size()) {
            i = Palette.f7OK;
        } else {
            i = i3 > 0 ? Palette.WARN : Palette.DANGER;
        }
        statusPill.set(i3 + " / " + listModules.size() + " READY", i);
        linearLayoutRow.addView(statusPill);
        linearLayoutCard.addView(linearLayoutRow);
        int i4 = 0;
        while (i4 < listModules.size()) {
            ModuleInfo moduleInfo = listModules.get(i4);
            linearLayoutCard.addView(hairlineWithSpace(i4 == 0 ? 12 : 6));
            LinearLayout linearLayoutRow2 = C0035Ui.row(this.context);
            linearLayoutRow2.setPadding(0, C0035Ui.dpi(this.context, 6.0f), 0, C0035Ui.dpi(this.context, 6.0f));
            LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
            linearLayoutColumn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutColumn.addView(C0035Ui.text(this.context, moduleInfo.title, 13.5f, Palette.TEXT, C0035Ui.semibold(this.context)));
            TextView textViewText = C0035Ui.text(this.context, moduleInfo.libFile, 10.5f, Palette.TEXT_FAINT, Typeface.MONOSPACE);
            textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 4));
            linearLayoutColumn.addView(textViewText);
            linearLayoutRow2.addView(linearLayoutColumn);
            if (moduleInfo.state == ModuleInfo.State.READY) {
                i2 = Palette.f7OK;
                str = "READY";
            } else if (moduleInfo.state == ModuleInfo.State.FAILED) {
                i2 = Palette.DANGER;
                str = "FAILED";
            } else {
                i2 = Palette.WARN;
                str = "PENDING";
            }
            TextView textViewText2 = C0035Ui.text(this.context, str, 11.0f, i2, C0035Ui.bold(this.context));
            textViewText2.setLetterSpacing(0.08f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.leftMargin = C0035Ui.dpi(this.context, 10.0f);
            textViewText2.setLayoutParams(layoutParams);
            linearLayoutRow2.addView(textViewText2);
            linearLayoutCard.addView(linearLayoutRow2);
            i4++;
        }
        LinearLayout linearLayoutButtonRow = buttonRow();
        linearLayoutButtonRow.setPadding(0, C0035Ui.dpi(this.context, 4.0f), 0, 0);
        TextView textViewActionButton = actionButton("Open research modules", Palette.ACCENT, false, 1.0f);
        textViewActionButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.DashboardPage.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DashboardPage.this.host.navigate(2);
            }
        });
        linearLayoutButtonRow.addView(textViewActionButton);
        linearLayoutCard.addView(linearLayoutButtonRow);
        addCard(linearLayoutCard, 10, 0);
    }

    private void addActions(final SessionState sessionState) {
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        linearLayoutRow.setLayoutParams(C0035Ui.m10ms(this.context, 18));
        TextView textViewCompactPillButton = C0035Ui.compactPillButton(this.context, this.host.probesRunning() ? "Probing…" : "Re-run probes", Palette.ACCENT, true);
        textViewCompactPillButton.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        textViewCompactPillButton.setEnabled(!this.host.probesRunning());
        textViewCompactPillButton.setAlpha(this.host.probesRunning() ? 0.55f : 1.0f);
        textViewCompactPillButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.DashboardPage.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!DashboardPage.this.host.probesRunning()) {
                    DashboardPage.this.host.rerunProbes();
                    DashboardPage.this.builtStamp = -1L;
                    DashboardPage.this.refresh();
                }
            }
        });
        linearLayoutRow.addView(textViewCompactPillButton);
        TextView textViewCompactPillButton2 = C0035Ui.compactPillButton(this.context, "Export report", Palette.ACCENT, false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = C0035Ui.dpi(this.context, 10.0f);
        textViewCompactPillButton2.setLayoutParams(layoutParams);
        textViewCompactPillButton2.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.DashboardPage.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DashboardPage.this.host.exportReport("RASPSU research report", ReportBuilder.build(sessionState, NativeHub.modules(), LogStore.snapshot()));
            }
        });
        linearLayoutRow.addView(textViewCompactPillButton2);
        this.content.addView(linearLayoutRow);
    }

    private void addFooter() {
        TextView textViewText = C0035Ui.text(this.context, "Diagnostics stay read-only · root actions are manual · INTERNET only, no runtime prompts", 11.0f, Palette.alpha(Palette.TEXT_FAINT, 0.9f), C0035Ui.regular(this.context));
        textViewText.setGravity(17);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 16));
        this.content.addView(textViewText);
    }

    static String badge(Assessment.Verdict verdict) {
        switch (verdict) {
            case PROFILE_MATCH:
                return "MATCH";
            case UNTESTED_BUILD:
                return "UNTESTED BUILD";
            case RESEARCH_ONLY:
                return "RESEARCH ONLY";
            case UNSUPPORTED_KERNEL:
                return "KERNEL MISMATCH";
            case UNSUPPORTED:
                return "UNSUPPORTED";
            case NON_QUEST:
                return "NON-QUEST";
            default:
                return "UNAVAILABLE";
        }
    }
}
