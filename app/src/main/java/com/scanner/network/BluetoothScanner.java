package com.scanner.network;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import androidx.core.app.ActivityCompat;
import java.util.Set;

public class BluetoothScanner {
    
    public interface ScanListener {
        void onScanResult(LogEntry logEntry);
        void onScanError(String error);
    }
    
    private Context context;
    private ScanListener listener;
    private BluetoothAdapter bluetoothAdapter;
    private Handler mainHandler;
    private boolean isScanning = false;
    
    private final BroadcastReceiver bluetoothReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null) {
                    handleDeviceFound(device);
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_STARTED.equals(action)) {
                logInfo("蓝牙发现已开始");
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                logInfo("蓝牙发现已完成");
                if (isScanning) {
                    // 重新开始扫描以持续监控
                    mainHandler.postDelayed(this::startDiscovery, 2000);
                }
            } else if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                handleBluetoothStateChange(state);
            }
        }
        
        private void startDiscovery() {
            if (isScanning && bluetoothAdapter != null) {
                if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
                    if (bluetoothAdapter.isDiscovering()) {
                        bluetoothAdapter.cancelDiscovery();
                    }
                    bluetoothAdapter.startDiscovery();
                }
            }
        }
    };
    
    public BluetoothScanner(Context context, ScanListener listener) {
        this.context = context;
        this.listener = listener;
        this.mainHandler = new Handler(Looper.getMainLooper());
        
        BluetoothManager bluetoothManager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
        if (bluetoothManager != null) {
            bluetoothAdapter = bluetoothManager.getAdapter();
        }
    }
    
    public void startScanning() {
        if (isScanning) return;
        
        if (bluetoothAdapter == null) {
            logError("设备不支持蓝牙");
            return;
        }
        
        if (!bluetoothAdapter.isEnabled()) {
            logError("蓝牙未启用");
            return;
        }
        
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            logError("没有蓝牙扫描权限");
            return;
        }
        
        isScanning = true;
        logInfo("开始蓝牙扫描...");
        
        // 注册广播接收器
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothDevice.ACTION_FOUND);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        context.registerReceiver(bluetoothReceiver, filter);
        
        // 获取已配对设备
        getPairedDevices();
        
        // 开始发现新设备
        if (bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.cancelDiscovery();
        }
        bluetoothAdapter.startDiscovery();
    }
    
    public void stopScanning() {
        if (!isScanning) return;
        
        isScanning = false;
        logInfo("蓝牙扫描已停止");
        
        try {
            context.unregisterReceiver(bluetoothReceiver);
        } catch (IllegalArgumentException e) {
            // 接收器可能已经取消注册
        }
        
        if (bluetoothAdapter != null && ActivityCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
            if (bluetoothAdapter.isDiscovering()) {
                bluetoothAdapter.cancelDiscovery();
            }
        }
    }
    
    private void getPairedDevices() {
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            logError("没有蓝牙连接权限");
            return;
        }
        
        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        if (pairedDevices != null && !pairedDevices.isEmpty()) {
            logInfo("已配对设备数量: " + pairedDevices.size());
            for (BluetoothDevice device : pairedDevices) {
                logDevice("已配对设备: " + getDeviceInfo(device));
            }
        } else {
            logInfo("没有已配对的设备");
        }
    }
    
    private void handleDeviceFound(BluetoothDevice device) {
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            logError("没有蓝牙连接权限");
            return;
        }
        
        String deviceInfo = getDeviceInfo(device);
        logDevice("发现设备: " + deviceInfo);
    }
    
    private String getDeviceInfo(BluetoothDevice device) {
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            return "权限不足";
        }
        
        StringBuilder info = new StringBuilder();
        
        String name = device.getName();
        String address = device.getAddress();
        int deviceClass = device.getBluetoothClass().getDeviceClass();
        int bondState = device.getBondState();
        
        info.append("名称: ").append(name != null ? name : "未知");
        info.append(", MAC: ").append(address);
        info.append(", 类别: ").append(getDeviceClassDescription(deviceClass));
        info.append(", 配对状态: ").append(getBondStateDescription(bondState));
        
        return info.toString();
    }
    
    private String getDeviceClassDescription(int deviceClass) {
        switch (deviceClass) {
            case 0x1F00: return "未分类";
            case 0x0200: return "电话";
            case 0x0400: return "音频/视频";
            case 0x0500: return "外设";
            case 0x0600: return "成像";
            case 0x0700: return "可穿戴";
            case 0x0800: return "玩具";
            case 0x0900: return "健康";
            default: return "其他(" + Integer.toHexString(deviceClass) + ")";
        }
    }
    
    private String getBondStateDescription(int bondState) {
        switch (bondState) {
            case BluetoothDevice.BOND_NONE: return "未配对";
            case BluetoothDevice.BOND_BONDING: return "配对中";
            case BluetoothDevice.BOND_BONDED: return "已配对";
            default: return "未知";
        }
    }
    
    private void handleBluetoothStateChange(int state) {
        switch (state) {
            case BluetoothAdapter.STATE_OFF:
                logInfo("蓝牙已关闭");
                break;
            case BluetoothAdapter.STATE_TURNING_ON:
                logInfo("蓝牙正在开启");
                break;
            case BluetoothAdapter.STATE_ON:
                logInfo("蓝牙已开启");
                break;
            case BluetoothAdapter.STATE_TURNING_OFF:
                logInfo("蓝牙正在关闭");
                break;
        }
    }
    
    private void logInfo(String message) {
        mainHandler.post(() -> {
            if (listener != null) {
                listener.onScanResult(new LogEntry(message, LogEntry.LogType.INFO));
            }
        });
    }
    
    private void logDevice(String message) {
        mainHandler.post(() -> {
            if (listener != null) {
                listener.onScanResult(new LogEntry(message, LogEntry.LogType.BLUETOOTH_DEVICE));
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
    
    public void cleanup() {
        stopScanning();
    }
}