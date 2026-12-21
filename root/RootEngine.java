package com.raspsu.app.root;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import com.raspsu.app.core.SessionState;
import com.raspsu.app.diag.LogStore;
import com.raspsu.app.model.DeviceSnapshot;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class RootEngine {
    private static final long ADB_MDNS_QUICK_TIMEOUT_MS = 4000;
    private static final String AGENT_ASSET = "rasp.js";
    private static final int BYPASS_PORT_MAX = 59000;
    private static final int BYPASS_PORT_MIN = 41000;
    private static final long BYPASS_TIMEOUT_MS = 90000;
    private static final long CONNECT_BUDGET_MS = 45000;
    private static final long CONNECT_RETRY_SLEEP_MS = 700;
    private static final int CONNECT_ROUNDS = 3;
    private static final long DISCOVERY_QUERY_TIMEOUT_MS = 3500;
    private static final String ENGINE_LIB = "libraspsu_root_engine.so";
    private static final String FUGU_ASSET = "fugu-root.sh";
    private static final String FUGU_SCRIPT_MARKER = "RASPSU_FUGU_ALL_V2";
    private static final long FUGU_TIMEOUT_MS = 180000;
    private static final String INCREMENTAL_EUREKA = "53145330037100520";
    private static final String INCREMENTAL_PANTHER = "4183210024500610";
    private static final long INSTALL_TIMEOUT_MS = 180000;
    private static final String KERNEL_PREFIX = "5.10.";
    private static final String KEY_HOST = "connect_host";
    private static final String KEY_SERIAL = "serial";
    private static final String KEY_STAGED = "staged";
    private static final String KSUD_WRAPPER = "#!/system/bin/sh\n# RASPSU_ZIGISK_GUARD_V2\nREAL=/data/local/tmp/.raspsu/ksud.real\nGUARD=/data/local/tmp/.raspsu/.stage-guard\nif [ \"$1\" = \"zygisk\" ]; then\n  case \"$2\" in\n    status)\n      echo '{\"daemon_running\":false,\"daemons\":[],\"enabled\":false,\"fully_active\":false,\"monitor\":null,\"monitor_running\":false,\"version\":\"\",\"version_code\":\"\",\"zygote_injected\":true,\"zygotes\":[{\"abi\":\"64\",\"status\":\"unknown\"}]}'\n      echo \"[raspsu] built-in zygisk suppressed; existing modules keep the running zygote\"\n      exit 0\n      ;;\n    *)\n      echo \"[raspsu] built-in zygisk $2 suppressed; existing modules keep the running zygote\"\n      exit 0\n      ;;\n  esac\nfi\ncase \"$1\" in\n  soft-reboot|reboot)\n    echo \"[raspsu] $1 suppressed; RASPSU never auto-reboots the headset\"\n    exit 0\n    ;;\n  late-load)\n    mkdir -p \"$GUARD\" 2>/dev/null\n    echo '#!/system/bin/sh' > \"$GUARD/magisk\" 2>/dev/null\n    echo 'exit 0' >> \"$GUARD/magisk\" 2>/dev/null\n    chmod 755 \"$GUARD/magisk\" 2>/dev/null\n    PATH=\"$GUARD:/system/bin:/system/xbin:/vendor/bin\"\n    export PATH\n    exec \"$REAL\" \"$@\"\n    ;;\nesac\nexec \"$REAL\" \"$@\"\n";
    private static final String KSUD_WRAPPER_MARKER = "RASPSU_ZIGISK_GUARD_V2";
    private static final int LAUNCH_BLOCKED = 2;
    private static final int LAUNCH_FAILED = 1;
    private static final int LAUNCH_OK = 0;
    private static final int LAUNCH_POLL_ATTEMPTS = 5;
    private static final long LAUNCH_POLL_SLEEP_MS = 1500;
    private static final String LEGACY_FRIDA_PORT_HEX = "69A2";
    public static final String MANAGER_PACKAGE = "com.sukisu.nova";
    private static final int MAX_LOGGED_LINES = 10;
    private static final int MAX_LOG_LINE_CHARS = 200;
    private static final int MAX_TARGET_FILES = 8;
    private static final long MDNS_POLL_SLEEP_MS = 1000;
    private static final int MOCHI_ATTEMPTS = 40000;
    private static final int MOCHI_FILTER = 1023;
    private static final int MOCHI_GROOM = 512;
    private static final long MOCHI_IDLE_MS = 120000;
    private static final long MOCHI_KILL_TIMEOUT_MS = 10000;
    private static final String MOCHI_LOG = "/data/local/tmp/mochi.log";
    private static final String MOCHI_MAGISK_SHA256 = "3bc9a893cd0c62c78a4b2b61cf0157a871d71e682c9cc9ffc1449b5e0ea4f200";
    private static final int MOCHI_MAX_LOGGED_LINES = 8;
    private static final long MOCHI_POLL_MS = 2000;
    private static final int MOCHI_PORT = 4444;
    private static final long MOCHI_PREFLIGHT_TIMEOUT_MS = 20000;
    private static final String MOCHI_Q2_KERNEL = "4.19.325-cip132-st16-g78e749c3966f";
    private static final long MOCHI_Q2_MIN_BUILD = 52371960021400150L;
    private static final String MOCHI_SHA256 = "2088a23e381942d8e8b0e66cd69d3d3d089d94598e06d0fcb383065e4dd678f7";
    private static final int MOCHI_SPREAD = 0;
    private static final String MOCHI_SU_LOG = "/data/local/tmp/mochi_magisk.log";
    private static final int MOCHI_TAIL_LINES = 40;
    private static final String MOCHI_TUNING = "-a 40000 -n 512 -f 1023 -x 0 ";
    private static final long MOCHI_WINDOW_MS = 1500000;
    private static final String MOCHI_WORK = "/data/local/tmp/mochi";
    private static final long POST_PAIR_WAIT_MS = 15000;
    private static final String PREFS = "raspsu_root";
    private static final int PROBE_POLLS = 3;
    private static final long PROBE_POLL_SLEEP_MS = 500;
    private static final long PROBE_TIMEOUT_MS = 10000;
    private static final String REMOTE_AGENT = "/data/local/tmp/.raspsu/appsafety.js";
    private static final String REMOTE_BOOT_MARK = "/data/local/tmp/.raspsu/boot-mark";
    private static final String REMOTE_BOOT_PID = "/data/local/tmp/.raspsu/boot.pid";
    private static final String REMOTE_DFPOISON = "/data/local/tmp/.raspsu/dfpoison";
    static final String REMOTE_DIR = "/data/local/tmp/.raspsu";
    static final String REMOTE_EXPLOIT = "/data/local/tmp/.raspsu/engine";
    private static final String REMOTE_FUGU = "/data/local/tmp/.raspsu/fugu";
    private static final String REMOTE_FUGU_ROOT = "/data/local/tmp/.raspsu/fugu";
    private static final String REMOTE_FUGU_SCRIPT = "/data/local/tmp/.raspsu/fugu-root.sh";
    private static final String REMOTE_INJECT = "/data/local/tmp/.raspsu/inject";
    private static final String REMOTE_KSUD = "/data/local/tmp/.raspsu/ksud";
    private static final String REMOTE_KSUD_REAL = "/data/local/tmp/.raspsu/ksud.real";
    private static final String REMOTE_MANAGER_APK = "/data/local/tmp/.raspsu/SukiSU_Nova.apk";
    static final String REMOTE_RUN_OUT = "/data/local/tmp/.raspsu/run-out.txt";
    private static final String REMOTE_STASH = "/data/local/tmp/.rh";
    private static final String REMOTE_SUSFS_ZIP = "/data/local/tmp/.raspsu/susfs_module.zip";
    private static final String REMOTE_TARGETS = "/data/local/tmp/.raspsu/fugu/targets";
    private static final String REMOTE_TMSVC = "/data/local/tmp/.raspsu/tmsvc";
    private static final String SAFETY_GUARD_TOKEN = "rasp agent";
    private static final String SAFETY_PACKAGE = "com.oculus.appsafety";
    private static final long SHELL_TIMEOUT_MS = 30000;
    private static final String STAGED_PROBE = "test -x /data/local/tmp/.raspsu/engine && test -x /data/local/tmp/.raspsu/raspsu-root && test -x /data/local/tmp/.raspsu/ksud.real && grep -q RASPSU_ZIGISK_GUARD_V2 /data/local/tmp/.raspsu/ksud && test -f /data/local/tmp/.raspsu/SukiSU_Nova.apk && test -f /data/local/tmp/.raspsu/kernelsu-quest.ko && test -f /data/local/tmp/.raspsu/susfs_module.zip && test -x /data/local/tmp/.raspsu/tmsvc && test -x /data/local/tmp/.raspsu/fugu && test -x /data/local/tmp/.raspsu/dfpoison && test -f /data/local/tmp/.raspsu/e2e.dex && test -x /data/local/tmp/.raspsu/inject && test -f /data/local/tmp/.raspsu/appsafety.js && test -f /data/local/tmp/.raspsu/fugu/fugu && grep -q RASPSU_FUGU_ALL_V2 /data/local/tmp/.raspsu/fugu-root.sh && echo READY || echo MISSING";
    private static final int SU_POLL_ATTEMPTS = 15;
    private static final long SU_POLL_SLEEP_MS = 2000;
    private static final String TAG = "root";
    private static Context sAppContext;
    private static boolean sAutoTried;
    private static boolean sBusy;
    private static boolean sBypassOn;
    private static ExecutorService sExecutor;
    private static SharedPreferences sPrefs;
    private static boolean sStaged;
    private static boolean sSuVerified;
    private static int sTargetCount;
    private static boolean sTargetsLoaded;
    private static final String[] BYPASS_ALIASES = {"mediahal", "audiohal", "sensorhub", "qti_diagd", "netmond", "camxhald", "dpmserviced", "vndhelper", "gpu_tuner", "thermald", "cnss_diag"};
    private static final String[][] STAGE_PAYLOADS = {new String[]{"libraspsu_root_helper.so", "raspsu-root"}, new String[]{"libraspsu_root_ksud.so", "ksud.real"}, new String[]{"libraspsu_root_ksu_ko.so", "kernelsu-quest.ko"}, new String[]{"libraspsu_root_manager.so", "SukiSU_Nova.apk"}, new String[]{"libraspsu_root_susfs.so", "susfs_module.zip"}, new String[]{"libraspsu_root_tmsvc.so", "tmsvc"}, new String[]{"libraspsu_root_fugu_dfpoison.so", "dfpoison"}, new String[]{"libraspsu_root_fugu_e2e.so", "e2e.dex"}, new String[]{"libraspsu_root_fridainject.so", "inject"}};
    private static final Object LOCK = new Object();
    private static final List<Listener> LISTENERS = new ArrayList();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static String sSerial = "";
    private static String sHost = "";
    private static String sBootNote = "";
    private static String sBypassNote = "";
    private static final Random BYPASS_RNG = new Random();
    private static Map<String, TargetInfo> sTargetsByIncremental = Collections.emptyMap();
    private static RootState sState = new RootState(RootState.Phase.IDLE, "idle", "Not connected. Pair and connect over Wireless Debugging to begin.", "", "", false, false, false, "", System.currentTimeMillis());

    public interface Listener {
        void onRootState(RootState rootState);
    }

    private interface Task {
        void run(RootNative rootNative, Context context);
    }

    static final class TargetInfo {
        static final String STATUS_PATCHED = "PATCHED";
        final String incremental;
        final String kernel;
        final boolean merged;
        final String name;
        final String status;

        TargetInfo(String str, String str2, boolean z, String str3, String str4) {
            this.name = str;
            this.incremental = str2;
            this.merged = z;
            this.kernel = str3;
            this.status = str4;
        }

        boolean isPatched() {
            return STATUS_PATCHED.equals(this.status);
        }
    }

    private RootEngine() {
    }

    public static RootState state() {
        RootState rootState;
        synchronized (LOCK) {
            rootState = sState;
        }
        return rootState;
    }

    public static void addListener(Listener listener) {
        if (listener == null) {
            return;
        }
        synchronized (LOCK) {
            if (!LISTENERS.contains(listener)) {
                LISTENERS.add(listener);
            }
        }
    }

    public static void removeListener(Listener listener) {
        if (listener == null) {
            return;
        }
        synchronized (LOCK) {
            LISTENERS.remove(listener);
        }
    }

    public static void restore(Context context) {
        Context applicationContext = context.getApplicationContext();
        sAppContext = applicationContext;
        ensureTargetsLoaded();
        synchronized (LOCK) {
            if (sPrefs == null) {
                sPrefs = applicationContext.getSharedPreferences(PREFS, 0);
                sHost = sPrefs.getString(KEY_HOST, "");
                sSerial = sPrefs.getString(KEY_SERIAL, "");
                sStaged = false;
                if (!sSerial.isEmpty() || !sHost.isEmpty()) {
                    sState = new RootState(RootState.Phase.IDLE, "saved", "Saved adb endpoint " + (sHost.isEmpty() ? "saved endpoint" : sHost) + " · Root reconnects automatically.", sSerial, sBootNote, sStaged, false, sBypassOn, sBypassNote, System.currentTimeMillis());
                }
            }
        }
    }

    private static void ensureTargetsLoaded() {
        synchronized (LOCK) {
            if (sTargetsLoaded) {
                return;
            }
            sTargetsLoaded = true;
            Context context = sAppContext;
            if (context == null) {
                sTargetsLoaded = false;
                return;
            }
            try {
                JSONObject jSONObject = new JSONObject(Vault.readText(context, "fugu-targets.json"));
                JSONArray jSONArray = jSONObject.getJSONArray("targets");
                if (jSONArray.length() > 400) {
                    throw new JSONException("target index too large");
                }
                LinkedHashMap linkedHashMap = new LinkedHashMap();
                for (int i = 0; i < jSONArray.length(); i++) {
                    JSONObject jSONObject2 = jSONArray.getJSONObject(i);
                    String string = jSONObject2.getString("name");
                    String string2 = jSONObject2.getString("incremental");
                    if (!string.matches("[A-Za-z0-9_]{3,64}") || !string2.matches("[0-9]{5,32}")) {
                        throw new JSONException("invalid target entry");
                    }
                    if (linkedHashMap.containsKey(string2)) {
                        throw new JSONException("duplicate incremental " + string2);
                    }
                    String upperCase = jSONObject2.optString("status", "OK").toUpperCase(Locale.US);
                    if (!"OK".equals(upperCase) && !"PATCHED".equals(upperCase)) {
                        throw new JSONException("unknown target status " + upperCase);
                    }
                    linkedHashMap.put(string2, new TargetInfo(string, string2, jSONObject2.optBoolean("merged", false), jSONObject2.optString("kernel", ""), upperCase));
                }
                if (linkedHashMap.isEmpty() || jSONObject.optInt("count", -1) != linkedHashMap.size()) {
                    throw new JSONException("target index count mismatch");
                }
                Map<String, TargetInfo> mapUnmodifiableMap = Collections.unmodifiableMap(linkedHashMap);
                synchronized (LOCK) {
                    sTargetsByIncremental = mapUnmodifiableMap;
                    sTargetCount = mapUnmodifiableMap.size();
                }
                LogStore.m2i("root", "[targets] loaded " + mapUnmodifiableMap.size() + " fugu targets");
            } catch (IOException | RuntimeException | JSONException e) {
                LogStore.m3w("root", "[targets] index unavailable: " + describeError(e));
            }
        }
    }

    private static TargetInfo targetFor(String str) {
        TargetInfo targetInfo;
        ensureTargetsLoaded();
        if (str == null || str.isEmpty()) {
            return null;
        }
        synchronized (LOCK) {
            targetInfo = sTargetsByIncremental.get(str);
        }
        return targetInfo;
    }

    public static int fuguTargetCount() {
        int i;
        ensureTargetsLoaded();
        synchronized (LOCK) {
            i = sTargetCount;
        }
        return i;
    }

    private static String describeError(Throwable th) {
        String message = th.getMessage();
        return th.getClass().getSimpleName() + ((message == null || message.isEmpty()) ? "" : ": " + message);
    }

    public static void autoConnect(Context context) {
        restore(context);
        synchronized (LOCK) {
            if (!sAutoTried && !sBusy && !sHost.isEmpty()) {
                sAutoTried = true;
                final String str = sHost;
                if (!RootNative.validHostPort(str)) {
                    return;
                }
                LogStore.m2i("root", "[reconnect] saved endpoint " + str + " · reconnecting");
                submit(context, "reconnect", "Reconnecting to " + str + "…", new Task() { // from class: com.raspsu.app.root.RootEngine.1
                    @Override // com.raspsu.app.root.RootEngine.Task
                    public void run(RootNative rootNative, Context context2) {
                        if (!RootEngine.requireAdb(rootNative, "reconnect")) {
                            return;
                        }
                        ConnectOutcome connectOutcomeDoConnect = RootEngine.doConnect(rootNative, context2, str);
                        if (!connectOutcomeDoConnect.f3ok) {
                            RootEngine.finish(RootState.Phase.FAILED, "reconnect", "Reconnect failed · " + connectOutcomeDoConnect.failure);
                            return;
                        }
                        boolean zDoSuProbe = RootEngine.doSuProbe(rootNative);
                        boolean zProbeStaged = RootEngine.probeStaged(rootNative);
                        RootEngine.finish(zDoSuProbe ? RootState.Phase.SU_READY : RootState.Phase.READY, "reconnect", "Reconnected to " + RootEngine.connectedSerial() + " · " + connectOutcomeDoConnect.hostPort + (zDoSuProbe ? " · su verified." : " · tap Root to run every step.") + (zProbeStaged ? " · payloads staged." : " · payloads not staged."));
                    }
                });
            }
        }
    }

    public static String gateReason(SessionState sessionState) {
        String str;
        boolean zEquals;
        if (sessionState == null || sessionState.snapshot == null) {
            return "Probe pass has not completed yet.";
        }
        DeviceSnapshot deviceSnapshot = sessionState.snapshot;
        String lowerCase = deviceSnapshot.device == null ? "" : deviceSnapshot.device.toLowerCase(Locale.US);
        String str2 = deviceSnapshot.kernelRelease != null ? deviceSnapshot.kernelRelease : "";
        if (isMochiRoute(sessionState)) {
            return null;
        }
        if (str2.contains(MOCHI_Q2_KERNEL) && parseBuild(deviceSnapshot.incremental) < MOCHI_Q2_MIN_BUILD) {
            return "Quest 2 build " + safe(deviceSnapshot.incremental) + " predates the Mochi targets (minimum 52371960021400150).";
        }
        TargetInfo targetInfoTargetFor = targetFor(deviceSnapshot.incremental);
        if (targetInfoTargetFor != null) {
            if (targetInfoTargetFor.isPatched()) {
                return "Fugu (DirtyFrag) is patched on build " + targetInfoTargetFor.incremental + " · no fugu chain is available for this firmware.";
            }
            String strKernelSeries = kernelSeries(targetInfoTargetFor.kernel);
            if (!strKernelSeries.isEmpty() && !str2.startsWith(strKernelSeries)) {
                return "Kernel \"" + safe(deviceSnapshot.kernelRelease) + "\" does not match bundled target " + targetInfoTargetFor.name + " (expects " + targetInfoTargetFor.kernel + ").";
            }
            if (!strKernelSeries.isEmpty() || str2.startsWith(KERNEL_PREFIX) || str2.startsWith("4.19.")) {
                return null;
            }
            return "Unsupported kernel \"" + safe(deviceSnapshot.kernelRelease) + "\" for target " + targetInfoTargetFor.name + ".";
        }
        if ("panther".equals(lowerCase)) {
            String str3 = deviceSnapshot.incremental;
            str = INCREMENTAL_PANTHER;
            zEquals = INCREMENTAL_PANTHER.equals(str3);
        } else if ("eureka".equals(lowerCase)) {
            String str4 = deviceSnapshot.incremental;
            str = INCREMENTAL_EUREKA;
            zEquals = INCREMENTAL_EUREKA.equals(str4);
        } else {
            String strSafe = safe(deviceSnapshot.incremental);
            if (lowerCase.isEmpty()) {
                lowerCase = "unknown device";
            }
            return "Unsupported firmware incremental \"" + strSafe + "\" for " + lowerCase + ": no bundled fugu target (" + sTargetCount + ") or engine profile matches it.";
        }
        if (!str2.startsWith(KERNEL_PREFIX)) {
            return "Unsupported kernel \"" + safe(deviceSnapshot.kernelRelease) + "\": engine payloads target the 5.10 series.";
        }
        if (zEquals) {
            return null;
        }
        return "Unsupported firmware incremental \"" + safe(deviceSnapshot.incremental) + "\" for " + lowerCase + " (expected " + str + ", or one of " + sTargetCount + " bundled fugu targets).";
    }

    private static String kernelSeries(String str) {
        if (str == null) {
            return "";
        }
        int iIndexOf = str.indexOf(45);
        if (iIndexOf > 0) {
            str = str.substring(0, iIndexOf);
        }
        int iIndexOf2 = str.indexOf(46);
        int iIndexOf3 = iIndexOf2 < 0 ? -1 : str.indexOf(46, iIndexOf2 + 1);
        if (iIndexOf2 <= 0 || iIndexOf3 < 0) {
            return "";
        }
        return str.substring(0, iIndexOf3 + 1);
    }

    public static boolean isFuguRoute(SessionState sessionState) {
        TargetInfo targetInfoTargetFor;
        return (sessionState == null || sessionState.snapshot == null || (targetInfoTargetFor = targetFor(sessionState.snapshot.incremental)) == null || targetInfoTargetFor.isPatched()) ? false : true;
    }

    public static boolean isMochiRoute(SessionState sessionState) {
        if (sessionState == null || sessionState.snapshot == null) {
            return false;
        }
        DeviceSnapshot deviceSnapshot = sessionState.snapshot;
        return (deviceSnapshot.kernelRelease == null ? "" : deviceSnapshot.kernelRelease).contains(MOCHI_Q2_KERNEL) && parseBuild(deviceSnapshot.incremental) >= MOCHI_Q2_MIN_BUILD;
    }

    private static long parseBuild(String str) {
        if (str == null) {
            return -1L;
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty() || strTrim.length() > 18) {
            return -1L;
        }
        try {
            return Long.parseLong(strTrim);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    public static void rootAll(Context context, final SessionState sessionState) {
        final String str;
        if (rejectIfBusy("root")) {
            return;
        }
        final boolean zIsFuguRoute = isFuguRoute(sessionState);
        final boolean zIsMochiRoute = isMochiRoute(sessionState);
        synchronized (LOCK) {
            str = sHost;
        }
        submit(context, "root", "Root: checking connection…", new Task() { // from class: com.raspsu.app.root.RootEngine.2
            @Override // com.raspsu.app.root.RootEngine.Task
            public void run(RootNative rootNative, Context context2) {
                if (!RootEngine.requireAdb(rootNative, "root")) {
                    return;
                }
                String strConnectedSerial = RootEngine.connectedSerial();
                String str2 = RootNative.validHostPort(str) ? str : "";
                if (strConnectedSerial != null) {
                    RootEngine.progress("root", "Checking existing adb link…");
                    if (!RootEngine.doPing(rootNative)) {
                        synchronized (RootEngine.LOCK) {
                            RootEngine.sSerial = "";
                        }
                        RootEngine.progress("root", "Link stale · reconnecting…");
                        strConnectedSerial = null;
                    }
                }
                if (strConnectedSerial == null) {
                    if (str2.isEmpty()) {
                        RootEngine.progress("root", "Finding wireless debugging endpoint…");
                    } else {
                        RootEngine.progress("root", "Connecting to " + str2 + "…");
                    }
                    ConnectOutcome connectOutcomeDoConnect = RootEngine.doConnect(rootNative, context2, str2);
                    if (!connectOutcomeDoConnect.f3ok) {
                        RootEngine.finish(RootState.Phase.FAILED, "root", "Could not connect · " + connectOutcomeDoConnect.failure);
                        return;
                    }
                }
                if (RootEngine.doSuProbe(rootNative)) {
                    RootEngine.doInstallManager(rootNative);
                    RootEngine.finish(RootState.Phase.SU_READY, "root", "Already rooted · su verified on " + RootEngine.connectedSerial() + ".");
                    return;
                }
                String strGateReason = RootEngine.gateReason(sessionState);
                if (strGateReason != null) {
                    LogStore.m3w("root", "[root] gate: " + strGateReason);
                    RootEngine.finish(RootState.Phase.FAILED, "root", strGateReason);
                    return;
                }
                if (zIsMochiRoute) {
                    RootEngine.progress("root", "Running experimental Quest 2 Mochi race…");
                    MochiResult mochiResultDoMochiQuest2 = RootEngine.doMochiQuest2(rootNative);
                    RootEngine.finish(mochiResultDoMochiQuest2.code == 0 ? RootState.Phase.SU_READY : RootState.Phase.FAILED, "root", mochiResultDoMochiQuest2.message);
                    return;
                }
                RootEngine.progress("root", "Staging payloads…");
                if (!RootEngine.ensureStaged(rootNative, context2)) {
                    RootEngine.finish(RootState.Phase.FAILED, "root", "Staging failed · see console.");
                    return;
                }
                boolean z = false;
                if (zIsFuguRoute) {
                    RootEngine.progress("root", "Running fugu chain…");
                    int iDoFuguChain = RootEngine.doFuguChain(rootNative, false);
                    if (iDoFuguChain == 2) {
                        RootEngine.finish(RootState.Phase.FAILED, "root", "This boot already ran the exploit · reboot the headset, re-enable Wireless debugging, then tap Root.");
                        return;
                    } else if (iDoFuguChain != 0) {
                        RootEngine.finish(RootState.Phase.FAILED, "root", "Fugu chain did not complete · see console.");
                        return;
                    } else {
                        RootEngine.progress("root", "Root adb ready · running KernelSU stage as uid 0…");
                        RootEngine.doFuguHelper(rootNative);
                    }
                } else {
                    RootEngine.progress("root", "Launching exploit…");
                    int iDoLaunch = RootEngine.doLaunch(rootNative, false);
                    if (iDoLaunch == 2) {
                        RootEngine.finish(RootState.Phase.FAILED, "root", "This boot already ran the exploit · reboot the headset, re-enable Wireless debugging, then tap Root.");
                        return;
                    } else if (iDoLaunch != 0) {
                        RootEngine.finish(RootState.Phase.FAILED, "root", "Exploit launch failed · see console.");
                        return;
                    }
                }
                RootEngine.progress("root", "Waiting for su…");
                for (int i = 0; i < RootEngine.SU_POLL_ATTEMPTS && RootEngine.sleep(2000L); i++) {
                    if (RootEngine.doSuProbe(rootNative)) {
                        z = true;
                        break;
                    }
                }
                if (!z) {
                    RootEngine.logLoaderTail(rootNative, 8);
                    RootEngine.finish(RootState.Phase.FAILED, "root", "Exploit ran but su did not answer · reboot the headset before trying again; loader output is in the console.");
                } else {
                    RootEngine.progress("root", "Installing SukiSU Nova…");
                    RootEngine.finish(RootState.Phase.SU_READY, "root", RootEngine.doInstallManager(rootNative) ? "Root complete · su verified · SukiSU Nova installed · no reboot performed." : "Root complete · su verified · manager install failed (see console) · no reboot performed.");
                }
            }
        });
    }

    public static void verifyRoot(Context context) {
        if (rejectIfBusy("verify-root")) {
            return;
        }
        if (connectedSerial() == null) {
            finish(RootState.Phase.FAILED, "verify-root", "Not connected · tap Root or Connect first.");
        } else {
            submit(context, "verify-root", "Verifying root…", new Task() { // from class: com.raspsu.app.root.RootEngine.3
                @Override // com.raspsu.app.root.RootEngine.Task
                public void run(RootNative rootNative, Context context2) {
                    if (!RootEngine.requireAdb(rootNative, "verify-root")) {
                        return;
                    }
                    if (!RootEngine.doSuProbe(rootNative)) {
                        RootEngine.logLoaderTail(rootNative, 8);
                        RootEngine.finish(RootState.Phase.FAILED, "verify-root", "su did not return uid=0 · tap Root to run every step.");
                    } else {
                        RootEngine.logLoaderTail(rootNative, 6);
                        RootEngine.finish(RootState.Phase.SU_READY, "verify-root", "su verified (uid=0) on " + RootEngine.connectedSerial() + ".");
                    }
                }
            });
        }
    }

    public static void pair(Context context, String str) {
        if (rejectIfBusy("pair")) {
            return;
        }
        final String strTrim = str == null ? "" : str.trim();
        if (!strTrim.matches("\\d{6}")) {
            finish(RootState.Phase.FAILED, "pair", "Pairing code must be exactly 6 digits.");
        } else {
            LogStore.m2i("root", "[pair] discovering pairing endpoint over mDNS (code hidden)");
            submit(context, "pair", "Finding headset pairing endpoint…", new Task() { // from class: com.raspsu.app.root.RootEngine.4
                /* JADX WARN: Code duplicated, block: B:34:0x00cf  */
                /* JADX WARN: Code duplicated, block: B:38:0x00e0  */
                /* JADX WARN: Code duplicated, block: B:40:0x00e4  */
                /* JADX WARN: Code duplicated, block: B:41:0x00e7  */
                /* JADX WARN: Code duplicated, block: B:45:0x00fb  */
                /* JADX WARN: Code duplicated, block: B:48:0x010c  */
                /* JADX WARN: Code duplicated, block: B:50:0x0115  */
                /* JADX WARN: Code duplicated, block: B:85:0x00d5 A[SYNTHETIC] */
                /* JADX WARN: Code duplicated, block: B:86:0x00f8 A[SYNTHETIC] */
                /* JADX WARN: Code duplicated, block: B:87:0x0104 A[SYNTHETIC] */
                /* JADX WARN: Code duplicated, block: B:88:0x013e A[EDGE_INSN: B:88:0x013e->B:55:0x013e BREAK  A[LOOP:0: B:10:0x002f->B:89:?], SYNTHETIC] */
                /* JADX WARN: Code duplicated, block: B:89:? A[LOOP:0: B:10:0x002f->B:89:?, LOOP_END, SYNTHETIC] */
                @Override // com.raspsu.app.root.RootEngine.Task
                public void run(RootNative rootNative, Context context2) {
                    if (!RootEngine.requireAdb(rootNative, "pair")) {
                        return;
                    }
                    List<String> listDiscoverPairingEndpoints = RootEngine.discoverPairingEndpoints(rootNative, context2);
                    if (listDiscoverPairingEndpoints.isEmpty()) {
                        LogStore.m3w("root", "[pair] mDNS pairing service not found");
                        RootEngine.finish(RootState.Phase.FAILED, "pair", "No pairing service found · keep the Wireless debugging pairing dialog open and tap pair & conenct again.");
                        return;
                    }
                    String strSubstring = "";
                    String strFirstLine = "";
                    for (String str2 : listDiscoverPairingEndpoints) {
                        LogStore.m2i("root", "[pair] pairing with " + str2 + " (code hidden)");
                        RootEngine.progress("pair", "Pairing with " + str2 + "…");
                        RootNative.Result resultPair = rootNative.pair(str2, strTrim);
                        boolean z = resultPair.m5ok() && resultPair.output.contains("Successfully paired");
                        if (!z && RootNative.looksLikeDaemonBroken(resultPair.output)) {
                            LogStore.m3w("root", "[pair] local adb server failed · restarting and retrying once");
                            if (!RootEngine.resetServer(rootNative)) {
                                RootEngine.logOutput("pair", resultPair.output, 3);
                                strFirstLine = "local adb server did not restart · see console";
                                break;
                            }
                            RootEngine.progress("pair", "adb server restarted · retrying pairing…");
                            resultPair = rootNative.pair(str2, strTrim);
                            z = resultPair.m5ok() && resultPair.output.contains("Successfully paired");
                            RootEngine.logOutput("pair", resultPair.output, z ? 2 : 3);
                            if (z) {
                                strSubstring = str2.substring(0, str2.lastIndexOf(58));
                                break;
                            }
                            if (resultPair.timedOut) {
                                strFirstLine = "pairing timed out";
                            } else {
                                strFirstLine = RootEngine.firstLine(resultPair.output, "check the code and keep the pairing dialog open");
                            }
                            if (RootNative.looksLikeDaemonBroken(resultPair.output)) {
                                strFirstLine = "local adb server did not start · see console";
                                break;
                            }
                            if (RootNative.looksLikeSocketDenied(resultPair.output)) {
                                LogStore.m3w("root", "[pair] adb server could not bind its local socket");
                                strFirstLine = "adb server could not open its local socket · grant INTERNET to RASPSU";
                                break;
                            }
                            if (RootNative.looksLikeRefused(resultPair.output)) {
                                LogStore.m3w("root", "[pair] " + str2 + " refused · stale pairing port");
                                strFirstLine = "connection refused · reopen the pairing dialog so the headset advertises a fresh port";
                            }
                            if (RootNative.looksLikeWrongPairingCode(resultPair.output)) {
                                break;
                                break;
                            }
                        } else {
                            RootEngine.logOutput("pair", resultPair.output, z ? 2 : 3);
                            if (z) {
                                strSubstring = str2.substring(0, str2.lastIndexOf(58));
                                break;
                            }
                            if (resultPair.timedOut) {
                                strFirstLine = "pairing timed out";
                            } else {
                                strFirstLine = RootEngine.firstLine(resultPair.output, "check the code and keep the pairing dialog open");
                            }
                            if (RootNative.looksLikeDaemonBroken(resultPair.output)) {
                                strFirstLine = "local adb server did not start · see console";
                                break;
                            }
                            if (RootNative.looksLikeSocketDenied(resultPair.output)) {
                                LogStore.m3w("root", "[pair] adb server could not bind its local socket");
                                strFirstLine = "adb server could not open its local socket · grant INTERNET to RASPSU";
                                break;
                            } else {
                                if (RootNative.looksLikeRefused(resultPair.output)) {
                                    LogStore.m3w("root", "[pair] " + str2 + " refused · stale pairing port");
                                    strFirstLine = "connection refused · reopen the pairing dialog so the headset advertises a fresh port";
                                }
                                if (RootNative.looksLikeWrongPairingCode(resultPair.output)) {
                                    break;
                                }
                            }
                        }
                    }
                    if (strSubstring.isEmpty()) {
                        if (strFirstLine.isEmpty()) {
                            strFirstLine = "no pairing endpoint answered";
                        }
                        RootEngine.finish(RootState.Phase.FAILED, "pair", "Pairing failed · " + strFirstLine);
                        return;
                    }
                    RootEngine.progress("pair", "Paired with " + strSubstring + " · finding connect endpoint…");
                    String strWaitForConnectEndpoint = RootEngine.waitForConnectEndpoint(rootNative, context2);
                    if (strWaitForConnectEndpoint.isEmpty()) {
                        LogStore.m2i("root", "[pair] connect service not advertised yet · probing known endpoints");
                        RootEngine.progress("pair", "Paired with " + strSubstring + " · probing for the connect port…");
                    } else {
                        RootEngine.progress("pair", "Connecting to " + strWaitForConnectEndpoint + "…");
                    }
                    ConnectOutcome connectOutcomeDoConnect = RootEngine.doConnect(rootNative, context2, strWaitForConnectEndpoint);
                    if (!connectOutcomeDoConnect.f3ok) {
                        RootEngine.finish(RootState.Phase.READY, "pair", "Paired with " + strSubstring + " · " + connectOutcomeDoConnect.failure + " · tap find & conenct.");
                        return;
                    }
                    boolean zDoSuProbe = RootEngine.doSuProbe(rootNative);
                    boolean zProbeStaged = RootEngine.probeStaged(rootNative);
                    RootEngine.finish(zDoSuProbe ? RootState.Phase.SU_READY : RootState.Phase.READY, "pair", "Paired and connected to " + RootEngine.connectedSerial() + (zDoSuProbe ? " · su verified." : " · tap Root.") + (zProbeStaged ? " · payloads staged." : " · payloads not staged."));
                }
            });
        }
    }

    public static void connectAuto(Context context) {
        final String str;
        if (rejectIfBusy("connect")) {
            return;
        }
        synchronized (LOCK) {
            str = sHost;
        }
        LogStore.m2i("root", "[connect] discovering wireless debugging endpoint over mDNS");
        submit(context, "connect", "Finding headset…", new Task() { // from class: com.raspsu.app.root.RootEngine.5
            @Override // com.raspsu.app.root.RootEngine.Task
            public void run(RootNative rootNative, Context context2) {
                if (!RootEngine.requireAdb(rootNative, "connect")) {
                    return;
                }
                ConnectOutcome connectOutcomeDoConnect = RootEngine.doConnect(rootNative, context2, RootNative.validHostPort(str) ? str : "");
                if (!connectOutcomeDoConnect.f3ok) {
                    LogStore.m3w("root", "[connect] connect failed · " + connectOutcomeDoConnect.failure);
                    RootEngine.finish(RootState.Phase.FAILED, "connect", "Could not connect · " + connectOutcomeDoConnect.failure);
                    return;
                }
                boolean zDoSuProbe = RootEngine.doSuProbe(rootNative);
                boolean zProbeStaged = RootEngine.probeStaged(rootNative);
                RootEngine.finish(zDoSuProbe ? RootState.Phase.SU_READY : RootState.Phase.READY, "connect", "Connected to " + RootEngine.connectedSerial() + " · " + connectOutcomeDoConnect.hostPort + (zDoSuProbe ? " · su verified." : " · tap Root.") + (zProbeStaged ? " · payloads staged." : " · payloads not staged."));
            }
        });
    }

    public static void stage(Context context) {
        if (rejectIfBusy("stage")) {
            return;
        }
        if (connectedSerial() == null) {
            finish(RootState.Phase.FAILED, "stage", "Not connected · pair and connect over Wireless Debugging first.");
        } else {
            submit(context, "stage", "Staging payloads…", new Task() { // from class: com.raspsu.app.root.RootEngine.6
                @Override // com.raspsu.app.root.RootEngine.Task
                public void run(RootNative rootNative, Context context2) {
                    if (RootEngine.requireAdb(rootNative, "stage") && RootEngine.doStage(rootNative, context2)) {
                        RootEngine.finish(RootState.Phase.READY, "stage", "Staged payloads in /data/local/tmp/.raspsu with the exploit at /data/local/tmp/.raspsu/engine.");
                    }
                }
            });
        }
    }

    public static void launch(Context context, SessionState sessionState, final boolean z) {
        if (rejectIfBusy("launch")) {
            return;
        }
        String strGateReason = gateReason(sessionState);
        if (strGateReason != null) {
            LogStore.m3w("root", "[launch] gate: " + strGateReason);
            finish(RootState.Phase.FAILED, "launch", strGateReason);
        } else {
            if (connectedSerial() == null) {
                finish(RootState.Phase.FAILED, "launch", "Not connected · pair and connect over Wireless Debugging first.");
                return;
            }
            final boolean zIsFuguRoute = isFuguRoute(sessionState);
            final boolean zIsMochiRoute = isMochiRoute(sessionState);
            if (zIsMochiRoute || staged()) {
                submit(context, "launch", z ? "Force-retrying exploit…" : "Launching exploit…", new Task() { // from class: com.raspsu.app.root.RootEngine.7
                    @Override // com.raspsu.app.root.RootEngine.Task
                    public void run(RootNative rootNative, Context context2) {
                        if (!RootEngine.requireAdb(rootNative, "launch")) {
                            return;
                        }
                        if (zIsMochiRoute) {
                            RootEngine.progress("launch", "Running experimental Quest 2 Mochi race…");
                            MochiResult mochiResultDoMochiQuest2 = RootEngine.doMochiQuest2(rootNative);
                            RootEngine.finish(mochiResultDoMochiQuest2.code == 0 ? RootState.Phase.SU_READY : RootState.Phase.FAILED, "launch", mochiResultDoMochiQuest2.message);
                            return;
                        }
                        if (!RootEngine.ensureStaged(rootNative, context2)) {
                            RootEngine.finish(RootState.Phase.FAILED, "launch", "Staging failed · see console.");
                            return;
                        }
                        if (zIsFuguRoute) {
                            RootEngine.progress("launch", "Running fugu chain…");
                            int iDoFuguChain = RootEngine.doFuguChain(rootNative, z);
                            if (iDoFuguChain == 2) {
                                RootEngine.finish(RootState.Phase.FAILED, "launch", "Exploit already attempted this boot · reboot the headset or use Force retry.");
                                return;
                            }
                            if (iDoFuguChain != 0) {
                                RootEngine.finish(RootState.Phase.FAILED, "launch", "Fugu chain did not complete · see console.");
                                return;
                            }
                            RootEngine.progress("launch", "Root adb ready · running KernelSU stage as uid 0…");
                            RootEngine.doFuguHelper(rootNative);
                            boolean zDoSuProbe = RootEngine.doSuProbe(rootNative);
                            RootEngine.finish(zDoSuProbe ? RootState.Phase.SU_READY : RootState.Phase.READY, "launch", zDoSuProbe ? "Fugu complete · root adb and su verified · no reboot performed." : "Fugu complete · root adb ready · su not verified yet (tap Verify root).");
                            return;
                        }
                        int iDoLaunch = RootEngine.doLaunch(rootNative, z);
                        if (iDoLaunch == 2) {
                            RootEngine.finish(RootState.Phase.FAILED, "launch", "Exploit already attempted this boot · reboot the headset or use Force retry.");
                        } else if (iDoLaunch != 0) {
                            RootEngine.finish(RootState.Phase.FAILED, "launch", "Exploit launch failed · see console (missing payload or adb failure).");
                        } else {
                            RootEngine.finish(RootState.Phase.READY, "launch", "Exploit launched. Tap Verify root in a few seconds.");
                        }
                    }
                });
            } else {
                finish(RootState.Phase.FAILED, "launch", "Payloads are not staged yet · run Stage components first.");
            }
        }
    }

    public static void verifySu(Context context) {
        verifyRoot(context);
    }

    public static void installManager(Context context) {
        if (rejectIfBusy("manager")) {
            return;
        }
        if (connectedSerial() == null) {
            finish(RootState.Phase.FAILED, "manager", "Not connected · pair and connect over Wireless Debugging first.");
        } else if (!staged()) {
            finish(RootState.Phase.FAILED, "manager", "Payloads are not staged yet · run Stage components first.");
        } else {
            submit(context, "manager", "Installing SukiSU Nova…", new Task() { // from class: com.raspsu.app.root.RootEngine.8
                @Override // com.raspsu.app.root.RootEngine.Task
                public void run(RootNative rootNative, Context context2) {
                    if (!RootEngine.requireAdb(rootNative, "manager")) {
                        return;
                    }
                    if (RootEngine.doInstallManager(rootNative)) {
                        RootEngine.finish(RootEngine.phaseAfterAction(), "manager", "SukiSU Nova installed (com.sukisu.nova).");
                    } else {
                        RootEngine.finish(RootState.Phase.FAILED, "manager", "pm install failed · see console.");
                    }
                }
            });
        }
    }

    public static void launchManager(Context context) {
        if (rejectIfBusy("manager")) {
            return;
        }
        final String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            finish(RootState.Phase.FAILED, "manager", "Not connected · pair and connect over Wireless Debugging first.");
        } else {
            submit(context, "manager", "Launching SukiSU Nova…", new Task() { // from class: com.raspsu.app.root.RootEngine.9
                @Override // com.raspsu.app.root.RootEngine.Task
                public void run(RootNative rootNative, Context context2) {
                    if (!RootEngine.requireAdb(rootNative, "manager")) {
                        return;
                    }
                    RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "monkey -p com.sukisu.nova -c android.intent.category.LAUNCHER 1", RootEngine.SHELL_TIMEOUT_MS);
                    boolean z = resultShell.m5ok() && resultShell.output.contains("Events injected: 1");
                    RootEngine.logOutput("manager", resultShell.output, z ? 2 : 3);
                    if (z) {
                        RootEngine.finish(RootEngine.phaseAfterAction(), "manager", "Launched SukiSU Nova (com.sukisu.nova).");
                    } else {
                        RootEngine.finish(RootState.Phase.FAILED, "manager", "Could not launch com.sukisu.nova · install the manager first.");
                    }
                }
            });
        }
    }

    public static void enableBypass(Context context) {
        if (rejectIfBusy("bypass")) {
            return;
        }
        final String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            finish(RootState.Phase.FAILED, "bypass", "Not connected · pair and connect over Wireless Debugging first.");
        } else if (!staged()) {
            finish(RootState.Phase.FAILED, "bypass", "Payloads are not staged yet · run Stage components first.");
        } else {
            submit(context, "bypass", "Arming anti-root bypass…", new Task() { // from class: com.raspsu.app.root.RootEngine.10
                @Override // com.raspsu.app.root.RootEngine.Task
                public void run(RootNative rootNative, Context context2) {
                    if (!RootEngine.requireAdb(rootNative, "bypass")) {
                        return;
                    }
                    if (!RootEngine.doSuProbe(rootNative)) {
                        RootEngine.finish(RootState.Phase.FAILED, "bypass", "Root required · su did not return uid=0, tap Root first.");
                    } else if (!RootEngine.ensureStaged(rootNative, context2)) {
                        RootEngine.finish(RootState.Phase.FAILED, "bypass", "Staging failed · see console.");
                    } else {
                        RootEngine.doEnableBypass(rootNative, strConnectedSerial);
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void doEnableBypass(RootNative rootNative, String str) {
        String str2;
        String str3;
        progress("bypass", "Stashing server and injector…");
        RootNative.Result resultShell = rootNative.shell(str, "su -c 'mkdir -p /data/local/tmp/.rh; cp /data/local/tmp/.raspsu/tmsvc /data/local/tmp/.rh/srv; cp /data/local/tmp/.raspsu/inject /data/local/tmp/.rh/inj; chmod 755 /data/local/tmp/.rh/srv /data/local/tmp/.rh/inj; echo STASHED'", SHELL_TIMEOUT_MS);
        if (!resultShell.m5ok() || !resultShell.output.contains("STASHED")) {
            logOutput("bypass", resultShell.output, 3);
            finish(RootState.Phase.FAILED, "bypass", "Could not stash binaries in /data/local/tmp/.rh · see console.");
            return;
        }
        progress("bypass", "Wiping frida-named files…");
        String strLastLine = lastLine(rootNative.shell(str, "su -c 'cat /data/local/tmp/.rh/.cur 2>/dev/null'", SHELL_TIMEOUT_MS).output);
        StringBuilder sb = new StringBuilder("su -c 'for p in $(pidof frida-server 2>/dev/null); do kill -9 $p; done; ");
        if (strLastLine.matches("[a-z0-9_]{1,16}")) {
            sb.append("pkill -9 -x ").append(strLastLine).append(" 2>/dev/null; rm -f /data/local/tmp/").append(strLastLine).append("; ");
        }
        sb.append("cd /data/local/tmp && rm -f rasp-thingymajingy frida-server frida-inject *frida* frida_shield* 2>/dev/null; echo WIPED'");
        RootNative.Result resultShell2 = rootNative.shell(str, sb.toString(), SHELL_TIMEOUT_MS);
        if (!resultShell2.output.contains("WIPED")) {
            logOutput("bypass", resultShell2.output, 3);
            finish(RootState.Phase.FAILED, "bypass", "Wipe step did not complete · see console.");
            return;
        }
        synchronized (LOCK) {
            sBypassOn = false;
            sBypassNote = "";
        }
        String str4 = BYPASS_ALIASES[BYPASS_RNG.nextInt(BYPASS_ALIASES.length)];
        int iNextInt = BYPASS_RNG.nextInt(18001) + BYPASS_PORT_MIN;
        progress("bypass", "Starting " + str4 + " on 127.0.0.1:" + iNextInt + "…");
        RootNative.Result resultShell3 = rootNative.shell(str, "su -c 'cp /data/local/tmp/.rh/srv /data/local/tmp/" + str4 + "; chmod 755 /data/local/tmp/" + str4 + "; setsid /data/local/tmp/" + str4 + " -l 127.0.0.1:" + iNextInt + " >/dev/null 2>&1 &'", SHELL_TIMEOUT_MS);
        rootNative.shell(str, "su -c 'echo " + str4 + " > /data/local/tmp/.rh/.cur'", SHELL_TIMEOUT_MS);
        String str5 = String.format(Locale.US, "%04X", Integer.valueOf(iNextInt));
        boolean zContains = false;
        for (int i = 0; i < LAUNCH_POLL_ATTEMPTS && !zContains && sleep(800L); i++) {
            zContains = rootNative.shell(str, "su -c 'pidof " + str4 + " >/dev/null 2>&1 && grep -qi \":" + str5 + " \" /proc/net/tcp && echo UP || echo DOWN'", SHELL_TIMEOUT_MS).output.contains("UP");
        }
        if (!zContains) {
            logOutput("bypass", resultShell3.output, 3);
            finish(RootState.Phase.FAILED, "bypass", "Server " + str4 + " did not come up on 127.0.0.1:" + iNextInt + " · see console.");
            return;
        }
        LogStore.m2i("root", "[bypass] server running as " + str4 + " on 127.0.0.1:" + iNextInt);
        progress("bypass", "Implanting appsafety agent…");
        rootNative.shell(str, "su -c 'cmd jobscheduler run -f com.oculus.appsafety 500 >/dev/null 2>&1; true'", SHELL_TIMEOUT_MS);
        String[] strArrSplit = rootNative.shell(str, "su -c 'pidof com.oculus.appsafety'", SHELL_TIMEOUT_MS).output.trim().split("\\s+");
        String str6 = (strArrSplit.length <= 0 || !strArrSplit[0].matches("\\d+")) ? "" : strArrSplit[0];
        if (str6.isEmpty()) {
            str2 = "appsafety not running, agent not implanted";
            LogStore.m3w("root", "[bypass] appsafety not running, agent not implanted");
        } else {
            String str7 = str4 + "d";
            RootNative.Result resultShell4 = rootNative.shell(str, "su -c 'cp /data/local/tmp/.rh/inj /data/local/tmp/" + str7 + "; chmod 755 /data/local/tmp/" + str7 + "; timeout 25 /data/local/tmp/" + str7 + " -p " + str6 + " -s /data/local/tmp/.raspsu/appsafety.js --eternalize 2>&1; echo INJECT_EXIT=$?; rm -f /data/local/tmp/" + str7 + "'", BYPASS_TIMEOUT_MS);
            logOutput("bypass", resultShell4.output, 2);
            boolean zContains2 = resultShell4.output.contains("INJECT_EXIT=0");
            str2 = zContains2 ? "agent implanted (pid " + str6 + ")" : "implant exit nonzero (pid " + str6 + "), see console";
            if (!zContains2) {
                LogStore.m3w("root", "[bypass] " + str2);
            }
        }
        progress("bypass", "Checking cloak state…");
        String strTrim = rootNative.shell(str, "su -c 'ps -A -o NAME 2>/dev/null | grep -i frida; ls /data/local/tmp 2>/dev/null | grep -i frida; grep -qi \":69A2 \" /proc/net/tcp && echo LEGACY_PORT_PRESENT; true'", SHELL_TIMEOUT_MS).output.trim();
        boolean zContains3 = strTrim.contains("LEGACY_PORT_PRESENT");
        String strLastLine2 = lastLine(strTrim.replace("LEGACY_PORT_PRESENT", ""));
        if (zContains3 || !strLastLine2.isEmpty()) {
            logOutput("bypass", strTrim, 3);
        }
        synchronized (LOCK) {
            sBypassOn = true;
            sBypassNote = str4 + " · 127.0.0.1:" + iNextInt;
        }
        if (zContains3) {
            str3 = " · port 27042 still open";
        } else {
            str3 = !strLastLine2.isEmpty() ? " · frida residue still visible" : " · frida-named files wiped";
        }
        finish(RootState.Phase.SU_READY, "bypass", "Bypass armed · server " + str4 + " on 127.0.0.1:" + iNextInt + " · " + str2 + str3);
    }

    public static void installSusfs(Context context) {
        if (rejectIfBusy("susfs")) {
            return;
        }
        final String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            finish(RootState.Phase.FAILED, "susfs", "Not connected · pair and connect over Wireless Debugging first.");
            return;
        }
        if (!staged()) {
            finish(RootState.Phase.FAILED, "susfs", "Payloads are not staged yet · run Stage components first.");
        } else if (!suVerified()) {
            finish(RootState.Phase.FAILED, "susfs", "Verify root first — ksud module install requires root.");
        } else {
            submit(context, "susfs", "Installing SUSFS module via ksud…", new Task() { // from class: com.raspsu.app.root.RootEngine.11
                @Override // com.raspsu.app.root.RootEngine.Task
                public void run(RootNative rootNative, Context context2) {
                    String str;
                    if (!RootEngine.requireAdb(rootNative, "susfs")) {
                        return;
                    }
                    RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "su -c '/data/local/tmp/.raspsu/ksud module install /data/local/tmp/.raspsu/susfs_module.zip'", 180000L);
                    boolean z = resultShell.m5ok() && resultShell.output.toLowerCase(Locale.US).contains("installed successfully");
                    RootEngine.logOutput("susfs", resultShell.output, z ? 2 : 3);
                    if (z) {
                        RootEngine.finish(RootEngine.phaseAfterAction(), "susfs", "SUSFS module installed via ksud. Reboot the headset to activate it.");
                        return;
                    }
                    RootState.Phase phase = RootState.Phase.FAILED;
                    if (resultShell.timedOut) {
                        str = "ksud module install timed out.";
                    } else {
                        str = "ksud module install did not report success · see console.";
                    }
                    RootEngine.finish(phase, "susfs", str);
                }
            });
        }
    }

    private static final class ConnectOutcome {
        final String failure;
        final String hostPort;

        /* JADX INFO: renamed from: ok */
        final boolean f3ok;

        ConnectOutcome(boolean z, String str, String str2) {
            this.f3ok = z;
            this.hostPort = str;
            this.failure = str2;
        }

        static ConnectOutcome success(String str) {
            return new ConnectOutcome(true, str, "");
        }

        static ConnectOutcome failure(String str) {
            return new ConnectOutcome(false, "", str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:13:0x0057 A[LOOP:1: B:11:0x0051->B:13:0x0057, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:21:0x007b  */
    /* JADX WARN: Code duplicated, block: B:23:0x0083  */
    /* JADX WARN: Code duplicated, block: B:28:0x0094  */
    /* JADX WARN: Code duplicated, block: B:31:0x009e  */
    /* JADX WARN: Code duplicated, block: B:35:0x00b0  */
    /* JADX WARN: Code duplicated, block: B:38:0x00bb  */
    /* JADX WARN: Code duplicated, block: B:41:0x00ca  */
    /* JADX WARN: Code duplicated, block: B:43:0x00d2  */
    /* JADX WARN: Code duplicated, block: B:48:0x00e1  */
    /* JADX WARN: Code duplicated, block: B:51:0x00ea  */
    /* JADX WARN: Code duplicated, block: B:55:0x00fc  */
    /* JADX WARN: Code duplicated, block: B:57:0x0104  */
    /* JADX WARN: Code duplicated, block: B:67:0x0067 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:71:0x007a A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:72:0x00a7 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:73:0x0090 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:74:0x009a A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:75:0x008e A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:76:0x0113 A[EDGE_INSN: B:76:0x0113->B:62:0x0113 BREAK  A[LOOP:0: B:3:0x0015->B:84:0x0015], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:77:0x00b8 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:78:0x00c9 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:79:0x00f3 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:80:0x00de A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:81:0x00e7 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:82:0x00dc A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:83:0x0113 A[EDGE_INSN: B:83:0x0113->B:62:0x0113 BREAK  A[LOOP:0: B:3:0x0015->B:84:0x0015], SYNTHETIC] */
    public static ConnectOutcome doConnect(RootNative rootNative, Context context, String str) {
        LinkedHashSet linkedHashSet;
        Iterator<String> it;
        ConnectOutcome connectOutcomeTryCandidates;
        ConnectOutcome connectOutcomeTryCandidates2;
        long jCurrentTimeMillis = System.currentTimeMillis() + CONNECT_BUDGET_MS;
        ArrayList arrayList = new ArrayList();
        String str2 = "no wireless-debugging endpoint found";
        int i = 0;
        boolean z = false;
        boolean z2 = false;
        while (i < 3) {
            if (i > 0) {
                if (!sleep(CONNECT_RETRY_SLEEP_MS)) {
                    break;
                }
                progress("connect", "Retrying wireless debugging · round " + (i + 1) + "…");
                linkedHashSet = new LinkedHashSet();
                it = MdnsDiscovery.connectEndpointsFromProperty().iterator();
                while (it.hasNext()) {
                    addEndpoint(linkedHashSet, it.next());
                }
                addEndpoint(linkedHashSet, str);
                synchronized (LOCK) {
                    addEndpoint(linkedHashSet, sHost);
                    connectOutcomeTryCandidates = tryCandidates(rootNative, new ArrayList(linkedHashSet), arrayList, jCurrentTimeMillis);
                    if (connectOutcomeTryCandidates.f3ok) {
                        return connectOutcomeTryCandidates;
                    }
                    if (!connectOutcomeTryCandidates.failure.isEmpty()) {
                        str2 = connectOutcomeTryCandidates.failure;
                    }
                    if (str2.contains("clean server")) {
                        if (z) {
                            str2 = "local adb server is still not responding after a restart · see console";
                            break;
                        }
                        if (!resetServer(rootNative)) {
                            str2 = "local adb server did not restart · see console";
                            break;
                        }
                        arrayList.clear();
                        z2 = false;
                        z = true;
                    } else {
                        if (!str2.contains("could not open its local socket")) {
                            break;
                            break;
                        }
                        if (System.currentTimeMillis() >= jCurrentTimeMillis) {
                            str2 = "connection attempts ran out of time";
                            break;
                        }
                        connectOutcomeTryCandidates2 = tryCandidates(rootNative, collectMdnsEndpoints(rootNative, context, !z2), arrayList, jCurrentTimeMillis);
                        if (connectOutcomeTryCandidates2.f3ok) {
                            return connectOutcomeTryCandidates2;
                        }
                        if (!connectOutcomeTryCandidates2.failure.isEmpty()) {
                            str2 = connectOutcomeTryCandidates2.failure;
                        }
                        if (str2.contains("clean server")) {
                            if (z) {
                                str2 = "local adb server is still not responding after a restart · see console";
                                break;
                            }
                            if (!resetServer(rootNative)) {
                                str2 = "local adb server did not restart · see console";
                                break;
                            }
                            arrayList.clear();
                            z2 = false;
                            z = true;
                        } else {
                            if (str2.contains("could not open its local socket")) {
                                break;
                                break;
                            }
                            if (str2.contains("refused")) {
                                LogStore.m2i("root", "[connect] endpoint list rebuilt after a refused port");
                            }
                            i++;
                            z2 = true;
                        }
                    }
                }
            } else {
                linkedHashSet = new LinkedHashSet();
                it = MdnsDiscovery.connectEndpointsFromProperty().iterator();
                while (it.hasNext()) {
                    addEndpoint(linkedHashSet, it.next());
                }
                addEndpoint(linkedHashSet, str);
                synchronized (LOCK) {
                    addEndpoint(linkedHashSet, sHost);
                }
                connectOutcomeTryCandidates = tryCandidates(rootNative, new ArrayList(linkedHashSet), arrayList, jCurrentTimeMillis);
                if (connectOutcomeTryCandidates.f3ok) {
                    return connectOutcomeTryCandidates;
                }
                if (!connectOutcomeTryCandidates.failure.isEmpty()) {
                    str2 = connectOutcomeTryCandidates.failure;
                }
                if (str2.contains("clean server")) {
                    if (z) {
                        str2 = "local adb server is still not responding after a restart · see console";
                        break;
                    }
                    if (!resetServer(rootNative)) {
                        str2 = "local adb server did not restart · see console";
                        break;
                    }
                    arrayList.clear();
                    z2 = false;
                    z = true;
                } else {
                    if (!str2.contains("could not open its local socket")) {
                        break;
                    }
                    if (System.currentTimeMillis() >= jCurrentTimeMillis) {
                        str2 = "connection attempts ran out of time";
                        break;
                    }
                    connectOutcomeTryCandidates2 = tryCandidates(rootNative, collectMdnsEndpoints(rootNative, context, !z2), arrayList, jCurrentTimeMillis);
                    if (connectOutcomeTryCandidates2.f3ok) {
                        return connectOutcomeTryCandidates2;
                    }
                    if (!connectOutcomeTryCandidates2.failure.isEmpty()) {
                        str2 = connectOutcomeTryCandidates2.failure;
                    }
                    if (str2.contains("clean server")) {
                        if (z) {
                            str2 = "local adb server is still not responding after a restart · see console";
                            break;
                        }
                        if (!resetServer(rootNative)) {
                            str2 = "local adb server did not restart · see console";
                            break;
                        }
                        arrayList.clear();
                        z2 = false;
                        z = true;
                    } else {
                        if (str2.contains("could not open its local socket")) {
                            break;
                        }
                        if (str2.contains("refused")) {
                            LogStore.m2i("root", "[connect] endpoint list rebuilt after a refused port");
                        }
                        i++;
                        z2 = true;
                    }
                }
            }
        }
        if (str2.isEmpty()) {
            str2 = "no wireless-debugging endpoint answered";
        }
        LogStore.m3w("root", "[connect] gave up · " + str2);
        return ConnectOutcome.failure(str2);
    }

    private static ConnectOutcome tryCandidates(RootNative rootNative, List<String> list, List<String> list2, long j) {
        ConnectOutcome connectOutcomeFailure = ConnectOutcome.failure("");
        for (String str : list) {
            if (str != null && !str.isEmpty() && !list2.contains(str)) {
                if (System.currentTimeMillis() > j) {
                    return ConnectOutcome.failure("connection attempts ran out of time");
                }
                list2.add(str);
                progress("connect", "Connecting to " + str + "…");
                RootNative.Result resultConnect = rootNative.connect(str);
                String str2 = resultConnect.output == null ? "" : resultConnect.output;
                String lowerCase = str2.toLowerCase(Locale.US);
                boolean z = lowerCase.contains("connected to") || lowerCase.contains("already connected");
                logOutput("connect", str2, z ? 2 : 3);
                if (!z && RootNative.looksLikeDaemonBroken(str2)) {
                    connectOutcomeFailure = ConnectOutcome.failure("local adb server did not start · restarting with a clean server");
                } else if (RootNative.looksLikeSocketDenied(str2)) {
                    connectOutcomeFailure = ConnectOutcome.failure("adb server could not open its local socket · grant INTERNET to RASPSU");
                    LogStore.m3w("root", "[connect] adb server could not bind its local socket");
                } else if (RootNative.looksLikeRefused(str2)) {
                    LogStore.m3w("root", "[connect] " + str + " refused · stale wireless-debugging port");
                    rootNative.disconnect(str);
                    connectOutcomeFailure = ConnectOutcome.failure("connection refused · the headset rotated its wireless-debugging port");
                } else if (RootNative.looksLikeAuthRejected(str2)) {
                    connectOutcomeFailure = ConnectOutcome.failure("headset rejected the saved adb key · pair again with a fresh code");
                } else if (RootNative.looksLikeUnreachable(str2)) {
                    connectOutcomeFailure = ConnectOutcome.failure("headset unreachable · put the Quest and this device on the same Wi-Fi");
                } else if (resultConnect.timedOut || RootNative.looksLikeTimeout(str2)) {
                    connectOutcomeFailure = ConnectOutcome.failure("connect to " + str + " timed out · the headset is not answering");
                } else if (!z) {
                    String strFirstLine = firstLine(str2, "");
                    connectOutcomeFailure = ConnectOutcome.failure("adb connect failed for " + str + (strFirstLine.isEmpty() ? "" : " · " + strFirstLine));
                } else {
                    String strProbeLink = probeLink(rootNative, str);
                    if (strProbeLink == null) {
                        if (RootNative.hasUnauthorized(rootNative.devices().output)) {
                            connectOutcomeFailure = ConnectOutcome.failure("headset lists the adb key as unauthorized · toggle Wireless debugging or re-pair");
                        } else {
                            connectOutcomeFailure = ConnectOutcome.failure("link to " + str + " did not answer a shell probe");
                            list2.remove(str);
                        }
                        rootNative.disconnect(str);
                    } else {
                        if (RootNative.validHostPort(strProbeLink)) {
                            str = strProbeLink;
                        }
                        persistLink(str, strProbeLink);
                        return ConnectOutcome.success(str);
                    }
                }
            }
        }
        return connectOutcomeFailure;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean resetServer(RootNative rootNative) {
        rootNative.killServer();
        RootNative.Result resultStartServer = rootNative.startServer();
        logOutput("connect", resultStartServer.output, resultStartServer.m5ok() ? 2 : 3);
        if (!((!resultStartServer.m5ok() || RootNative.looksLikeDaemonBroken(resultStartServer.output) || RootNative.looksLikeSocketDenied(resultStartServer.output)) ? false : true)) {
            LogStore.m3w("root", "[connect] bundled adb server did not come up after a restart");
            return false;
        }
        LogStore.m3w("root", "[connect] bundled adb server restarted after a daemon failure");
        return true;
    }

    private static List<String> collectMdnsEndpoints(RootNative rootNative, Context context, boolean z) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        int i = z ? 1 : 3;
        long j = z ? ADB_MDNS_QUICK_TIMEOUT_MS : 6000L;
        String str = "";
        for (int i2 = 0; i2 < i; i2++) {
            RootNative.Result resultMdnsServices = rootNative.mdnsServices(j);
            str = resultMdnsServices.output == null ? "" : resultMdnsServices.output;
            Iterator<String> it = RootNative.parseMdnsServices(str).iterator();
            while (it.hasNext()) {
                addEndpoint(linkedHashSet, it.next());
            }
            if (!linkedHashSet.isEmpty() || i2 == i - 1 || !sleep(MDNS_POLL_SLEEP_MS)) {
                break;
            }
        }
        if (!str.trim().isEmpty()) {
            logOutput("mdns", str, 2);
        }
        addEndpoint(linkedHashSet, MdnsDiscovery.discover(context, "_adb-tls-connect._tcp", DISCOVERY_QUERY_TIMEOUT_MS));
        if (!linkedHashSet.isEmpty()) {
            LogStore.m2i("root", "[connect] mDNS offered " + linkedHashSet.size() + " endpoint(s)");
        }
        return new ArrayList(linkedHashSet);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String waitForConnectEndpoint(RootNative rootNative, Context context) {
        long jCurrentTimeMillis = System.currentTimeMillis() + POST_PAIR_WAIT_MS;
        boolean z = false;
        while (System.currentTimeMillis() < jCurrentTimeMillis) {
            RootNative.Result resultMdnsServices = rootNative.mdnsServices(ADB_MDNS_QUICK_TIMEOUT_MS);
            String str = resultMdnsServices.output == null ? "" : resultMdnsServices.output;
            List<String> mdnsServices = RootNative.parseMdnsServices(str);
            if (!mdnsServices.isEmpty()) {
                logOutput("mdns", str, 2);
                return mdnsServices.get(0);
            }
            String strConnectEndpointFromProperty = MdnsDiscovery.connectEndpointFromProperty();
            if (!strConnectEndpointFromProperty.isEmpty()) {
                LogStore.m2i("root", "[pair] connect endpoint from service.adb.tls.port → " + strConnectEndpointFromProperty);
                return strConnectEndpointFromProperty;
            }
            if (!z) {
                String strDiscover = MdnsDiscovery.discover(context, "_adb-tls-connect._tcp", DISCOVERY_QUERY_TIMEOUT_MS);
                if (strDiscover.isEmpty()) {
                    z = true;
                } else {
                    return strDiscover;
                }
            }
            if (!sleep(MDNS_POLL_SLEEP_MS)) {
                break;
            }
        }
        return "";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static List<String> discoverPairingEndpoints(RootNative rootNative, Context context) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        String str = "";
        for (int i = 0; i < 3; i++) {
            RootNative.Result resultMdnsServices = rootNative.mdnsServices(ADB_MDNS_QUICK_TIMEOUT_MS);
            str = resultMdnsServices.output == null ? "" : resultMdnsServices.output;
            Iterator<String> it = RootNative.parseMdnsPairingServices(str).iterator();
            while (it.hasNext()) {
                addEndpoint(linkedHashSet, it.next());
            }
            if (!linkedHashSet.isEmpty() || i == 2 || !sleep(MDNS_POLL_SLEEP_MS)) {
                break;
            }
        }
        if (!str.trim().isEmpty()) {
            logOutput("mdns", str, 2);
        }
        if (linkedHashSet.isEmpty()) {
            addEndpoint(linkedHashSet, MdnsDiscovery.discover(context, "_adb-tls-pairing._tcp", 6000L));
        }
        return new ArrayList(linkedHashSet);
    }

    private static void addEndpoint(LinkedHashSet<String> linkedHashSet, String str) {
        if (str == null) {
            return;
        }
        String strTrim = str.trim();
        if (!strTrim.isEmpty() && RootNative.validHostPort(strTrim)) {
            linkedHashSet.add(strTrim);
        }
    }

    private static String probeLink(RootNative rootNative, String str) {
        List<String> arrayList = new ArrayList<>();
        RootNative.Result resultDevices = null;
        String strOfflineSerial = "";
        for (int i = 0; i < 3; i++) {
            resultDevices = rootNative.devices();
            arrayList = RootNative.parseSerials(resultDevices.output);
            if (!arrayList.isEmpty()) {
                break;
            }
            strOfflineSerial = RootNative.offlineSerial(resultDevices.output);
            if (strOfflineSerial.isEmpty() || RootNative.hasUnauthorized(resultDevices.output) || i == 2 || !sleep(PROBE_POLL_SLEEP_MS)) {
                break;
            }
        }
        logOutput("devices", resultDevices != null ? resultDevices.output : "", 2);
        if (arrayList.isEmpty()) {
            if (resultDevices != null && RootNative.hasUnauthorized(resultDevices.output)) {
                LogStore.m3w("root", "[connect] device listed unauthorized · revoke stale adb keys on the headset or re-pair");
            }
            if (!strOfflineSerial.isEmpty()) {
                LogStore.m3w("root", "[connect] " + strOfflineSerial + " is listed offline · dropping the stale transport");
                rootNative.disconnect(strOfflineSerial);
            }
            return null;
        }
        String strHostOf = hostOf(str);
        ArrayList<String> arrayList2 = new ArrayList();
        if (arrayList.contains(str)) {
            arrayList2.add(str);
        }
        if (!strHostOf.isEmpty()) {
            for (String str2 : arrayList) {
                if (!arrayList2.contains(str2) && str2.startsWith(strHostOf + ":")) {
                    arrayList2.add(str2);
                }
            }
        }
        if (arrayList2.isEmpty()) {
            return null;
        }
        for (String str3 : arrayList2) {
            RootNative.Result resultShell = rootNative.shell(str3, "echo raspsu-ok", 10000L);
            if (resultShell.m5ok() && resultShell.output.contains("raspsu-ok")) {
                return str3;
            }
            logOutput("connect", resultShell.output, 3);
        }
        return null;
    }

    private static String hostOf(String str) {
        if (!RootNative.validHostPort(str)) {
            return "";
        }
        return str.substring(0, str.lastIndexOf(58));
    }

    private static void persistLink(String str, String str2) {
        synchronized (LOCK) {
            sSerial = str2;
            sHost = str;
            if (sPrefs != null) {
                sPrefs.edit().putString(KEY_HOST, str).putString(KEY_SERIAL, str2).apply();
            }
        }
        LogStore.m2i("root", "[connect] adb shell ready on " + str2 + " · endpoint saved");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean doPing(RootNative rootNative) {
        String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            return false;
        }
        RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "echo raspsu-ok", 10000L);
        return resultShell.m5ok() && resultShell.output.contains("raspsu-ok");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean probeStaged(RootNative rootNative) {
        String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            return false;
        }
        boolean zContains = rootNative.shell(strConnectedSerial, STAGED_PROBE, SHELL_TIMEOUT_MS).output.contains("READY");
        synchronized (LOCK) {
            sStaged = zContains;
            if (sPrefs != null) {
                sPrefs.edit().putBoolean(KEY_STAGED, zContains).apply();
            }
        }
        return zContains;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean ensureStaged(RootNative rootNative, Context context) {
        if (probeStaged(rootNative)) {
            LogStore.m2i("root", "[root] staged payloads already present · skipping push");
            return true;
        }
        return doStage(rootNative, context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v0 */
    /* JADX WARN: Type inference failed for: r2v1, types: [boolean] */
    /* JADX WARN: Type inference failed for: r2v55 */
    public static boolean doStage(RootNative rootNative, Context context) {
        String strConnectedSerial = connectedSerial();
        ?? r2 = 0;
        if (strConnectedSerial != null) {
            RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "rm -rf /data/local/tmp/.tiramisu /data/local/tmp/tiramisu /data/local/tmp/.raspsu && mkdir -p /data/local/tmp/.raspsu /data/local/tmp/.raspsu/fugu /data/local/tmp/.raspsu/fugu/targets", SHELL_TIMEOUT_MS);
            if (resultShell.m5ok()) {
                File filePayload = rootNative.payload(ENGINE_LIB);
                if (!filePayload.isFile()) {
                    LogStore.m1e("root", "[stage] bundled payload missing: libraspsu_root_engine.so");
                    return false;
                }
                progress("stage", "Pushing exploit (" + filePayload.length() + " B)…");
                RootNative.Result resultPush = rootNative.push(strConnectedSerial, filePayload.getAbsolutePath(), REMOTE_EXPLOIT);
                if (!resultPush.m5ok()) {
                    logOutput("stage", resultPush.output, 3);
                    return false;
                }
                String[][] strArr = STAGE_PAYLOADS;
                int length = strArr.length;
                int i = 1;
                int i2 = 0;
                int i3 = 1;
                while (i2 < length) {
                    String[] strArr2 = strArr[i2];
                    i3 += i;
                    File filePayload2 = rootNative.payload(strArr2[r2]);
                    if (!filePayload2.isFile()) {
                        LogStore.m1e("root", "[stage] bundled payload missing: " + strArr2[r2]);
                        return r2;
                    }
                    boolean z = r2;
                    String[][] strArr3 = strArr;
                    int i4 = i;
                    progress("stage", "Pushing " + strArr2[i] + " (" + i3 + ", " + filePayload2.length() + " B)…");
                    RootNative.Result resultPush2 = rootNative.push(strConnectedSerial, filePayload2.getAbsolutePath(), "/data/local/tmp/.raspsu/" + strArr2[i4]);
                    if (!resultPush2.m5ok()) {
                        logOutput("stage", resultPush2.output, 3);
                        return z;
                    }
                    LogStore.m2i("root", "[stage] pushed " + strArr2[z ? 1 : 0] + " → " + strArr2[i4] + " (" + filePayload2.length() + " B)");
                    i2++;
                    strArr = strArr3;
                    r2 = z ? 1 : 0;
                    i = i4;
                }
                boolean z2 = r2;
                boolean z3 = i;
                File filePayload3 = rootNative.payload("libraspsu_root_fugu.so");
                if (filePayload3.isFile()) {
                    RootNative.Result resultPush3 = rootNative.push(strConnectedSerial, filePayload3.getAbsolutePath(), "/data/local/tmp/.raspsu/fugu/fugu");
                    if (resultPush3.m5ok()) {
                        String strFirstLine = firstLine(rootNative.shell(strConnectedSerial, "getprop ro.build.version.incremental", SHELL_TIMEOUT_MS).output, "");
                        TargetInfo targetInfoTargetFor = targetFor(strFirstLine);
                        if (targetInfoTargetFor == null) {
                            LogStore.m3w("root", "[stage] no fugu target matches device build \"" + strFirstLine + "\" · staging shared payloads only");
                        } else {
                            progress("stage", "Extracting bundled target " + targetInfoTargetFor.name + "…");
                            try {
                                File fileExtractTargets = Vault.extractTargets(context);
                                File file = new File(fileExtractTargets, "targets/" + targetInfoTargetFor.name + ".json");
                                File file2 = new File(fileExtractTargets, "targets/" + targetInfoTargetFor.name);
                                if (!file.isFile() || !file2.isDirectory()) {
                                    LogStore.m1e("root", "[stage] extracted target missing: " + targetInfoTargetFor.name);
                                    return z2;
                                }
                                progress("stage", "Pushing " + targetInfoTargetFor.name + ".json…");
                                RootNative.Result resultPush4 = rootNative.push(strConnectedSerial, file.getAbsolutePath(), "/data/local/tmp/.raspsu/fugu/targets/" + targetInfoTargetFor.name + ".json");
                                if (resultPush4.m5ok()) {
                                    rootNative.shell(strConnectedSerial, "mkdir -p /data/local/tmp/.raspsu/fugu/targets/" + targetInfoTargetFor.name, SHELL_TIMEOUT_MS);
                                    File[] fileArrListFiles = file2.listFiles();
                                    if (fileArrListFiles == null) {
                                        LogStore.m1e("root", "[stage] target dir unreadable: " + targetInfoTargetFor.name);
                                        return z2;
                                    }
                                    ArrayList<File> arrayList = new ArrayList();
                                    int length2 = fileArrListFiles.length;
                                    for (int i5 = z2 ? 1 : 0; i5 < length2; i5++) {
                                        File file3 = fileArrListFiles[i5];
                                        if (file3.isFile() && file3.getName().matches("[A-Za-z0-9_.-]{1,64}")) {
                                            arrayList.add(file3);
                                        }
                                    }
                                    Collections.sort(arrayList, new Comparator<File>() { // from class: com.raspsu.app.root.RootEngine.12
                                        @Override // java.util.Comparator
                                        public int compare(File file4, File file5) {
                                            return file4.getName().compareTo(file5.getName());
                                        }
                                    });
                                    if (arrayList.isEmpty() || arrayList.size() > 8) {
                                        LogStore.m1e("root", "[stage] target file list invalid for " + targetInfoTargetFor.name);
                                        return z2;
                                    }
                                    int i6 = z2 ? 1 : 0;
                                    for (File file4 : arrayList) {
                                        progress("stage", "Pushing " + targetInfoTargetFor.name + "/" + file4.getName() + " (" + file4.length() + " B)…");
                                        RootNative.Result resultPush5 = rootNative.push(strConnectedSerial, file4.getAbsolutePath(), "/data/local/tmp/.raspsu/fugu/targets/" + targetInfoTargetFor.name + "/" + file4.getName());
                                        if (!resultPush5.m5ok()) {
                                            logOutput("stage", resultPush5.output, 3);
                                            return z2;
                                        }
                                        i6++;
                                    }
                                    LogStore.m2i("root", "[stage] target " + targetInfoTargetFor.name + " · build " + strFirstLine + " · merged=" + targetInfoTargetFor.merged + " · files=" + i6);
                                } else {
                                    logOutput("stage", resultPush4.output, 3);
                                    return z2;
                                }
                            } catch (IOException e) {
                                LogStore.m1e("root", "[stage] target pack extraction failed: " + describeError(e));
                                return z2;
                            }
                        }
                        progress("stage", "Writing ksud guard and fugu chain script…");
                        String strAssetText = rootNative.assetText(FUGU_ASSET);
                        if (strAssetText == null) {
                            LogStore.m1e("root", "[stage] bundled script missing or vault authentication failed: fugu-root.sh");
                            return z2;
                        }
                        if (strAssetText.contains(FUGU_SCRIPT_MARKER)) {
                            String strAssetText2 = rootNative.assetText(AGENT_ASSET);
                            if (strAssetText2 == null) {
                                LogStore.m1e("root", "[stage] bundled agent missing or vault authentication failed: rasp.js");
                                return z2;
                            }
                            if (!strAssetText2.contains(SAFETY_GUARD_TOKEN)) {
                                LogStore.m1e("root", "[stage] bundled agent marker missing: rasp.js");
                                return z2;
                            }
                            RootNative.Result resultShell2 = rootNative.shell(strConnectedSerial, "echo " + Base64.getEncoder().encodeToString(KSUD_WRAPPER.getBytes(StandardCharsets.UTF_8)) + " | base64 -d > /data/local/tmp/.raspsu/ksud.new && mv /data/local/tmp/.raspsu/ksud.new /data/local/tmp/.raspsu/ksud && chmod 755 /data/local/tmp/.raspsu/ksud && echo " + Base64.getEncoder().encodeToString(strAssetText.getBytes(StandardCharsets.UTF_8)) + " | base64 -d > /data/local/tmp/.raspsu/fugu-root.sh.new && mv /data/local/tmp/.raspsu/fugu-root.sh.new /data/local/tmp/.raspsu/fugu-root.sh && chmod 755 /data/local/tmp/.raspsu/fugu-root.sh && echo " + Base64.getEncoder().encodeToString(strAssetText2.getBytes(StandardCharsets.UTF_8)) + " | base64 -d > /data/local/tmp/.raspsu/appsafety.js.new && mv /data/local/tmp/.raspsu/appsafety.js.new /data/local/tmp/.raspsu/appsafety.js && chmod 644 /data/local/tmp/.raspsu/appsafety.js", SHELL_TIMEOUT_MS);
                            if (!resultShell2.m5ok()) {
                                logOutput("stage", resultShell2.output, 3);
                                return z2;
                            }
                            progress("stage", "Setting permissions…");
                            StringBuilder sb = new StringBuilder();
                            sb.append("chmod 755 ").append(REMOTE_EXPLOIT).append(" ").append(REMOTE_DIR).append("/raspsu-root ").append(REMOTE_KSUD_REAL).append(" ").append(REMOTE_KSUD).append(" ").append(REMOTE_TMSVC).append(" ").append(REMOTE_INJECT).append(" ").append("/data/local/tmp/.raspsu/fugu").append(" ").append(REMOTE_DFPOISON).append(" ").append(REMOTE_FUGU_SCRIPT).append(" && chmod 644 ").append(REMOTE_MANAGER_APK).append(" ").append(REMOTE_DIR).append("/kernelsu-quest.ko ").append(REMOTE_SUSFS_ZIP).append(" ").append(REMOTE_DIR).append("/e2e.dex").append(" ").append(REMOTE_AGENT);
                            if (targetInfoTargetFor != null) {
                                sb.append(" ").append(REMOTE_TARGETS).append("/").append(targetInfoTargetFor.name).append(".json");
                                File[] fileArrListFiles2 = new File(new File(context.getFilesDir(), "vault/fugu-targets/targets"), targetInfoTargetFor.name).listFiles();
                                if (fileArrListFiles2 != null) {
                                    int length3 = fileArrListFiles2.length;
                                    for (int i7 = z2 ? 1 : 0; i7 < length3; i7++) {
                                        File file5 = fileArrListFiles2[i7];
                                        if (file5.isFile() && file5.getName().matches("[A-Za-z0-9_.-]{1,64}")) {
                                            sb.append(" ").append(REMOTE_TARGETS).append("/").append(targetInfoTargetFor.name).append("/").append(file5.getName());
                                        }
                                    }
                                }
                            }
                            sb.append(" && ls -l ").append(REMOTE_DIR);
                            RootNative.Result resultShell3 = rootNative.shell(strConnectedSerial, sb.toString(), SHELL_TIMEOUT_MS);
                            logOutput("stage", resultShell3.output, resultShell3.m5ok() ? 2 : 3);
                            if (resultShell3.m5ok()) {
                                String str = rootNative.shell(strConnectedSerial, STAGED_PROBE, SHELL_TIMEOUT_MS).output;
                                if (!str.contains("READY")) {
                                    LogStore.m3w("root", "[stage] staged layout failed verification: " + firstLine(str, "no output"));
                                    return z2;
                                }
                                synchronized (LOCK) {
                                    sStaged = z3;
                                    if (sPrefs != null) {
                                        sPrefs.edit().putBoolean(KEY_STAGED, z3).apply();
                                    }
                                }
                                return true;
                            }
                            return z2;
                        }
                        LogStore.m1e("root", "[stage] bundled script marker missing: fugu-root.sh");
                        return z2;
                    }
                    logOutput("stage", resultPush3.output, 3);
                    return z2;
                }
                LogStore.m1e("root", "[stage] bundled payload missing: libraspsu_root_fugu.so");
                return z2;
            }
            logOutput("stage", resultShell.output, 3);
            return false;
        }
        return false;
    }

    private static byte[] readAll(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[8192];
        int i = 0;
        while (true) {
            int i2 = inputStream.read(bArr);
            if (i2 > 0) {
                i += i2;
                if (i > 1048576) {
                    throw new IOException("script exceeds 1 MiB");
                }
                byteArrayOutputStream.write(bArr, 0, i2);
            } else {
                return byteArrayOutputStream.toByteArray();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int doLaunch(RootNative rootNative, boolean z) {
        String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            return 1;
        }
        String strLocalBootId = localBootId();
        String strTrim = rootNative.shell(strConnectedSerial, "cat /data/local/tmp/.raspsu/boot-mark 2>/dev/null", SHELL_TIMEOUT_MS).output.trim();
        if (!strLocalBootId.isEmpty() && strLocalBootId.equals(strTrim) && !z) {
            LogStore.m3w("root", "[launch] " + ("Exploit already attempted this boot (" + strLocalBootId.substring(0, Math.min(8, strLocalBootId.length())) + ") — reboot the headset before trying again; running it twice in one boot can crash or restart VR."));
            synchronized (LOCK) {
                sBootNote = "already attempted this boot";
            }
            return 2;
        }
        if (strLocalBootId.isEmpty()) {
            LogStore.m3w("root", "[launch] boot_id unreadable locally · boot guard skipped");
        }
        if (z) {
            progress("launch", "Clearing previous exploit attempt…");
            LogStore.m3w("root", "[launch] force retry at user request · same-boot re-run can crash or restart VR");
            rootNative.shell(strConnectedSerial, "pkill -x engine 2>/dev/null; pkill -x tiramisu 2>/dev/null; pkill -x raspsu-root 2>/dev/null; true", SHELL_TIMEOUT_MS);
        }
        RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "rm -f /data/local/tmp/.raspsu/run-out.txt /data/local/tmp/.raspsu/boot.pid 2>/dev/null", SHELL_TIMEOUT_MS);
        if (!resultShell.m5ok()) {
            logOutput("launch", resultShell.output, 3);
        }
        progress("launch", "Starting exploit…");
        RootNative.Result resultShell2 = rootNative.shell(strConnectedSerial, "nohup setsid /system/bin/sh -c 'echo $$ > /data/local/tmp/.raspsu/boot.pid; exec /data/local/tmp/.raspsu/engine' </dev/null > /data/local/tmp/.raspsu/run-out.txt 2>&1 & echo LAUNCHED", SHELL_TIMEOUT_MS);
        logOutput("launch", resultShell2.output, resultShell2.m5ok() ? 2 : 3);
        if (resultShell2.timedOut || !resultShell2.output.contains("LAUNCHED")) {
            return 1;
        }
        rootNative.shell(strConnectedSerial, "cat /proc/sys/kernel/random/boot_id > /data/local/tmp/.raspsu/boot-mark 2>/dev/null; true", SHELL_TIMEOUT_MS);
        synchronized (LOCK) {
            sBootNote = strLocalBootId.isEmpty() ? "" : "boot " + strLocalBootId.substring(0, Math.min(8, strLocalBootId.length())) + " marked";
        }
        LogStore.m2i("root", "[launch] exploit process started · no reboot issued by RASPSU");
        progress("launch", "Waiting for loader output…");
        for (int i = 0; i < LAUNCH_POLL_ATTEMPTS && sleep(LAUNCH_POLL_SLEEP_MS); i++) {
            RootNative.Result resultShell3 = rootNative.shell(strConnectedSerial, "tail -n 3 /data/local/tmp/.raspsu/run-out.txt 2>/dev/null", SHELL_TIMEOUT_MS);
            if (resultShell3.m5ok() && !resultShell3.output.trim().isEmpty()) {
                logOutput("loader", resultShell3.output, 2);
                break;
            }
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int doFuguChain(RootNative rootNative, boolean z) {
        String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            return 1;
        }
        String strLocalBootId = localBootId();
        String strTrim = rootNative.shell(strConnectedSerial, "cat /data/local/tmp/.raspsu/boot-mark 2>/dev/null", SHELL_TIMEOUT_MS).output.trim();
        if (!strLocalBootId.isEmpty() && strLocalBootId.equals(strTrim) && !z) {
            LogStore.m3w("root", "[launch] " + ("Fugu already attempted this boot (" + strLocalBootId.substring(0, Math.min(8, strLocalBootId.length())) + ") — reboot the headset before trying again; running it twice in one boot can crash or restart VR."));
            synchronized (LOCK) {
                sBootNote = "already attempted this boot";
            }
            return 2;
        }
        if (strLocalBootId.isEmpty()) {
            LogStore.m3w("root", "[launch] boot_id unreadable locally · boot guard skipped");
        }
        if (z) {
            progress("launch", "Clearing previous fugu attempt…");
            LogStore.m3w("root", "[launch] force retry at user request · same-boot re-run can crash or restart VR");
            rootNative.shell(strConnectedSerial, "pkill -x fugu 2>/dev/null; pkill -x dfpoison 2>/dev/null; pkill -f 'q3.Stager' 2>/dev/null; true", SHELL_TIMEOUT_MS);
        }
        String strFirstLine = firstLine(rootNative.shell(strConnectedSerial, "getprop ro.build.version.incremental", SHELL_TIMEOUT_MS).output, "");
        TargetInfo targetInfoTargetFor = targetFor(strFirstLine);
        if (targetInfoTargetFor == null) {
            LogStore.m3w("root", "[launch] no bundled fugu target matches device build \"" + strFirstLine + "\"");
            return 1;
        }
        String str = "/data/local/tmp/.raspsu/fugu/targets/" + targetInfoTargetFor.name;
        if (!rootNative.shell(strConnectedSerial, "test -f " + str + ".json && test -f " + str + "/init.insmod.cfg && echo READY || echo MISSING", SHELL_TIMEOUT_MS).output.contains("READY")) {
            LogStore.m3w("root", "[launch] staged target " + targetInfoTargetFor.name + " missing · restaging");
            if (sAppContext == null || !doStage(rootNative, sAppContext)) {
                return 1;
            }
        }
        String str2 = "cat /proc/sys/kernel/random/boot_id > /data/local/tmp/.raspsu/boot-mark 2>/dev/null; rm -f /data/local/tmp/.raspsu/run-out.txt; /system/bin/sh /data/local/tmp/.raspsu/fugu-root.sh " + targetInfoTargetFor.name + " > /data/local/tmp/.raspsu/run-out.txt 2>&1; echo FUGU_EXIT=$? >> /data/local/tmp/.raspsu/run-out.txt";
        progress("launch", "Running fugu chain for " + targetInfoTargetFor.name + " (about 60–90 s)…");
        RootNative.Result resultShell = rootNative.shell(strConnectedSerial, str2, 180000L);
        RootNative.Result resultShell2 = rootNative.shell(strConnectedSerial, "tail -n 12 /data/local/tmp/.raspsu/run-out.txt 2>/dev/null", SHELL_TIMEOUT_MS);
        if (resultShell2.m5ok() && !resultShell2.output.trim().isEmpty()) {
            logOutput("fugu", resultShell2.output, 2);
        } else if (!resultShell.output.trim().isEmpty()) {
            logOutput("fugu", resultShell.output, 3);
        }
        if (resultShell.timedOut) {
            LogStore.m3w("root", "[launch] fugu chain timed out after 180 s");
            return 1;
        }
        if (!resultShell2.output.contains("root adb ready") || !resultShell2.output.contains("FUGU_EXIT=0")) {
            LogStore.m3w("root", "[launch] fugu chain did not report root adb ready");
            return 1;
        }
        String strTrim2 = rootNative.shell(strConnectedSerial, "id", SHELL_TIMEOUT_MS).output.trim();
        logOutput("fugu", strTrim2, strTrim2.contains("uid=0") ? 2 : 3);
        if (strTrim2.isEmpty() || !strTrim2.contains("uid=0")) {
            LogStore.m3w("root", "[launch] adb shell is not uid 0 after fugu");
            return 1;
        }
        synchronized (LOCK) {
            sBootNote = strLocalBootId.isEmpty() ? "" : "boot " + strLocalBootId.substring(0, Math.min(8, strLocalBootId.length())) + " marked";
        }
        LogStore.m2i("root", "[launch] fugu chain complete (" + targetInfoTargetFor.name + ") · root adb ready · no reboot issued by RASPSU");
        return 0;
    }

    private static final class MochiResult {
        final int code;
        final String message;

        /* JADX INFO: renamed from: su */
        final boolean f4su;

        MochiResult(int i, boolean z, String str) {
            this.code = i;
            this.f4su = z;
            this.message = str;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:163:0x04bf  */
    /* JADX WARN: Code duplicated, block: B:167:0x04d3  */
    /* JADX WARN: Code duplicated, block: B:170:0x04e2 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:171:0x04e4  */
    /* JADX WARN: Code duplicated, block: B:175:0x04f2  */
    /* JADX WARN: Code duplicated, block: B:177:0x050a  */
    /* JADX WARN: Code duplicated, block: B:178:0x050d  */
    /* JADX WARN: Code duplicated, block: B:181:0x051b  */
    /* JADX WARN: Code duplicated, block: B:182:0x051e  */
    /* JADX WARN: Code duplicated, block: B:185:0x0559  */
    /* JADX WARN: Code duplicated, block: B:186:0x055c  */
    /* JADX WARN: Code duplicated, block: B:189:0x0598  */
    /* JADX WARN: Code duplicated, block: B:192:0x05bd  */
    /* JADX WARN: Code duplicated, block: B:195:0x05ce  */
    /* JADX WARN: Code duplicated, block: B:197:0x05d1  */
    /* JADX WARN: Code duplicated, block: B:201:0x05dc  */
    /* JADX WARN: Code duplicated, block: B:203:0x05df  */
    /* JADX WARN: Code duplicated, block: B:210:0x05ef  */
    /* JADX WARN: Code duplicated, block: B:212:0x0607  */
    /* JADX WARN: Code duplicated, block: B:213:0x060a  */
    /* JADX WARN: Code duplicated, block: B:216:0x0618  */
    /* JADX WARN: Code duplicated, block: B:217:0x061b  */
    /* JADX WARN: Code duplicated, block: B:221:0x0652  */
    /* JADX WARN: Code duplicated, block: B:222:0x0655  */
    /* JADX WARN: Code duplicated, block: B:281:0x04ea A[EDGE_INSN: B:281:0x04ea->B:173:0x04ea BREAK  A[LOOP:3: B:165:0x04d0->B:172:0x04e7], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:283:0x04e7 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:284:0x05cc A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:285:0x05d9 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:287:0x05d6 A[SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v103 */
    /* JADX WARN: Type inference failed for: r0v105 */
    /* JADX WARN: Type inference failed for: r0v135 */
    /* JADX WARN: Type inference failed for: r0v88, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r4v15 */
    /* JADX WARN: Type inference failed for: r4v16, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r4v43 */
    /* JADX WARN: Type inference failed for: r4v50 */
    /* JADX WARN: Type inference failed for: r4v64 */
    /* JADX WARN: Type inference failed for: r4v65 */
    public static MochiResult doMochiQuest2(RootNative rootNative) {
        String str;
        String str2;
        boolean z;
        String strLoopback;
        int i;
        String strLoopback2;
        int i2;
        boolean z2;
        String strLastLine;
        String strFirstLine;
        String str3;
        String str4;
        String strLastLine2;
        String strFirstLine2;
        String str5;
        String str6;
        int i3;
        ?? r0;
        long j;
        ?? r4;
        String strConnectedSerial = connectedSerial();
        int i4 = 0;
        if (strConnectedSerial == null) {
            return new MochiResult(1, false, "Not connected.");
        }
        LogStore.m2i("root", "[mochi] experimental Quest 2 root race starting (CVE-2026-98276)");
        long j2 = SHELL_TIMEOUT_MS;
        String strFirstLine3 = firstLine(rootNative.shell(strConnectedSerial, "uname -r 2>/dev/null", SHELL_TIMEOUT_MS).output, "");
        String strFirstLine4 = firstLine(rootNative.shell(strConnectedSerial, "getprop ro.build.version.incremental 2>/dev/null", SHELL_TIMEOUT_MS).output, "");
        LogStore.m2i("root", "[mochi] kernel " + safe(strFirstLine3) + " · build " + safe(strFirstLine4));
        if (!strFirstLine3.contains(MOCHI_Q2_KERNEL)) {
            return new MochiResult(1, false, "Mochi is calibrated for 4.19.325-cip132-st16-g78e749c3966f only (detected " + safe(strFirstLine3) + ", build " + safe(strFirstLine4) + ") · stopped without launching.");
        }
        if (parseBuild(strFirstLine4) < MOCHI_Q2_MIN_BUILD) {
            return new MochiResult(1, false, "Build " + safe(strFirstLine4) + " predates the Mochi targets (minimum 52371960021400150) · stopped without launching.");
        }
        if (loopback(rootNative, strConnectedSerial, "printf 'id\\n' | nc -w 5 127.0.0.1 4444 2>/dev/null").contains("uid=0")) {
            LogStore.m2i("root", "[mochi] root shell already answers; not running the race again");
            boolean zContains = loopback(rootNative, strConnectedSerial, "printf 'su -c id\\n' | nc -w 8 127.0.0.1 4444 2>/dev/null").contains("uid=0");
            if (zContains) {
                synchronized (LOCK) {
                    sSuVerified = true;
                }
            }
            return new MochiResult(0, zContains, "Mochi root shell already answers on 127.0.0.1:4444" + (zContains ? " · su active" : " · su not answering") + " · race skipped in this boot.");
        }
        String strFirstLine5 = firstLine(rootNative.shell(strConnectedSerial, "pidof mochi 2>/dev/null", SHELL_TIMEOUT_MS).output, "");
        if (strFirstLine5.isEmpty()) {
            File filePayload = rootNative.payload("mochi");
            File filePayload2 = rootNative.payload("mochi_magisk");
            if (!filePayload.isFile() || !filePayload2.isFile()) {
                LogStore.m1e("root", "[mochi] bundled payload missing: mochi / mochi_magisk");
                return new MochiResult(1, false, "The vaulted Mochi payloads are missing from this install · see console.");
            }
            if (!MOCHI_SHA256.equals(sha256Hex(filePayload)) || !MOCHI_MAGISK_SHA256.equals(sha256Hex(filePayload2))) {
                LogStore.m1e("root", "[mochi] payload digest mismatch · refusing to push");
                return new MochiResult(1, false, "Mochi payload digest mismatch · refusing to push.");
            }
            progress("mochi", "Staging Mochi payloads in /data/local/tmp/mochi…");
            RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "rm -rf /data/local/tmp/mochi; mkdir -p /data/local/tmp/mochi; chmod 0777 /data/local/tmp/mochi", SHELL_TIMEOUT_MS);
            if (resultShell.m5ok()) {
                RootNative.Result resultPush = rootNative.push(strConnectedSerial, filePayload.getAbsolutePath(), "/data/local/tmp/mochi/mochi");
                if (resultPush.m5ok()) {
                    RootNative.Result resultPush2 = rootNative.push(strConnectedSerial, filePayload2.getAbsolutePath(), "/data/local/tmp/mochi/mochi_magisk");
                    if (resultPush2.m5ok()) {
                        RootNative.Result resultShell2 = rootNative.shell(strConnectedSerial, "chmod 755 /data/local/tmp/mochi/mochi /data/local/tmp/mochi/mochi_magisk", SHELL_TIMEOUT_MS);
                        if (!resultShell2.m5ok()) {
                            logOutput("mochi", resultShell2.output, 3);
                            return new MochiResult(1, false, "Could not chmod Mochi payloads · see console.");
                        }
                        filePayload.delete();
                        filePayload2.delete();
                        String str7 = "-b " + strFirstLine4 + " ";
                        LogStore.m2i("root", "[mochi] tuning: " + MOCHI_TUNING.trim() + " " + str7.trim());
                        progress("mochi", "Running Mochi preflight…");
                        RootNative.Result resultShell3 = rootNative.shell(strConnectedSerial, "cd /data/local/tmp/mochi && ./mochi " + str7 + "-a 40000 -n 512 -f 1023 -x 0 -p 2>&1; echo __MOCHI_PREFLIGHT_EXIT=$?", MOCHI_PREFLIGHT_TIMEOUT_MS);
                        String str8 = resultShell3.output == null ? "" : resultShell3.output;
                        boolean zContains2 = str8.contains("__MOCHI_PREFLIGHT_EXIT=0");
                        String strFirstLine6 = "";
                        String str9 = "";
                        for (String str10 : str8.split("\\r?\\n")) {
                            String strTrim = str10.trim();
                            if (strTrim.startsWith("[-]") && str9.isEmpty()) {
                                str9 = strTrim;
                            }
                            if (strTrim.startsWith("[+] preflight ok")) {
                                strFirstLine6 = strTrim;
                            }
                        }
                        if (resultShell3.timedOut || !resultShell3.m5ok() || !zContains2 || strFirstLine6.isEmpty()) {
                            String strTrim2 = str8.replaceAll("__MOCHI_PREFLIGHT_EXIT=\\d+", "").trim();
                            if (strTrim2.length() > 240) {
                                strTrim2 = strTrim2.substring(0, 240);
                            }
                            if (!str9.isEmpty()) {
                                strFirstLine6 = str9;
                            } else if (strFirstLine6.isEmpty()) {
                                strFirstLine6 = firstLine(strTrim2, resultShell3.timedOut ? "timed out" : "no output");
                            }
                            if (str8.contains("TLS segment is underaligned")) {
                                str = " The loader rejected the payload before it could start: this build carries a stale mochi binary.";
                            } else {
                                str = "";
                            }
                            LogStore.m3w("root", "[mochi] preflight failed: " + strFirstLine6);
                            return new MochiResult(1, false, "Mochi preflight failed: " + strFirstLine6 + (zContains2 ? "" : " (exit nonzero)") + "." + str);
                        }
                        LogStore.m2i("root", "[mochi] " + strFirstLine6);
                        progress("mochi", "Starting Mochi race (experimental)…");
                        RootNative.Result resultShell4 = rootNative.shell(strConnectedSerial, "rm -f /data/local/tmp/mochi.log /data/local/tmp/mochi_magisk.log; cd /data/local/tmp/mochi && setsid sh -c './mochi " + str7 + "-a 40000 -n 512 -f 1023 -x 0 -c \"/data/local/tmp/mochi/mochi_magisk --post-root >> /data/local/tmp/mochi_magisk.log 2>&1\"' > /data/local/tmp/mochi.log 2>&1 < /dev/null & sleep 2; echo started:$!", 40000L);
                        String str11 = resultShell4.output == null ? "" : resultShell4.output;
                        if (!resultShell4.m5ok() || !str11.contains("started:")) {
                            logOutput("mochi", str11, 3);
                            if (resultShell4.timedOut) {
                                str2 = "Mochi launch command timed out · the root shell is busy or the race stalled.";
                            } else {
                                str2 = "Mochi did not start · see console.";
                            }
                            return new MochiResult(1, false, str2);
                        }
                        LogStore.m2i("root", "[mochi] race launched; watching /data/local/tmp/mochi.log for up to 25 min");
                        progress("mochi", "Mochi race running · watching log (experimental)…");
                        long jCurrentTimeMillis = System.currentTimeMillis();
                        long j3 = MOCHI_WINDOW_MS + jCurrentTimeMillis;
                        ?? r5 = "";
                        boolean z3 = false;
                        int i5 = 0;
                        long j4 = jCurrentTimeMillis;
                        while (true) {
                            if (System.currentTimeMillis() < j3 && sleep(2000L)) {
                                long jCurrentTimeMillis2 = System.currentTimeMillis();
                                RootNative.Result resultShell5 = rootNative.shell(strConnectedSerial, "N=$(wc -l < /data/local/tmp/mochi.log 2>/dev/null || echo 0); tail -n 40 /data/local/tmp/mochi.log 2>/dev/null; echo __MOCHI_LINES=$N", j2);
                                String str12 = resultShell5.output == null ? "" : resultShell5.output;
                                int iLastIndexOf = str12.lastIndexOf("__MOCHI_LINES=");
                                if (iLastIndexOf < 0) {
                                    i3 = -1;
                                    r0 = str12;
                                } else {
                                    String strSubstring = str12.substring(i4, iLastIndexOf);
                                    try {
                                        i3 = Integer.parseInt(firstLine(str12.substring(iLastIndexOf + "__MOCHI_LINES=".length()), "").trim());
                                        r0 = strSubstring;
                                    } catch (NumberFormatException e) {
                                        i3 = -1;
                                        r0 = strSubstring;
                                    }
                                }
                                if (r0.trim().isEmpty()) {
                                    j = j2;
                                    r4 = r5;
                                } else {
                                    if (i3 > i5) {
                                        String[] strArrSplit = r0.split("\\r?\\n");
                                        int iMax = Math.max(i4, strArrSplit.length - (i3 - i5));
                                        int i6 = i4;
                                        while (iMax < strArrSplit.length) {
                                            String strTrim3 = strArrSplit[iMax].trim();
                                            if (!strTrim3.isEmpty() && i6 < 8) {
                                                LogStore.add(strTrim3.startsWith("[-]") ? 3 : 2, "root", "[mochi] " + strTrim3);
                                                i6++;
                                            }
                                            iMax++;
                                            j2 = j2;
                                            strArrSplit = strArrSplit;
                                        }
                                        j = j2;
                                        i5 = i3;
                                        j4 = jCurrentTimeMillis2;
                                    } else {
                                        j = j2;
                                        if (!r0.equals(r5)) {
                                            j4 = jCurrentTimeMillis2;
                                        }
                                    }
                                    if (r0.contains("Q2ROOT WIN") || r0.contains("uid=0")) {
                                        z3 = true;
                                    }
                                    if (r0.contains("root shell on 127.0.0.1:4444") || r0.contains("uid=0(root)")) {
                                        z = true;
                                        if (!z) {
                                            LogStore.m3w("root", "[mochi] root shell marker not seen inside the watch window");
                                        }
                                        progress("mochi", "Verifying Mochi root shell…");
                                        strLoopback = "";
                                        for (i = 1; i <= 3; i++) {
                                            strLoopback = loopback(rootNative, strConnectedSerial, "printf 'id\\n' | nc -w 5 127.0.0.1 4444 2>/dev/null");
                                            if (strLoopback.contains("uid=0")) {
                                                break;
                                            }
                                            if (i < 3) {
                                                sleep(2000L);
                                            }
                                        }
                                        if (!strLoopback.contains("uid=0")) {
                                            strLastLine2 = lastLine(rootNative.shell(strConnectedSerial, "tail -n 20 /data/local/tmp/mochi.log 2>/dev/null", SHELL_TIMEOUT_MS).output);
                                            if (strLoopback.trim().isEmpty()) {
                                                strFirstLine2 = "no answer";
                                            } else {
                                                strFirstLine2 = firstLine(strLoopback, "no answer");
                                            }
                                            if (strLastLine2.isEmpty()) {
                                                str5 = "";
                                            } else {
                                                str5 = " · last log line: " + strLastLine2;
                                            }
                                            LogStore.m3w("root", "[mochi] root shell did not answer uid=0 (got: " + strFirstLine2 + ")" + str5);
                                            if (strLastLine2.isEmpty()) {
                                                str6 = "";
                                            } else {
                                                str6 = " · last log line: " + strLastLine2;
                                            }
                                            return new MochiResult(1, false, "Mochi did not yield uid=0 (got: " + strFirstLine2 + ")" + str6 + ". The exploit parent may be parked on purpose; reboot the headset before retrying.");
                                        }
                                        LogStore.m2i("root", "[mochi] root active (CVE-2026-98276 UDP race) · " + firstLine(strLoopback, "uid=0"));
                                        strLoopback2 = "";
                                        i2 = 1;
                                        while (true) {
                                            if (i2 <= 3) {
                                                z2 = false;
                                                break;
                                            }
                                            strLoopback2 = loopback(rootNative, strConnectedSerial, "printf 'su -c id\\n' | nc -w 8 127.0.0.1 4444 2>/dev/null");
                                            if (strLoopback2.contains("uid=0")) {
                                                z2 = true;
                                                break;
                                            }
                                            if (i2 < 3) {
                                                sleep(2500L);
                                            }
                                            i2++;
                                        }
                                        if (z2) {
                                            synchronized (LOCK) {
                                                sSuVerified = true;
                                            }
                                            LogStore.m2i("root", "[mochi] /system/bin/su answers uid=0; module overlay is active");
                                        } else {
                                            strLastLine = lastLine(rootNative.shell(strConnectedSerial, "tail -n 20 /data/local/tmp/mochi_magisk.log 2>/dev/null", SHELL_TIMEOUT_MS).output);
                                            if (strLoopback2.trim().isEmpty()) {
                                                strFirstLine = "no answer";
                                            } else {
                                                strFirstLine = firstLine(strLoopback2, "no answer");
                                            }
                                            if (strLastLine.isEmpty()) {
                                                str3 = "";
                                            } else {
                                                str3 = " · layer tail: " + strLastLine;
                                            }
                                            LogStore.m3w("root", "[mochi] root is up but su did not answer (" + strFirstLine + ")" + str3);
                                        }
                                        if (z2) {
                                            str4 = " · su active";
                                        } else {
                                            str4 = " · su did not answer yet";
                                        }
                                        return new MochiResult(0, z2, "Experimental Mochi root active · uid 0 · root shell 127.0.0.1:4444" + str4 + " · no reboot performed.");
                                    }
                                    r4 = r0;
                                }
                                if (jCurrentTimeMillis2 - j4 > MOCHI_IDLE_MS && jCurrentTimeMillis2 - jCurrentTimeMillis > j) {
                                    LogStore.m3w("root", "[mochi] no log progress for 120 s · stopping the watch");
                                    if (!z3) {
                                        String strFirstLine7 = firstLine(rootNative.shell(strConnectedSerial, "pidof mochi 2>/dev/null", j).output, "");
                                        if (!strFirstLine7.isEmpty()) {
                                            rootNative.shell(strConnectedSerial, "kill -9 " + strFirstLine7 + " 2>/dev/null", 10000L);
                                            LogStore.m3w("root", "[mochi] stalled race killed (pid " + strFirstLine7 + ")");
                                        }
                                    }
                                } else {
                                    i4 = 0;
                                    j2 = SHELL_TIMEOUT_MS;
                                    r5 = r4;
                                }
                            }
                            z = false;
                            if (!z) {
                                LogStore.m3w("root", "[mochi] root shell marker not seen inside the watch window");
                            }
                            progress("mochi", "Verifying Mochi root shell…");
                            strLoopback = "";
                            while (i <= 3) {
                                strLoopback = loopback(rootNative, strConnectedSerial, "printf 'id\\n' | nc -w 5 127.0.0.1 4444 2>/dev/null");
                                if (strLoopback.contains("uid=0")) {
                                    break;
                                    break;
                                }
                                if (i < 3) {
                                    sleep(2000L);
                                }
                            }
                            if (!strLoopback.contains("uid=0")) {
                                strLastLine2 = lastLine(rootNative.shell(strConnectedSerial, "tail -n 20 /data/local/tmp/mochi.log 2>/dev/null", SHELL_TIMEOUT_MS).output);
                                if (strLoopback.trim().isEmpty()) {
                                    strFirstLine2 = "no answer";
                                } else {
                                    strFirstLine2 = firstLine(strLoopback, "no answer");
                                }
                                if (strLastLine2.isEmpty()) {
                                    str5 = "";
                                } else {
                                    str5 = " · last log line: " + strLastLine2;
                                }
                                LogStore.m3w("root", "[mochi] root shell did not answer uid=0 (got: " + strFirstLine2 + ")" + str5);
                                if (strLastLine2.isEmpty()) {
                                    str6 = "";
                                } else {
                                    str6 = " · last log line: " + strLastLine2;
                                }
                                return new MochiResult(1, false, "Mochi did not yield uid=0 (got: " + strFirstLine2 + ")" + str6 + ". The exploit parent may be parked on purpose; reboot the headset before retrying.");
                            }
                            LogStore.m2i("root", "[mochi] root active (CVE-2026-98276 UDP race) · " + firstLine(strLoopback, "uid=0"));
                            strLoopback2 = "";
                            i2 = 1;
                            while (true) {
                                if (i2 <= 3) {
                                    z2 = false;
                                    break;
                                }
                                strLoopback2 = loopback(rootNative, strConnectedSerial, "printf 'su -c id\\n' | nc -w 8 127.0.0.1 4444 2>/dev/null");
                                if (strLoopback2.contains("uid=0")) {
                                    z2 = true;
                                    break;
                                }
                                if (i2 < 3) {
                                    sleep(2500L);
                                }
                                i2++;
                            }
                            if (z2) {
                                synchronized (LOCK) {
                                    sSuVerified = true;
                                    LogStore.m2i("root", "[mochi] /system/bin/su answers uid=0; module overlay is active");
                                }
                            } else {
                                strLastLine = lastLine(rootNative.shell(strConnectedSerial, "tail -n 20 /data/local/tmp/mochi_magisk.log 2>/dev/null", SHELL_TIMEOUT_MS).output);
                                if (strLoopback2.trim().isEmpty()) {
                                    strFirstLine = "no answer";
                                } else {
                                    strFirstLine = firstLine(strLoopback2, "no answer");
                                }
                                if (strLastLine.isEmpty()) {
                                    str3 = "";
                                } else {
                                    str3 = " · layer tail: " + strLastLine;
                                }
                                LogStore.m3w("root", "[mochi] root is up but su did not answer (" + strFirstLine + ")" + str3);
                            }
                            if (z2) {
                                str4 = " · su active";
                            } else {
                                str4 = " · su did not answer yet";
                            }
                            return new MochiResult(0, z2, "Experimental Mochi root active · uid 0 · root shell 127.0.0.1:4444" + str4 + " · no reboot performed.");
                        }
                    }
                    logOutput("mochi", resultPush2.output, 3);
                    return new MochiResult(1, false, "Push of mochi_magisk failed · see console.");
                }
                logOutput("mochi", resultPush.output, 3);
                return new MochiResult(1, false, "Push of mochi failed · see console.");
            }
            logOutput("mochi", resultShell.output, 3);
            return new MochiResult(1, false, "Could not prepare /data/local/tmp/mochi · see console.");
        }
        if (strFirstLine5.length() > 32) {
            strFirstLine5 = strFirstLine5.substring(0, 32);
        }
        return new MochiResult(1, false, "A Mochi process from an earlier attempt is still alive (pid " + strFirstLine5 + "). It is parked deliberately after a failed plant and must not be raced again in this boot. Reboot the headset, reconnect ADB, then tap Root.");
    }

    private static String loopback(RootNative rootNative, String str, String str2) {
        RootNative.Result resultShell = rootNative.shell(str, str2, SHELL_TIMEOUT_MS);
        return resultShell.output == null ? "" : resultShell.output.trim();
    }

    private static String sha256Hex(File file) {
        try {
            byte[] bArrDigest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(Paths.get(file.getAbsolutePath(), new String[0])));
            StringBuilder sb = new StringBuilder(bArrDigest.length * 2);
            for (byte b : bArrDigest) {
                sb.append(String.format(Locale.US, "%02x", Integer.valueOf(b & 255)));
            }
            return sb.toString();
        } catch (IOException | RuntimeException | NoSuchAlgorithmException e) {
            return "";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean doFuguHelper(RootNative rootNative) {
        String strConnectedSerial = connectedSerial();
        boolean z = false;
        if (strConnectedSerial == null) {
            return false;
        }
        RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "TIRAMISU_STAGE_DIR=/data/local/tmp/.raspsu TIRAMISU_KMI=android12-5.10 /data/local/tmp/.raspsu/raspsu-root", 180000L);
        if (resultShell.m5ok() && !resultShell.timedOut) {
            z = true;
        }
        logOutput("helper", resultShell.output, z ? 2 : 3);
        if (!z) {
            LogStore.m3w("root", "[helper] root stage exited nonzero or timed out");
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean doSuProbe(RootNative rootNative) {
        String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            return false;
        }
        String strTrim = rootNative.shell(strConnectedSerial, "(su -c id 2>/dev/null || /data/local/tmp/su -c id 2>/dev/null)", SHELL_TIMEOUT_MS).output.trim();
        boolean zContains = strTrim.contains("uid=0");
        if (strTrim.isEmpty()) {
            strTrim = "no su response";
        }
        logOutput("su", strTrim, zContains ? 2 : 3);
        if (zContains) {
            synchronized (LOCK) {
                sSuVerified = true;
            }
        }
        return zContains;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean doInstallManager(RootNative rootNative) {
        String strConnectedSerial = connectedSerial();
        boolean z = false;
        if (strConnectedSerial == null) {
            return false;
        }
        RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "pm install -r -g /data/local/tmp/.raspsu/SukiSU_Nova.apk", 180000L);
        if (resultShell.m5ok() && resultShell.output.contains("Success")) {
            z = true;
        }
        logOutput("manager", resultShell.output, z ? 2 : 3);
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logLoaderTail(RootNative rootNative, int i) {
        String strConnectedSerial = connectedSerial();
        if (strConnectedSerial == null) {
            return;
        }
        RootNative.Result resultShell = rootNative.shell(strConnectedSerial, "tail -n " + i + " /data/local/tmp/.raspsu/run-out.txt 2>/dev/null", SHELL_TIMEOUT_MS);
        if (resultShell.m5ok() && !resultShell.output.trim().isEmpty()) {
            logOutput("loader", resultShell.output, 2);
        }
        if (rootNative.shell(strConnectedSerial, "[ -e /dev/.root_success ] && echo yes || echo no", SHELL_TIMEOUT_MS).output.contains("yes")) {
            LogStore.m2i("root", "[su] /dev/.root_success present");
        }
    }

    private static void submit(Context context, final String str, String str2, final Task task) {
        final Context applicationContext = context.getApplicationContext();
        synchronized (LOCK) {
            if (sBusy) {
                LogStore.m3w("root", "[" + str + "] busy: " + sState.step + " is still running");
            } else {
                sBusy = true;
                sState = new RootState(RootState.Phase.WORKING, str, str2, sSerial, sBootNote, sStaged, sSuVerified, sBypassOn, sBypassNote, System.currentTimeMillis());
                notifyListeners();
                executor().execute(new Runnable() { // from class: com.raspsu.app.root.RootEngine.13
                    @Override // java.lang.Runnable
                    public void run() {
                        String str3;
                        boolean z = true;
                        try {
                            task.run(new RootNative(applicationContext), applicationContext);
                            synchronized (RootEngine.LOCK) {
                                if (RootEngine.sBusy) {
                                    RootEngine.sBusy = false;
                                    if (RootEngine.sState.phase == RootState.Phase.WORKING) {
                                        RootEngine.sState = new RootState(RootState.Phase.FAILED, str, "Operation ended without a result.", RootEngine.sSerial, RootEngine.sBootNote, RootEngine.sStaged, RootEngine.sSuVerified, RootEngine.sBypassOn, RootEngine.sBypassNote, System.currentTimeMillis());
                                    }
                                } else {
                                    z = false;
                                }
                            }
                            if (!z) {
                            }
                        } catch (Throwable th) {
                            try {
                                String simpleName = th.getClass().getSimpleName();
                                if (th.getMessage() == null) {
                                    str3 = "";
                                } else {
                                    str3 = ": " + th.getMessage();
                                }
                                String str4 = simpleName + str3;
                                LogStore.m1e("root", "[" + str + "] unexpected failure: " + str4);
                                RootEngine.finish(RootState.Phase.FAILED, str, "Unexpected failure · " + str4);
                                synchronized (RootEngine.LOCK) {
                                    if (RootEngine.sBusy) {
                                        RootEngine.sBusy = false;
                                        if (RootEngine.sState.phase == RootState.Phase.WORKING) {
                                            RootEngine.sState = new RootState(RootState.Phase.FAILED, str, "Operation ended without a result.", RootEngine.sSerial, RootEngine.sBootNote, RootEngine.sStaged, RootEngine.sSuVerified, RootEngine.sBypassOn, RootEngine.sBypassNote, System.currentTimeMillis());
                                        }
                                    } else {
                                        z = false;
                                    }
                                    if (!z) {
                                    }
                                }
                            } finally {
                                synchronized (RootEngine.LOCK) {
                                    if (RootEngine.sBusy) {
                                        RootEngine.sBusy = false;
                                        if (RootEngine.sState.phase == RootState.Phase.WORKING) {
                                            RootEngine.sState = new RootState(RootState.Phase.FAILED, str, "Operation ended without a result.", RootEngine.sSerial, RootEngine.sBootNote, RootEngine.sStaged, RootEngine.sSuVerified, RootEngine.sBypassOn, RootEngine.sBypassNote, System.currentTimeMillis());
                                        }
                                    } else {
                                        z = false;
                                    }
                                    if (z) {
                                        RootEngine.notifyListeners();
                                    }
                                }
                            }
                        }
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void finish(RootState.Phase phase, String str, String str2) {
        synchronized (LOCK) {
            sBusy = false;
            sState = new RootState(phase, str, str2, sSerial, sBootNote, sStaged, sSuVerified, sBypassOn, sBypassNote, System.currentTimeMillis());
        }
        LogStore.m0d("root", "state " + String.valueOf(phase) + " · " + str + " · " + str2);
        notifyListeners();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void progress(String str, String str2) {
        synchronized (LOCK) {
            sState = new RootState(RootState.Phase.WORKING, str, str2, sSerial, sBootNote, sStaged, sSuVerified, sBypassOn, sBypassNote, System.currentTimeMillis());
        }
        notifyListeners();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void notifyListeners() {
        synchronized (LOCK) {
            if (LISTENERS.isEmpty()) {
                return;
            }
            final ArrayList arrayList = new ArrayList(LISTENERS);
            MAIN.post(new Runnable() { // from class: com.raspsu.app.root.RootEngine.14
                @Override // java.lang.Runnable
                public void run() {
                    RootState rootStateState = RootEngine.state();
                    Iterator it = arrayList.iterator();
                    while (it.hasNext()) {
                        ((Listener) it.next()).onRootState(rootStateState);
                    }
                }
            });
        }
    }

    private static ExecutorService executor() {
        ExecutorService executorService;
        synchronized (LOCK) {
            if (sExecutor == null) {
                sExecutor = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: com.raspsu.app.root.RootEngine.15
                    @Override // java.util.concurrent.ThreadFactory
                    public Thread newThread(Runnable runnable) {
                        Thread thread = new Thread(runnable, "raspsu-root");
                        thread.setDaemon(true);
                        return thread;
                    }
                });
            }
            executorService = sExecutor;
        }
        return executorService;
    }

    private static boolean rejectIfBusy(String str) {
        boolean z;
        synchronized (LOCK) {
            z = sBusy;
        }
        if (z) {
            LogStore.m3w("root", "[" + str + "] another root operation is still running");
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String connectedSerial() {
        String str;
        synchronized (LOCK) {
            str = sSerial.isEmpty() ? null : sSerial;
        }
        return str;
    }

    private static boolean staged() {
        boolean z;
        synchronized (LOCK) {
            z = sStaged;
        }
        return z;
    }

    private static boolean suVerified() {
        boolean z;
        synchronized (LOCK) {
            z = sSuVerified;
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static RootState.Phase phaseAfterAction() {
        RootState.Phase phase;
        synchronized (LOCK) {
            phase = sSuVerified ? RootState.Phase.SU_READY : RootState.Phase.READY;
        }
        return phase;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean requireAdb(RootNative rootNative, String str) {
        if (!rootNative.available()) {
            LogStore.m1e("root", "[" + str + "] bundled adb client missing or not executable at " + rootNative.adbPath());
            finish(RootState.Phase.FAILED, str, "Bundled adb client missing or not executable.");
            return false;
        }
        RootNative.Result resultStartServer = rootNative.startServer();
        boolean z = RootNative.looksLikeDaemonBroken(resultStartServer.output) || RootNative.looksLikeSocketDenied(resultStartServer.output);
        if (!resultStartServer.m5ok() || z) {
            LogStore.m3w("root", "[" + str + "] local adb server not answering · restarting it");
            if (!resetServer(rootNative) || !startServerOk(rootNative)) {
                finish(RootState.Phase.FAILED, str, "Local adb server did not start · see the console log for adb output.");
                return false;
            }
        }
        return true;
    }

    private static boolean startServerOk(RootNative rootNative) {
        RootNative.Result resultStartServer = rootNative.startServer();
        boolean z = (!resultStartServer.m5ok() || RootNative.looksLikeDaemonBroken(resultStartServer.output) || RootNative.looksLikeSocketDenied(resultStartServer.output)) ? false : true;
        if (!z) {
            logOutput("connect", resultStartServer.output, 3);
        }
        return z;
    }

    private static String localBootId() {
        try {
            return new String(Files.readAllBytes(Paths.get("/proc/sys/kernel/random/boot_id", new String[0])), StandardCharsets.UTF_8).trim();
        } catch (IOException | RuntimeException e) {
            return "";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean sleep(long j) {
        try {
            Thread.sleep(j);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logOutput(String str, String str2, int i) {
        if (str2 == null || str2.isEmpty()) {
            return;
        }
        int i2 = 0;
        int i3 = 0;
        for (String str3 : str2.split("\\r?\\n")) {
            String strTrim = str3.trim();
            if (!strTrim.isEmpty()) {
                if (i3 >= MAX_LOGGED_LINES) {
                    i2++;
                } else {
                    if (strTrim.length() > MAX_LOG_LINE_CHARS) {
                        strTrim = strTrim.substring(0, 199) + "…";
                    }
                    LogStore.add(i, "root", "[" + str + "] " + strTrim);
                    i3++;
                }
            }
        }
        if (i2 > 0) {
            LogStore.add(i, "root", "[" + str + "] … " + i2 + " more line(s) omitted");
        }
    }

    private static String lastLine(String str) {
        if (str == null) {
            return "";
        }
        String[] strArrSplit = str.split("\\r?\\n");
        for (int length = strArrSplit.length - 1; length >= 0; length--) {
            String strTrim = strArrSplit[length].trim();
            if (!strTrim.isEmpty()) {
                return strTrim;
            }
        }
        return "";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String firstLine(String str, String str2) {
        if (str != null) {
            for (String str3 : str.split("\\r?\\n")) {
                String strTrim = str3.trim();
                if (!strTrim.isEmpty()) {
                    if (strTrim.length() <= 140) {
                        return strTrim;
                    }
                    return strTrim.substring(0, 139) + "…";
                }
            }
        }
        return str2;
    }

    private static String safe(String str) {
        return (str == null || str.isEmpty()) ? "unknown" : str;
    }
}
