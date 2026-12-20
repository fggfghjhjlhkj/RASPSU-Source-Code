package com.raspsu.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.raspsu.app.core.CoreNative;
import com.raspsu.app.core.DeviceCollector;
import com.raspsu.app.core.NativeHub;
import com.raspsu.app.core.SessionState;
import com.raspsu.app.diag.LogStore;
import com.raspsu.app.model.Assessment;
import com.raspsu.app.model.DeviceSnapshot;
import com.raspsu.app.p000ui.BerryScene;
import com.raspsu.app.p000ui.C0035Ui;
import com.raspsu.app.p000ui.NavView;
import com.raspsu.app.p000ui.Palette;
import com.raspsu.app.p000ui.SplashView;
import com.raspsu.app.p000ui.page.AboutPage;
import com.raspsu.app.p000ui.page.BasePage;
import com.raspsu.app.p000ui.page.DashboardPage;
import com.raspsu.app.p000ui.page.DevicePage;
import com.raspsu.app.p000ui.page.ModulesPage;
import com.raspsu.app.p000ui.page.PageHost;
import com.raspsu.app.p000ui.page.RootPage;
import com.raspsu.app.p000ui.page.SettingsPage;
import com.raspsu.app.research.CompatibilityEngine;
import com.raspsu.app.settings.SettingsStore;
import com.raspsu.app.update.UpdateManager;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/* JADX INFO: loaded from: classes.dex */
public final class MainActivity extends Activity implements PageHost {
    private static final int PAGE_COUNT = 6;
    private static final int RAIL_MIN_WIDTH_DP = 720;
    private static final long SPLASH_MIN_MS = 950;
    private static final String STATE_PAGE = "raspsu.selectedPage";
    private static final String TAG = "session";
    private static WeakReference<MainActivity> sCurrent;
    private static ExecutorService sExecutor;
    private static boolean sProbesRunning;
    private static int sSelectedPage;
    private static SessionState sState;
    private BerryScene berries;
    private FrameLayout contentHost;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private NavView nav;
    private BasePage[] pages;
    private boolean railLayout;
    private boolean resumed;
    private SettingsStore settings;
    private SplashView splash;
    private boolean splashFinished;
    private long splashShownAt;

