package com.raspsu.app.p000ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final class StatusPill extends View {
    private final Paint dotPaint;
    private final float dotR;
    private final Paint fillPaint;
    private final float gap;
    private String label;
    private final float padH;
    private final float pillHeight;
    private final RectF rect;
    private final Paint strokePaint;
    private final Paint textPaint;

    public StatusPill(Context context) {
        super(context);
        this.label = "";
        this.fillPaint = new Paint(1);
        this.strokePaint = new Paint(1);
        this.dotPaint = new Paint(1);
        this.textPaint = new Paint(1);
        this.rect = new RectF();
        this.padH = C0035Ui.m6dp(context, 10.0f);
        this.dotR = C0035Ui.m6dp(context, 3.5f);
        this.gap = C0035Ui.m6dp(context, 6.0f);
        this.pillHeight = C0035Ui.m6dp(context, 26.0f);
        this.textPaint.setTypeface(C0035Ui.semibold(context));
        this.textPaint.setTextSize(C0035Ui.m11sp(context, 11.0f));
        this.textPaint.setLetterSpacing(0.03f);
        this.strokePaint.setStyle(Paint.Style.STROKE);
        this.strokePaint.setStrokeWidth(Math.max(1.0f, C0035Ui.m6dp(context, 1.0f)));
        applyTone(Palette.NEUTRAL);
        setImportantForAccessibility(2);
    }

    public void set(String str, int i) {
        if (str == null) {
            str = "";
        }
        boolean zEquals = str.equals(this.label);
        this.label = str;
        applyTone(i);
        if (!zEquals) {
            requestLayout();
        }
        invalidate();
    }

    private void applyTone(int i) {
        this.fillPaint.setColor(Palette.alpha(i, 0.14f));
        this.strokePaint.setColor(Palette.alpha(i, 0.42f));
        this.dotPaint.setColor(i);
        this.textPaint.setColor(i);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(resolveSize(Math.round((this.padH * 2.0f) + (this.dotR * 2.0f) + this.gap + this.textPaint.measureText(this.label)), i), resolveSize(Math.round(this.pillHeight), i2));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float f = height * 0.5f;
        this.rect.set(0.0f, 0.0f, width, height);
        canvas.drawRoundRect(this.rect, f, f, this.fillPaint);
        canvas.drawRoundRect(this.rect, f, f, this.strokePaint);
        float f2 = this.padH + this.dotR;
        canvas.drawCircle(f2, f, this.dotR, this.dotPaint);
        if (!this.label.isEmpty()) {
            Paint.FontMetrics fontMetrics = this.textPaint.getFontMetrics();
            canvas.drawText(this.label, f2 + this.dotR + this.gap, f - ((fontMetrics.ascent + fontMetrics.descent) * 0.5f), this.textPaint);
        }
    }
}
