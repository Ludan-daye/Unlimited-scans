package com.scanner.network;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import androidx.core.app.ActivityCompat;
import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkScanner {
    
    public interface ScanListener {
        void onScanResult(LogEntry logEntry);
        void onScanError(String error);
    }
    
    private Context context;
    private ScanListener listener;
    private ExecutorService executorService;
    private Handler mainHandler;
    private boolean isScanning = false;
    
    public NetworkScanner(Context context, ScanListener listener) {
        this.context = context;
        this.listener = listener;
        this.executorService = Executors.newCachedThreadPool();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }
    
    public void startScanning() {
        if (isScanning) return;
        
        isScanning = true;
        logInfo("开始网络扫描...");
        
        // 获取网络信息
        getNetworkInfo();
        
        // 开始网络监控
        startNetworkMonitoring();
    }
    
    public void stopScanning() {
        if (!isScanning) return;
        
        isScanning = false;
        logInfo("网络扫描已停止");
    }
    
    private void getNetworkInfo() {
        executorService.execute(() -> {
            try {
                ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
                
                if (activeNetwork != null && activeNetwork.isConnected()) {
                    String networkType = activeNetwork.getTypeName();
                    logInfo("当前网络类型: " + networkType);
                    
                    if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) {
                        getWifiInfo();
                    }
                }
                
                // 获取本机网络接口信息
                getNetworkInterfaces();
                
            } catch (Exception e) {
                logError("获取网络信息失败: " + e.getMessage());
            }
        });
    }
    
    private void getWifiInfo() {
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null) {
            if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                if (wifiInfo != null) {
                    String ssid = wifiInfo.getSSID();
                    String bssid = wifiInfo.getBSSID();
                    int rssi = wifiInfo.getRssi();
                    int linkSpeed = wifiInfo.getLinkSpeed();
                    
                    logInfo("WiFi SSID: " + ssid);
                    logInfo("WiFi BSSID: " + bssid);
                    logInfo("信号强度: " + rssi + " dBm");
                    logInfo("连接速度: " + linkSpeed + " Mbps");
                }
            } else {
                logError("缺少位置权限，无法获取WiFi信息");
            }
        }
    }
    
    private void getNetworkInterfaces() {
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface networkInterface : interfaces) {
                if (!networkInterface.isUp() || networkInterface.isLoopback()) {
                    continue;
                }
                
                String interfaceName = networkInterface.getName();
                String displayName = networkInterface.getDisplayName();
                
                logInfo("网络接口: " + interfaceName + " (" + displayName + ")");
                
                List<InetAddress> addresses = Collections.list(networkInterface.getInetAddresses());
                for (InetAddress address : addresses) {
                    if (!address.isLoopbackAddress()) {
                        String ip = address.getHostAddress();
                        logInfo("IP地址: " + ip);
                    }
                }
            }
        } catch (Exception e) {
            logError("获取网络接口失败: " + e.getMessage());
        }
    }
    
    private void startNetworkMonitoring() {
        executorService.execute(() -> {
            while (isScanning) {
                try {
                    // 扫描本地网络段
                    scanLocalNetwork();
                    
                    // 检测常用端口
                    scanCommonPorts();
                    
                    Thread.sleep(5000); // 每5秒扫描一次
                    
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    logError("网络监控错误: " + e.getMessage());
                }
            }
        });
    }
    
    private void scanLocalNetwork() {
        try {
            WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            if (wifiManager != null && ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                if (wifiInfo != null) {
                    int ipAddress = wifiInfo.getIpAddress();
                    String localIp = String.format("%d.%d.%d.%d",
                        (ipAddress & 0xff),
                        (ipAddress >> 8 & 0xff),
                        (ipAddress >> 16 & 0xff),
                        (ipAddress >> 24 & 0xff));
                    
                    String network = localIp.substring(0, localIp.lastIndexOf("."));
                    
                    for (int i = 1; i <= 254; i++) {
                        if (!isScanning) break;
                        
                        String targetIp = network + "." + i;
                        if (!targetIp.equals(localIp)) {
                            pingHost(targetIp);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logError("扫描本地网络失败: " + e.getMessage());
        }
    }
    
    private void pingHost(String host) {
        executorService.execute(() -> {
            try {
                InetAddress address = InetAddress.getByName(host);
                if (address.isReachable(1000)) { // 1秒超时
                    logPacket("发现活跃主机: " + host);
                }
            } catch (IOException e) {
                // 静默处理，避免日志过多
            }
        });
    }
    
    private void scanCommonPorts() {
        // 扫描一些常用端口
        int[] commonPorts = {22, 23, 25, 53, 80, 110, 443, 993, 995, 1433, 3306, 3389, 5432, 8080};
        
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null && ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            if (wifiInfo != null) {
                int ipAddress = wifiInfo.getIpAddress();
                String gatewayIp = String.format("%d.%d.%d.1",
                    (ipAddress & 0xff),
                    (ipAddress >> 8 & 0xff),
                    (ipAddress >> 16 & 0xff));
                
                for (int port : commonPorts) {
                    if (!isScanning) break;
                    scanPort(gatewayIp, port);
                }
            }
        }
    }
    
    private void scanPort(String host, int port) {
        executorService.execute(() -> {
            try {
                Socket socket = new Socket();
                socket.connect(new java.net.InetSocketAddress(host, port), 1000);
                socket.close();
                logPacket("端口开放: " + host + ":" + port);
            } catch (IOException e) {
                // 端口关闭或不可达，静默处理
            }
        });
    }
    
    private void logInfo(String message) {
        mainHandler.post(() -> {
            if (listener != null) {
                listener.onScanResult(new LogEntry(message, LogEntry.LogType.INFO));
            }
        });
    }
    
    private void logPacket(String message) {
        mainHandler.post(() -> {
            if (listener != null) {
                listener.onScanResult(new LogEntry(message, LogEntry.LogType.NETWORK_PACKET));
            }
        });
    }
    
    private void logError(String message) {
        mainHandler.post(() -> {
            if (listener != null) {
                listener.onScanResult(new LogEntry(message, LogEntry.LogType.ERROR));
            }
        });
    }
    
    public void scanSpecificIP(String targetIP) {
        if (targetIP == null || targetIP.trim().isEmpty()) {
            logError("目标IP地址不能为空");
            return;
        }
        
        if (!isValidIP(targetIP.trim())) {
            logError("IP地址格式不正确: " + targetIP);
            return;
        }
        
        String ip = targetIP.trim();
        logInfo("开始扫描IP: " + ip);
        
        executorService.execute(() -> {
            // 先检查主机是否可达
            try {
                InetAddress address = InetAddress.getByName(ip);
                if (address.isReachable(3000)) {
                    logPacket("主机 " + ip + " 可达");
                } else {
                    logInfo("主机 " + ip + " 不可达或无响应");
                }
            } catch (Exception e) {
                logError("检查主机可达性失败: " + e.getMessage());
            }
            
            // 扫描常用端口和一些额外端口
            int[] allPorts = {21, 22, 23, 25, 53, 80, 110, 135, 139, 143, 443, 445, 993, 995, 
                             1433, 1521, 3306, 3389, 5432, 5900, 8080, 8443, 9000, 27017};
            
            logInfo("扫描 " + allPorts.length + " 个常用端口...");
            
            for (int port : allPorts) {
                if (!isScanning) break;
                scanSinglePort(ip, port);
            }
            
            logInfo("IP " + ip + " 端口扫描完成");
        });
    }
    
    private void scanSinglePort(String host, int port) {
        try {
            Socket socket = new Socket();
            socket.connect(new java.net.InetSocketAddress(host, port), 2000);
            socket.close();
            
            String portDescription = getPortDescription(port);
            logPacket("端口开放: " + host + ":" + port + " (" + portDescription + ")");
        } catch (IOException e) {
            // 端口关闭或不可达，静默处理大部分情况
            // 只记录明显的连接被拒绝情况
            if (e.getMessage().contains("Connection refused")) {
                // 静默处理被拒绝的连接
            }
        }
    }
    
    private String getPortDescription(int port) {
        switch (port) {
            case 21: return "FTP";
            case 22: return "SSH";
            case 23: return "Telnet";
            case 25: return "SMTP";
            case 53: return "DNS";
            case 80: return "HTTP";
            case 110: return "POP3";
            case 135: return "RPC";
            case 139: return "NetBIOS";
            case 143: return "IMAP";
            case 443: return "HTTPS";
            case 445: return "SMB";
            case 993: return "IMAPS";
            case 995: return "POP3S";
            case 1433: return "MSSQL";
            case 1521: return "Oracle";
            case 3306: return "MySQL";
            case 3389: return "RDP";
            case 5432: return "PostgreSQL";
            case 5900: return "VNC";
            case 8080: return "HTTP-Alt";
            case 8443: return "HTTPS-Alt";
            case 9000: return "SonarQube";
            case 27017: return "MongoDB";
            default: return "Unknown";
        }
    }
    
    private boolean isValidIP(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }
        
        try {
            for (String part : parts) {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) {
                    return false;
                }
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public void cleanup() {
        isScanning = false;
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}