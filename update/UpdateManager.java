package com.raspsu.app.update;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import com.raspsu.app.BuildInfo;
import com.raspsu.app.diag.LogStore;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class UpdateManager {
    private static final String API_LATEST = "https://api.github.com/repos/easyemailbecausealt-cell/raspsu/releases/latest";
    private static final String API_LIST = "https://api.github.com/repos/easyemailbecausealt-cell/raspsu/releases?per_page=10";
    private static final String APK_MIME = "application/vnd.android.package-archive";
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final long MAX_APK_BYTES = 268435456;
    private static final int MAX_JSON_BYTES = 524288;
    private static final int READ_TIMEOUT_MS = 30000;
    public static final String REPO = "easyemailbecausealt-cell/raspsu";
    public static final int RESULT_NEED_PERMISSION = 1;
    public static final int RESULT_NO_INSTALLER = 3;
    public static final int RESULT_NO_UPDATE = 2;
    public static final int RESULT_STARTED = 0;
    private static final String TAG = "updates";

    /* JADX INFO: renamed from: UA */
    private static final String f9UA = "RASPSU-Updater";
    private static boolean sAutoChecked;
    private static boolean sAwaitingInstallPermission;
    private static boolean sBusy;
    private static ExecutorService sExecutor;
    private static File sReadyFile;
    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static String sMessage = "Not checked yet.";
    private static String sVersion = "";

    public interface Listener {
        void onSnapshot(Snapshot snapshot);
    }

    private UpdateManager() {
    }

    public static final class Snapshot {
        public final boolean busy;
        public final String message;
        public final boolean ready;
        public final String version;

        Snapshot(boolean z, boolean z2, String str, String str2) {
            this.busy = z;
            this.ready = z2;
            this.version = str;
            this.message = str2;
        }
    }

    public static Snapshot snapshot() {
        Snapshot snapshot;
        synchronized (LOCK) {
            snapshot = new Snapshot(sBusy, sReadyFile != null && sReadyFile.isFile(), sVersion, sMessage);
        }
        return snapshot;
    }

    public static void autoCheck(Activity activity) {
        synchronized (LOCK) {
            if (sAutoChecked) {
                return;
            }
            sAutoChecked = true;
            check(activity, true, null);
        }
    }

    public static void check(final Activity activity, final boolean z, final Listener listener) {
        final Context applicationContext = activity.getApplicationContext();
        synchronized (LOCK) {
            if (sBusy) {
                deliver(listener);
                return;
            }
            sBusy = true;
            sMessage = "Checking GitHub for releases…";
            deliver(listener);
            LogStore.m2i(TAG, "checking easyemailbecausealt-cell/raspsu for updates");
            executor().execute(new Runnable() { // from class: com.raspsu.app.update.UpdateManager.1
                @Override // java.lang.Runnable
                public void run() throws Throwable {
                    final boolean z2;
                    final File fileDownload;
                    String str;
                    final String str2 = "";
                    try {
                        Release releaseFetchLatest = UpdateManager.fetchLatest();
                        if (releaseFetchLatest == null) {
                            str = "No releases published yet.";
                            z2 = false;
                            fileDownload = null;
                        } else if (!UpdateManager.isNewer(releaseFetchLatest.version, BuildInfo.VERSION_NAME)) {
                            str = "Up to date · " + BuildInfo.versionLine() + ".";
                            z2 = false;
                            fileDownload = null;
                        } else if (releaseFetchLatest.apkUrl.isEmpty()) {
                            str = "Release " + releaseFetchLatest.tag + " has no APK asset.";
                            z2 = false;
                            fileDownload = null;
                        } else {
                            str2 = releaseFetchLatest.version;
                            String str3 = "Downloading " + releaseFetchLatest.tag + "…";
                            synchronized (UpdateManager.LOCK) {
                                UpdateManager.sMessage = str3;
                            }
                            UpdateManager.deliver(listener);
                            fileDownload = UpdateManager.download(applicationContext, releaseFetchLatest);
                            try {
                                UpdateManager.validate(applicationContext, fileDownload, releaseFetchLatest);
                                z2 = true;
                                try {
                                    str = "Update " + releaseFetchLatest.tag + " downloaded · " + UpdateManager.megabytes(fileDownload.length()) + " · signature verified.";
                                } catch (Exception e) {
                                    e = e;
                                    str = "Update check failed · " + UpdateManager.describe(e);
                                    LogStore.m3w(UpdateManager.TAG, str);
                                }
                            } catch (Exception e2) {
                                e = e2;
                                z2 = false;
                            }
                        }
                    } catch (Exception e3) {
                        e = e3;
                        z2 = false;
                        fileDownload = null;
                    }
                    synchronized (UpdateManager.LOCK) {
                        UpdateManager.sBusy = false;
                        UpdateManager.sReadyFile = z2 ? fileDownload : null;
                        UpdateManager.sVersion = str2;
                        UpdateManager.sMessage = str;
                    }
                    UpdateManager.MAIN.post(new Runnable() { // from class: com.raspsu.app.update.UpdateManager.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (z2) {
                                LogStore.m2i(UpdateManager.TAG, "update " + str2 + " ready at " + fileDownload.getName());
                            }
                            UpdateManager.deliver(listener);
                            if (z && z2) {
                                UpdateManager.showInstallDialog(activity);
                            }
                        }
                    });
                }
            });
        }
    }

    public static int install(Activity activity) {
        File file;
        synchronized (LOCK) {
            file = sReadyFile;
        }
        if (file == null || !file.isFile()) {
            return 2;
        }
        if (!activity.getPackageManager().canRequestPackageInstalls()) {
            try {
                activity.startActivity(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + activity.getPackageName())));
            } catch (ActivityNotFoundException e) {
                LogStore.m3w(TAG, "unknown-sources settings unavailable");
            }
            synchronized (LOCK) {
                sAwaitingInstallPermission = true;
            }
            return 1;
        }
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.setDataAndType(UpdateProvider.uriFor(activity, file), APK_MIME);
        intent.addFlags(268435457);
        try {
            activity.startActivity(intent);
            LogStore.m2i(TAG, "installer opened for " + file.getName());
            return 0;
        } catch (ActivityNotFoundException e2) {
            LogStore.m3w(TAG, "no package installer available");
            return 3;
        }
    }

    public static void promptInstall(Activity activity) {
        showInstallDialog(activity);
    }

    public static void resumePendingInstall(Activity activity) {
        boolean z;
        synchronized (LOCK) {
            z = sAwaitingInstallPermission;
            sAwaitingInstallPermission = false;
        }
        if (z) {
            promptInstall(activity);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showInstallDialog(final Activity activity) {
        Snapshot snapshot = snapshot();
        if (!snapshot.ready || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("RASPSU " + snapshot.version + " ready");
        builder.setMessage("The update was downloaded and its package name, version and signing certificate match this build. Android will ask you to confirm the install.");
        builder.setPositiveButton("Install", new DialogInterface.OnClickListener() { // from class: com.raspsu.app.update.UpdateManager.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                int iInstall = UpdateManager.install(activity);
                if (iInstall == 1) {
                    Toast.makeText(activity, "Allow installs from RASPSU, then tap Install update.", 1).show();
                } else if (iInstall == 3) {
                    Toast.makeText(activity, "No package installer available.", 1).show();
                }
            }
        });
        builder.setNegativeButton("Later", (DialogInterface.OnClickListener) null);
        builder.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void deliver(final Listener listener) {
        if (listener == null) {
            return;
        }
        final Snapshot snapshot = snapshot();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            listener.onSnapshot(snapshot);
        } else {
            MAIN.post(new Runnable() { // from class: com.raspsu.app.update.UpdateManager.3
                @Override // java.lang.Runnable
                public void run() {
                    listener.onSnapshot(snapshot);
                }
            });
        }
    }

    private static synchronized ExecutorService executor() {
        if (sExecutor == null) {
            sExecutor = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: com.raspsu.app.update.UpdateManager.4
                @Override // java.util.concurrent.ThreadFactory
                public Thread newThread(Runnable runnable) {
                    Thread thread = new Thread(runnable, "raspsu-updater");
                    thread.setDaemon(true);
                    return thread;
                }
            });
        }
        return sExecutor;
    }

    private static final class Release {
        final String apkName;
        final long apkSize;
        final String apkUrl;
        final String tag;
        final String version;

        Release(String str, String str2, String str3, String str4, long j) {
            this.tag = str;
            this.version = str2;
            this.apkUrl = str3;
            this.apkName = str4;
            this.apkSize = j;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Release fetchLatest() throws Throwable {
        Release release;
        String strHttpGet = httpGet(API_LATEST, MAX_JSON_BYTES);
        if (strHttpGet != null) {
            try {
                return parseRelease(new JSONObject(strHttpGet));
            } catch (JSONException e) {
                throw new IOException("latest release JSON invalid");
            }
        }
        String strHttpGet2 = httpGet(API_LIST, MAX_JSON_BYTES);
        if (strHttpGet2 == null) {
            return null;
        }
        try {
            JSONArray jSONArray = new JSONArray(strHttpGet2);
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                if (!jSONObject.optBoolean("draft", false) && !jSONObject.optBoolean("prerelease", false) && (release = parseRelease(jSONObject)) != null && !release.apkUrl.isEmpty()) {
                    return release;
                }
            }
            return null;
        } catch (JSONException e2) {
            throw new IOException("release list JSON invalid");
        }
    }

    /* JADX WARN: Code duplicated, block: B:27:0x0076  */
    private static Release parseRelease(JSONObject jSONObject) throws JSONException {
        long jOptLong;
        String str;
        String str2;
        String strTrim = jSONObject.optString("tag_name", "").trim();
        JSONObject jSONObject2 = null;
        if (strTrim.isEmpty()) {
            return null;
        }
        String strNormalizeVersion = normalizeVersion(strTrim);
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("assets");
        if (jSONArrayOptJSONArray != null) {
            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
                if (jSONObjectOptJSONObject != null) {
                    String strOptString = jSONObjectOptJSONObject.optString("name", "");
                    if (strOptString.toLowerCase(Locale.US).endsWith(".apk") && (jSONObject2 == null || strOptString.equalsIgnoreCase("RASPSU.apk"))) {
                        if (!strOptString.equalsIgnoreCase("RASPSU.apk")) {
                            jSONObject2 = jSONObjectOptJSONObject;
                        } else {
                            jSONObject2 = jSONObjectOptJSONObject;
                            break;
                        }
                    }
                }
            }
            if (jSONObject2 != null) {
                String strOptString2 = jSONObject2.optString("browser_download_url", "");
                String strOptString3 = jSONObject2.optString("name", "RASPSU.apk");
                jOptLong = jSONObject2.optLong("size", 0L);
                str2 = strOptString3;
                str = strOptString2;
            } else {
                jOptLong = 0;
                str = "";
                str2 = str;
            }
        } else {
            jOptLong = 0;
            str = "";
            str2 = str;
        }
        return new Release(strTrim, strNormalizeVersion, str, str2, jOptLong);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static File download(Context context, Release release) throws IOException {
        File file = new File(context.getCacheDir(), "update");
        if (!file.isDirectory() && !file.mkdirs()) {
            throw new IOException("cannot create update cache");
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                if (file2.isFile()) {
                    file2.delete();
                }
            }
        }
        String strReplaceAll = release.tag.replaceAll("[^A-Za-z0-9._-]", "_");
        File file3 = new File(file, "RASPSU-" + strReplaceAll + ".apk.part");
        File file4 = new File(file, "RASPSU-" + strReplaceAll + ".apk");
        HttpURLConnection httpURLConnection = null;
        try {
            try {
                HttpURLConnection httpURLConnectionOpen = open(release.apkUrl);
                int responseCode = httpURLConnectionOpen.getResponseCode();
                if (responseCode != 200) {
                    throw new IOException("APK download HTTP " + responseCode);
                }
                long contentLengthLong = httpURLConnectionOpen.getContentLengthLong();
                if (release.apkSize > 0 && contentLengthLong > 0 && contentLengthLong != release.apkSize) {
                    throw new IOException("APK size mismatch from GitHub");
                }
                BufferedInputStream bufferedInputStream = new BufferedInputStream(httpURLConnectionOpen.getInputStream());
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(file3);
                    try {
                        byte[] bArr = new byte[65536];
                        long j = 0;
                        while (true) {
                            int i = bufferedInputStream.read(bArr);
                            if (i > 0) {
                                j += (long) i;
                                if (j > MAX_APK_BYTES) {
                                    throw new IOException("APK exceeds size cap");
                                }
                                fileOutputStream.write(bArr, 0, i);
                            } else {
                                fileOutputStream.getFD().sync();
                                fileOutputStream.close();
                                bufferedInputStream.close();
                                if (j <= 0) {
                                    throw new IOException("APK download empty");
                                }
                                if (release.apkSize > 0 && j != release.apkSize) {
                                    throw new IOException("APK download truncated");
                                }
                                if (!file3.renameTo(file4)) {
                                    throw new IOException("cannot finalize APK download");
                                }
                                if (httpURLConnectionOpen != null) {
                                    httpURLConnectionOpen.disconnect();
                                }
                                return file4;
                            }
                        }
                    } catch (Throwable th) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                } catch (Throwable th3) {
                    try {
                        bufferedInputStream.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                    throw th3;
                }
            } catch (IOException e) {
                file3.delete();
                file4.delete();
                throw e;
            }
        } catch (Throwable th5) {
            if (0 != 0) {
                httpURLConnection.disconnect();
            }
            throw th5;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void validate(Context context, File file, Release release) throws IOException {
        PackageManager packageManager = context.getPackageManager();
        PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(file.getAbsolutePath(), 134217728);
        if (packageArchiveInfo == null) {
            throw new IOException("downloaded file is not an APK");
        }
        if (!BuildInfo.PACKAGE.equals(packageArchiveInfo.packageName)) {
            throw new IOException("downloaded package is " + packageArchiveInfo.packageName);
        }
        if (packageArchiveInfo.getLongVersionCode() <= 19) {
            throw new IOException("downloaded version code is not newer");
        }
        Signature[] apkContentsSigners = packageArchiveInfo.signingInfo == null ? null : packageArchiveInfo.signingInfo.getApkContentsSigners();
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(BuildInfo.PACKAGE, 134217728);
            Signature[] apkContentsSigners2 = packageInfo.signingInfo != null ? packageInfo.signingInfo.getApkContentsSigners() : null;
            if (apkContentsSigners == null || apkContentsSigners.length == 0 || apkContentsSigners2 == null || apkContentsSigners2.length == 0 || !MessageDigest.isEqual(apkContentsSigners[0].toByteArray(), apkContentsSigners2[0].toByteArray())) {
                throw new IOException("downloaded APK signer does not match this build");
            }
            LogStore.m2i(TAG, "validated " + release.tag + " versionCode " + packageArchiveInfo.getLongVersionCode());
        } catch (PackageManager.NameNotFoundException e) {
            throw new IOException("installed package not found");
        }
    }

    private static HttpURLConnection open(String str) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        httpURLConnection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        httpURLConnection.setReadTimeout(READ_TIMEOUT_MS);
        httpURLConnection.setInstanceFollowRedirects(true);
        httpURLConnection.setRequestProperty("User-Agent", f9UA);
        httpURLConnection.setRequestProperty("Accept", "application/vnd.github+json");
        return httpURLConnection;
    }

    private static String httpGet(String str, int i) throws Throwable {
        HttpURLConnection httpURLConnection = null;
        try {
            HttpURLConnection httpURLConnectionOpen = open(str);
            try {
                int responseCode = httpURLConnectionOpen.getResponseCode();
                if (responseCode != 404) {
                    if (responseCode != 200) {
                        throw new IOException("GitHub HTTP " + responseCode);
                    }
                    BufferedInputStream bufferedInputStream = new BufferedInputStream(httpURLConnectionOpen.getInputStream());
                    try {
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        try {
                            byte[] bArr = new byte[16384];
                            while (true) {
                                int i2 = bufferedInputStream.read(bArr);
                                if (i2 > 0) {
                                    if (byteArrayOutputStream.size() + i2 > i) {
                                        throw new IOException("GitHub response too large");
                                    }
                                    byteArrayOutputStream.write(bArr, 0, i2);
                                } else {
                                    String str2 = new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
                                    byteArrayOutputStream.close();
                                    bufferedInputStream.close();
                                    if (httpURLConnectionOpen != null) {
                                        httpURLConnectionOpen.disconnect();
                                    }
                                    return str2;
                                }
                            }
                        } catch (Throwable th) {
                            try {
                                byteArrayOutputStream.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                            throw th;
                        }
                    } catch (Throwable th3) {
                        try {
                            bufferedInputStream.close();
                        } catch (Throwable th4) {
                            th3.addSuppressed(th4);
                        }
                        throw th3;
                    }
                } else {
                    if (httpURLConnectionOpen != null) {
                        httpURLConnectionOpen.disconnect();
                    }
                    return null;
                }
            } catch (Throwable th5) {
                th = th5;
                httpURLConnection = httpURLConnectionOpen;
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
                throw th;
            }
        } catch (Throwable th6) {
            th = th6;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isNewer(String str, String str2) {
        int[] iArrVersionParts = versionParts(str);
        int[] iArrVersionParts2 = versionParts(str2);
        if (iArrVersionParts.length == 0) {
            return false;
        }
        int iMax = Math.max(iArrVersionParts.length, iArrVersionParts2.length);
        int i = 0;
        while (i < iMax) {
            int i2 = i < iArrVersionParts.length ? iArrVersionParts[i] : 0;
            int i3 = i < iArrVersionParts2.length ? iArrVersionParts2[i] : 0;
            if (i2 != i3) {
                return i2 > i3;
            }
            i++;
        }
        return false;
    }

    private static int[] versionParts(String str) {
        if (str == null) {
            return new int[0];
        }
        String strTrim = str.trim();
        if (strTrim.startsWith("v") || strTrim.startsWith("V")) {
            strTrim = strTrim.substring(1);
        }
        String[] strArrSplit = strTrim.split("\\.");
        int[] iArr = new int[strArrSplit.length];
        for (int i = 0; i < strArrSplit.length; i++) {
            int i2 = 0;
            while (i2 < strArrSplit[i].length() && Character.isDigit(strArrSplit[i].charAt(i2))) {
                i2++;
            }
            if (i2 != 0) {
                try {
                    iArr[i] = Integer.parseInt(strArrSplit[i].substring(0, i2));
                } catch (NumberFormatException e) {
                    return new int[0];
                }
            } else {
                return new int[0];
            }
        }
        return iArr;
    }

    private static String normalizeVersion(String str) {
        String strTrim = str.trim();
        if (strTrim.startsWith("v") || strTrim.startsWith("V")) {
            return strTrim.substring(1);
        }
        return strTrim;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String megabytes(long j) {
        return String.format(Locale.US, "%.1f MB", Double.valueOf(j / 1048576.0d));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String describe(Exception exc) {
        String message = exc.getMessage();
        return exc.getClass().getSimpleName() + ((message == null || message.isEmpty()) ? "" : ": " + message);
    }
}
