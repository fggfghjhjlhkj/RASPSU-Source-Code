package com.raspsu.app.root;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class MdnsPacket {
    private static final int MAX_JUMPS = 16;
    private static final int MAX_NAME_CHARS = 255;
    private static final int MAX_RECORDS = 128;
    private static final int QCLASS_IN_UNICAST = 32769;
    private static final int TYPE_A = 1;
    private static final int TYPE_PTR = 12;
    private static final int TYPE_SRV = 33;

    static final class Service {
        final String ipv4;
        final int port;
        final String target;
        final String via;

        Service(String str, int i, String str2, String str3) {
            this.target = str;
            this.port = i;
            this.ipv4 = str2;
            this.via = str3;
        }
    }

    private MdnsPacket() {
    }

    static byte[] buildPtrQuery(String str) {
        byte[] bArrEncodeName = encodeName(str);
        if (bArrEncodeName.length == 0 || bArrEncodeName.length > MAX_NAME_CHARS) {
            throw new IllegalArgumentException("invalid mDNS name");
        }
        byte[] bArr = new byte[bArrEncodeName.length + TYPE_PTR + 4];
        bArr[5] = 1;
        System.arraycopy(bArrEncodeName, 0, bArr, TYPE_PTR, bArrEncodeName.length);
        int length = bArrEncodeName.length + TYPE_PTR;
        bArr[length] = 0;
        bArr[length + 1] = 12;
        bArr[length + 2] = -128;
        bArr[length + 3] = 1;
        return bArr;
    }

    static Service parseResponse(byte[] bArr, int i, String str, String str2) {
        int iIntValue;
        byte[] bArr2 = bArr;
        Service service = null;
        if (bArr2 != null) {
            int i2 = TYPE_PTR;
            if (i >= TYPE_PTR) {
                if (i > bArr2.length) {
                    return null;
                }
                String strNormalize = normalize(str);
                if (strNormalize.isEmpty()) {
                    return null;
                }
                int iU16 = u16(bArr2, 4);
                int iU17 = u16(bArr2, 6);
                int iU18 = u16(bArr2, 8);
                int iU19 = u16(bArr2, 10);
                int i3 = 128;
                if (iU16 > 128) {
                    return null;
                }
                int i4 = TYPE_PTR;
                for (int i5 = 0; i5 < iU16; i5++) {
                    Name name = readName(bArr2, i, i4);
                    if (name == null || (i4 = name.next + 4) > i) {
                        return null;
                    }
                }
                int i6 = iU17 + iU18 + iU19;
                if (i6 >= 0 && i6 <= 128) {
                    i3 = i6;
                }
                ArrayList arrayList = new ArrayList();
                ArrayList arrayList2 = new ArrayList();
                ArrayList arrayList3 = new ArrayList();
                HashMap map = new HashMap();
                int i7 = 0;
                boolean z = false;
                while (i7 < i3) {
                    Name name2 = readName(bArr2, i, i4);
                    if (name2 == null) {
                        return service;
                    }
                    Service service2 = service;
                    int i8 = name2.next;
                    int i9 = i8 + 10;
                    if (i9 > i) {
                        return service2;
                    }
                    int iU110 = u16(bArr2, i8);
                    int iU111 = u16(bArr2, i8 + 8);
                    int i10 = i9 + iU111;
                    if (i10 > i) {
                        return service2;
                    }
                    if (iU110 == i2) {
                        Name name3 = readName(bArr2, i, i9);
                        if (name3 != null && matchesService(name3.name, strNormalize)) {
                            z = true;
                        }
                    } else if (iU110 == TYPE_SRV && iU111 >= 7) {
                        Name name4 = readName(bArr2, i, i9 + 6);
                        if (name4 != null) {
                            arrayList3.add(normalize(name2.name));
                            arrayList2.add(normalize(name4.name));
                            arrayList.add(Integer.valueOf(u16(bArr2, i9 + 4)));
                        }
                    } else if (iU110 == 1 && iU111 == 4) {
                        map.put(normalize(name2.name), (bArr2[i9] & 255) + "." + (bArr2[i9 + 1] & 255) + "." + (bArr2[i9 + 2] & 255) + "." + (bArr2[i9 + 3] & 255));
                    }
                    i7++;
                    bArr2 = bArr;
                    i4 = i10;
                    service = service2;
                    i2 = TYPE_PTR;
                }
                Service service3 = service;
                if (!z) {
                    Iterator it = arrayList3.iterator();
                    while (it.hasNext()) {
                        if (matchesService((String) it.next(), strNormalize)) {
                            z = true;
                            break;
                        }
                    }
                }
                if (!z) {
                    return service3;
                }
                for (int i11 = 0; i11 < arrayList.size(); i11++) {
                    if (matchesService((String) arrayList3.get(i11), strNormalize) && (iIntValue = ((Integer) arrayList.get(i11)).intValue()) > 0 && iIntValue <= 65535) {
                        String str3 = (String) arrayList2.get(i11);
                        String strTrim = (String) map.get(str3);
                        if (strTrim == null || strTrim.isEmpty()) {
                            strTrim = str2 == null ? "" : str2.trim();
                        }
                        if (!strTrim.isEmpty()) {
                            return new Service(str3, iIntValue, strTrim, "mdns-udp");
                        }
                    }
                }
                return service3;
            }
        }
        return null;
    }

    private static boolean matchesService(String str, String str2) {
        String strNormalize = normalize(str);
        return strNormalize.equals(str2) || strNormalize.endsWith(new StringBuilder().append(".").append(str2).toString());
    }

    private static String normalize(String str) {
        if (str == null) {
            return "";
        }
        String lowerCase = str.trim().toLowerCase(Locale.US);
        while (lowerCase.endsWith(".")) {
            lowerCase = lowerCase.substring(0, lowerCase.length() - 1);
        }
        return lowerCase;
    }

    private static byte[] encodeName(String str) {
        String strNormalize = normalize(str);
        if (strNormalize.isEmpty() || strNormalize.length() > MAX_NAME_CHARS) {
            return new byte[0];
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        for (String str2 : strNormalize.split("\\.")) {
            byte[] bytes = str2.getBytes(StandardCharsets.ISO_8859_1);
            if (bytes.length == 0 || bytes.length > 63 || str2.indexOf(0) >= 0) {
                return new byte[0];
            }
            byteArrayOutputStream.write(bytes.length);
            byteArrayOutputStream.write(bytes, 0, bytes.length);
        }
        byteArrayOutputStream.write(0);
        return byteArrayOutputStream.toByteArray();
    }

    private static int u16(byte[] bArr, int i) {
        return (bArr[i + 1] & 255) | ((bArr[i] & 255) << 8);
    }

    private static final class Name {
        final String name;
        final int next;

        Name(String str, int i) {
            this.name = str;
            this.next = i;
        }
    }

    private static Name readName(byte[] bArr, int i, int i2) {
        if (i2 < 0 || i2 >= i) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        int i3 = -1;
        int i4 = 0;
        while (i2 < i) {
            int i5 = bArr[i2] & MAX_NAME_CHARS;
            if (i5 == 0) {
                if (i3 < 0) {
                    i3 = i2 + 1;
                }
                return new Name(sb.toString(), i3);
            }
            int i6 = i5 & 192;
            if (i6 == 192) {
                int i7 = i2 + 1;
                if (i7 >= i) {
                    return null;
                }
                if (i3 < 0) {
                    i3 = i2 + 2;
                }
                i2 = ((i5 & 63) << 8) | (bArr[i7] & MAX_NAME_CHARS);
                i4++;
                if (i4 > MAX_JUMPS || i2 >= i) {
                    return null;
                }
            } else {
                if (i6 == 0 && i5 <= 63) {
                    int i8 = i2 + 1;
                    if (i8 + i5 <= i) {
                        if (sb.length() > 0) {
                            sb.append('.');
                        }
                        if (sb.length() + i5 > MAX_NAME_CHARS) {
                            return null;
                        }
                        for (int i9 = 0; i9 < i5; i9++) {
                            sb.append((char) (bArr[i8 + i9] & MAX_NAME_CHARS));
                        }
                        i2 += i5 + 1;
                    }
                }
                return null;
            }
        }
        return null;
    }
}
