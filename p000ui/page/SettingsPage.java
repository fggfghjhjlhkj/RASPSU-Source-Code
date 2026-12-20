package com.raspsu.app.p000ui.page;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.raspsu.app.BuildInfo;
import com.raspsu.app.core.NativeHub;
import com.raspsu.app.core.ReportBuilder;
import com.raspsu.app.diag.LogStore;
import com.raspsu.app.p000ui.C0035Ui;
import com.raspsu.app.p000ui.Glyphs;
import com.raspsu.app.p000ui.Palette;
import com.raspsu.app.p000ui.SegmentedControl;
import com.raspsu.app.p000ui.SwitchView;
import com.raspsu.app.settings.SettingsStore;
import com.raspsu.app.update.UpdateManager;

/* JADX INFO: loaded from: classes.dex */
public final class SettingsPage extends BasePage {
    private TextView animationSummary;
    private SwitchView foregroundSwitch;
    private SegmentedControl intensityControl;
    private TextView updateCheck;
    private TextView updateInstall;
    private final UpdateManager.Listener updateListener;
    private TextView updateStatus;

    public SettingsPage(Context context, PageHost pageHost) {
        super(context, pageHost);
        this.updateListener = new UpdateManager.Listener() { // from class: com.raspsu.app.ui.page.SettingsPage.1
            @Override // com.raspsu.app.update.UpdateManager.Listener
            public void onSnapshot(UpdateManager.Snapshot snapshot) {
                SettingsPage.this.applyUpdateSnapshot(snapshot);
            }
        };
    }

    @Override // com.raspsu.app.p000ui.page.BasePage
    public void refresh() {
        clearContent();
        addHeader("SETTINGS", "Preferences", "Appearance, animation and diagnostics behaviour. All settings persist across launches.");
        addSectionLabel("Appearance", 20);
        addThemeCard();
        addSectionLabel("Animation", 18);
        addAnimationCard();
        addSectionLabel("Logging", 18);
        addLoggingCard();
        addSectionLabel("Updates", 18);
        addUpdateCard();
        addSectionLabel("App info", 18);
        addAppInfoCard();
    }

