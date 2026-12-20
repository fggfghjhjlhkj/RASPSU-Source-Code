package com.raspsu.app.update;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class UpdateProvider extends ContentProvider {
    public static final String AUTHORITY = "com.raspsu.app.updates";
    private static final String MIME_APK = "application/vnd.android.package-archive";

    static Uri uriFor(Context context, File file) {
        return new Uri.Builder().scheme("content").authority(AUTHORITY).appendPath(file.getName()).build();
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        return MIME_APK;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        File fileResolve = resolve(uri);
        if (strArr == null) {
            strArr = new String[]{"_display_name", "_size"};
        }
        MatrixCursor matrixCursor = new MatrixCursor(strArr, 1);
        Object[] objArr = new Object[strArr.length];
        for (int i = 0; i < strArr.length; i++) {
            if (!"_display_name".equals(strArr[i])) {
                if ("_size".equals(strArr[i])) {
                    objArr[i] = Long.valueOf(fileResolve.length());
                } else {
                    objArr[i] = null;
                }
            } else {
                objArr[i] = fileResolve.getName();
            }
        }
        matrixCursor.addRow(objArr);
        return matrixCursor;
    }

    @Override // android.content.ContentProvider
    public ParcelFileDescriptor openFile(Uri uri, String str) throws FileNotFoundException {
        if (str == null || !str.startsWith("r")) {
            throw new FileNotFoundException("update provider is read-only");
        }
        File fileResolve = resolve(uri);
        if (!fileResolve.isFile()) {
            throw new FileNotFoundException("update file missing");
        }
        return ParcelFileDescriptor.open(fileResolve, 268435456);
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        throw new UnsupportedOperationException("read-only provider");
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        throw new UnsupportedOperationException("read-only provider");
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        throw new UnsupportedOperationException("read-only provider");
    }

    private File resolve(Uri uri) {
        Context context = getContext();
        if (context == null) {
            throw new IllegalStateException("no context");
        }
        if (uri == null || !AUTHORITY.equals(uri.getAuthority()) || uri.getPathSegments().size() != 1) {
            throw new IllegalArgumentException("bad update uri");
        }
        String str = uri.getPathSegments().get(0);
        if (str == null || !str.matches("[A-Za-z0-9._-]{1,96}") || str.contains("..")) {
            throw new IllegalArgumentException("bad update file name");
        }
        File file = new File(context.getCacheDir(), "update");
        File file2 = new File(file, str);
        try {
            if (!file2.getCanonicalPath().startsWith(file.getCanonicalPath() + File.separator)) {
                throw new IllegalArgumentException("update file escapes cache dir");
            }
            return file2;
        } catch (IOException e) {
            throw new IllegalArgumentException("cannot resolve update file", e);
        }
    }
}
