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
public final class SwitchView extends View {
    private ValueAnimator animator;
    private boolean checked;
    private final int colorKnobOff;
    private final int colorKnobOn;
    private final int colorOffTrack;
    private final int colorOnTrack;
    private final float inset;
    private final Paint knobPaint;
    private OnCheckedChangeListener listener;
    private float progress;
    private final RectF rect;
    private final float trackHeight;
    private final Paint trackPaint;
    private final float trackWidth;

    public interface OnCheckedChangeListener {
        void onCheckedChanged(SwitchView switchView, boolean z);
    }

    public SwitchView(Context context) {
        super(context);
        this.trackPaint = new Paint(1);
        this.knobPaint = new Paint(1);
        this.rect = new RectF();
        this.trackWidth = C0035Ui.m6dp(context, 46.0f);
        this.trackHeight = C0035Ui.m6dp(context, 26.0f);
        this.inset = C0035Ui.m6dp(context, 3.0f);
        this.colorOffTrack = Palette.mix(Palette.SURFACE_HIGH, Palette.STROKE, 0.45f);
        this.colorOnTrack = Palette.ACCENT;
        this.colorKnobOff = Palette.TEXT_DIM;
        this.colorKnobOn = -1;
        setClickable(true);
        setFocusable(true);
    }

    public boolean isChecked() {
        return this.checked;
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener onCheckedChangeListener) {
        this.listener = onCheckedChangeListener;
    }

    public void setChecked(boolean z, boolean z2) {
        float f = z ? 1.0f : 0.0f;
        if (this.checked == z) {
            if (this.animator != null) {
                this.animator.cancel();
                this.animator = null;
            }
            this.progress = f;
            invalidate();
            return;
        }
        this.checked = z;
        if (this.animator != null) {
            this.animator.cancel();
            this.animator = null;
        }
        if (z2 && isLaidOut()) {
            this.animator = ValueAnimator.ofFloat(this.progress, f);
            this.animator.setDuration(170L);
            this.animator.setInterpolator(new DecelerateInterpolator());
            this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.raspsu.app.ui.SwitchView.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    SwitchView.this.progress = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    SwitchView.this.invalidate();
                }
            });
            this.animator.start();
            return;
        }
        this.progress = f;
        invalidate();
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        super.setEnabled(z);
        setAlpha(z ? 1.0f : 0.42f);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(resolveSize(Math.round(this.trackWidth), i), resolveSize(Math.round(this.trackHeight), i2));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        float f = height * 0.5f;
        this.rect.set(0.0f, 0.0f, width, height);
        this.trackPaint.setColor(Palette.mix(this.colorOffTrack, this.colorOnTrack, this.progress));
        canvas.drawRoundRect(this.rect, f, f, this.trackPaint);
        float fMax = Math.max(1.0f, (height - (this.inset * 2.0f)) * 0.5f);
        float f2 = this.inset + fMax + (((width - (this.inset * 2.0f)) - (2.0f * fMax)) * this.progress);
        this.knobPaint.setColor(Palette.mix(this.colorKnobOff, this.colorKnobOn, this.progress));
        canvas.drawCircle(f2, f, fMax, this.knobPaint);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (!isEnabled()) {
            return false;
        }
        switch (motionEvent.getActionMasked()) {
            case 0:
                setPressed(true);
                return true;
            case 1:
                setPressed(false);
                if (motionEvent.getX() >= 0.0f && motionEvent.getX() <= getWidth() && motionEvent.getY() >= 0.0f && motionEvent.getY() <= getHeight()) {
                    performClick();
                }
                return true;
            case 2:
                return true;
            case 3:
                setPressed(false);
                return true;
            default:
                return true;
        }
    }

    @Override // android.view.View
    public boolean performClick() {
        super.performClick();
        boolean z = !this.checked;
        setChecked(z, true);
        if (this.listener != null) {
            this.listener.onCheckedChanged(this, z);
        }
        return true;
    }
}
