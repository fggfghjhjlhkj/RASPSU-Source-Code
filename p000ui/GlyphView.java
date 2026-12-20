package com.raspsu.app.p000ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final class GlyphView extends View {
    private int color;
    private String icon;
    private final Paint paint;
    private float sizeDp;

    public GlyphView(Context context) {
        super(context);
        this.icon = Glyphs.DASHBOARD;
        this.color = Palette.TEXT_DIM;
        this.sizeDp = 22.0f;
        this.paint = new Paint(1);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
        this.paint.setStrokeWidth(1.9f);
        setImportantForAccessibility(2);
    }

    public void setIcon(String str) {
        if (str != null && !str.equals(this.icon)) {
            this.icon = str;
            invalidate();
        }
    }

    public void setColor(int i) {
        if (i != this.color) {
            this.color = i;
            invalidate();
        }
    }

    public void setIconSizeDp(float f) {
        if (f != this.sizeDp) {
            this.sizeDp = f;
            requestLayout();
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int iRound = Math.round(C0035Ui.m6dp(getContext(), this.sizeDp));
        setMeasuredDimension(resolveSize(iRound, i), resolveSize(iRound, i2));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        float fMin = Math.min(width, height) / 24.0f;
        canvas.save();
        float f = 24.0f * fMin;
        canvas.translate((width - f) * 0.5f, (height - f) * 0.5f);
        canvas.scale(fMin, fMin);
        Glyphs.draw(canvas, this.icon, this.paint, this.color);
        canvas.restore();
    }
}
