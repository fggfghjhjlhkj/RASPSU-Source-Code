package com.raspsu.app.p000ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import com.raspsu.app.BuildInfo;
import com.raspsu.app.C0005R;

/* JADX INFO: loaded from: classes.dex */
public final class SplashView extends View {
    private final Paint barPaint;
    private final RectF barRect;
    private Shader baseShader;
    private final float density;
    private boolean dismissed;
    private final Paint fillPaint;
    private final Paint footerPaint;
    private final Bitmap mark;
    private boolean running;
    private long startMs;
    private final Paint statusPaint;
    private String statusText;
    private final Paint subPaint;
    private final Runnable ticker;
    private final Paint wordPaint;

    public SplashView(Context context) {
        Bitmap bitmapDecodeResource;
        super(context);
        this.fillPaint = new Paint();
        this.barPaint = new Paint(1);
        this.wordPaint = new Paint(1);
        this.subPaint = new Paint(1);
        this.statusPaint = new Paint(1);
        this.footerPaint = new Paint(1);
        this.barRect = new RectF();
        this.statusText = "Starting";
        this.ticker = new Runnable() { // from class: com.raspsu.app.ui.SplashView.1
            @Override // java.lang.Runnable
            public void run() {
                if (!SplashView.this.running) {
                    return;
                }
                SplashView.this.invalidate();
                SplashView.this.postOnAnimation(this);
            }
        };
        this.density = context.getResources().getDisplayMetrics().density;
        setClickable(true);
        setFocusable(true);
        try {
            bitmapDecodeResource = BitmapFactory.decodeResource(context.getResources(), C0005R.drawable.raspsu_mark);
        } catch (Throwable th) {
            bitmapDecodeResource = null;
        }
        this.mark = bitmapDecodeResource;
        this.barPaint.setColor(Palette.alpha(Palette.ACCENT, 0.96f));
        this.wordPaint.setTypeface(C0035Ui.bold(context));
        this.wordPaint.setTextSize(C0035Ui.m11sp(context, 32.0f));
        this.wordPaint.setLetterSpacing(0.04f);
        this.wordPaint.setTextAlign(Paint.Align.CENTER);
        this.subPaint.setTypeface(C0035Ui.regular(context));
        this.subPaint.setTextSize(C0035Ui.m11sp(context, 12.0f));
        this.subPaint.setLetterSpacing(0.02f);
        this.subPaint.setTextAlign(Paint.Align.CENTER);
        this.statusPaint.setTypeface(C0035Ui.medium(context));
        this.statusPaint.setTextSize(C0035Ui.m11sp(context, 12.5f));
        this.statusPaint.setTextAlign(Paint.Align.CENTER);
        this.footerPaint.setTypeface(C0035Ui.regular(context));
        this.footerPaint.setTextSize(C0035Ui.m11sp(context, 10.5f));
        this.footerPaint.setLetterSpacing(0.02f);
        this.footerPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setStatus(String str) {
        if (str == null) {
            str = "";
        }
        if (!str.equals(this.statusText)) {
            this.statusText = str;
            invalidate();
        }
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!this.dismissed) {
            startTicker();
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        stopTicker();
        super.onDetachedFromWindow();
    }

    private void startTicker() {
        if (this.running) {
            return;
        }
        this.running = true;
        this.startMs = SystemClock.uptimeMillis();
        postOnAnimation(this.ticker);
    }

    private void stopTicker() {
        this.running = false;
        removeCallbacks(this.ticker);
    }

    public void dismiss(final Runnable runnable) {
        if (this.dismissed) {
            if (runnable != null) {
                runnable.run();
            }
        } else {
            this.dismissed = true;
            stopTicker();
            setClickable(false);
            invalidate();
            animate().alpha(0.0f).scaleX(1.03f).scaleY(1.03f).setDuration(320L).setInterpolator(new AccelerateInterpolator()).withEndAction(new Runnable() { // from class: com.raspsu.app.ui.SplashView.2
                @Override // java.lang.Runnable
                public void run() {
                    SplashView.this.setVisibility(8);
                    if (runnable != null) {
                        runnable.run();
                    }
                }
            }).start();
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        if (i <= 0 || i2 <= 0) {
            return;
        }
        this.baseShader = new LinearGradient(0.0f, 0.0f, 0.0f, i2, new int[]{Palette.BG_MID, Palette.BG_BOTTOM}, (float[]) null, Shader.TileMode.CLAMP);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Canvas canvas2;
        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) {
            return;
        }
        if (this.baseShader != null) {
            this.fillPaint.setShader(this.baseShader);
            canvas2 = canvas;
            canvas2.drawRect(0.0f, 0.0f, width, height, this.fillPaint);
            this.fillPaint.setShader(null);
        } else {
            canvas2 = canvas;
            canvas2.drawColor(Palette.BG_BOTTOM);
        }
        float f = width * 0.5f;
        float f2 = height;
        float f3 = f2 * 0.5f;
        float fUptimeMillis = (SystemClock.uptimeMillis() - this.startMs) / 1000.0f;
        float fM6dp = C0035Ui.m6dp(getContext(), 112.0f);
        float f4 = 0.3f * f2;
        if (fM6dp > f4) {
            fM6dp = f4;
        }
        float fM6dp2 = f3 - C0035Ui.m6dp(getContext(), 86.0f);
        if (this.mark != null && !this.mark.isRecycled()) {
            float f5 = fM6dp * 0.5f;
            this.barRect.set(f - f5, fM6dp2 - f5, f + f5, fM6dp2 + f5);
            canvas2.drawBitmap(this.mark, (Rect) null, this.barRect, (Paint) null);
        }
        this.wordPaint.setColor(Palette.TEXT);
        float fM6dp3 = f3 - C0035Ui.m6dp(getContext(), 4.0f);
        canvas2.drawText(BuildInfo.APP_NAME, (this.wordPaint.getLetterSpacing() * this.wordPaint.getTextSize() * 0.5f) + f, fM6dp3, this.wordPaint);
        this.subPaint.setColor(Palette.TEXT_FAINT);
        canvas2.drawText("Kernel research suite", (this.subPaint.getLetterSpacing() * this.subPaint.getTextSize() * 0.5f) + f, fM6dp3 + C0035Ui.m6dp(getContext(), 22.0f), this.subPaint);
        float fM6dp4 = C0035Ui.m6dp(getContext(), 224.0f);
        float fM6dp5 = C0035Ui.m6dp(getContext(), 4.0f);
        float fM6dp6 = C0035Ui.m6dp(getContext(), 46.0f) + f3;
        float f6 = fM6dp4 * 0.5f;
        float f7 = f - f6;
        float f8 = fM6dp5 * 0.5f;
        float f9 = fM6dp6 - f8;
        float f10 = fM6dp6 + f8;
        this.barRect.set(f7, f9, f6 + f, f10);
        this.barPaint.setColor(Palette.alpha(Palette.TEXT_FAINT, 0.2f));
        canvas2.drawRoundRect(this.barRect, f8, f8, this.barPaint);
        float f11 = 0.34f * fM6dp4;
        float f12 = (fUptimeMillis * 0.62f) % 2.0f;
        if (f12 >= 1.0f) {
            f12 = 2.0f - f12;
        }
        float f13 = f7 + ((fM6dp4 - f11) * f12);
        this.barRect.set(f13, f9, f11 + f13, f10);
        this.barPaint.setColor(Palette.alpha(Palette.ACCENT, 0.96f));
        canvas2.drawRoundRect(this.barRect, f8, f8, this.barPaint);
        this.statusPaint.setColor(Palette.TEXT_DIM);
        canvas2.drawText(this.statusText, f, f3 + C0035Ui.m6dp(getContext(), 72.0f), this.statusPaint);
        this.footerPaint.setColor(Palette.alpha(Palette.TEXT_FAINT, 0.85f));
        canvas2.drawText("arm64-v8a  ·  diagnostics + root", f, f2 - C0035Ui.m6dp(getContext(), 20.0f), this.footerPaint);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return true;
    }
}
