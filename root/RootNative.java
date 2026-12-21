package com.raspsu.app.root;

import android.content.Context;
import android.util.Log;
import com.raspsu.app.BuildInfo;
import com.raspsu.app.p000ui.Glyphs;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
final class RootNative {
    private static final String ADB_BINARY = "libraspsu_root_adb.so";
    private static final int KILL_GRACE_SECONDS = 5;
    private static final int MAX_OUTPUT_BYTES = 65536;
    static final int SERVER_PORT = 5038;
    private static final String SHELL_PATH = "/system/bin:/system/xbin:/vendor/bin";
    private final File adb;
    private final Context app;
    private final File home;
    private final File nativeDir;
    private final File tmp;

    static final class Result {
        final int exitCode;
        final String output;
        final boolean started;
        final boolean timedOut;

        Result(boolean z, boolean z2, int i, String str) {
            this.started = z;
            this.timedOut = z2;
            this.exitCode = i;
            this.output = str;
        }

        /* JADX INFO: renamed from: ok */
        boolean m5ok() {
            return this.started && !this.timedOut && this.exitCode == 0;
        }
    }

    RootNative(Context context) {
        this.app = context.getApplicationContext();
        this.nativeDir = new File(this.app.getApplicationInfo().nativeLibraryDir);
        this.adb = new File(this.nativeDir, ADB_BINARY);
        this.home = new File(this.app.getFilesDir(), "adbhome");
        this.tmp = this.app.getCacheDir();
    }

    String adbPath() {
        return this.adb.getAbsolutePath();
    }

    File payload(String str) {
        if (Vault.isVaulted(str)) {
            try {
                return Vault.resolve(this.app, str);
            } catch (IOException e) {
                Log.w(BuildInfo.APP_NAME, "vault resolve failed: " + str + " (" + e.getMessage() + ")");
                return new File(this.nativeDir, str + ".missing");
            }
        }
        return new File(this.nativeDir, str);
    }

    String assetText(String str) {
        try {
            return Vault.readText(this.app, str);
        } catch (IOException e) {
            Log.w(BuildInfo.APP_NAME, "vault text failed: " + str + " (" + e.getMessage() + ")");
            return null;
        }
    }

    boolean available() {
        return this.adb.isFile() && this.adb.canExecute();
    }

    Result pair(String str, String str2) {
        return raw(new String[]{"pair", str, str2}, 70000L);
    }

    Result connect(String str) {
        return raw(new String[]{"connect", str}, 12000L);
    }

    Result disconnect(String str) {
        return raw(new String[]{"disconnect", str}, 10000L);
    }

    Result killServer() {
        return raw(new String[]{"kill-server"}, 10000L);
    }

    Result startServer() {
        return raw(new String[]{"start-server"}, 20000L);
    }

    Result devices() {
        return raw(new String[]{"devices"}, 20000L);
    }

    Result mdnsServices(long j) {
        return raw(new String[]{"mdns", "services"}, j);
    }

    Result push(String str, String str2, String str3) {
        return raw(new String[]{"-s", str, "push", str2, str3}, 120000L);
    }

    Result shell(String str, String str2, long j) {
        return raw(new String[]{"-s", str, "shell", str2}, j);
    }

