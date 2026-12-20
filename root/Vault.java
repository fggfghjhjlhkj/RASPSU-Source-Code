package com.raspsu.app.root;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.zip.GZIPInputStream;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
final class Vault {
    private static final int CHUNK_BYTES = 1048576;
    private static final String DIR_ASSET = "vault";
    private static final int IV_BYTES = 12;
    private static final String KEY_DOMAIN = "vault-v1:34";
    private static final int MAX_CHUNKS = 512;
    private static final long MAX_PLAIN_BYTES = 167772160;
    private static final int MAX_TAR_ENTRIES = 800;
    private static final long MAX_TAR_FILE_BYTES = 8388608;
    private static final long MAX_TAR_TOTAL_BYTES = 33554432;
    private static final int TAG_BITS = 128;
    private static final byte[] SALT_A = {82, 65, 83, 80, 83, 85, 47, 118, 97, 117, 108, 116, 47, 97};
    private static final byte[] SALT_B = {47, 114, 97, 115, 112, 115, 117, 45, 118, 97, 117, 108, 116, 47, 98};
    static final String TARGETS_PACK = "fugu-targets.tar.gz";
    static final String TARGETS_INDEX = "fugu-targets.json";
    static final String MOCHI_BIN = "mochi";
    static final String MOCHI_MAGISK = "mochi_magisk";
    private static final String[] SLOTS = {"libraspsu_root_engine.so", "libraspsu_root_helper.so", "libraspsu_root_ksud.so", "libraspsu_root_ksu_ko.so", "libraspsu_root_manager.so", "libraspsu_root_susfs.so", "libraspsu_root_tmsvc.so", "libraspsu_root_fugu.so", "libraspsu_root_fugu_dfpoison.so", "libraspsu_root_fugu_e2e.so", "libraspsu_root_fridainject.so", "fugu-root.sh", TARGETS_PACK, TARGETS_INDEX, "rasp.js", MOCHI_BIN, MOCHI_MAGISK};

    private Vault() {
    }

    static boolean isVaulted(String str) {
        for (String str2 : SLOTS) {
            if (str2.equals(str)) {
                return true;
            }
        }
        return false;
    }

    static File resolve(Context context, String str) throws IOException {
        Context applicationContext = context.getApplicationContext();
        File file = new File(applicationContext.getFilesDir(), DIR_ASSET);
        File file2 = new File(file, ".version");
        String strVersionTag = versionTag(applicationContext);
        if (file.isDirectory() && !strVersionTag.equals(readSmall(file2))) {
            clearDir(file);
        }
        if (!file.isDirectory() && !file.mkdirs()) {
            throw new IOException("cannot create vault dir");
        }
        if (!file2.isFile()) {
            writeSmall(file2, strVersionTag);
        }
        File file3 = new File(file, str);
        if (file3.isFile() && file3.length() > 0) {
            return file3;
        }
        int i = 0;
        while (true) {
            if (i >= SLOTS.length) {
                i = -1;
                break;
            }
            if (SLOTS[i].equals(str)) {
                break;
            }
            i++;
        }
        if (i < 0) {
            throw new IOException("no vault slot for " + str);
        }
        File file4 = new File(file, str + ".part");
        try {
            decryptToFile(applicationContext, i, str, file4);
            if (!file4.renameTo(file3)) {
                if (file3.exists() && !file3.delete()) {
                    throw new IOException("cannot replace vault output");
                }
                if (!file4.renameTo(file3)) {
                    throw new IOException("cannot move vault output");
                }
            }
            if (file4.exists()) {
                file4.delete();
            }
            return file3;
        } catch (Throwable th) {
            if (file4.exists()) {
                file4.delete();
            }
            throw th;
        }
    }

