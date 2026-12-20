package com.raspsu.app.p000ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/* JADX INFO: loaded from: classes.dex */
public final class Glyphs {
    public static final String ABOUT = "about";
    public static final String CHECK = "check";
    public static final String DASHBOARD = "dashboard";
    public static final String DEVICE = "device";
    public static final String MODULES = "modules";
    private static final RectF RECT = new RectF();
    public static final String ROOT = "root";
    public static final String SETTINGS = "settings";

    private Glyphs() {
    }

    public static void draw(Canvas canvas, String str, Paint paint, int i) {
        Paint.Style style = paint.getStyle();
        int color = paint.getColor();
        paint.setColor(i);
        if (CHECK.equals(str)) {
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawLine(5.0f, 12.6f, 10.0f, 17.2f, paint);
            canvas.drawLine(10.0f, 17.2f, 19.0f, 7.2f, paint);
        } else if (DASHBOARD.equals(str)) {
            paint.setStyle(Paint.Style.STROKE);
            RECT.set(2.6f, 2.6f, 10.4f, 10.4f);
            canvas.drawRoundRect(RECT, 2.4f, 2.4f, paint);
            RECT.set(13.6f, 2.6f, 21.4f, 10.4f);
            canvas.drawRoundRect(RECT, 2.4f, 2.4f, paint);
            RECT.set(2.6f, 13.6f, 10.4f, 21.4f);
            canvas.drawRoundRect(RECT, 2.4f, 2.4f, paint);
            RECT.set(13.6f, 13.6f, 21.4f, 21.4f);
            canvas.drawRoundRect(RECT, 2.4f, 2.4f, paint);
        } else if (DEVICE.equals(str)) {
            paint.setStyle(Paint.Style.STROKE);
            RECT.set(2.2f, 6.6f, 21.8f, 17.4f);
            canvas.drawRoundRect(RECT, 4.8f, 4.8f, paint);
            canvas.drawCircle(8.4f, 12.0f, 2.4f, paint);
            canvas.drawCircle(15.6f, 12.0f, 2.4f, paint);
            canvas.drawLine(10.8f, 12.0f, 13.2f, 12.0f, paint);
            canvas.drawLine(4.2f, 6.6f, 2.6f, 4.4f, paint);
            canvas.drawLine(19.8f, 6.6f, 21.4f, 4.4f, paint);
        } else if (MODULES.equals(str)) {
            paint.setStyle(Paint.Style.STROKE);
            RECT.set(6.0f, 6.0f, 18.0f, 18.0f);
            canvas.drawRoundRect(RECT, 2.2f, 2.2f, paint);
            RECT.set(9.5f, 9.5f, 14.5f, 14.5f);
            canvas.drawRoundRect(RECT, 1.2f, 1.2f, paint);
            canvas.drawLine(9.0f, 3.0f, 9.0f, 6.0f, paint);
            canvas.drawLine(15.0f, 3.0f, 15.0f, 6.0f, paint);
            canvas.drawLine(9.0f, 18.0f, 9.0f, 21.0f, paint);
            canvas.drawLine(15.0f, 18.0f, 15.0f, 21.0f, paint);
            canvas.drawLine(3.0f, 9.0f, 6.0f, 9.0f, paint);
            canvas.drawLine(3.0f, 15.0f, 6.0f, 15.0f, paint);
            canvas.drawLine(18.0f, 9.0f, 21.0f, 9.0f, paint);
            canvas.drawLine(18.0f, 15.0f, 21.0f, 15.0f, paint);
        } else if (SETTINGS.equals(str)) {
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawLine(3.0f, 6.6f, 21.0f, 6.6f, paint);
            canvas.drawLine(3.0f, 12.0f, 21.0f, 12.0f, paint);
            canvas.drawLine(3.0f, 17.4f, 21.0f, 17.4f, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(8.2f, 6.6f, 2.3f, paint);
            canvas.drawCircle(15.8f, 12.0f, 2.3f, paint);
            canvas.drawCircle(10.4f, 17.4f, 2.3f, paint);
        } else if (ABOUT.equals(str)) {
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawCircle(12.0f, 12.0f, 9.2f, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(12.0f, 7.9f, 1.25f, paint);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawLine(12.0f, 11.2f, 12.0f, 16.6f, paint);
        } else if (ROOT.equals(str)) {
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawCircle(8.2f, 12.0f, 4.6f, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(8.2f, 12.0f, 1.5f, paint);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawLine(12.8f, 12.0f, 21.2f, 12.0f, paint);
            canvas.drawLine(17.4f, 12.0f, 17.4f, 15.2f, paint);
            canvas.drawLine(20.2f, 12.0f, 20.2f, 14.4f, paint);
        } else {
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawCircle(12.0f, 12.0f, 8.5f, paint);
        }
        paint.setStyle(style);
        paint.setColor(color);
    }
}
