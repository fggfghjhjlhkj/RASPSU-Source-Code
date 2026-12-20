package com.raspsu.app.p000ui;

import com.raspsu.app.model.Assessment;

/* JADX INFO: loaded from: classes.dex */
public final class Palette {
    public static int ACCENT;
    public static int ACCENT_BRIGHT;
    public static int ACCENT_DEEP;
    public static int BG_BOTTOM;
    public static int BG_MID;
    public static int BG_TOP;
    public static int CONSOLE_BG;
    public static int DANGER;
    public static int GLOW_ACCENT;
    public static int GLOW_DEEP;
    public static int INFO;
    public static int NAV_BG;
    public static int NEUTRAL;

    /* JADX INFO: renamed from: OK */
    public static int f7OK;
    public static int ON_ACCENT;
    public static int STROKE;
    public static int STROKE_SOFT;
    public static int SURFACE;
    public static int SURFACE_ALT;
    public static int SURFACE_HIGH;
    public static int TEXT;
    public static int TEXT_DIM;
    public static int TEXT_FAINT;
    public static int WARN;
    public static int currentTheme = 0;

    private Palette() {
    }

    public static void apply(int i) {
        currentTheme = i;
        switch (i) {
            case 1:
                BG_TOP = -15657961;
                BG_MID = -15921390;
                BG_BOTTOM = -16184820;
                GLOW_ACCENT = -15592167;
                GLOW_DEEP = -16052977;
                SURFACE = -15131359;
                SURFACE_ALT = -14736343;
                SURFACE_HIGH = -14275534;
                STROKE = -13419967;
                STROKE_SOFT = -14407120;
                ACCENT = -10584157;
                ACCENT_BRIGHT = -7689783;
                ACCENT_DEEP = -12691339;
                ON_ACCENT = -1;
                TEXT = -1446415;
                TEXT_DIM = -6116171;
                TEXT_FAINT = -9471614;
                f7OK = -10966914;
                WARN = -3958194;
                DANGER = -4171174;
                INFO = -8609852;
                NEUTRAL = -6774617;
                CONSOLE_BG = -16118770;
                NAV_BG = -15526375;
                break;
            case 2:
                BG_TOP = -15265008;
                BG_MID = -15593716;
                BG_BOTTOM = -15988216;
                GLOW_ACCENT = -15199217;
                GLOW_DEEP = -15856887;
                SURFACE = -14804715;
                SURFACE_ALT = -14344422;
                SURFACE_HIGH = -13818336;
                STROKE = -12897750;
                STROKE_SOFT = -14015715;
                ACCENT = -5866414;
                ACCENT_BRIGHT = -3563403;
                ACCENT_DEEP = -9547724;
                ON_ACCENT = -1;
                TEXT = -988445;
                TEXT_DIM = -5003366;
                TEXT_FAINT = -8490136;
                f7OK = -10573443;
                WARN = -3694507;
                DANGER = -4039588;
                INFO = -9399368;
                NEUTRAL = -6055280;
                CONSOLE_BG = -15922423;
                NAV_BG = -15330801;
                break;
            default:
                BG_TOP = -15527149;
                BG_MID = -15856114;
                BG_BOTTOM = -16119286;
                GLOW_ACCENT = -15461356;
                GLOW_DEEP = -15921907;
                SURFACE = -15000805;
                SURFACE_ALT = -14606047;
                SURFACE_HIGH = -14145496;
                STROKE = -13355980;
                STROKE_SOFT = -14277082;
                ACCENT = -4958913;
                ACCENT_BRIGHT = -3116710;
                ACCENT_DEEP = -8504789;
                ON_ACCENT = -1;
                TEXT = -1250068;
                TEXT_DIM = -5855578;
                TEXT_FAINT = -9079435;
                f7OK = -10834306;
                WARN = -3696053;
                DANGER = -4041387;
                INFO = -9530433;
                NEUTRAL = -6579301;
                CONSOLE_BG = -15987700;
                NAV_BG = -15395563;
                break;
        }
    }

    public static int alpha(int i, float f) {
        return (i & 16777215) | (Math.round(Math.max(0.0f, Math.min(1.0f, f)) * 255.0f) << 24);
    }

    public static int mix(int i, int i2, float f) {
        float fMax = Math.max(0.0f, Math.min(1.0f, f));
        int i3 = (i >>> 24) & 255;
        int i4 = (i >>> 16) & 255;
        int i5 = (i >>> 8) & 255;
        int i6 = i & 255;
        return Math.round(i6 + (((i2 & 255) - i6) * fMax)) | (Math.round(i3 + ((((i2 >>> 24) & 255) - i3) * fMax)) << 24) | (Math.round(i4 + ((((i2 >>> 16) & 255) - i4) * fMax)) << 16) | (Math.round(i5 + ((((i2 >>> 8) & 255) - i5) * fMax)) << 8);
    }

    public static int tone(Assessment.Tone tone) {
        switch (tone) {
            case OK:
                return f7OK;
            case WARN:
                return WARN;
            case DANGER:
                return DANGER;
            case INFO:
                return INFO;
            default:
                return NEUTRAL;
        }
    }
}
