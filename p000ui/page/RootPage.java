package com.raspsu.app.p000ui.page;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.InputFilter;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.raspsu.app.core.SessionState;
import com.raspsu.app.diag.LogStore;
import com.raspsu.app.model.DeviceSnapshot;
import com.raspsu.app.model.LogEntry;
import com.raspsu.app.p000ui.C0035Ui;
import com.raspsu.app.p000ui.Glyphs;
import com.raspsu.app.p000ui.LogConsoleView;
import com.raspsu.app.p000ui.Palette;
import com.raspsu.app.p000ui.StatusPill;
import com.raspsu.app.root.RootEngine;
import com.raspsu.app.root.RootState;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class RootPage extends BasePage {
    private final List<TextView> actionButtons;
    private TextView adbValue;
    private TextView bootValue;
    private boolean built;
    private TextView bypassValue;
    private EditText codeInput;
    private LogConsoleView console;
    private final RootEngine.Listener engineListener;
    private TextView gateValue;
    private TextView stagedValue;
    private TextView stateMessage;
    private StatusPill statePill;
    private TextView suValue;

    public RootPage(final Context context, PageHost pageHost) {
        super(context, pageHost);
        this.engineListener = new RootEngine.Listener() { // from class: com.raspsu.app.ui.page.RootPage.1
            @Override // com.raspsu.app.root.RootEngine.Listener
            public void onRootState(RootState rootState) {
                RootPage.this.updateState(rootState);
            }
        };
        this.actionButtons = new ArrayList();
        RootEngine.restore(context);
        root().addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: com.raspsu.app.ui.page.RootPage.2
            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View view) {
                RootEngine.addListener(RootPage.this.engineListener);
                RootPage.this.updateState(RootEngine.state());
                RootEngine.autoConnect(context);
            }

            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View view) {
                RootEngine.removeListener(RootPage.this.engineListener);
            }
        });
    }

    @Override // com.raspsu.app.p000ui.page.BasePage
    public void refresh() {
        if (!this.built) {
            build();
            this.built = true;
        }
        updateGate(this.host.state());
        updateState(RootEngine.state());
        if (this.console != null) {
            this.console.refresh();
        }
    }

    private void build() {
        clearContent();
        this.actionButtons.clear();
        addHeader("ROOT", "Root & Kernel Module", "One tap runs the whole chain on supported firmware. Pair once with just the 6-digit code; the endpoint is discovered and remembered across app restarts and reboots.");
        addStatusCard();
        addConnectionCard();
        addPrimaryCard();
        addAdvancedCard();
        addConsoleCard();
        TextView textViewText = C0035Ui.text(this.context, "Root actions are explicit. RASPSU never stops, force-closes or restarts a running game.", 11.0f, Palette.alpha(Palette.TEXT_FAINT, 0.9f), C0035Ui.regular(this.context));
        textViewText.setGravity(17);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 16));
        this.content.addView(textViewText);
    }

    private void addStatusCard() {
        addSectionLabel("Status", 18);
        LinearLayout linearLayoutCard = card(16);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewText = C0035Ui.text(this.context, "Root engine", 15.0f, Palette.TEXT, C0035Ui.semibold(this.context));
        textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewText);
        this.statePill = new StatusPill(this.context);
        this.statePill.set("IDLE", Palette.NEUTRAL);
        linearLayoutRow.addView(this.statePill);
        linearLayoutCard.addView(linearLayoutRow);
        this.stateMessage = C0035Ui.text(this.context, "", 12.5f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
        this.stateMessage.setLineSpacing(0.0f, 1.28f);
        this.stateMessage.setLayoutParams(C0035Ui.m10ms(this.context, 8));
        linearLayoutCard.addView(this.stateMessage);
        linearLayoutCard.addView(hairlineWithTop(12));
        BasePage.C0036KV c0036kv = new BasePage.C0036KV(linearLayoutCard);
        this.adbValue = c0036kv.mono("ADB link", "not connected");
        this.gateValue = c0036kv.row("Compatibility", "—");
        this.stagedValue = c0036kv.row("Payloads", "not staged");
        this.suValue = c0036kv.row("Root", "not verified");
        this.bypassValue = c0036kv.row("Bypass", "not armed");
        this.bootValue = c0036kv.mono("Boot guard", "not marked");
        addCard(linearLayoutCard, 10, 0);
    }

    private void addConnectionCard() {
        addSectionLabel("Wireless debugging", 18);
        LinearLayout linearLayoutCard = card(16);
        linearLayoutCard.addView(paragraph("Open developer settings, enable Wireless debugging, then tap the words “Wireless debugging” (not the toggle) → “Pair device with pairing code” and type the 6-digit code here. RASPSU finds the headset IP and pairing port over mDNS, pairs, then finds the connect port and connects on its own. Keep the pairing dialog open until pairing succeeds. The endpoint and adb key are saved, so a reboot does not need a new pairing.", 12.5f, Palette.TEXT_DIM, 0));
        this.codeInput = inputField("6-digit pairing code", 2, 6);
        this.codeInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        linearLayoutCard.addView(this.codeInput, C0035Ui.m10ms(this.context, 12));
        this.codeInput.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.raspsu.app.ui.page.RootPage.3
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == 6) {
                    RootEngine.pair(RootPage.this.context, RootPage.this.codeInput.getText().toString());
                    return true;
                }
                return false;
            }
        });
        LinearLayout linearLayoutButtonRow = buttonRow();
        TextView textViewWeightedButton = weightedButton("Pair & connect", Palette.ACCENT, true, 1.0f, 0);
        TextView textViewWeightedButton2 = weightedButton("Find & connect", Palette.ACCENT, false, 1.0f, 8);
        linearLayoutButtonRow.addView(textViewWeightedButton);
        linearLayoutButtonRow.addView(textViewWeightedButton2);
        linearLayoutCard.addView(linearLayoutButtonRow);
        this.actionButtons.add(textViewWeightedButton);
        this.actionButtons.add(textViewWeightedButton2);
        TextView textViewWeightedButton3 = weightedButton("Open developer settings", Palette.NEUTRAL, false, 1.0f, 0);
        LinearLayout linearLayoutActionRow = actionRow(8);
        linearLayoutActionRow.addView(textViewWeightedButton3);
        linearLayoutCard.addView(linearLayoutActionRow);
        this.actionButtons.add(textViewWeightedButton3);
        textViewWeightedButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.pair(RootPage.this.context, RootPage.this.codeInput.getText().toString());
            }
        });
        textViewWeightedButton2.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.connectAuto(RootPage.this.context);
            }
        });
        textViewWeightedButton3.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootPage.this.openDeveloperSettings();
            }
        });
        addCard(linearLayoutCard, 10, 0);
    }

    private void addPrimaryCard() {
        addSectionLabel("One-tap root", 18);
        LinearLayout linearLayoutCard = card(16);
        linearLayoutCard.addView(paragraph("Root reconnects to the saved endpoint, stages only what is missing, and launches the matching chain: 173 runnable fugu targets across Quest 2, Quest Pro, Quest 3 / 3S / 3SX, or the experimental ROOTBEER Mochi UDP race for Quest 2 builds 52371960021400150 and newer (unverified on hardware). A PATCHED reference entry for Quest 2 build 52371960023100150 is gated with the DirtyFrag patch reason instead of launched. Engine and fugu routes wait for su and install SukiSU Nova; the Mochi route stages to /data/local/tmp/mochi, watches its log for the 127.0.0.1:4444 shell, verifies uid=0 and tries its su/module layer. Verify root re-checks uid=0 and shows the loader tail. Enable Bypass stashes the bundled server and injector, wipes frida-named files, starts the server under a random daemon alias on a random loopback port, and implants the appsafety agent with --eternalize.", 12.5f, Palette.TEXT_DIM, 0));
        LinearLayout linearLayoutActionRow = actionRow(12);
        TextView textViewWeightedButton = weightedButton("Root", Palette.ACCENT, true, 1.0f, 0);
        linearLayoutActionRow.addView(textViewWeightedButton);
        linearLayoutCard.addView(linearLayoutActionRow);
        this.actionButtons.add(textViewWeightedButton);
        LinearLayout linearLayoutActionRow2 = actionRow(8);
        TextView textViewWeightedButton2 = weightedButton("Enable Bypass", Palette.ACCENT, false, 1.0f, 0);
        linearLayoutActionRow2.addView(textViewWeightedButton2);
        linearLayoutCard.addView(linearLayoutActionRow2);
        this.actionButtons.add(textViewWeightedButton2);
        LinearLayout linearLayoutActionRow3 = actionRow(8);
        TextView textViewWeightedButton3 = weightedButton("Verify root", Palette.ACCENT, false, 1.0f, 0);
        linearLayoutActionRow3.addView(textViewWeightedButton3);
        linearLayoutCard.addView(linearLayoutActionRow3);
        this.actionButtons.add(textViewWeightedButton3);
        textViewWeightedButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.rootAll(RootPage.this.context, RootPage.this.host.state());
            }
        });
        textViewWeightedButton2.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.enableBypass(RootPage.this.context);
            }
        });
        textViewWeightedButton3.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.verifyRoot(RootPage.this.context);
            }
        });
        addCard(linearLayoutCard, 10, 0);
    }

    private void addAdvancedCard() {
        addSectionLabel("Advanced", 18);
        LinearLayout linearLayoutCard = card(16);
        linearLayoutCard.addView(paragraph("Manual steps for debugging. Staging is skipped automatically when the payloads are already present in /data/local/tmp/.raspsu.", 12.5f, Palette.TEXT_DIM, 0));
        LinearLayout linearLayoutActionRow = actionRow(12);
        TextView textViewWeightedButton = weightedButton("Stage components", Palette.ACCENT, false, 1.0f, 0);
        TextView textViewWeightedButton2 = weightedButton("Launch exploit", Palette.ACCENT, false, 1.0f, 8);
        linearLayoutActionRow.addView(textViewWeightedButton);
        linearLayoutActionRow.addView(textViewWeightedButton2);
        linearLayoutCard.addView(linearLayoutActionRow);
        LinearLayout linearLayoutActionRow2 = actionRow(8);
        TextView textViewWeightedButton3 = weightedButton("Force retry", Palette.WARN, false, 1.0f, 0);
        TextView textViewWeightedButton4 = weightedButton("Install SukiSU Nova", Palette.ACCENT, false, 1.0f, 8);
        linearLayoutActionRow2.addView(textViewWeightedButton3);
        linearLayoutActionRow2.addView(textViewWeightedButton4);
        linearLayoutCard.addView(linearLayoutActionRow2);
        LinearLayout linearLayoutActionRow3 = actionRow(8);
        TextView textViewWeightedButton5 = weightedButton("Launch SukiSU Nova", Palette.ACCENT, false, 1.0f, 0);
        TextView textViewWeightedButton6 = weightedButton("Install SUSFS module", Palette.ACCENT, false, 1.0f, 8);
        linearLayoutActionRow3.addView(textViewWeightedButton5);
        linearLayoutActionRow3.addView(textViewWeightedButton6);
        linearLayoutCard.addView(linearLayoutActionRow3);
        this.actionButtons.add(textViewWeightedButton);
        this.actionButtons.add(textViewWeightedButton2);
        this.actionButtons.add(textViewWeightedButton3);
        this.actionButtons.add(textViewWeightedButton4);
        this.actionButtons.add(textViewWeightedButton5);
        this.actionButtons.add(textViewWeightedButton6);
        textViewWeightedButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.stage(RootPage.this.context);
            }
        });
        textViewWeightedButton2.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.launch(RootPage.this.context, RootPage.this.host.state(), false);
            }
        });
        textViewWeightedButton3.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.launch(RootPage.this.context, RootPage.this.host.state(), true);
            }
        });
        textViewWeightedButton4.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.installManager(RootPage.this.context);
            }
        });
        textViewWeightedButton5.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.launchManager(RootPage.this.context);
            }
        });
        textViewWeightedButton6.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RootEngine.installSusfs(RootPage.this.context);
            }
        });
        linearLayoutCard.addView(paragraph("Install SUSFS module requires verified root and a headset reboot to activate. Enable Bypass lives in the one-tap root card.", 12.0f, Palette.TEXT_FAINT, 12));
        addCard(linearLayoutCard, 10, 0);
    }

    private void addConsoleCard() {
        addSectionLabel("Root console", 18);
        LinearLayout linearLayoutCard = card(16);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewText = C0035Ui.text(this.context, "adb & loader log", 15.0f, Palette.TEXT, C0035Ui.semibold(this.context));
        textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewText);
        StatusPill statusPill = new StatusPill(this.context);
        statusPill.set("SHARED RING", Palette.INFO);
        linearLayoutRow.addView(statusPill);
        linearLayoutCard.addView(linearLayoutRow);
        linearLayoutCard.addView(paragraph("Every adb command, payload push and loader line is mirrored into the shared log ring below.", 12.5f, Palette.TEXT_DIM, 8));
        LinearLayout linearLayoutActionRow = actionRow(10);
        TextView textViewWeightedButton = weightedButton("Copy log", Palette.ACCENT, false, 1.0f, 0);
        TextView textViewWeightedButton2 = weightedButton("Clear log", Palette.WARN, false, 1.0f, 8);
        linearLayoutActionRow.addView(textViewWeightedButton);
        linearLayoutActionRow.addView(textViewWeightedButton2);
        linearLayoutCard.addView(linearLayoutActionRow);
        this.console = new LogConsoleView(this.context);
        LinearLayout.LayoutParams layoutParamsM10ms = C0035Ui.m10ms(this.context, 12);
        layoutParamsM10ms.height = C0035Ui.dpi(this.context, 250.0f);
        this.console.setLayoutParams(layoutParamsM10ms);
        linearLayoutCard.addView(this.console);
        textViewWeightedButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.16
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                List<LogEntry> listSnapshot = LogStore.snapshot();
                StringBuilder sb = new StringBuilder();
                Iterator<LogEntry> it = listSnapshot.iterator();
                while (it.hasNext()) {
                    sb.append(it.next().wireFormat()).append('\n');
                }
                RootPage.this.host.exportReport("RASPSU root log", sb.toString());
            }
        });
        textViewWeightedButton2.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.17
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LogStore.clear();
            }
        });
        addCard(linearLayoutCard, 10, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openDeveloperSettings() {
        Intent intent = new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS");
        intent.addFlags(268435456);
        try {
            this.context.startActivity(intent);
        } catch (RuntimeException e) {
            Intent intent2 = new Intent("android.settings.SETTINGS");
            intent2.addFlags(268435456);
            try {
                this.context.startActivity(intent2);
            } catch (RuntimeException e2) {
                LogStore.m3w(Glyphs.ROOT, "[settings] no settings activity answered the intent");
            }
        }
    }

    private EditText inputField(String str, int i, int i2) {
        EditText editText = new EditText(this.context);
        editText.setSingleLine(true);
        editText.setHint(str);
        editText.setInputType(i);
        editText.setImeOptions(i2);
        editText.setTextColor(Palette.TEXT);
        editText.setHintTextColor(Palette.TEXT_FAINT);
        editText.setTextSize(2, 13.0f);
        editText.setTypeface(Typeface.MONOSPACE);
        editText.setIncludeFontPadding(false);
        editText.setBackground(C0035Ui.roundRect(Palette.alpha(Palette.CONSOLE_BG, 0.92f), C0035Ui.m6dp(this.context, 12.0f), Palette.alpha(Palette.STROKE_SOFT, 0.95f), C0035Ui.m6dp(this.context, 1.0f)));
        int iDpi = C0035Ui.dpi(this.context, 12.0f);
        editText.setPadding(iDpi, iDpi, iDpi, iDpi);
        return editText;
    }

    private LinearLayout actionRow(int i) {
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        linearLayoutRow.setLayoutParams(C0035Ui.m10ms(this.context, i));
        return linearLayoutRow;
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

    private View hairlineWithTop(int i) {
        View viewHairline = hairline();
        ((LinearLayout.LayoutParams) viewHairline.getLayoutParams()).topMargin = C0035Ui.dpi(this.context, i);
        return viewHairline;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateState(RootState rootState) {
        if (rootState == null) {
            return;
        }
        if (this.statePill != null) {
            switch (rootState.phase) {
                case WORKING:
                    this.statePill.set("WORKING", Palette.INFO);
                    break;
                case READY:
                    this.statePill.set("READY", Palette.ACCENT);
                    break;
                case SU_READY:
                    this.statePill.set("ROOTED", Palette.f7OK);
                    break;
                case FAILED:
                    this.statePill.set("FAILED", Palette.DANGER);
                    break;
                default:
                    this.statePill.set("IDLE", Palette.NEUTRAL);
                    break;
            }
        }
        if (this.stateMessage != null) {
            this.stateMessage.setText(safe(rootState.message));
            int i = Palette.TEXT_DIM;
            if (rootState.phase == RootState.Phase.FAILED) {
                i = Palette.DANGER;
            } else if (rootState.phase == RootState.Phase.SU_READY) {
                i = Palette.f7OK;
            } else if (rootState.phase == RootState.Phase.WORKING) {
                i = Palette.INFO;
            }
            this.stateMessage.setTextColor(i);
        }
        if (this.adbValue != null) {
            this.adbValue.setText(rootState.adbConnected ? rootState.serial : "not connected");
            this.adbValue.setTextColor(rootState.adbConnected ? Palette.f7OK : Palette.TEXT_DIM);
        }
        if (this.stagedValue != null) {
            this.stagedValue.setText(rootState.staged ? "staged · " + RootEngine.fuguTargetCount() + " fugu targets" : "not staged");
            this.stagedValue.setTextColor(rootState.staged ? Palette.f7OK : Palette.TEXT_DIM);
        }
        if (this.suValue != null) {
            this.suValue.setText(rootState.suVerified ? "verified · uid=0" : "not verified");
            this.suValue.setTextColor(rootState.suVerified ? Palette.f7OK : Palette.TEXT_DIM);
        }
        if (this.bypassValue != null) {
            this.bypassValue.setText(rootState.bypassOn ? "armed · " + safe(rootState.bypassNote) : "not armed");
            this.bypassValue.setTextColor(rootState.bypassOn ? Palette.f7OK : Palette.TEXT_DIM);
        }
        if (this.bootValue != null) {
            this.bootValue.setText((rootState.bootNote == null || rootState.bootNote.isEmpty()) ? "not marked" : rootState.bootNote);
        }
        boolean z = rootState.phase == RootState.Phase.WORKING;
        for (TextView textView : this.actionButtons) {
            textView.setEnabled(!z);
            textView.setAlpha(z ? 0.55f : 1.0f);
        }
    }

    private void updateGate(SessionState sessionState) {
        if (this.gateValue == null) {
            return;
        }
        String strGateReason = RootEngine.gateReason(sessionState);
        if (strGateReason == null) {
            DeviceSnapshot deviceSnapshot = sessionState.snapshot;
            this.gateValue.setText("match · " + safe(deviceSnapshot.device) + " · " + safe(deviceSnapshot.incremental));
            this.gateValue.setTextColor(Palette.f7OK);
            return;
        }
        this.gateValue.setText(strGateReason);
        this.gateValue.setTextColor(Palette.WARN);
    }
}
