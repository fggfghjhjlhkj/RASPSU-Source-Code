package com.raspsu.app.p000ui.page;

import com.raspsu.app.core.SessionState;
import com.raspsu.app.settings.SettingsStore;

/* JADX INFO: loaded from: classes.dex */
public interface PageHost {
    void applySettings();

    void exportReport(String str, String str2);

    void navigate(int i);

    boolean probesRunning();

    void requestThemeRecreate();

    void rerunProbes();

    SettingsStore settings();

    SessionState state();
}
