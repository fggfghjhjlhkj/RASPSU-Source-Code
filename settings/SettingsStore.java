package com.raspsu.app.settings;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes.dex */
public final class SettingsStore {
    private static final String FILE = "raspsu_settings";
    public static final int INTENSITY_BALANCED = 1;
    public static final int INTENSITY_CINEMATIC = 2;
    public static final int INTENSITY_PERFORMANCE = 0;
    private static final String KEY_AUTO_UPDATE = "auto_update";
    private static final String KEY_BERRIES = "berries_enabled";
    private static final String KEY_FOREGROUND = "foreground_layer";
    private static final String KEY_INTENSITY = "animation_level";
    private static final String KEY_LOG_LEVEL = "log_level";
    private static final String KEY_THEME = "theme";
    public static final int LOG_DEBUG = 1;
    public static final int LOG_ERROR = 4;
    public static final int LOG_INFO = 2;
    public static final int LOG_WARN = 3;
    public static final int THEME_BURGUNDY = 1;
    public static final int THEME_MIDNIGHT = 0;
    public static final int THEME_ROSE = 2;
    private final SharedPreferences prefs;
    public static final String[] THEME_NAMES = {"Graphite", "Slate", "Clay"};
    public static final String[] INTENSITY_NAMES = {"Performance", "Balanced", "Cinematic"};
    public static final String[] LOG_LEVEL_NAMES = {"Debug", "Info", "Warn", "Error"};

    public SettingsStore(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(FILE, 0);
    }

    private int clamp(int i, int i2, int i3) {
        return Math.max(i2, Math.min(i3, i));
    }

    public int theme() {
        return clamp(this.prefs.getInt(KEY_THEME, 0), 0, 2);
    }

    public void setTheme(int i) {
        this.prefs.edit().putInt(KEY_THEME, clamp(i, 0, 2)).apply();
    }

    public boolean berriesEnabled() {
        return this.prefs.getBoolean(KEY_BERRIES, false);
    }

    public void setBerriesEnabled(boolean z) {
        this.prefs.edit().putBoolean(KEY_BERRIES, z).apply();
    }

    public int intensity() {
        return clamp(this.prefs.getInt(KEY_INTENSITY, 1), 0, 2);
    }

    public void setIntensity(int i) {
        this.prefs.edit().putInt(KEY_INTENSITY, clamp(i, 0, 2)).apply();
    }

    public boolean foregroundLayer() {
        return this.prefs.getBoolean(KEY_FOREGROUND, false);
    }

    public void setForegroundLayer(boolean z) {
        this.prefs.edit().putBoolean(KEY_FOREGROUND, z).apply();
    }

    public int logLevel() {
        return clamp(this.prefs.getInt(KEY_LOG_LEVEL, 2), 1, 4);
    }

    public void setLogLevel(int i) {
        this.prefs.edit().putInt(KEY_LOG_LEVEL, clamp(i, 1, 4)).apply();
    }

    public boolean autoUpdate() {
        return this.prefs.getBoolean(KEY_AUTO_UPDATE, true);
    }

    public void setAutoUpdate(boolean z) {
        this.prefs.edit().putBoolean(KEY_AUTO_UPDATE, z).apply();
    }
}
