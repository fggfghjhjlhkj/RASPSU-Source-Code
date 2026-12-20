package com.raspsu.app.p000ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final class GaugeView extends View {
    private final float barHeight;
    private final Paint fillPaint;
    private float fraction;
    private final RectF rect;
    private final Paint trackPaint;

    public GaugeView(Context context) {
        super(context);
        this.fraction = 0.0f;
        this.trackPaint = new Paint(1);
        this.fillPaint = new Paint(1);
        this.rect = new RectF();
        this.barHeight = C0035Ui.m6dp(context, 10.0f);
        this.trackPaint.setColor(Palette.alpha(Palette.TEXT_FAINT, 0.2f));
        this.fillPaint.setAntiAlias(true);
        setImportantForAccessibility(2);
    }

    public void setFraction(float f) {
        float fMax = Math.max(0.0f, Math.min(1.0f, f));
        if (Math.abs(fMax - this.fraction) > 5.0E-4f) {
            this.fraction = fMax;
            invalidate();
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(getDefaultSize(getSuggestedMinimumWidth(), i), resolveSize(Math.round(this.barHeight), i2));
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        this.fillPaint.setShader(new LinearGradient(0.0f, 0.0f, Math.max(1, i), 0.0f, new int[]{Palette.ACCENT_DEEP, Palette.ACCENT, Palette.ACCENT_BRIGHT}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        float f = 0.5f * height;
        this.rect.set(0.0f, 0.0f, width, height);
        canvas.drawRoundRect(this.rect, f, f, this.trackPaint);
        if (this.fraction <= 0.0f) {
            return;
        }
        float fMax = Math.max(height, this.fraction * width);
        if (fMax <= width) {
            width = fMax;
        }
        this.rect.set(0.0f, 0.0f, width, height);
        canvas.drawRoundRect(this.rect, f, f, this.fillPaint);
    }
}
