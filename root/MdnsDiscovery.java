package com.raspsu.app.root;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Handler;
import android.os.Looper;
import com.raspsu.app.diag.LogStore;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/* JADX INFO: loaded from: classes.dex */
final class MdnsDiscovery {
    private static final String MDNS_GROUP = "224.0.0.251";
    private static final int MDNS_PORT = 5353;
    private static final long NSD_WINDOW_MS = 5000;
    private static final long PROPERTY_WAIT_MS = 1500;
    private static final long RAW_SEND_INTERVAL_MS = 500;
    static final String SERVICE_CONNECT = "_adb-tls-connect._tcp";
    static final String SERVICE_PAIRING = "_adb-tls-pairing._tcp";
    private static final String TAG = "mdns";
    private static final int UDP_BUFFER_BYTES = 4096;
    private static final int UDP_READ_TIMEOUT_MS = 1200;

    private MdnsDiscovery() {
    }

    static String discover(final Context context, final String str, long j) {
        String strQueryOnce;
        long jCurrentTimeMillis = System.currentTimeMillis() + Math.max(1000L, j);
        String strStripTrailingDot = stripTrailingDot(str);
        final String strLocalIpv4 = localIpv4();
        final AtomicReference atomicReference = new AtomicReference("");
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        if (context != null) {
            Thread thread = new Thread(new Runnable() { // from class: com.raspsu.app.root.MdnsDiscovery.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        try {
                            String strViaNsd = MdnsDiscovery.viaNsd(context, str, MdnsDiscovery.NSD_WINDOW_MS, strLocalIpv4);
                            if (!strViaNsd.isEmpty()) {
                                atomicReference.set(strViaNsd);
                            }
                        } catch (RuntimeException e) {
                            LogStore.m3w(MdnsDiscovery.TAG, "[mdns] NsdManager error: " + e.getClass().getSimpleName());
                        }
                    } finally {
                        countDownLatch.countDown();
                    }
                }
            }, "raspsu-nsd");
            thread.setDaemon(true);
            thread.start();
        } else {
            countDownLatch.countDown();
        }
        long jMin = Math.min(jCurrentTimeMillis, System.currentTimeMillis() + NSD_WINDOW_MS);
        while (true) {
            if (System.currentTimeMillis() < jMin) {
                strQueryOnce = queryOnce(strStripTrailingDot, strLocalIpv4, Math.min(1200L, Math.max(250L, jMin - System.currentTimeMillis())));
                if (!strQueryOnce.isEmpty()) {
                    break;
                }
                if (countDownLatch.getCount() != 0 && sleep(RAW_SEND_INTERVAL_MS)) {
                }
            }
            strQueryOnce = "";
            break;
        }
        if (!strQueryOnce.isEmpty()) {
            LogStore.m2i(TAG, "[mdns] " + strStripTrailingDot + " via direct UDP query → " + strQueryOnce);
            return strQueryOnce;
        }
        long jCurrentTimeMillis2 = jCurrentTimeMillis - System.currentTimeMillis();
        if (jCurrentTimeMillis2 > 0) {
            try {
                countDownLatch.await(jCurrentTimeMillis2, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        String str2 = (String) atomicReference.get();
        if (str2.isEmpty()) {
            return "";
        }
        LogStore.m2i(TAG, "[mdns] " + strStripTrailingDot + " via NsdManager → " + str2);
        return str2;
    }

    static List<String> connectEndpointsFromProperty() {
        ArrayList arrayList = new ArrayList();
        String property = readProperty("service.adb.tls.port");
        if (property == null) {
            return arrayList;
        }
        String strTrim = property.trim();
        if (!strTrim.matches("\\d{1,5}")) {
            return arrayList;
        }
        try {
            int i = Integer.parseInt(strTrim);
            if (i < 1 || i > 65535) {
                return arrayList;
            }
            Iterator<String> it = localIpv4s().iterator();
            while (it.hasNext()) {
                arrayList.add(it.next() + ":" + i);
            }
            return arrayList;
        } catch (NumberFormatException e) {
            return arrayList;
        }
    }

    static String connectEndpointFromProperty() {
        List<String> listConnectEndpointsFromProperty = connectEndpointsFromProperty();
        return listConnectEndpointsFromProperty.isEmpty() ? "" : listConnectEndpointsFromProperty.get(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String viaNsd(Context context, String str, long j, final String str2) {
        Runnable runnable;
        try {
            final NsdManager nsdManager = (NsdManager) context.getSystemService("servicediscovery");
            if (nsdManager == null) {
                return "";
            }
            final String strStripTrailingDot = stripTrailingDot(str);
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
            final AtomicBoolean atomicBoolean2 = new AtomicBoolean(false);
            final AtomicReference atomicReference = new AtomicReference("");
            final NsdManager.DiscoveryListener discoveryListener = new NsdManager.DiscoveryListener() { // from class: com.raspsu.app.root.MdnsDiscovery.2
                @Override // android.net.nsd.NsdManager.DiscoveryListener
                public void onDiscoveryStarted(String str3) {
                }

                @Override // android.net.nsd.NsdManager.DiscoveryListener
                public void onServiceFound(NsdServiceInfo nsdServiceInfo) {
                    if (atomicBoolean2.get() || nsdServiceInfo == null || !MdnsDiscovery.sameServiceType(nsdServiceInfo.getServiceType(), strStripTrailingDot) || !atomicBoolean.compareAndSet(false, true)) {
                        return;
                    }
                    try {
                        nsdManager.resolveService(nsdServiceInfo, new NsdManager.ResolveListener() { // from class: com.raspsu.app.root.MdnsDiscovery.2.1
                            @Override // android.net.nsd.NsdManager.ResolveListener
                            public void onResolveFailed(NsdServiceInfo nsdServiceInfo2, int i) {
                                atomicBoolean.set(false);
                            }

                            @Override // android.net.nsd.NsdManager.ResolveListener
                            public void onServiceResolved(NsdServiceInfo nsdServiceInfo2) {
                                atomicBoolean.set(false);
                                if (atomicBoolean2.get() || nsdServiceInfo2 == null) {
                                    return;
                                }
                                String strEndpointFromInfo = MdnsDiscovery.endpointFromInfo(nsdServiceInfo2, str2);
                                if (!strEndpointFromInfo.isEmpty()) {
                                    MdnsDiscovery$2$1$$ExternalSyntheticBackportWithForwarding0.m4m(atomicReference, "", strEndpointFromInfo);
                                    countDownLatch.countDown();
                                }
                            }
                        });
                    } catch (RuntimeException e) {
                        atomicBoolean.set(false);
                    }
                }

                @Override // android.net.nsd.NsdManager.DiscoveryListener
                public void onServiceLost(NsdServiceInfo nsdServiceInfo) {
                }

                @Override // android.net.nsd.NsdManager.DiscoveryListener
                public void onDiscoveryStopped(String str3) {
                }

                @Override // android.net.nsd.NsdManager.DiscoveryListener
                public void onStartDiscoveryFailed(String str3, int i) {
                    LogStore.m3w(MdnsDiscovery.TAG, "[mdns] NsdManager start failed (" + i + ")");
                    countDownLatch.countDown();
                }

                @Override // android.net.nsd.NsdManager.DiscoveryListener
                public void onStopDiscoveryFailed(String str3, int i) {
                }
            };
            if (!strStripTrailingDot.endsWith(".")) {
                strStripTrailingDot = strStripTrailingDot + ".";
            }
            Handler handler = new Handler(Looper.getMainLooper());
            handler.post(new Runnable() { // from class: com.raspsu.app.root.MdnsDiscovery.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        nsdManager.discoverServices(strStripTrailingDot, 1, discoveryListener);
                    } catch (RuntimeException e) {
                        LogStore.m3w(MdnsDiscovery.TAG, "[mdns] NsdManager discoverServices rejected: " + e.getClass().getSimpleName());
                        countDownLatch.countDown();
                    }
                }
            });
            try {
                try {
                    countDownLatch.await(j, TimeUnit.MILLISECONDS);
                    atomicBoolean2.set(true);
                    runnable = new Runnable() { // from class: com.raspsu.app.root.MdnsDiscovery.4
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                nsdManager.stopServiceDiscovery(discoveryListener);
                            } catch (RuntimeException e) {
                            }
                        }
                    };
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    atomicBoolean2.set(true);
                    runnable = new Runnable() { // from class: com.raspsu.app.root.MdnsDiscovery.4
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                nsdManager.stopServiceDiscovery(discoveryListener);
                            } catch (RuntimeException e2) {
                            }
                        }
                    };
                }
                handler.post(runnable);
                return (String) atomicReference.get();
            } catch (Throwable th) {
                atomicBoolean2.set(true);
                handler.post(new Runnable() { // from class: com.raspsu.app.root.MdnsDiscovery.4
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            nsdManager.stopServiceDiscovery(discoveryListener);
                        } catch (RuntimeException e2) {
                        }
                    }
                });
                throw th;
            }
        } catch (RuntimeException e2) {
            return "";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String endpointFromInfo(NsdServiceInfo nsdServiceInfo, String str) {
        int port = nsdServiceInfo.getPort();
        if (port < 1 || port > 65535) {
            return "";
        }
        String strTrim = str == null ? "" : str.trim();
        if (strTrim.isEmpty()) {
            try {
                InetAddress host = nsdServiceInfo.getHost();
                if ((host instanceof Inet4Address) && !host.isLoopbackAddress() && !host.isAnyLocalAddress() && !host.isLinkLocalAddress()) {
                    strTrim = host.getHostAddress();
                }
            } catch (RuntimeException e) {
            }
        }
        return strTrim.isEmpty() ? "" : strTrim + ":" + port;
    }

    private static String queryOnce(String str, String str2, long j) throws Throwable {
        MdnsPacket.Service response;
        try {
            byte[] bArrBuildPtrQuery = MdnsPacket.buildPtrQuery(str);
            DatagramSocket datagramSocket = null;
            try {
                DatagramSocket datagramSocket2 = new DatagramSocket();
                try {
                    try {
                        datagramSocket2.setSoTimeout(UDP_READ_TIMEOUT_MS);
                        datagramSocket2.send(new DatagramPacket(bArrBuildPtrQuery, bArrBuildPtrQuery.length, InetAddress.getByName(MDNS_GROUP), MDNS_PORT));
                        long jCurrentTimeMillis = System.currentTimeMillis() + j;
                        byte[] bArr = new byte[UDP_BUFFER_BYTES];
                        while (true) {
                            long jCurrentTimeMillis2 = jCurrentTimeMillis - System.currentTimeMillis();
                            if (jCurrentTimeMillis2 <= 0) {
                                datagramSocket2.close();
                                return "";
                            }
                            datagramSocket2.setSoTimeout((int) Math.min(jCurrentTimeMillis2, 1200L));
                            DatagramPacket datagramPacket = new DatagramPacket(bArr, UDP_BUFFER_BYTES);
                            try {
                                datagramSocket2.receive(datagramPacket);
                                if (datagramPacket.getLength() > 0 && (response = MdnsPacket.parseResponse(datagramPacket.getData(), datagramPacket.getLength(), str, str2)) != null) {
                                    String str3 = response.ipv4 + ":" + response.port;
                                    datagramSocket2.close();
                                    return str3;
                                }
                            } catch (SocketTimeoutException e) {
                                datagramSocket2.close();
                                return "";
                            }
                        }
                    } catch (IOException | RuntimeException e2) {
                        datagramSocket = datagramSocket2;
                        if (datagramSocket != null) {
                            datagramSocket.close();
                        }
                        return "";
                    }
                } catch (Throwable th) {
                    th = th;
                    datagramSocket = datagramSocket2;
                    if (datagramSocket != null) {
                        datagramSocket.close();
                    }
                    throw th;
                }
            } catch (IOException | RuntimeException e3) {
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (IllegalArgumentException e4) {
            return "";
        }
    }

    private static String readProperty(String str) {
        Process process = null;
        try {
            Process processStart = new ProcessBuilder("/system/bin/getprop", str).redirectErrorStream(true).start();
            if (!processStart.waitFor(PROPERTY_WAIT_MS, TimeUnit.MILLISECONDS)) {
                processStart.destroyForcibly();
                return "";
            }
            return new String(readBounded(processStart.getInputStream(), LogStore.CAPACITY), StandardCharsets.UTF_8).trim();
        } catch (IOException | InterruptedException | RuntimeException e) {
            if (0 != 0) {
                process.destroyForcibly();
            }
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return "";
        }
    }

    private static byte[] readBounded(InputStream inputStream, int i) throws IOException {
        int i2;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[64];
        while (byteArrayOutputStream.size() < i && (i2 = inputStream.read(bArr, 0, Math.min(64, i - byteArrayOutputStream.size()))) > 0) {
            byteArrayOutputStream.write(bArr, 0, i2);
        }
        return byteArrayOutputStream.toByteArray();
    }

    static String localIpv4() {
        List<String> listLocalIpv4s = localIpv4s();
        return listLocalIpv4s.isEmpty() ? "" : listLocalIpv4s.get(0);
    }

    static List<String> localIpv4s() {
        String hostAddress;
        ArrayList arrayList = new ArrayList();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            if (networkInterfaces == null) {
                return arrayList;
            }
            ArrayList<NetworkInterface> list = Collections.list(networkInterfaces);
            ArrayList<NetworkInterface> arrayList2 = new ArrayList();
            for (NetworkInterface networkInterface : list) {
                String lowerCase = networkInterface.getName() == null ? "" : networkInterface.getName().toLowerCase(Locale.US);
                if (lowerCase.startsWith("wlan") || lowerCase.startsWith("swlan") || lowerCase.contains("wifi")) {
                    arrayList2.add(networkInterface);
                }
            }
            for (NetworkInterface networkInterface2 : list) {
                if (!arrayList2.contains(networkInterface2)) {
                    arrayList2.add(networkInterface2);
                }
            }
            ArrayList arrayList3 = new ArrayList();
            for (NetworkInterface networkInterface3 : arrayList2) {
                try {
                    if (networkInterface3.isUp() && !networkInterface3.isLoopback()) {
                        Enumeration<InetAddress> inetAddresses = networkInterface3.getInetAddresses();
                        while (inetAddresses != null && inetAddresses.hasMoreElements()) {
                            InetAddress inetAddressNextElement = inetAddresses.nextElement();
                            if ((inetAddressNextElement instanceof Inet4Address) && !inetAddressNextElement.isLoopbackAddress() && !inetAddressNextElement.isAnyLocalAddress() && !inetAddressNextElement.isLinkLocalAddress() && (hostAddress = inetAddressNextElement.getHostAddress()) != null && !hostAddress.isEmpty() && !arrayList.contains(hostAddress) && !arrayList3.contains(hostAddress)) {
                                if (inetAddressNextElement.isSiteLocalAddress()) {
                                    arrayList.add(hostAddress);
                                } else {
                                    arrayList3.add(hostAddress);
                                }
                            }
                        }
                    }
                } catch (RuntimeException e) {
                }
            }
            arrayList.addAll(arrayList3);
        } catch (IOException | RuntimeException e2) {
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean sameServiceType(String str, String str2) {
        if (str == null) {
            return true;
        }
        String lowerCase = stripTrailingDot(str).toLowerCase(Locale.US);
        String lowerCase2 = stripTrailingDot(str2).toLowerCase(Locale.US);
        return lowerCase.equals(lowerCase2) || lowerCase.equals(new StringBuilder().append(".").append(lowerCase2).toString()) || lowerCase.endsWith(new StringBuilder().append(".").append(lowerCase2).toString());
    }

    private static String stripTrailingDot(String str) {
        if (str == null) {
            return "";
        }
        String strTrim = str.trim();
        while (strTrim.endsWith(".")) {
            strTrim = strTrim.substring(0, strTrim.length() - 1);
        }
        return strTrim;
    }

    private static boolean sleep(long j) {
        try {
            Thread.sleep(j);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