    private Result raw(String[] strArr, long j) {
        String strTrim;
        int iExitValue = -1;
        boolean z = false;
        if (!available()) {
            return new Result(false, false, -1, "adb client missing at " + this.adb.getAbsolutePath());
        }
        if (!this.home.isDirectory() && !this.home.mkdirs()) {
            return new Result(false, false, -1, "cannot create adb home " + this.home.getAbsolutePath());
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add(this.adb.getAbsolutePath());
        arrayList.add("-P");
        arrayList.add(Integer.toString(SERVER_PORT));
        for (String str : strArr) {
            arrayList.add(str);
        }
        ProcessBuilder processBuilder = new ProcessBuilder(arrayList);
        processBuilder.directory(this.home);
        processBuilder.redirectErrorStream(true);
        Map<String, String> mapEnvironment = processBuilder.environment();
        mapEnvironment.put("HOME", this.home.getAbsolutePath());
        mapEnvironment.put("TMPDIR", this.tmp.getAbsolutePath());
        mapEnvironment.put("ADB_MDNS", "1");
        mapEnvironment.put("ANDROID_ADB_SERVER_PORT", Integer.toString(SERVER_PORT));
        mapEnvironment.put("PATH", SHELL_PATH);
        try {
            Process processStart = processBuilder.start();
            try {
                closeQuietly(processStart.getOutputStream());
            } catch (RuntimeException e) {
            }
            final InputStream inputStream = processStart.getInputStream();
            final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            Thread thread = new Thread(new Runnable() { // from class: com.raspsu.app.root.RootNative.1
                @Override // java.lang.Runnable
                public void run() {
                    byte[] bArr = new byte[4096];
                    int iMin = 0;
                    while (true) {
                        try {
                            int i = inputStream.read(bArr);
                            if (i == -1) {
                                break;
                            }
                            int i2 = RootNative.MAX_OUTPUT_BYTES - iMin;
                            if (i2 > 0) {
                                byteArrayOutputStream.write(bArr, 0, Math.min(i, i2));
                                iMin += Math.min(i, i2);
                            }
                        } catch (IOException e2) {
                        } finally {
                            RootNative.closeQuietly(inputStream);
                        }
                    }
                }
            }, "raspsu-adb-reader");
            thread.setDaemon(true);
            thread.start();
            try {
                if (!processStart.waitFor(j, TimeUnit.MILLISECONDS)) {
                    processStart.destroyForcibly();
                    processStart.waitFor(5L, TimeUnit.SECONDS);
                    z = true;
                } else {
                    iExitValue = processStart.exitValue();
                }
            } catch (InterruptedException e2) {
                Thread.currentThread().interrupt();
                processStart.destroyForcibly();
                z = true;
            }
            if (processStart.isAlive()) {
                processStart.destroyForcibly();
            }
            try {
                thread.join(2000L);
            } catch (InterruptedException e3) {
                Thread.currentThread().interrupt();
            }
            synchronized (byteArrayOutputStream) {
                strTrim = new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8).trim();
            }
            if (z) {
                strTrim = (strTrim.isEmpty() ? "" : strTrim + "\n") + "(timed out after " + j + " ms)";
            }
            return new Result(true, z, iExitValue, strTrim);
        } catch (IOException | RuntimeException e4) {
            return new Result(false, false, -1, "cannot start adb: " + describe(e4));
        }
    }

