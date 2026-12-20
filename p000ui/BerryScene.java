package com.raspsu.app.p000ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Choreographer;
import android.view.View;
import com.raspsu.app.C0005R;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/* JADX INFO: loaded from: classes.dex */
public final class BerryScene {
    private static final float FALL_BOTTOM = 1.15f;
    private static final float FALL_TOP = -0.15f;
    private final BerryBackdropView back;
    private boolean configured;
    private final float density;
    private boolean destroyed;
    private final BerryOverlayView front;
    private long lastFrameNs;
    private boolean running;
    private final Bitmap[] sprites = new Bitmap[3];
    private final List<Berry> background = new ArrayList();
    private final List<Berry> foreground = new ArrayList();
    private final Random rng = new Random(1380012880);
    private final Paint bitmapPaint = new Paint(6);
    private boolean enabled = true;
    private int level = 1;
    private boolean foregroundEnabled = true;
    private final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() { // from class: com.raspsu.app.ui.BerryScene.1
        @Override // android.view.Choreographer.FrameCallback
        public void doFrame(long j) {
            if (!BerryScene.this.running) {
                return;
            }
            float fMin = BerryScene.this.lastFrameNs == 0 ? 0.0f : Math.min(0.066f, (j - BerryScene.this.lastFrameNs) / 1.0E9f);
            BerryScene.this.lastFrameNs = j;
            BerryScene.this.advance(BerryScene.this.background, fMin);
            BerryScene.this.advance(BerryScene.this.foreground, fMin);
            BerryScene.this.back.invalidate();
            if (BerryScene.this.foregroundEnabled && !BerryScene.this.foreground.isEmpty()) {
                BerryScene.this.front.invalidate();
            }
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    private static final class Berry {
        float alpha;
        float rot;
        float sizeDp;
        float speed;
        float spin;
        int variant;

        /* JADX INFO: renamed from: x */
        float f5x;

        /* JADX INFO: renamed from: y */
        float f6y;

        private Berry() {
        }
    }

    public BerryScene(Context context) {
        this.density = context.getResources().getDisplayMetrics().density;
        int[] iArr = {C0005R.drawable.berry_deep, C0005R.drawable.berry_pink, C0005R.drawable.berry_bright};
        for (int i = 0; i < 3; i++) {
            try {
                this.sprites[i] = BitmapFactory.decodeResource(context.getResources(), iArr[i]);
            } catch (Throwable th) {
                this.sprites[i] = null;
            }
        }
        this.back = new BerryBackdropView(context);
        this.front = new BerryOverlayView(context);
        this.front.setVisibility(8);
    }

    public View backgroundLayer() {
        return this.back;
    }

    public View foregroundLayer() {
        return this.front;
    }

    public void configure(boolean z, int i, boolean z2) {
        int iMax = Math.max(0, Math.min(2, i));
        boolean z3 = z2 && z;
        if (this.configured && this.enabled == z && this.level == iMax && this.foregroundEnabled == z3) {
            return;
        }
        this.enabled = z;
        this.level = iMax;
        this.foregroundEnabled = z3;
        this.configured = true;
        rebuildField();
        this.back.invalidate();
        this.front.setVisibility((!z3 || this.foreground.isEmpty()) ? 8 : 0);
        this.front.invalidate();
        if (!z) {
            stop();
        }
    }

    private void rebuildField() {
        int i;
        int i2;
        this.background.clear();
        this.foreground.clear();
        if (!this.enabled) {
            return;
        }
        switch (this.level) {
            case 0:
                i = 8;
                i2 = 2;
                break;
            case 1:
            default:
                i = 16;
                i2 = 4;
                break;
            case 2:
                i = 26;
                i2 = 6;
                break;
        }
        for (int i3 = 0; i3 < i; i3++) {
            this.background.add(randomBerry(false));
        }
        if (this.foregroundEnabled) {
            for (int i4 = 0; i4 < i2; i4++) {
                this.foreground.add(randomBerry(true));
            }
        }
    }

    private Berry randomBerry(boolean z) {
        Berry berry = new Berry();
        berry.variant = this.rng.nextInt(3);
        if (z) {
            berry.sizeDp = (this.rng.nextFloat() * 72.0f) + 78.0f;
            berry.speed = (this.rng.nextFloat() * 0.045f) + 0.04f;
            berry.alpha = (this.rng.nextFloat() * 0.065f) + 0.055f;
            berry.spin = (this.rng.nextFloat() - 0.5f) * 44.0f;
            berry.f5x = (this.rng.nextFloat() * 1.04f) - 0.02f;
        } else {
            berry.sizeDp = (this.rng.nextFloat() * 44.0f) + 20.0f;
            berry.speed = (this.rng.nextFloat() * 0.042f) + 0.016f;
            berry.alpha = (this.rng.nextFloat() * 0.3f) + 0.2f;
            berry.spin = (this.rng.nextFloat() - 0.5f) * 56.0f;
            berry.f5x = this.rng.nextFloat();
        }
        berry.f6y = (this.rng.nextFloat() * 1.2f) - 0.1f;
        berry.rot = this.rng.nextFloat() * 360.0f;
        return berry;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void advance(List<Berry> list, float f) {
        if (f <= 0.0f) {
            return;
        }
        int size = list.size();
        for (int i = 0; i < size; i++) {
            Berry berry = list.get(i);
            berry.f6y += berry.speed * f;
            berry.rot += berry.spin * f;
            if (berry.rot >= 360.0f) {
                berry.rot -= 360.0f;
            } else if (berry.rot < 0.0f) {
                berry.rot += 360.0f;
            }
            if (berry.f6y > FALL_BOTTOM) {
                berry.f6y = FALL_TOP - (this.rng.nextFloat() * 0.1f);
                berry.f5x = (this.rng.nextFloat() * 1.06f) - 0.03f;
                berry.variant = this.rng.nextInt(3);
            }
        }
    }

    public void start() {
        if (this.destroyed || !this.enabled || this.running) {
            return;
        }
        this.running = true;
        this.lastFrameNs = 0L;
        Choreographer.getInstance().postFrameCallback(this.frameCallback);
    }

    public void stop() {
        if (!this.running) {
            return;
        }
        this.running = false;
        Choreographer.getInstance().removeFrameCallback(this.frameCallback);
    }

    public boolean isRunning() {
        return this.running;
    }

    public void destroy() {
        this.destroyed = true;
        stop();
        this.back.release();
        this.front.setVisibility(8);
        for (int i = 0; i < this.sprites.length; i++) {
            if (this.sprites[i] != null) {
                this.sprites[i].recycle();
                this.sprites[i] = null;
            }
        }
        this.background.clear();
        this.foreground.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawList(Canvas canvas, List<Berry> list, float f, float f2) {
        int size = list.size();
        for (int i = 0; i < size; i++) {
            Berry berry = list.get(i);
            Bitmap bitmap = this.sprites[berry.variant];
            if (bitmap != null && !bitmap.isRecycled()) {
                float width = (berry.sizeDp * this.density) / bitmap.getWidth();
                this.bitmapPaint.setAlpha(Math.round(Math.max(0.0f, Math.min(1.0f, berry.alpha)) * 255.0f));
                canvas.save();
                canvas.translate(berry.f5x * f, berry.f6y * f2);
                canvas.rotate(berry.rot);
                canvas.scale(width, width);
                canvas.drawBitmap(bitmap, (-bitmap.getWidth()) * 0.5f, (-bitmap.getHeight()) * 0.5f, this.bitmapPaint);
                canvas.restore();
            }
        }
    }

    private final class BerryBackdropView extends View {
        BerryBackdropView(Context context) {
            super(context);
            setImportantForAccessibility(2);
        }

        void release() {
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            int width = getWidth();
            int height = getHeight();
            if (width == 0 || height == 0 || BerryScene.this.destroyed) {
                return;
            }
            canvas.drawColor(Palette.BG_BOTTOM);
            if (BerryScene.this.enabled && !BerryScene.this.background.isEmpty()) {
                BerryScene.this.drawList(canvas, BerryScene.this.background, width, height);
            }
        }
    }

    private final class BerryOverlayView extends View {
        BerryOverlayView(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(2);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            int width = getWidth();
            int height = getHeight();
            if (width == 0 || height == 0 || BerryScene.this.destroyed || !BerryScene.this.foregroundEnabled) {
                return;
            }
            BerryScene.this.drawList(canvas, BerryScene.this.foreground, width, height);
        }
    }
}
