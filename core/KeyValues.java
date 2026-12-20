package com.raspsu.app.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class KeyValues {
    public final Map<String, String> map = new LinkedHashMap();
    private final List<String> lines = new ArrayList();

    private KeyValues() {
    }

    public static KeyValues parse(String[] strArr) {
        KeyValues keyValues = new KeyValues();
        if (strArr == null) {
            return keyValues;
        }
        int iMin = Math.min(strArr.length, 256);
        for (int i = 0; i < iMin; i++) {
            String str = strArr[i];
            if (str != null) {
                keyValues.lines.add(str);
                int iIndexOf = str.indexOf(61);
                if (iIndexOf > 0) {
                    keyValues.map.put(str.substring(0, iIndexOf), str.substring(iIndexOf + 1));
                }
            }
        }
        return keyValues;
    }

    public String get(String str) {
        return get(str, "");
    }

    public String get(String str, String str2) {
        String str3 = this.map.get(str);
        return str3 == null ? str2 : str3;
    }

    public boolean flag(String str) {
        return "yes".equals(this.map.get(str));
    }

    public int intValue(String str, int i) {
        try {
            String str2 = this.map.get(str);
            if (str2 != null) {
                i = Integer.parseInt(str2.trim());
            }
            return i;
        } catch (NumberFormatException e) {
            return i;
        }
    }

    public long longValue(String str, long j) {
        try {
            String str2 = this.map.get(str);
            if (str2 != null) {
                j = Long.parseLong(str2.trim());
            }
            return j;
        } catch (NumberFormatException e) {
            return j;
        }
    }

    public List<String> allValues(String str) {
        ArrayList arrayList = new ArrayList();
        String str2 = str + "=";
        for (String str3 : this.lines) {
            if (str3.startsWith(str2)) {
                arrayList.add(str3.substring(str2.length()));
            }
        }
        return arrayList;
    }

    public List<String> lines() {
        return new ArrayList(this.lines);
    }
}