    private void addThemeCard() {
        final SettingsStore settingsStore = this.host.settings();
        LinearLayout linearLayoutCard = card(16);
        linearLayoutCard.addView(C0035Ui.text(this.context, "Theme", 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutCard.addView(paragraph("Graphite is neutral charcoal, Slate is cool grey, Clay is warm brown.", 12.0f, Palette.TEXT_DIM, 5));
        SegmentedControl segmentedControl = new SegmentedControl(this.context);
        segmentedControl.setOptions(SettingsStore.THEME_NAMES);
        segmentedControl.setSelected(settingsStore.theme(), false);
        LinearLayout.LayoutParams layoutParamsM10ms = C0035Ui.m10ms(this.context, 12);
        layoutParamsM10ms.height = C0035Ui.dpi(this.context, 42.0f);
        segmentedControl.setLayoutParams(layoutParamsM10ms);
        segmentedControl.setOnSegmentSelectedListener(new SegmentedControl.OnSegmentSelectedListener() { // from class: com.raspsu.app.ui.page.SettingsPage.2
            @Override // com.raspsu.app.ui.SegmentedControl.OnSegmentSelectedListener
            public void onSelected(int i) {
                if (i != settingsStore.theme()) {
                    settingsStore.setTheme(i);
                    SettingsPage.this.host.requestThemeRecreate();
                }
            }
        });
        linearLayoutCard.addView(segmentedControl);
        addCard(linearLayoutCard, 10, 0);
    }

    private void addAnimationCard() {
        final SettingsStore settingsStore = this.host.settings();
        LinearLayout linearLayoutCard = card(16);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
        linearLayoutColumn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutColumn.addView(C0035Ui.text(this.context, "Background animation", 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutColumn.addView(paragraph("Slow berry sprites behind the interface. Off by default.", 12.0f, Palette.TEXT_DIM, 4));
        linearLayoutRow.addView(linearLayoutColumn);
        SwitchView switchView = new SwitchView(this.context);
        switchView.setChecked(settingsStore.berriesEnabled(), false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = C0035Ui.dpi(this.context, 12.0f);
        switchView.setLayoutParams(layoutParams);
        linearLayoutRow.addView(switchView);
        linearLayoutCard.addView(linearLayoutRow);
        linearLayoutCard.addView(hairline());
        TextView textViewText = C0035Ui.text(this.context, "Intensity", 13.5f, Palette.TEXT, C0035Ui.semibold(this.context));
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 12));
        linearLayoutCard.addView(textViewText);
        linearLayoutCard.addView(paragraph("Performance: 8 + 2 sprites. Balanced: 16 + 4. Cinematic: 26 + 6.", 12.0f, Palette.TEXT_DIM, 5));
        this.intensityControl = new SegmentedControl(this.context);
        this.intensityControl.setOptions(SettingsStore.INTENSITY_NAMES);
        this.intensityControl.setSelected(settingsStore.intensity(), false);
        LinearLayout.LayoutParams layoutParamsM10ms = C0035Ui.m10ms(this.context, 10);
        layoutParamsM10ms.height = C0035Ui.dpi(this.context, 42.0f);
        this.intensityControl.setLayoutParams(layoutParamsM10ms);
        this.intensityControl.setOnSegmentSelectedListener(new SegmentedControl.OnSegmentSelectedListener() { // from class: com.raspsu.app.ui.page.SettingsPage.3
            @Override // com.raspsu.app.ui.SegmentedControl.OnSegmentSelectedListener
            public void onSelected(int i) {
                if (i != settingsStore.intensity()) {
                    settingsStore.setIntensity(i);
                    SettingsPage.this.host.applySettings();
                }
                SettingsPage.this.updateAnimationState(settingsStore);
            }
        });
        linearLayoutCard.addView(this.intensityControl);
        linearLayoutCard.addView(hairline());
        LinearLayout linearLayoutRow2 = C0035Ui.row(this.context);
        linearLayoutRow2.setPadding(0, C0035Ui.dpi(this.context, 10.0f), 0, 0);
        LinearLayout linearLayoutColumn2 = C0035Ui.column(this.context);
        linearLayoutColumn2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutColumn2.addView(C0035Ui.text(this.context, "Foreground layer", 13.5f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutColumn2.addView(paragraph("Large faint sprites above the content. Does not take touches.", 12.0f, Palette.TEXT_DIM, 4));
        linearLayoutRow2.addView(linearLayoutColumn2);
        this.foregroundSwitch = new SwitchView(this.context);
        this.foregroundSwitch.setChecked(settingsStore.foregroundLayer(), false);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.leftMargin = C0035Ui.dpi(this.context, 12.0f);
        this.foregroundSwitch.setLayoutParams(layoutParams2);
        this.foregroundSwitch.setOnCheckedChangeListener(new SwitchView.OnCheckedChangeListener() { // from class: com.raspsu.app.ui.page.SettingsPage.4
            @Override // com.raspsu.app.ui.SwitchView.OnCheckedChangeListener
            public void onCheckedChanged(SwitchView switchView2, boolean z) {
                settingsStore.setForegroundLayer(z);
                SettingsPage.this.host.applySettings();
                SettingsPage.this.updateAnimationState(settingsStore);
            }
        });
        linearLayoutRow2.addView(this.foregroundSwitch);
        linearLayoutCard.addView(linearLayoutRow2);
        this.animationSummary = paragraph("", 11.5f, Palette.TEXT_FAINT, 12);
        linearLayoutCard.addView(this.animationSummary);
        switchView.setOnCheckedChangeListener(new SwitchView.OnCheckedChangeListener() { // from class: com.raspsu.app.ui.page.SettingsPage.5
            @Override // com.raspsu.app.ui.SwitchView.OnCheckedChangeListener
            public void onCheckedChanged(SwitchView switchView2, boolean z) {
                settingsStore.setBerriesEnabled(z);
                SettingsPage.this.host.applySettings();
                SettingsPage.this.updateAnimationState(settingsStore);
            }
        });
        updateAnimationState(settingsStore);
        addCard(linearLayoutCard, 10, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAnimationState(SettingsStore settingsStore) {
        boolean zBerriesEnabled = settingsStore.berriesEnabled();
        if (this.intensityControl != null) {
            this.intensityControl.setEnabled(zBerriesEnabled);
        }
        if (this.foregroundSwitch != null) {
            this.foregroundSwitch.setEnabled(zBerriesEnabled);
        }
        if (this.animationSummary != null) {
            if (!zBerriesEnabled) {
                this.animationSummary.setText("Off. The background is a flat colour.");
            } else {
                this.animationSummary.setText("Active · " + SettingsStore.INTENSITY_NAMES[settingsStore.intensity()] + " · foreground " + (settingsStore.foregroundLayer() ? "on" : "off"));
            }
        }
    }

    private void addLoggingCard() {
        final SettingsStore settingsStore = this.host.settings();
        LinearLayout linearLayoutCard = card(16);
        linearLayoutCard.addView(C0035Ui.text(this.context, "Minimum log level", 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutCard.addView(paragraph("Controls the diagnostic console filter and the native logging threshold. Every entry is still recorded in the ring buffer.", 12.0f, Palette.TEXT_DIM, 5));
        SegmentedControl segmentedControl = new SegmentedControl(this.context);
        segmentedControl.setOptions(SettingsStore.LOG_LEVEL_NAMES);
        segmentedControl.setSelected(settingsStore.logLevel() - 1, false);
        LinearLayout.LayoutParams layoutParamsM10ms = C0035Ui.m10ms(this.context, 12);
        layoutParamsM10ms.height = C0035Ui.dpi(this.context, 42.0f);
        segmentedControl.setLayoutParams(layoutParamsM10ms);
        segmentedControl.setOnSegmentSelectedListener(new SegmentedControl.OnSegmentSelectedListener() { // from class: com.raspsu.app.ui.page.SettingsPage.6
            @Override // com.raspsu.app.ui.SegmentedControl.OnSegmentSelectedListener
            public void onSelected(int i) {
                int i2 = i + 1;
                if (i2 != settingsStore.logLevel()) {
                    settingsStore.setLogLevel(i2);
                    LogStore.setMinLevel(i2);
                    LogStore.m2i(Glyphs.SETTINGS, "minimum log level set to " + SettingsStore.LOG_LEVEL_NAMES[i].toUpperCase());
                    SettingsPage.this.host.applySettings();
                }
            }
        });
        linearLayoutCard.addView(segmentedControl);
        linearLayoutCard.addView(hairline());
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        linearLayoutRow.setPadding(0, C0035Ui.dpi(this.context, 10.0f), 0, 0);
        LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
        linearLayoutColumn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutColumn.addView(C0035Ui.text(this.context, "Export research report", 13.5f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutColumn.addView(paragraph("Copies the full device, compatibility and log report to the clipboard.", 12.0f, Palette.TEXT_DIM, 4));
        linearLayoutRow.addView(linearLayoutColumn);
        TextView textViewCompactPillButton = C0035Ui.compactPillButton(this.context, "Copy", Palette.ACCENT, false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = C0035Ui.dpi(this.context, 12.0f);
        textViewCompactPillButton.setLayoutParams(layoutParams);
        textViewCompactPillButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.SettingsPage.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsPage.this.host.exportReport("RASPSU research report", ReportBuilder.build(SettingsPage.this.host.state(), NativeHub.modules(), LogStore.snapshot()));
            }
        });
        linearLayoutRow.addView(textViewCompactPillButton);
        linearLayoutCard.addView(linearLayoutRow);
        addCard(linearLayoutCard, 10, 0);
    }

    private void addUpdateCard() {
        final SettingsStore settingsStore = this.host.settings();
        LinearLayout linearLayoutCard = card(16);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
        linearLayoutColumn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutColumn.addView(C0035Ui.text(this.context, "Automatic update check", 14.0f, Palette.TEXT, C0035Ui.semibold(this.context)));
        linearLayoutColumn.addView(paragraph("Checks the GitHub release feed once per launch. A newer build is downloaded and its package, version code and signing certificate are verified before Android asks you to confirm the install.", 12.0f, Palette.TEXT_DIM, 4));
        linearLayoutRow.addView(linearLayoutColumn);
        SwitchView switchView = new SwitchView(this.context);
        switchView.setChecked(settingsStore.autoUpdate(), false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = C0035Ui.dpi(this.context, 12.0f);
        switchView.setLayoutParams(layoutParams);
        switchView.setOnCheckedChangeListener(new SwitchView.OnCheckedChangeListener() { // from class: com.raspsu.app.ui.page.SettingsPage.8
            @Override // com.raspsu.app.ui.SwitchView.OnCheckedChangeListener
            public void onCheckedChanged(SwitchView switchView2, boolean z) {
                settingsStore.setAutoUpdate(z);
                LogStore.m2i(Glyphs.SETTINGS, "automatic update check " + (z ? "enabled" : "disabled"));
            }
        });
        linearLayoutRow.addView(switchView);
        linearLayoutCard.addView(linearLayoutRow);
        linearLayoutCard.addView(hairline());
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.mono("Release source", UpdateManager.REPO);
        c0036kv.mono("Installed", BuildInfo.versionLine());
        this.updateStatus = paragraph("", 12.0f, Palette.TEXT_DIM, 12);
        linearLayoutCard.addView(this.updateStatus);
        LinearLayout linearLayoutButtonRow = buttonRow();
        this.updateCheck = actionButton("Check now", Palette.ACCENT, true, 1.0f);
        this.updateCheck.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.SettingsPage.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                UpdateManager.check(SettingsPage.this.activity(), false, SettingsPage.this.updateListener);
            }
        });
        linearLayoutButtonRow.addView(this.updateCheck);
        this.updateInstall = actionButton("Install update", Palette.ACCENT, false, 1.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.leftMargin = C0035Ui.dpi(this.context, 8.0f);
        this.updateInstall.setLayoutParams(layoutParams2);
        this.updateInstall.setVisibility(8);
        this.updateInstall.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.SettingsPage.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int iInstall = UpdateManager.install(SettingsPage.this.activity());
                if (iInstall == 1) {
                    Toast.makeText(SettingsPage.this.context, "Allow installs from RASPSU, then tap Install update again.", 1).show();
                } else if (iInstall == 3) {
                    Toast.makeText(SettingsPage.this.context, "No package installer available.", 1).show();
                } else if (iInstall == 2) {
                    Toast.makeText(SettingsPage.this.context, "No downloaded update.", 0).show();
                }
            }
        });
        linearLayoutButtonRow.addView(this.updateInstall);
        linearLayoutCard.addView(linearLayoutButtonRow);
        addCard(linearLayoutCard, 10, 0);
        applyUpdateSnapshot(UpdateManager.snapshot());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyUpdateSnapshot(UpdateManager.Snapshot snapshot) {
        if (this.updateStatus != null) {
            this.updateStatus.setText(snapshot.message);
        }
        if (this.updateCheck != null) {
            this.updateCheck.setEnabled(!snapshot.busy);
            this.updateCheck.setText(snapshot.busy ? "Checking…" : "Check now");
        }
        if (this.updateInstall != null) {
            this.updateInstall.setVisibility(snapshot.ready ? 0 : 8);
            this.updateInstall.setEnabled(snapshot.ready);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Activity activity() {
        return (Activity) this.context;
    }

    private void addAppInfoCard() {
        LinearLayout linearLayoutCard = card(16);
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        c0036kv.row("Application", BuildInfo.APP_NAME);
        c0036kv.mono("Package", BuildInfo.PACKAGE);
        c0036kv.mono("Version", BuildInfo.versionLine());
        c0036kv.mono("Native ABI", BuildInfo.NATIVE_ABI_LABEL);
        c0036kv.row("Permissions", "INTERNET · REQUEST_INSTALL_PACKAGES (unknown sources for in-app updates)");
        c0036kv.row("Data storage", "App-private storage (SharedPreferences, adb home, in-memory log ring)");
        addCard(linearLayoutCard, 10, 0);
        LinearLayout linearLayoutCard2 = card(14);
        linearLayoutCard2.addView(paragraph("Diagnostics never modify the device. The Root page stages bundled payloads and runs the Tiramisu root stack or the fugu chain only when you tap its buttons; nothing loads at boot or in the background, and a running game is never stopped or restarted.", 12.0f, Palette.TEXT_DIM, 0));
        addCard(linearLayoutCard2, 10, 0);
        TextView textViewText = C0035Ui.text(this.context, "Brand mark: scripts/gen_assets.py · Typeface: Inter (SIL OFL 1.1)", 11.0f, Palette.TEXT_FAINT, C0035Ui.regular(this.context));
        textViewText.setGravity(17);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 14));
        this.content.addView(textViewText);
    }
}
