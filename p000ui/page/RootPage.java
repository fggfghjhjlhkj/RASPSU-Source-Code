package com.raspsu.app.p000ui.page;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.os.Bundle;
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
        addHeader(Glyphs.ROOT, "root & kernel module", "one tap runs the whole chain on supported firmware. pair once with just the 6-digit code; the endpoint is found and remebered across app restarts and reboots.");
        addStatusCard();
        addConnectionCard();
        addPrimaryCard();
        addConsoleCard();
        TextView textViewText = C0035Ui.text(this.context, "root actions are explicit. raspsu never stops, force-closes or restarts a running game.", 11.0f, Palette.alpha(Palette.TEXT_FAINT, 0.9f), C0035Ui.regular(this.context));
        textViewText.setGravity(17);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 16));
        this.content.addView(textViewText);
    }

    private void addStatusCard() {
        addSectionLabel("stauts", 18);
        LinearLayout linearLayoutCard = card(16);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewText = C0035Ui.text(this.context, "root engine", 15.0f, Palette.TEXT, C0035Ui.semibold(this.context));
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
        this.adbValue = c0036kv.mono("adb link", "not connected");
        this.gateValue = c0036kv.row("compatability", "—");
        this.stagedValue = c0036kv.row("payloads", "not staged");
        this.suValue = c0036kv.row(Glyphs.ROOT, "not verified");
        this.bypassValue = c0036kv.row("bypass", "not armed");
        addCard(linearLayoutCard, 10, 0);
    }

    private void addConnectionCard() {
        addSectionLabel("wireles debuging", 18);
        LinearLayout linearLayoutCard = card(16);
        linearLayoutCard.addView(paragraph("open developer setings, turn on wireles debuging, then tap the words “wireless debugging” (not the toggle) → “pair device with pairing code” and type the 6-digit code here. raspsu finds the pairing port, pairs, then finds the connect port and conencts on its own. keep the pairing dialog open until pairing succeeds. the endpoint and adb key are saved, so a reboot does not need a new pairing.", 12.5f, Palette.TEXT_DIM, 0));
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
        TextView textViewWeightedButton = weightedButton("pair & conenct", Palette.ACCENT, true, 1.0f, 0);
        TextView textViewWeightedButton2 = weightedButton("find & conenct", Palette.ACCENT, false, 1.0f, 8);
        linearLayoutButtonRow.addView(textViewWeightedButton);
        linearLayoutButtonRow.addView(textViewWeightedButton2);
        linearLayoutCard.addView(linearLayoutButtonRow);
        this.actionButtons.add(textViewWeightedButton);
        this.actionButtons.add(textViewWeightedButton2);
        TextView textViewWeightedButton3 = weightedButton("open developer setings", Palette.NEUTRAL, false, 1.0f, 0);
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
        addSectionLabel("one-tap root", 18);
        LinearLayout linearLayoutCard = card(16);
        linearLayoutCard.addView(paragraph("root reconnects, stages only what is missing, and launches the matching chain: 173 fugu targets across quest 2, quest pro, quest 3 / 3s / 3sx, or the experimental mochi route on newer quest 2 builds. it waits for su, verifies uid=0 and installs sukisu nova. enable bypass stashes the bundled server and injector, wipes frida-named files, restarts the server under a random alias and implants the appsafety agent.", 12.5f, Palette.TEXT_DIM, 0));
        LinearLayout linearLayoutActionRow = actionRow(12);
        TextView textViewWeightedButton = weightedButton(Glyphs.ROOT, Palette.ACCENT, true, 1.0f, 0);
        linearLayoutActionRow.addView(textViewWeightedButton);
        linearLayoutCard.addView(linearLayoutActionRow);
        this.actionButtons.add(textViewWeightedButton);
        LinearLayout linearLayoutActionRow2 = actionRow(8);
        TextView textViewWeightedButton2 = weightedButton("enable bypass", Palette.ACCENT, false, 1.0f, 0);
        linearLayoutActionRow2.addView(textViewWeightedButton2);
        linearLayoutCard.addView(linearLayoutActionRow2);
        this.actionButtons.add(textViewWeightedButton2);
        LinearLayout linearLayoutActionRow3 = actionRow(8);
        TextView textViewWeightedButton3 = weightedButton("verify root", Palette.ACCENT, false, 1.0f, 0);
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

    private void addConsoleCard() {
        addSectionLabel("root consoel", 18);
        LinearLayout linearLayoutCard = card(16);
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        TextView textViewText = C0035Ui.text(this.context, "adb & loader log", 15.0f, Palette.TEXT, C0035Ui.semibold(this.context));
        textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewText);
        StatusPill statusPill = new StatusPill(this.context);
        statusPill.set("shared ring", Palette.INFO);
        linearLayoutRow.addView(statusPill);
        linearLayoutCard.addView(linearLayoutRow);
        linearLayoutCard.addView(paragraph("every adb command, payload push and loader line lands in the log below.", 12.5f, Palette.TEXT_DIM, 8));
        LinearLayout linearLayoutActionRow = actionRow(10);
        TextView textViewWeightedButton = weightedButton("copy log", Palette.ACCENT, false, 1.0f, 0);
        TextView textViewWeightedButton2 = weightedButton("clear log", Palette.WARN, false, 1.0f, 8);
        linearLayoutActionRow.addView(textViewWeightedButton);
        linearLayoutActionRow.addView(textViewWeightedButton2);
        linearLayoutCard.addView(linearLayoutActionRow);
        this.console = new LogConsoleView(this.context);
        LinearLayout.LayoutParams layoutParamsM10ms = C0035Ui.m10ms(this.context, 12);
        layoutParamsM10ms.height = C0035Ui.dpi(this.context, 250.0f);
        this.console.setLayoutParams(layoutParamsM10ms);
        linearLayoutCard.addView(this.console);
        textViewWeightedButton.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.10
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
        textViewWeightedButton2.setOnClickListener(new View.OnClickListener() { // from class: com.raspsu.app.ui.page.RootPage.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LogStore.clear();
            }
        });
        addCard(linearLayoutCard, 10, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openDeveloperSettings() {
        LogStore.m2i(Glyphs.ROOT, "[settings] opening developer options");
        Intent intent = new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS");
        Bundle bundle = new Bundle();
        bundle.putString(":settings:fragment_args_key", "toggle_adb_wireless");
        intent.putExtra(":settings:show_fragment_args", bundle);
        if (launchSystemPanel(intent)) {
            return;
        }
        Intent intent2 = new Intent("android.service.quicksettings.action.QS_TILE_PREFERENCES");
        intent2.setPackage("com.android.settings");
        intent2.putExtra("android.intent.extra.COMPONENT_NAME", new ComponentName("com.android.settings", "com.android.settings.development.qstile.DevelopmentTiles$WirelessDebugging"));
        if (launchSystemPanel(intent2) || launchQuestSettings()) {
            return;
        }
        Intent intent3 = new Intent("android.settings.SETTINGS");
        intent3.addFlags(268435456);
        try {
            this.context.startActivity(intent3);
            LogStore.m2i(Glyphs.ROOT, "[settings] opened plain android settings");
        } catch (RuntimeException e) {
            LogStore.m3w(Glyphs.ROOT, "[settings] no settings activity answered the intent");
        }
    }

    private boolean launchSystemPanel(Intent intent) {
        intent.addFlags(335544320);
        try {
            ResolveInfo resolveInfoResolveActivity = this.context.getPackageManager().resolveActivity(intent, 0);
            ActivityInfo activityInfo = resolveInfoResolveActivity == null ? null : resolveInfoResolveActivity.activityInfo;
            if (activityInfo == null || !activityInfo.exported) {
                return false;
            }
            boolean z = "com.android.settings".equals(activityInfo.packageName) || "com.oculus.vrshell".equals(activityInfo.packageName);
            boolean z2 = activityInfo.name != null && activityInfo.name.contains("DevelopmentSettingsDisabledActivity");
            if (!z || z2) {
                return false;
            }
            try {
                this.context.startActivity(intent);
                LogStore.m2i(Glyphs.ROOT, "[settings] opened " + intent.getAction() + " via " + activityInfo.packageName);
                return true;
            } catch (RuntimeException e) {
                return false;
            }
        } catch (RuntimeException e2) {
            return false;
        }
    }

    private boolean launchQuestSettings() {
        try {
            Intent launchIntentForPackage = this.context.getPackageManager().getLaunchIntentForPackage("com.oculus.vrshell");
            if (launchIntentForPackage == null) {
                return false;
            }
            launchIntentForPackage.addFlags(268435456);
            launchIntentForPackage.putExtra("intent_data", "systemux://settings");
            launchIntentForPackage.putExtra("uri", "systemux://settings");
            try {
                this.context.startActivity(launchIntentForPackage);
                LogStore.m2i(Glyphs.ROOT, "[settings] opened quest settings deep link");
                return true;
            } catch (RuntimeException e) {
                return false;
            }
        } catch (RuntimeException e2) {
            return false;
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
                    this.statePill.set("ROOTED", Palette.f8OK);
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
                i = Palette.f8OK;
            } else if (rootState.phase == RootState.Phase.WORKING) {
                i = Palette.INFO;
            }
            this.stateMessage.setTextColor(i);
        }
        if (this.adbValue != null) {
            this.adbValue.setText(rootState.adbConnected ? rootState.serial : "not connected");
            this.adbValue.setTextColor(rootState.adbConnected ? Palette.f8OK : Palette.TEXT_DIM);
        }
        if (this.stagedValue != null) {
            this.stagedValue.setText(rootState.staged ? "staged · " + RootEngine.fuguTargetCount() + " fugu targets" : "not staged");
            this.stagedValue.setTextColor(rootState.staged ? Palette.f8OK : Palette.TEXT_DIM);
        }
        if (this.suValue != null) {
            this.suValue.setText(rootState.suVerified ? "verified · uid=0" : "not verified");
            this.suValue.setTextColor(rootState.suVerified ? Palette.f8OK : Palette.TEXT_DIM);
        }
        if (this.bypassValue != null) {
            this.bypassValue.setText(rootState.bypassOn ? "armed · " + safe(rootState.bypassNote) : "not armed");
            this.bypassValue.setTextColor(rootState.bypassOn ? Palette.f8OK : Palette.TEXT_DIM);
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
            this.gateValue.setTextColor(Palette.f8OK);
            return;
        }
        this.gateValue.setText(strGateReason);
        this.gateValue.setTextColor(Palette.WARN);
    }
}