    static String readText(Context context, String str) throws IOException {
        File fileResolve = resolve(context, str);
        if (fileResolve.length() > 1048576) {
            throw new IOException("vault text too large");
        }
        int length = (int) fileResolve.length();
        byte[] bArr = new byte[length];
        FileInputStream fileInputStream = new FileInputStream(fileResolve);
        int i = 0;
        while (i < length) {
            try {
                int i2 = fileInputStream.read(bArr, i, length - i);
                if (i2 < 0) {
                    throw new IOException("short read");
                }
                i += i2;
            } catch (Throwable th) {
                try {
                    fileInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
        fileInputStream.close();
        return new String(bArr, StandardCharsets.UTF_8);
    }

    private static void decryptToFile(Context context, int i, String str, File file) throws IOException {
        String str2 = "vault/" + String.format(Locale.US, "%02d.bin", Integer.valueOf(i));
        byte[] bArrKeyFor = keyFor(context);
        InputStream inputStreamOpen = context.getAssets().open(str2);
        try {
            GZIPInputStream gZIPInputStream = new GZIPInputStream(new ChunkStream(inputStreamOpen, bArrKeyFor, str));
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    byte[] bArr = new byte[32768];
                    long j = 0;
                    while (true) {
                        int i2 = gZIPInputStream.read(bArr);
                        if (i2 > 0) {
                            j += (long) i2;
                            if (j > MAX_PLAIN_BYTES) {
                                throw new IOException("vault payload exceeds limit: " + str);
                            }
                            fileOutputStream.write(bArr, 0, i2);
                        } else {
                            fileOutputStream.getFD().sync();
                            fileOutputStream.close();
                            gZIPInputStream.close();
                            if (inputStreamOpen != null) {
                                inputStreamOpen.close();
                                return;
                            }
                            return;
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
                    gZIPInputStream.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
                throw th3;
            }
        } catch (Throwable th5) {
            if (inputStreamOpen != null) {
                try {
                    inputStreamOpen.close();
                } catch (Throwable th6) {
                    th5.addSuppressed(th6);
                }
            }
            throw th5;
        }
    }

    private static final class ChunkStream extends InputStream {

        /* JADX INFO: renamed from: in */
        private final InputStream f4in;
        private int index;
        private final SecretKeySpec key;
        private final String name;
        private int pos;
        private final byte[] header = new byte[4];
        private byte[] chunk = new byte[0];

        ChunkStream(InputStream inputStream, byte[] bArr, String str) {
            this.f4in = inputStream;
            this.key = new SecretKeySpec(bArr, "AES");
            this.name = str;
        }

        @Override // java.io.InputStream
        public int read() throws IOException {
            byte[] bArr = new byte[1];
            if (read(bArr, 0, 1) < 0) {
                return -1;
            }
            return bArr[0] & 255;
        }

        @Override // java.io.InputStream
        public int read(byte[] bArr, int i, int i2) throws IOException {
            if (i2 == 0) {
                return 0;
            }
            while (this.pos >= this.chunk.length) {
                if (!nextChunk()) {
                    return -1;
                }
            }
            int iMin = Math.min(i2, this.chunk.length - this.pos);
            System.arraycopy(this.chunk, this.pos, bArr, i, iMin);
            this.pos += iMin;
            return iMin;
        }

        private boolean nextChunk() throws IOException {
            int fully = readFully(this.header, 0, 4, true);
            if (fully <= 0) {
                return false;
            }
            if (fully < 4) {
                throw new IOException("vault stream truncated: " + this.name);
            }
            int i = ((this.header[0] & 255) << 24) | ((this.header[1] & 255) << 16) | ((this.header[2] & 255) << 8) | (this.header[3] & 255);
            if (i <= 28 || i > 1048604) {
                throw new IOException("vault chunk length invalid: " + this.name);
            }
            byte[] bArr = new byte[Vault.IV_BYTES];
            int i2 = i - Vault.IV_BYTES;
            byte[] bArr2 = new byte[i2];
            if (readFully(bArr, 0, Vault.IV_BYTES, false) != Vault.IV_BYTES || readFully(bArr2, 0, i2, false) != i2) {
                throw new IOException("vault chunk truncated: " + this.name);
            }
            int i3 = this.index + 1;
            this.index = i3;
            if (i3 > Vault.MAX_CHUNKS) {
                throw new IOException("vault chunk count exceeded: " + this.name);
            }
            try {
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(2, this.key, new GCMParameterSpec(128, bArr));
                cipher.updateAAD((this.name + ":" + (this.index - 1)).getBytes(StandardCharsets.UTF_8));
                this.chunk = cipher.doFinal(bArr2);
                this.pos = 0;
                return true;
            } catch (GeneralSecurityException e) {
                throw new IOException("vault authentication failed for " + this.name + ": " + e.getClass().getSimpleName());
            }
        }

        private int readFully(byte[] bArr, int i, int i2, boolean z) throws IOException {
            int i3 = 0;
            while (i3 < i2) {
                int i4 = this.f4in.read(bArr, i + i3, i2 - i3);
                if (i4 < 0) {
                    if (i3 == 0 && z) {
                        return -1;
                    }
                    return i3;
                }
                i3 += i4;
            }
            return i3;
        }

        @Override // java.io.InputStream, java.io.Closeable, java.lang.AutoCloseable
        public void close() throws IOException {
            this.f4in.close();
            super.close();
        }
    }

    /* JADX WARN: Bottom block not found for handler: all -> 0x0255 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    static java.io.File extractTargets(android.content.Context r23) throws java.io.IOException {
        /*
            Method dump skipped, instruction units count: 645
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.raspsu.app.root.Vault.extractTargets(android.content.Context):java.io.File");
    }

    private static String validateTarName(String str) throws IOException {
        if (str.length() < 8 || str.length() > 200 || !str.startsWith("targets/")) {
            throw new IOException("tar entry outside targets/: " + str);
        }
        if (str.startsWith("/") || str.contains("\\") || str.contains("//")) {
            throw new IOException("unsafe tar entry: " + str);
        }
        for (String str2 : str.split("/")) {
            if (str2.isEmpty() || str2.equals(".") || str2.equals("..")) {
                throw new IOException("unsafe tar entry: " + str);
            }
            for (int i = 0; i < str2.length(); i++) {
                char cCharAt = str2.charAt(i);
                if (!((cCharAt >= 'a' && cCharAt <= 'z') || (cCharAt >= 'A' && cCharAt <= 'Z') || ((cCharAt >= '0' && cCharAt <= '9') || cCharAt == '_' || cCharAt == '.' || cCharAt == '-'))) {
                    throw new IOException("unsafe character in tar entry: " + str);
                }
            }
        }
        return str;
    }

    private static boolean readBlock(InputStream inputStream, byte[] bArr) throws IOException {
        int i = 0;
        while (i < bArr.length) {
            int i2 = inputStream.read(bArr, i, bArr.length - i);
            if (i2 < 0) {
                return false;
            }
            i += i2;
        }
        return true;
    }

    private static boolean readExact(InputStream inputStream, byte[] bArr, int i) throws IOException {
        int i2 = 0;
        while (i2 < i) {
            int i3 = inputStream.read(bArr, i2, i - i2);
            if (i3 < 0) {
                return false;
            }
            i2 += i3;
        }
        return true;
    }

    private static boolean isZeroBlock(byte[] bArr) {
        for (byte b : bArr) {
            if (b != 0) {
                return false;
            }
        }
        return true;
    }

    private static String cString(byte[] bArr, int i, int i2) {
        int iMin = Math.min(bArr.length, i2 + i);
        int i3 = i;
        while (i3 < iMin && bArr[i3] != 0) {
            i3++;
        }
        return new String(bArr, i, i3 - i, StandardCharsets.US_ASCII);
    }

    private static long parseOctal(byte[] bArr, int i, int i2) throws IOException {
        int i3 = i2 + i;
        boolean z = false;
        long j = 0;
        while (i < i3) {
            byte b = bArr[i];
            if (b == 0 || b == 32) {
                if (z) {
                    break;
                }
            } else {
                if (b < 48 || b > 55) {
                    throw new IOException("invalid tar size field");
                }
                j = (j << 3) | ((long) (b - 48));
                if (j < 0 || j > MAX_TAR_FILE_BYTES) {
                    throw new IOException("tar size overflow");
                }
                z = true;
            }
            i++;
        }
        if (z) {
            return j;
        }
        return 0L;
    }

    private static void deleteTree(File file) {
        File[] fileArrListFiles;
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory() && (fileArrListFiles = file.listFiles()) != null) {
            for (File file2 : fileArrListFiles) {
                deleteTree(file2);
            }
        }
        file.delete();
    }

    private static byte[] keyFor(Context context) throws IOException {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 134217728);
            Signature[] apkContentsSigners = packageInfo.signingInfo == null ? null : packageInfo.signingInfo.getApkContentsSigners();
            if (apkContentsSigners == null || apkContentsSigners.length == 0) {
                throw new IOException("no signing certificate");
            }
            byte[] byteArray = apkContentsSigners[0].toByteArray();
            try {
                MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
                messageDigest.update(SALT_A);
                messageDigest.update(byteArray);
                messageDigest.update(context.getPackageName().getBytes(StandardCharsets.UTF_8));
                messageDigest.update(SALT_B);
                messageDigest.update(KEY_DOMAIN.getBytes(StandardCharsets.UTF_8));
                byte[] bArrDigest = messageDigest.digest();
                messageDigest.reset();
                messageDigest.update(SALT_B);
                messageDigest.update(bArrDigest);
                messageDigest.update(SALT_A);
                return messageDigest.digest();
            } catch (GeneralSecurityException e) {
                throw new IOException("key derivation unavailable");
            }
        } catch (PackageManager.NameNotFoundException e2) {
            throw new IOException("package info unavailable");
        }
    }

    private static String versionTag(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).getLongVersionCode() + ":" + context.getPackageName();
        } catch (PackageManager.NameNotFoundException e) {
            return "0:" + context.getPackageName();
        }
    }

    private static String readSmall(File file) {
        if (!file.isFile() || file.length() > 256) {
            return "";
        }
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                int length = (int) file.length();
                byte[] bArr = new byte[length];
                int i = 0;
                while (i < length) {
                    int i2 = fileInputStream.read(bArr, i, length - i);
                    if (i2 < 0) {
                        break;
                    }
                    i += i2;
                }
                String str = new String(bArr, 0, i, StandardCharsets.UTF_8);
                fileInputStream.close();
                return str;
            } catch (Throwable th) {
                try {
                    fileInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException e) {
            return "";
        }
    }

    private static void writeSmall(File file, String str) throws IOException {
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        try {
            fileOutputStream.write(str.getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
        } catch (Throwable th) {
            try {
                fileOutputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private static void clearDir(File file) throws IOException {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                if (file2.isDirectory()) {
                    clearDir(file2);
                } else if (!file2.delete()) {
                    throw new IOException("cannot clear vault cache");
                }
            }
        }
    }
}
