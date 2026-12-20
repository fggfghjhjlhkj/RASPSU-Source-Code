package com.raspsu.app.p000ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/* JADX INFO: loaded from: classes.dex */
public final class SegmentedControl extends View {
    private final Paint activeFill;
    private final Paint activeStroke;
    private ValueAnimator animator;
    private final Paint containerFill;
    private final Paint containerStroke;
    private final float heightPx;
    private float indicator;
    private final Paint labelPaint;
    private OnSegmentSelectedListener listener;
    private String[] options;
    private final float pad;
    private final float radius;
    private final RectF rect;
    private final float segRadius;
    private int selected;

    public interface OnSegmentSelectedListener {
        void onSelected(int i);
    }

    public SegmentedControl(Context context) {
        super(context);
        this.options = new String[0];
        this.containerFill = new Paint(1);
        this.containerStroke = new Paint(1);
        this.activeFill = new Paint(1);
        this.activeStroke = new Paint(1);
        this.labelPaint = new Paint(1);
        this.rect = new RectF();
        this.heightPx = C0035Ui.m6dp(context, 42.0f);
        this.pad = C0035Ui.m6dp(context, 3.0f);
        this.radius = C0035Ui.m6dp(context, 14.0f);
        this.segRadius = C0035Ui.m6dp(context, 11.0f);
        this.containerFill.setColor(Palette.alpha(Palette.CONSOLE_BG, 0.82f));
        this.containerStroke.setStyle(Paint.Style.STROKE);
        this.containerStroke.setStrokeWidth(Math.max(1.0f, C0035Ui.m6dp(context, 1.0f)));
        this.containerStroke.setColor(Palette.alpha(Palette.STROKE_SOFT, 0.95f));
        this.activeFill.setColor(Palette.alpha(Palette.ACCENT, 0.2f));
        this.activeStroke.setStyle(Paint.Style.STROKE);
        this.activeStroke.setStrokeWidth(Math.max(1.0f, C0035Ui.m6dp(context, 1.0f)));
        this.activeStroke.setColor(Palette.alpha(Palette.ACCENT, 0.68f));
        this.labelPaint.setTypeface(C0035Ui.semibold(context));
        this.labelPaint.setTextSize(C0035Ui.m11sp(context, 12.0f));
        this.labelPaint.setLetterSpacing(0.01f);
        this.labelPaint.setTextAlign(Paint.Align.CENTER);
        setClickable(true);
        setFocusable(true);
    }

    public void setOptions(String[] strArr) {
        this.options = strArr == null ? new String[0] : (String[]) strArr.clone();
        this.selected = 0;
        this.indicator = 0.0f;
        requestLayout();
        invalidate();
    }

    public void setOnSegmentSelectedListener(OnSegmentSelectedListener onSegmentSelectedListener) {
        this.listener = onSegmentSelectedListener;
    }

    public int getSelectedIndex() {
        return this.selected;
    }

    public void setSelected(int i, boolean z) {
        if (this.options.length == 0) {
            return;
        }
        int iMax = Math.max(0, Math.min(this.options.length - 1, i));
        this.selected = iMax;
        if (this.animator != null) {
            this.animator.cancel();
            this.animator = null;
        }
        if (z && isLaidOut()) {
            this.animator = ValueAnimator.ofFloat(this.indicator, iMax);
            this.animator.setDuration(170L);
            this.animator.setInterpolator(new DecelerateInterpolator());
            this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.raspsu.app.ui.SegmentedControl.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    SegmentedControl.this.indicator = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    SegmentedControl.this.invalidate();
                }
            });
            this.animator.start();
            return;
        }
        this.indicator = iMax;
        invalidate();
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        super.setEnabled(z);
        setAlpha(z ? 1.0f : 0.42f);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(resolveSize(Math.round(Math.max(1, this.options.length) * C0035Ui.m6dp(getContext(), 92.0f)), i), resolveSize(Math.round(this.heightPx), i2));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        int length = this.options.length;
        if (width > 0.0f && height > 0.0f && length != 0) {
            this.rect.set(0.0f, 0.0f, width, height);
            canvas.drawRoundRect(this.rect, this.radius, this.radius, this.containerFill);
            canvas.drawRoundRect(this.rect, this.radius, this.radius, this.containerStroke);
            float f = width - (this.pad * 2.0f);
            float f2 = height - (this.pad * 2.0f);
            float f3 = f / length;
            float f4 = this.pad + (this.indicator * f3);
            this.rect.set(f4, this.pad, f4 + f3, this.pad + f2);
            canvas.drawRoundRect(this.rect, this.segRadius, this.segRadius, this.activeFill);
            canvas.drawRoundRect(this.rect, this.segRadius, this.segRadius, this.activeStroke);
            Paint.FontMetrics fontMetrics = this.labelPaint.getFontMetrics();
            float f5 = (height * 0.5f) - ((fontMetrics.ascent + fontMetrics.descent) * 0.5f);
            int i = 0;
            while (i < length) {
                this.labelPaint.setColor(i == this.selected ? Palette.TEXT : Palette.TEXT_DIM);
                float f6 = this.pad + ((i + 0.5f) * f3);
                float fM6dp = f3 - C0035Ui.m6dp(getContext(), 8.0f);
                float textSize = this.labelPaint.getTextSize();
                float fMeasureText = this.labelPaint.measureText(this.options[i]);
                if (fMeasureText > fM6dp && fMeasureText > 0.0f) {
                    this.labelPaint.setTextSize((fM6dp / fMeasureText) * textSize);
                    canvas.drawText(this.options[i], f6, f5, this.labelPaint);
                    this.labelPaint.setTextSize(textSize);
                } else {
                    canvas.drawText(this.options[i], f6, f5, this.labelPaint);
                }
                i++;
            }
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (!isEnabled() || this.options.length == 0) {
            return false;
        }
        switch (motionEvent.getActionMasked()) {
            case 0:
                setPressed(true);
                return true;
            case 1:
                setPressed(false);
                float width = getWidth();
                int iMax = Math.max(0, Math.min(this.options.length - 1, (int) ((motionEvent.getX() - this.pad) / Math.max(1.0f, (width - (this.pad * 2.0f)) / this.options.length))));
                if (motionEvent.getX() >= 0.0f && motionEvent.getX() <= width && iMax != this.selected) {
                    performClick();
                    setSelected(iMax, true);
                    if (this.listener != null) {
                        this.listener.onSelected(iMax);
                    }
                }
                return true;
            case 2:
            default:
                return true;
            case 3:
                setPressed(false);
                return true;
        }
    }
}