    private static synchronized ExecutorService executor() {
        if (sExecutor == null) {
            sExecutor = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: com.raspsu.app.MainActivity.1
                @Override // java.util.concurrent.ThreadFactory
                public Thread newThread(Runnable runnable) {
                    Thread thread = new Thread(runnable, "raspsu-probe");
                    thread.setDaemon(true);
                    return thread;
                }
            });
        }
        return sExecutor;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        int intExtra;
        super.onCreate(bundle);
        sCurrent = new WeakReference<>(this);
        if (bundle != null) {
            sSelectedPage = bundle.getInt(STATE_PAGE, sSelectedPage);
        }
        Intent intent = getIntent();
        if (intent != null && (intExtra = intent.getIntExtra("page", -1)) >= 0 && intExtra < PAGE_COUNT) {
            sSelectedPage = intExtra;
        }
        this.settings = new SettingsStore(this);
        Palette.apply(this.settings.theme());
        LogStore.setMinLevel(this.settings.logLevel());
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundColor(Palette.BG_BOTTOM);
        setContentView(frameLayout);
        this.berries = new BerryScene(this);
        this.berries.configure(this.settings.berriesEnabled(), this.settings.intensity(), this.settings.foregroundLayer());
        frameLayout.addView(this.berries.backgroundLayer(), matchFrame());
        this.railLayout = getResources().getConfiguration().screenWidthDp >= RAIL_MIN_WIDTH_DP;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(!this.railLayout ? 1 : 0);
        linearLayout.setGravity(17);
        this.nav = new NavView(this);
        this.nav.setVertical(this.railLayout);
        this.nav.setSelected(sSelectedPage);
        this.nav.setListener(new NavView.Listener() { // from class: com.raspsu.app.MainActivity.2
            @Override // com.raspsu.app.ui.NavView.Listener
            public void onNavigate(int i) {
                MainActivity.this.selectPage(i);
            }
        });
        this.contentHost = new FrameLayout(this);
        this.pages = new BasePage[]{new DashboardPage(this, this), new DevicePage(this, this), new ModulesPage(this, this), new SettingsPage(this, this), new AboutPage(this, this), new RootPage(this, this)};
        int i = 0;
        while (i < PAGE_COUNT) {
            View viewRoot = this.pages[i].root();
            viewRoot.setVisibility(i == sSelectedPage ? 0 : 8);
            this.contentHost.addView(viewRoot, matchFrame());
            i++;
        }
        if (this.railLayout) {
            int iDpi = C0035Ui.dpi(this, 206.0f);
            int iDpi2 = C0035Ui.dpi(this, 452.0f);
            int iDpi3 = C0035Ui.dpi(this, 18.0f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iDpi, Math.min(iDpi2, C0035Ui.dpi(this, 470.0f)));
            layoutParams.leftMargin = iDpi3;
            layoutParams.rightMargin = C0035Ui.dpi(this, 6.0f);
            linearLayout.addView(this.nav, layoutParams);
            linearLayout.addView(this.contentHost, new LinearLayout.LayoutParams(0, -1, 1.0f));
            linearLayout.setPadding(0, C0035Ui.dpi(this, 10.0f), C0035Ui.dpi(this, 14.0f), C0035Ui.dpi(this, 10.0f));
        } else {
            linearLayout.addView(this.contentHost, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(C0035Ui.dpi(this, 400.0f), C0035Ui.dpi(this, 68.0f));
            layoutParams2.gravity = 1;
            layoutParams2.bottomMargin = C0035Ui.dpi(this, 10.0f);
            linearLayout.addView(this.nav, layoutParams2);
        }
        frameLayout.addView(linearLayout, matchFrame());
        View viewForegroundLayer = this.berries.foregroundLayer();
        viewForegroundLayer.setClickable(false);
        viewForegroundLayer.setFocusable(false);
        frameLayout.addView(viewForegroundLayer, matchFrame());
        if (sState != null && sState.complete()) {
            this.splashFinished = true;
            refreshAllPages();
            this.pages[sSelectedPage].refresh();
        } else {
            this.splash = new SplashView(this);
            this.splash.setStatus(sProbesRunning ? "Finishing read-only probe pass…" : "Initialising native modules…");
            frameLayout.addView(this.splash, matchFrame());
            this.splashShownAt = SystemClock.uptimeMillis();
            if (!sProbesRunning) {
                startProbePass();
            }
        }
        if (this.settings.autoUpdate()) {
            UpdateManager.autoCheck(this);
        }
    }

    private static FrameLayout.LayoutParams matchFrame() {
        return new FrameLayout.LayoutParams(-1, -1);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.resumed = true;
        sCurrent = new WeakReference<>(this);
        this.berries.configure(this.settings.berriesEnabled(), this.settings.intensity(), this.settings.foregroundLayer());
        if (this.settings.berriesEnabled()) {
            this.berries.start();
        }
        if (sState != null && sState.complete()) {
            refreshAllPages();
        }
        UpdateManager.resumePendingInstall(this);
    }

    @Override // android.app.Activity
    protected void onPause() {
        this.resumed = false;
        this.berries.stop();
        if (sCurrent != null && sCurrent.get() == this) {
            sCurrent.clear();
        }
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (this.berries != null) {
            this.berries.destroy();
        }
        if (sCurrent != null && sCurrent.get() == this) {
            sCurrent.clear();
        }
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt(STATE_PAGE, sSelectedPage);
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if ((configuration.screenWidthDp >= RAIL_MIN_WIDTH_DP) != this.railLayout) {
            recreate();
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (sSelectedPage != 0) {
            selectPage(0);
        } else {
            super.onBackPressed();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectPage(int i) {
        int iMax = Math.max(0, Math.min(5, i));
        sSelectedPage = iMax;
        if (this.nav != null) {
            this.nav.setSelected(iMax);
        }
        if (this.pages != null && this.contentHost != null) {
            int i2 = 0;
            while (i2 < this.pages.length) {
                this.pages[i2].root().setVisibility(i2 == iMax ? 0 : 8);
                i2++;
            }
            this.pages[iMax].refresh();
        }
    }

    private void refreshAllPages() {
        if (this.pages == null) {
            return;
        }
        for (BasePage basePage : this.pages) {
            if (basePage != null) {
                basePage.refresh();
            }
        }
    }

    private void startProbePass() {
        if (sProbesRunning) {
            return;
        }
        sProbesRunning = true;
        final Context applicationContext = getApplicationContext();
        executor().execute(new Runnable() { // from class: com.raspsu.app.MainActivity.3
            @Override // java.lang.Runnable
            public void run() {
                String str;
                Handler handler;
                Runnable runnable;
                try {
                    long jElapsedRealtime = SystemClock.elapsedRealtime();
                    boolean zInitAll = NativeHub.initAll();
                    long jElapsedRealtime2 = SystemClock.elapsedRealtime() - jElapsedRealtime;
                    LogStore.m2i(MainActivity.TAG, "native modules " + (zInitAll ? "all ready" : "degraded") + " · init " + jElapsedRealtime2 + " ms");
                    DeviceSnapshot deviceSnapshotCollect = DeviceCollector.collect(applicationContext);
                    Assessment assessmentAssess = CompatibilityEngine.assess(deviceSnapshotCollect);
                    MainActivity.sState = new SessionState(deviceSnapshotCollect, assessmentAssess, CompatibilityEngine.profiles(), jElapsedRealtime2);
                    LogStore.m2i(MainActivity.TAG, "probe pass complete in " + deviceSnapshotCollect.collectionMillis + " ms · verdict " + String.valueOf(assessmentAssess.verdict) + " · confidence " + assessmentAssess.confidence + "%");
                    if (CoreNative.isReady()) {
                        LogStore.m0d(MainActivity.TAG, "collected " + deviceSnapshotCollect.coreProbeLines.size() + " core lines and " + deviceSnapshotCollect.kernelProbeLines.size() + " kernel lines");
                    }
                    MainActivity.sProbesRunning = false;
                    handler = MainActivity.this.mainHandler;
                    runnable = new Runnable() { // from class: com.raspsu.app.MainActivity.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.deliverProbesFinished();
                        }
                    };
                } catch (Throwable th) {
                    try {
                        String simpleName = th.getClass().getSimpleName();
                        if (th.getMessage() == null) {
                            str = "";
                        } else {
                            str = ": " + th.getMessage();
                        }
                        LogStore.m1e(MainActivity.TAG, "probe pass failed: " + simpleName + str);
                        MainActivity.sProbesRunning = false;
                        handler = MainActivity.this.mainHandler;
                        runnable = new Runnable() { // from class: com.raspsu.app.MainActivity.3.1
                            @Override // java.lang.Runnable
                            public void run() {
                                MainActivity.deliverProbesFinished();
                            }
                        };
                    } catch (Throwable th2) {
                        MainActivity.sProbesRunning = false;
                        MainActivity.this.mainHandler.post(new Runnable() { // from class: com.raspsu.app.MainActivity.3.1
                            @Override // java.lang.Runnable
                            public void run() {
                                MainActivity.deliverProbesFinished();
                            }
                        });
                        throw th2;
                    }
                }
                handler.post(runnable);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void deliverProbesFinished() {
        MainActivity mainActivity = sCurrent == null ? null : sCurrent.get();
        if (mainActivity != null && !mainActivity.isFinishing() && !mainActivity.isDestroyed()) {
            mainActivity.onProbesFinished();
        }
    }

    private void onProbesFinished() {
        refreshAllPages();
        if (this.splash == null || this.splashFinished) {
            return;
        }
        long jUptimeMillis = SystemClock.uptimeMillis() - this.splashShownAt;
        if (jUptimeMillis < SPLASH_MIN_MS) {
            this.mainHandler.postDelayed(new Runnable() { // from class: com.raspsu.app.MainActivity.4
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.finishSplash();
                }
            }, SPLASH_MIN_MS - jUptimeMillis);
        } else {
            finishSplash();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finishSplash() {
        if (this.splash == null || this.splashFinished) {
            return;
        }
        this.splashFinished = true;
        this.splash.setStatus("Ready");
        SplashView splashView = this.splash;
        this.splash = null;
        splashView.dismiss(new Runnable() { // from class: com.raspsu.app.MainActivity.5
            @Override // java.lang.Runnable
            public void run() {
                if (!MainActivity.this.isFinishing() && !MainActivity.this.isDestroyed() && MainActivity.this.pages != null) {
                    MainActivity.this.pages[MainActivity.sSelectedPage].refresh();
                    if (MainActivity.this.resumed && MainActivity.this.settings.berriesEnabled()) {
                        MainActivity.this.berries.start();
                    }
                }
            }
        });
    }

    @Override // com.raspsu.app.p000ui.page.PageHost
    public SessionState state() {
        return sState;
    }

    @Override // com.raspsu.app.p000ui.page.PageHost
    public SettingsStore settings() {
        return this.settings;
    }

    @Override // com.raspsu.app.p000ui.page.PageHost
    public void navigate(int i) {
        selectPage(i);
    }

    @Override // com.raspsu.app.p000ui.page.PageHost
    public void applySettings() {
        if (this.berries == null) {
            return;
        }
        this.berries.configure(this.settings.berriesEnabled(), this.settings.intensity(), this.settings.foregroundLayer());
        if (this.settings.berriesEnabled() && this.resumed) {
            this.berries.start();
        } else {
            this.berries.stop();
        }
        if (this.pages != null && this.pages.length > 2) {
            this.pages[2].refresh();
        }
    }

    @Override // com.raspsu.app.p000ui.page.PageHost
    public void requestThemeRecreate() {
        recreate();
    }

    @Override // com.raspsu.app.p000ui.page.PageHost
    public void exportReport(String str, String str2) {
        if (str == null) {
            str = "RASPSU export";
        }
        if (str2 == null) {
            str2 = "";
        }
        try {
            ClipboardManager clipboardManager = (ClipboardManager) getSystemService("clipboard");
            if (clipboardManager != null) {
                clipboardManager.setPrimaryClip(ClipData.newPlainText(str, str2));
            }
            LogStore.m2i("export", "copied " + str + " (" + str2.length() + " chars) to clipboard");
            if (Build.VERSION.SDK_INT < 33) {
                Toast.makeText(this, "Copied " + str + " to clipboard", 0).show();
            }
        } catch (Throwable th) {
            LogStore.m3w("export", "clipboard write failed: " + th.getClass().getSimpleName());
            Toast.makeText(this, "Clipboard unavailable", 0).show();
        }
    }

    @Override // com.raspsu.app.p000ui.page.PageHost
    public void rerunProbes() {
        if (sProbesRunning) {
            return;
        }
        LogStore.m2i(TAG, "manual probe pass requested");
        startProbePass();
        selectPage(sSelectedPage);
    }

    @Override // com.raspsu.app.p000ui.page.PageHost
    public boolean probesRunning() {
        return sProbesRunning;
    }
}
