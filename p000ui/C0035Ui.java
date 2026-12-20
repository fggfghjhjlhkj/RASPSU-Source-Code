package com.raspsu.app.p000ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: renamed from: com.raspsu.app.ui.Ui */
/* JADX INFO: loaded from: classes.dex */
public final class C0035Ui {
    private static Typeface sBold;
    private static Typeface sMedium;
    private static Typeface sRegular;
    private static Typeface sSemiBold;

    private C0035Ui() {
    }

    /* JADX INFO: renamed from: dp */
    public static float m6dp(Context context, float f) {
        return TypedValue.applyDimension(1, f, context.getResources().getDisplayMetrics());
    }

    public static int dpi(Context context, float f) {
        return Math.round(m6dp(context, f));
    }

    /* JADX INFO: renamed from: sp */
    public static float m11sp(Context context, float f) {
        return TypedValue.applyDimension(2, f, context.getResources().getDisplayMetrics());
    }

    public static synchronized Typeface regular(Context context) {
        if (sRegular == null) {
            sRegular = Typeface.create("sans-serif", 0);
        }
        return sRegular;
    }

    public static synchronized Typeface medium(Context context) {
        if (sMedium == null) {
            sMedium = Typeface.create("sans-serif-medium", 0);
        }
        return sMedium;
    }

    public static synchronized Typeface semibold(Context context) {
        if (sSemiBold == null) {
            sSemiBold = Typeface.create("sans-serif-medium", 0);
        }
        return sSemiBold;
    }

    public static synchronized Typeface bold(Context context) {
        if (sBold == null) {
            sBold = Typeface.create("sans-serif", 1);
        }
        return sBold;
    }

    public static TextView text(Context context, CharSequence charSequence, float f, int i, Typeface typeface) {
        TextView textView = new TextView(context);
        textView.setText(charSequence);
        textView.setTextSize(2, f);
        textView.setTextColor(i);
        textView.setTypeface(typeface);
        textView.setIncludeFontPadding(false);
        textView.setLineSpacing(0.0f, 1.18f);
        return textView;
    }

    public static TextView caps(Context context, String str, int i) {
        TextView textViewText = text(context, str, 11.0f, i, semibold(context));
        textViewText.setLetterSpacing(0.02f);
        return textViewText;
    }

    public static GradientDrawable roundRect(int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(f);
        return gradientDrawable;
    }

    public static GradientDrawable roundRect(int i, float f, int i2, float f2) {
        GradientDrawable gradientDrawableRoundRect = roundRect(i, f);
        if (f2 > 0.0f) {
            gradientDrawableRoundRect.setStroke(Math.max(1, Math.round(f2)), i2);
        }
        return gradientDrawableRoundRect;
    }

    public static GradientDrawable oval(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }

    public static GradientDrawable oval(int i, int i2, float f) {
        GradientDrawable gradientDrawableOval = oval(i);
        if (f > 0.0f) {
            gradientDrawableOval.setStroke(Math.max(1, Math.round(f)), i2);
        }
        return gradientDrawableOval;
    }

    public static RippleDrawable ripple(int i, float f, int i2, float f2, int i3) {
        return new RippleDrawable(ColorStateList.valueOf(i3), roundRect(i, f, i2, f2), roundRect(-1, f));
    }

    public static LinearLayout card(Context context) {
        return card(context, 16);
    }

    public static LinearLayout card(Context context, int i) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(roundRect(Palette.SURFACE, m6dp(context, 8.0f), Palette.STROKE_SOFT, m6dp(context, 1.0f)));
        int iDpi = dpi(context, i);
        linearLayout.setPadding(iDpi, iDpi, iDpi, iDpi);
        return linearLayout;
    }

    public static LinearLayout row(Context context) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        return linearLayout;
    }

    public static LinearLayout column(Context context) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        return linearLayout;
    }

    public static View spacer(Context context) {
        View view = new View(context);
        view.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1.0f));
        return view;
    }

    /* JADX INFO: renamed from: lp */
    public static LinearLayout.LayoutParams m7lp(int i, int i2) {
        return new LinearLayout.LayoutParams(i, i2);
    }

    /* JADX INFO: renamed from: lp */
    public static LinearLayout.LayoutParams m8lp(int i, int i2, float f) {
        return new LinearLayout.LayoutParams(i, i2, f);
    }

    /* JADX INFO: renamed from: mp */
    public static LinearLayout.LayoutParams m9mp(Context context, int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dpi(context, i);
        layoutParams.bottomMargin = dpi(context, i2);
        return layoutParams;
    }

    /* JADX INFO: renamed from: ms */
    public static LinearLayout.LayoutParams m10ms(Context context, int i) {
        return m9mp(context, i, 0);
    }

    public static TextView pillButton(Context context, String str, int i, boolean z) {
        return pillButton(context, str, i, z, 16, 12.0f);
    }

    public static TextView compactPillButton(Context context, String str, int i, boolean z) {
        return pillButton(context, str, i, z, 9, 11.5f);
    }

    private static TextView pillButton(Context context, String str, int i, boolean z, int i2, float f) {
        TextView textViewText = text(context, str, f, z ? Palette.ON_ACCENT : i, semibold(context));
        textViewText.setGravity(17);
        textViewText.setLetterSpacing(0.0f);
        float f2 = i2;
        textViewText.setPadding(dpi(context, f2), dpi(context, 8.0f), dpi(context, f2), dpi(context, 8.0f));
        int iAlpha = z ? i : Palette.alpha(i, 0.12f);
        int iAlpha2 = z ? Palette.alpha(i, 0.0f) : Palette.alpha(i, 0.4f);
        if (z) {
            i = -1;
        }
        textViewText.setBackground(ripple(iAlpha, m6dp(context, 6.0f), iAlpha2, z ? 0.0f : m6dp(context, 1.0f), Palette.alpha(i, z ? 0.2f : 0.22f)));
        textViewText.setClickable(true);
        textViewText.setFocusable(true);
        return textViewText;
    }

    public static DisplayMetrics metrics(Context context) {
        return context.getResources().getDisplayMetrics();
    }
}