    private static String describe(Throwable th) {
        String message = th.getMessage();
        return th.getClass().getSimpleName() + ((message == null || message.isEmpty()) ? "" : ": " + message);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closeQuietly(Closeable closeable) {
        try {
            closeable.close();
        } catch (IOException e) {
        }
    }

    static List<String> parseSerials(String str) {
        ArrayList arrayList = new ArrayList();
        if (str == null) {
            return arrayList;
        }
        for (String str2 : str.split("\n")) {
            String strTrim = str2.trim();
            if (!strTrim.isEmpty() && !strTrim.startsWith("List of devices") && !strTrim.startsWith("*")) {
                String[] strArrSplit = strTrim.split("\\s+");
                if (strArrSplit.length >= 2 && Glyphs.DEVICE.equals(strArrSplit[1]) && !arrayList.contains(strArrSplit[0])) {
                    arrayList.add(strArrSplit[0]);
                }
            }
        }
        return arrayList;
    }

    static boolean hasUnauthorized(String str) {
        if (str == null) {
            return false;
        }
        for (String str2 : str.split("\n")) {
            String[] strArrSplit = str2.trim().split("\\s+");
            if (strArrSplit.length >= 2 && "unauthorized".equals(strArrSplit[1])) {
                return true;
            }
        }
        return false;
    }

    static boolean validHostPort(String str) {
        String strTrim;
        int iLastIndexOf;
        boolean z;
        if (str == null || (iLastIndexOf = (strTrim = str.trim()).lastIndexOf(58)) <= 0 || iLastIndexOf != strTrim.indexOf(58)) {
            return false;
        }
        String strSubstring = strTrim.substring(0, iLastIndexOf);
        String strSubstring2 = strTrim.substring(iLastIndexOf + 1);
        if (strSubstring.length() > 253 || strSubstring2.isEmpty() || strSubstring2.length() > KILL_GRACE_SECONDS) {
            return false;
        }
        for (int i = 0; i < strSubstring.length(); i++) {
            char cCharAt = strSubstring.charAt(i);
            if ((cCharAt < 'a' || cCharAt > 'z') && ((cCharAt < 'A' || cCharAt > 'Z') && ((cCharAt < '0' || cCharAt > '9') && cCharAt != '.' && cCharAt != '-' && cCharAt != '_'))) {
                z = false;
            } else {
                z = true;
            }
            if (!z) {
                return false;
            }
        }
        for (int i2 = 0; i2 < strSubstring2.length(); i2++) {
            char cCharAt2 = strSubstring2.charAt(i2);
            if (cCharAt2 < '0' || cCharAt2 > '9') {
                return false;
            }
        }
        try {
            int i3 = Integer.parseInt(strSubstring2);
            if (i3 < 1 || i3 > 65535) {
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static String offlineSerial(String str) {
        if (str == null) {
            return "";
        }
        for (String str2 : str.split("\n")) {
            String[] strArrSplit = str2.trim().split("\\s+");
            if (strArrSplit.length >= 2 && "offline".equals(strArrSplit[1])) {
                return strArrSplit[0].trim();
            }
        }
        return "";
    }

    static List<String> parseMdnsServices(String str) {
        return parseMdnsServices(str, "_adb-tls-connect._tcp");
    }

    static List<String> parseMdnsPairingServices(String str) {
        return parseMdnsServices(str, "_adb-tls-pairing._tcp");
    }

    private static List<String> parseMdnsServices(String str, String str2) {
        ArrayList arrayList = new ArrayList();
        if (str == null) {
            return arrayList;
        }
        for (String str3 : str.split("\\r?\\n")) {
            String strTrim = str3.trim();
            if (strTrim.contains(str2)) {
                String[] strArrSplit = strTrim.split("\\s+");
                for (int length = strArrSplit.length - 1; length >= 0; length--) {
                    String str4 = strArrSplit[length];
                    if (validHostPort(str4)) {
                        if (!arrayList.contains(str4)) {
                            arrayList.add(str4);
                            break;
                        }
                        break;
                    }
                }
            }
        }
        return arrayList;
    }

    static boolean looksLikeSocketDenied(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("permission denied") || lowerCase.contains("eacces") || lowerCase.contains("failed to create socket") || lowerCase.contains("cannot create socket") || lowerCase.contains("unable to start pairing client");
    }

    static boolean looksLikeRefused(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("connection refused") || lowerCase.contains("actively refused") || lowerCase.contains("(10061)");
    }

    static boolean looksLikeUnreachable(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("no route to host") || lowerCase.contains("host is unreachable") || lowerCase.contains("network is unreachable") || lowerCase.contains("host unreachable");
    }

    static boolean looksLikeDaemonBroken(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("cannot connect to daemon") || lowerCase.contains("daemon still not running") || lowerCase.contains("failed to start daemon") || lowerCase.contains("could not install *smartsocket* listener") || lowerCase.contains("adb server version") || lowerCase.contains("adb server didn't ack");
    }

    static boolean looksLikeAuthRejected(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("failed to authenticate") || lowerCase.contains("authentication failed") || lowerCase.contains("unauthorized");
    }

    static boolean looksLikeTimeout(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("timed out") || lowerCase.contains("timeout") || lowerCase.contains("(10060)") || lowerCase.contains("did not properly respond");
    }

    static boolean looksLikeWrongPairingCode(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("wrong password") || lowerCase.contains("protocol fault") || lowerCase.contains("failed to authenticate");
    }
}
