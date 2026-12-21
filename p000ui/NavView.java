package com.raspsu.app.p000ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import com.raspsu.app.BuildInfo;
import com.raspsu.app.C0005R;

/* JADX INFO: loaded from: classes.dex */
public final class NavView extends View {
    private final Paint capsPaint;
    private final float density;
    private final Paint fillPaint;
    private final Paint iconPaint;
    private final RectF[] itemRects;
    private Listener listener;
    private final Bitmap mark;
    private final RectF rect;
    private int selected;
    private final Paint strokePaint;
    private final Paint textPaint;
    private boolean vertical;
    public static final String[] LABELS = {"dashbord", Glyphs.DEVICE, Glyphs.MODULES, "setings", Glyphs.ABOUT, Glyphs.ROOT};
    private static final String[] ICONS = {Glyphs.DASHBOARD, Glyphs.DEVICE, Glyphs.MODULES, Glyphs.SETTINGS, Glyphs.ABOUT, Glyphs.ROOT};

    public interface Listener {
        void onNavigate(int i);
    }

    public NavView(Context context) {
        Bitmap bitmapDecodeResource;
        super(context);
        this.fillPaint = new Paint(1);
        this.strokePaint = new Paint(1);
        this.textPaint = new Paint(1);
        this.capsPaint = new Paint(1);
        this.iconPaint = new Paint(1);
        this.rect = new RectF();
        this.itemRects = new RectF[]{new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
        this.vertical = true;
        this.density = context.getResources().getDisplayMetrics().density;
        this.strokePaint.setStyle(Paint.Style.STROKE);
        this.strokePaint.setStrokeWidth(Math.max(1.0f, C0035Ui.m6dp(context, 1.0f)));
        this.iconPaint.setStyle(Paint.Style.STROKE);
        this.iconPaint.setStrokeCap(Paint.Cap.ROUND);
        this.iconPaint.setStrokeJoin(Paint.Join.ROUND);
        this.textPaint.setTypeface(C0035Ui.semibold(context));
        this.capsPaint.setTypeface(C0035Ui.semibold(context));
        try {
            bitmapDecodeResource = BitmapFactory.decodeResource(context.getResources(), C0005R.drawable.raspsu_mark);
        } catch (Throwable th) {
            bitmapDecodeResource = null;
        }
        this.mark = bitmapDecodeResource;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setVertical(boolean z) {
        if (this.vertical != z) {
            this.vertical = z;
            invalidate();
        }
    }

    public void setSelected(int i) {
        int iMax = Math.max(0, Math.min(LABELS.length - 1, i));
        if (this.selected != iMax) {
            this.selected = iMax;
            invalidate();
        }
    }

    public int getSelected() {
        return this.selected;
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(resolveSize(Math.round(C0035Ui.m6dp(getContext(), this.vertical ? 206.0f : 400.0f)), i), resolveSize(Math.round(C0035Ui.m6dp(getContext(), this.vertical ? 452.0f : 68.0f)), i2));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        float fM6dp = C0035Ui.m6dp(getContext(), 8.0f);
        this.rect.set(0.0f, 0.0f, width, height);
        this.fillPaint.setColor(Palette.NAV_BG);
        canvas.drawRoundRect(this.rect, fM6dp, fM6dp, this.fillPaint);
        this.strokePaint.setColor(Palette.STROKE_SOFT);
        canvas.drawRoundRect(this.rect, fM6dp, fM6dp, this.strokePaint);
        if (this.vertical) {
            drawVertical(canvas, width, height);
        } else {
            drawHorizontal(canvas, width, height);
        }
    }

    private void drawVertical(Canvas canvas, float f, float f2) {
        char c;
        Context context = getContext();
        float fM6dp = C0035Ui.m6dp(context, 78.0f);
        float fM6dp2 = C0035Ui.m6dp(context, 36.0f);
        float fM6dp3 = C0035Ui.m6dp(context, 18.0f);
        if (this.mark != null && !this.mark.isRecycled()) {
            float f3 = fM6dp * 0.5f;
            float f4 = fM6dp2 * 0.5f;
            this.rect.set(fM6dp3, f3 - f4, fM6dp3 + fM6dp2, f3 + f4);
            canvas.drawBitmap(this.mark, (Rect) null, this.rect, (Paint) null);
        }
        float fM6dp4 = fM6dp3 + fM6dp2 + C0035Ui.m6dp(context, 10.0f);
        this.textPaint.setTextAlign(Paint.Align.LEFT);
        this.textPaint.setTextSize(C0035Ui.m11sp(context, 16.0f));
        this.textPaint.setLetterSpacing(0.02f);
        this.textPaint.setColor(Palette.TEXT);
        float fM6dp5 = (fM6dp * 0.5f) - C0035Ui.m6dp(context, 2.0f);
        canvas.drawText(BuildInfo.APP_NAME, fM6dp4, fM6dp5, this.textPaint);
        this.capsPaint.setTextAlign(Paint.Align.LEFT);
        this.capsPaint.setTextSize(C0035Ui.m11sp(context, 10.0f));
        this.capsPaint.setLetterSpacing(0.01f);
        this.capsPaint.setColor(Palette.TEXT_FAINT);
        canvas.drawText("Kernel research suite", fM6dp4, fM6dp5 + C0035Ui.m6dp(context, 13.0f), this.capsPaint);
        float fM6dp6 = C0035Ui.m6dp(context, 30.0f);
        float fM6dp7 = C0035Ui.m6dp(context, 5.0f);
        float fM6dp8 = (((f2 - fM6dp) - fM6dp6) - (5.0f * fM6dp7)) / 6.0f;
        if (fM6dp8 < C0035Ui.m6dp(context, 26.0f)) {
            fM6dp8 = C0035Ui.m6dp(context, 26.0f);
        }
        float fM6dp9 = C0035Ui.m6dp(context, 10.0f);
        float fM6dp10 = f - C0035Ui.m6dp(context, 10.0f);
        float fM6dp11 = C0035Ui.m6dp(context, 20.0f);
        float fM6dp12 = C0035Ui.m6dp(context, 28.0f) + fM6dp9;
        this.textPaint.getFontMetrics();
        this.textPaint.setTextSize(C0035Ui.m11sp(context, 13.5f));
        this.textPaint.setLetterSpacing(0.01f);
        Paint.FontMetrics fontMetrics = this.textPaint.getFontMetrics();
        float fM6dp13 = C0035Ui.m6dp(context, 6.0f);
        int i = 0;
        while (i < LABELS.length) {
            float f5 = (i * (fM6dp8 + fM6dp7)) + fM6dp;
            this.rect.set(fM6dp9, f5, fM6dp10, f5 + fM6dp8);
            this.itemRects[i].set(this.rect);
            float f6 = f5 + (fM6dp8 * 0.5f);
            boolean z = i == this.selected;
            if (z) {
                this.fillPaint.setColor(Palette.alpha(Palette.ACCENT, 0.16f));
                canvas.drawRoundRect(this.rect, fM6dp13, fM6dp13, this.fillPaint);
            }
            int i2 = z ? Palette.ACCENT_BRIGHT : Palette.TEXT_FAINT;
            canvas.save();
            float f7 = fM6dp11 * 0.5f;
            canvas.translate(fM6dp12 - f7, f6 - f7);
            float f8 = fM6dp11 / 24.0f;
            canvas.scale(f8, f8);
            this.iconPaint.setStrokeWidth(2.0f);
            Glyphs.draw(canvas, ICONS[i], this.iconPaint, i2);
            canvas.restore();
            this.textPaint.setColor(z ? Palette.TEXT : Palette.TEXT_DIM);
            Paint.FontMetrics fontMetrics2 = fontMetrics;
            canvas.drawText(LABELS[i], fM6dp9 + C0035Ui.m6dp(context, 48.0f), f6 - ((fontMetrics.ascent + fontMetrics.descent) * 0.5f), this.textPaint);
            if (!z) {
                c = 0;
            } else {
                this.fillPaint.setColor(Palette.ACCENT);
                c = 0;
                canvas.drawCircle(fM6dp10 - C0035Ui.m6dp(context, 16.0f), f6, C0035Ui.m6dp(context, 3.0f), this.fillPaint);
            }
            i++;
            fM6dp = fM6dp;
            fM6dp9 = fM6dp9;
            fontMetrics = fontMetrics2;
        }
        this.capsPaint.setTextAlign(Paint.Align.CENTER);
        this.capsPaint.setTextSize(C0035Ui.m11sp(context, 10.0f));
        this.capsPaint.setLetterSpacing(0.02f);
        this.capsPaint.setColor(Palette.alpha(Palette.TEXT_FAINT, 0.85f));
        canvas.drawText("v1.7.1  ·  diagnostics + root", f * 0.5f, f2 - C0035Ui.m6dp(context, 12.0f), this.capsPaint);
    }

    private void drawHorizontal(Canvas canvas, float f, float f2) {
        float f3;
        Context context = getContext();
        float length = f / LABELS.length;
        float fM6dp = C0035Ui.m6dp(context, 50.0f);
        float fM6dp2 = C0035Ui.m6dp(context, 30.0f);
        float fM6dp3 = C0035Ui.m6dp(context, 8.0f);
        float fM6dp4 = C0035Ui.m6dp(context, 21.0f);
        float fM6dp5 = C0035Ui.m6dp(context, 6.0f);
        this.textPaint.setTextAlign(Paint.Align.CENTER);
        this.textPaint.setTextSize(C0035Ui.m11sp(context, 10.5f));
        this.textPaint.setLetterSpacing(0.02f);
        Paint.FontMetrics fontMetrics = this.textPaint.getFontMetrics();
        int i = 0;
        while (i < LABELS.length) {
            float f4 = i * length;
            this.itemRects[i].set(f4, 0.0f, f4 + length, f2);
            float f5 = f4 + (length * 0.5f);
            float f6 = (fM6dp2 * 0.5f) + fM6dp3;
            boolean z = i == this.selected;
            if (!z) {
                f3 = 0.5f;
            } else {
                f3 = 0.5f;
                float f7 = fM6dp * 0.5f;
                this.rect.set(f5 - f7, fM6dp3, f5 + f7, fM6dp3 + fM6dp2);
                this.fillPaint.setColor(Palette.alpha(Palette.ACCENT, 0.16f));
                canvas.drawRoundRect(this.rect, fM6dp5, fM6dp5, this.fillPaint);
            }
            canvas.save();
            float f8 = fM6dp4 * f3;
            canvas.translate(f5 - f8, f6 - f8);
            float f9 = fM6dp4 / 24.0f;
            canvas.scale(f9, f9);
            this.iconPaint.setStrokeWidth(2.0f);
            Glyphs.draw(canvas, ICONS[i], this.iconPaint, z ? Palette.ACCENT_BRIGHT : Palette.TEXT_FAINT);
            canvas.restore();
            this.textPaint.setColor(z ? Palette.TEXT : Palette.TEXT_DIM);
            float fM6dp6 = fM6dp3 + fM6dp2 + C0035Ui.m6dp(context, 15.0f);
            if (fM6dp6 > (f2 - C0035Ui.m6dp(context, 2.0f)) - fontMetrics.descent) {
                fM6dp6 = (f2 - C0035Ui.m6dp(context, 3.0f)) - fontMetrics.descent;
            }
            canvas.drawText(LABELS[i], f5, fM6dp6, this.textPaint);
            i++;
            fM6dp = fM6dp;
            length = length;
        }
    }

    private int indexAt(float f, float f2) {
        for (int i = 0; i < this.itemRects.length; i++) {
            if (this.itemRects[i].contains(f, f2)) {
                return i;
            }
        }
        return -1;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case 0:
                setPressed(true);
                break;
            case 1:
                setPressed(false);
                if (motionEvent.getX() >= 0.0f && motionEvent.getX() <= getWidth() && motionEvent.getY() >= 0.0f && motionEvent.getY() <= getHeight()) {
                    performClick();
                    int iIndexAt = indexAt(motionEvent.getX(), motionEvent.getY());
                    if (iIndexAt >= 0 && iIndexAt != this.selected) {
                        this.selected = iIndexAt;
                        invalidate();
                        if (this.listener != null) {
                            this.listener.onNavigate(iIndexAt);
                        }
                    }
                }
                break;
            case 3:
                setPressed(false);
                break;
        }
        return true;
    }

    @Override // android.view.View
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
