package com.raspsu.app.p000ui.page;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.raspsu.app.p000ui.C0035Ui;
import com.raspsu.app.p000ui.Palette;

/* JADX INFO: loaded from: classes.dex */
public abstract class BasePage {
    protected final LinearLayout content;
    protected final Context context;
    protected final PageHost host;
    private final ScrollView scroll;

    public abstract void refresh();

    protected BasePage(Context context, PageHost pageHost) {
        this.context = context;
        this.host = pageHost;
        this.scroll = new ScrollView(context);
        this.scroll.setFillViewport(true);
        this.scroll.setClipToPadding(false);
        this.scroll.setVerticalScrollBarEnabled(true);
        this.scroll.setScrollbarFadingEnabled(true);
        this.scroll.setOverScrollMode(2);
        this.scroll.setSmoothScrollingEnabled(true);
        this.content = new LinearLayout(context);
        this.content.setOrientation(1);
        int iDpi = C0035Ui.dpi(context, 22.0f);
        this.content.setPadding(iDpi, C0035Ui.dpi(context, 16.0f), iDpi, C0035Ui.dpi(context, 26.0f));
        this.scroll.addView(this.content, new FrameLayout.LayoutParams(-1, -2));
    }

    public View root() {
        return this.scroll;
    }

    protected void clearContent() {
        this.content.removeAllViews();
    }

    protected void addHeader(String str, String str2, String str3) {
        this.content.addView(C0035Ui.caps(this.context, str, Palette.ACCENT));
        TextView textViewText = C0035Ui.text(this.context, str2, 26.0f, Palette.TEXT, C0035Ui.bold(this.context));
        textViewText.setLetterSpacing(0.01f);
        textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 7));
        this.content.addView(textViewText);
        if (str3 != null && !str3.isEmpty()) {
            TextView textViewText2 = C0035Ui.text(this.context, str3, 13.0f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
            textViewText2.setLayoutParams(C0035Ui.m10ms(this.context, 7));
            this.content.addView(textViewText2);
        }
    }

    protected TextView addSectionLabel(String str, int i) {
        TextView textViewCaps = C0035Ui.caps(this.context, str, Palette.TEXT_FAINT);
        textViewCaps.setLayoutParams(C0035Ui.m10ms(this.context, i));
        this.content.addView(textViewCaps);
        return textViewCaps;
    }

    protected void addCard(LinearLayout linearLayout, int i, int i2) {
        this.content.addView(linearLayout, C0035Ui.m9mp(this.context, i, i2));
    }

    protected LinearLayout card(int i) {
        return C0035Ui.card(this.context, i);
    }

    protected View hairline() {
        View view = new View(this.context);
        view.setBackgroundColor(Palette.alpha(Palette.STROKE_SOFT, 0.85f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Math.max(1, C0035Ui.dpi(this.context, 1.0f)));
        layoutParams.topMargin = C0035Ui.dpi(this.context, 3.0f);
        layoutParams.bottomMargin = C0035Ui.dpi(this.context, 3.0f);
        view.setLayoutParams(layoutParams);
        return view;
    }

    protected void addListRow(LinearLayout linearLayout, String str, String str2) {
        LinearLayout linearLayoutColumn = C0035Ui.column(this.context);
        linearLayoutColumn.setPadding(0, C0035Ui.dpi(this.context, 8.0f), 0, C0035Ui.dpi(this.context, 8.0f));
        linearLayoutColumn.addView(C0035Ui.text(this.context, str, 13.5f, Palette.TEXT, C0035Ui.semibold(this.context)));
        if (str2 != null && !str2.isEmpty()) {
            TextView textViewText = C0035Ui.text(this.context, str2, 12.5f, Palette.TEXT_DIM, C0035Ui.regular(this.context));
            textViewText.setLineSpacing(0.0f, 1.28f);
            textViewText.setLayoutParams(C0035Ui.m10ms(this.context, 4));
            linearLayoutColumn.addView(textViewText);
        }
        linearLayout.addView(linearLayoutColumn);
    }

    protected TextView paragraph(String str, float f, int i, int i2) {
        TextView textViewText = C0035Ui.text(this.context, str, f, i, C0035Ui.regular(this.context));
        textViewText.setLineSpacing(0.0f, 1.3f);
        if (i2 > 0) {
            textViewText.setLayoutParams(C0035Ui.m10ms(this.context, i2));
        }
        return textViewText;
    }

    protected static String safe(String str) {
        return (str == null || str.isEmpty()) ? "—" : str;
    }

    protected static String safe(String str, String str2) {
        return (str == null || str.isEmpty()) ? str2 : str;
    }

    protected TextView actionButton(String str, int i, boolean z, float f) {
        TextView textViewCompactPillButton = C0035Ui.compactPillButton(this.context, str, i, z);
        textViewCompactPillButton.setLayoutParams(new LinearLayout.LayoutParams(0, -2, f));
        return textViewCompactPillButton;
    }

    protected LinearLayout buttonRow() {
        LinearLayout linearLayoutRow = C0035Ui.row(this.context);
        linearLayoutRow.setLayoutParams(C0035Ui.m10ms(this.context, 12));
        return linearLayoutRow;
    }

    /* JADX INFO: renamed from: com.raspsu.app.ui.page.BasePage$KV */
    protected final class C0036KV {
        private final LinearLayout card;
        private boolean first = true;

        C0036KV(LinearLayout linearLayout) {
            this.card = linearLayout;
        }

        TextView row(String str, String str2) {
            return add(str, str2, false);
        }

        TextView mono(String str, String str2) {
            return add(str, str2, true);
        }

        private TextView add(String str, String str2, boolean z) {
            if (!this.first) {
                this.card.addView(BasePage.this.hairline());
            }
            this.first = false;
            LinearLayout linearLayoutRow = C0035Ui.row(BasePage.this.context);
            linearLayoutRow.setGravity(48);
            linearLayoutRow.setPadding(0, C0035Ui.dpi(BasePage.this.context, 6.0f), 0, C0035Ui.dpi(BasePage.this.context, 6.0f));
            TextView textViewText = C0035Ui.text(BasePage.this.context, str, 12.0f, Palette.TEXT_FAINT, C0035Ui.medium(BasePage.this.context));
            textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 0.4f));
            linearLayoutRow.addView(textViewText);
            TextView textViewText2 = C0035Ui.text(BasePage.this.context, BasePage.safe(str2), z ? 11.5f : 12.5f, z ? Palette.TEXT_DIM : Palette.TEXT, z ? Typeface.MONOSPACE : C0035Ui.medium(BasePage.this.context));
            textViewText2.setLineSpacing(0.0f, 1.22f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 0.6f);
            layoutParams.leftMargin = C0035Ui.dpi(BasePage.this.context, 10.0f);
            textViewText2.setLayoutParams(layoutParams);
            linearLayoutRow.addView(textViewText2);
            this.card.addView(linearLayoutRow);
            return textViewText2;
        }
    }
}
