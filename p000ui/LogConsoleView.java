package com.raspsu.app.p000ui;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.raspsu.app.diag.LogStore;
import com.raspsu.app.model.LogEntry;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class LogConsoleView extends ScrollView {
    private static final int MAX_RENDERED = 128;
    private boolean attached;
    private int lastRenderedCount;
    private final Runnable listener;
    private final TextView output;
    private final SimpleDateFormat timeFormat;

    public LogConsoleView(Context context) {
        super(context);
        this.timeFormat = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);
        this.listener = new Runnable() { // from class: com.raspsu.app.ui.LogConsoleView.1
            @Override // java.lang.Runnable
            public void run() {
                LogConsoleView.this.refresh();
            }
        };
        this.lastRenderedCount = -1;
        setFillViewport(true);
        setClipToPadding(false);
        setVerticalScrollBarEnabled(true);
        setScrollbarFadingEnabled(false);
        setOverScrollMode(2);
        setBackground(C0035Ui.roundRect(Palette.alpha(Palette.CONSOLE_BG, 0.94f), C0035Ui.m6dp(context, 14.0f), Palette.alpha(Palette.STROKE_SOFT, 0.95f), C0035Ui.m6dp(context, 1.0f)));
        int iDpi = C0035Ui.dpi(context, 12.0f);
        setPadding(iDpi, iDpi, iDpi, iDpi);
        this.output = new TextView(context);
        this.output.setTypeface(Typeface.MONOSPACE);
        this.output.setTextSize(2, 10.5f);
        this.output.setLineSpacing(0.0f, 1.24f);
        this.output.setIncludeFontPadding(false);
        this.output.setTextColor(Palette.TEXT_DIM);
        this.output.setTextIsSelectable(false);
        addView(this.output, new FrameLayout.LayoutParams(-1, -2));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!this.attached) {
            this.attached = true;
            LogStore.addListener(this.listener);
            refresh();
        }
    }

    @Override // android.widget.ScrollView, android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        if (this.attached) {
            this.attached = false;
            LogStore.removeListener(this.listener);
        }
        super.onDetachedFromWindow();
    }

    public void refresh() {
        List<LogEntry> listSnapshot = LogStore.snapshot();
        int iMinLevel = LogStore.minLevel();
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        int i = 0;
        for (int iMax = Math.max(0, listSnapshot.size() - 128); iMax < listSnapshot.size(); iMax++) {
            LogEntry logEntry = listSnapshot.get(iMax);
            if (logEntry.level >= iMinLevel) {
                int length = spannableStringBuilder.length();
                spannableStringBuilder.append((CharSequence) this.timeFormat.format(new Date(logEntry.timeMs))).append(' ');
                int length2 = spannableStringBuilder.length();
                int length3 = spannableStringBuilder.length();
                spannableStringBuilder.append(logEntry.levelChar());
                int length4 = spannableStringBuilder.length();
                spannableStringBuilder.append(' ');
                int length5 = spannableStringBuilder.length();
                spannableStringBuilder.append((CharSequence) logEntry.tag);
                int length6 = spannableStringBuilder.length();
                spannableStringBuilder.append((CharSequence) "  ").append((CharSequence) logEntry.message).append('\n');
                spannableStringBuilder.setSpan(new ForegroundColorSpan(Palette.TEXT_FAINT), length, length2, 33);
                spannableStringBuilder.setSpan(new ForegroundColorSpan(levelColor(logEntry.level)), length3, length4, 33);
                spannableStringBuilder.setSpan(new ForegroundColorSpan(Palette.ACCENT_BRIGHT), length5, length6, 33);
                spannableStringBuilder.setSpan(new ForegroundColorSpan(bodyColor(logEntry.level)), length6 + 2, spannableStringBuilder.length() - 1, 33);
                i++;
            }
        }
        if (i == 0) {
            int length7 = spannableStringBuilder.length();
            spannableStringBuilder.append((CharSequence) "No entries at or above ").append((CharSequence) levelName(iMinLevel)).append((CharSequence) " level.");
            spannableStringBuilder.setSpan(new ForegroundColorSpan(Palette.TEXT_FAINT), length7, spannableStringBuilder.length(), 33);
        }
        this.output.setText(spannableStringBuilder);
        if (listSnapshot.size() != this.lastRenderedCount) {
            this.lastRenderedCount = listSnapshot.size();
            scrollToBottom();
        }
    }

    private void scrollToBottom() {
        post(new Runnable() { // from class: com.raspsu.app.ui.LogConsoleView.2
            @Override // java.lang.Runnable
            public void run() {
                LogConsoleView.this.fullScroll(130);
            }
        });
    }

    private static int levelColor(int i) {
        switch (i) {
            case 1:
                return Palette.TEXT_FAINT;
            case 2:
            default:
                return Palette.INFO;
            case 3:
                return Palette.WARN;
            case 4:
                return Palette.DANGER;
        }
    }

    private static int bodyColor(int i) {
        switch (i) {
            case 1:
                return Palette.TEXT_FAINT;
            case 2:
            default:
                return Palette.TEXT_DIM;
            case 3:
                return Palette.WARN;
            case 4:
                return Palette.DANGER;
        }
    }

    public static String levelName(int i) {
        switch (i) {
            case 1:
                return "DEBUG";
            case 2:
            default:
                return "INFO";
            case 3:
                return "WARN";
            case 4:
                return "ERROR";
        }
    }
}
