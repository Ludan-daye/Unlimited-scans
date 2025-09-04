package com.scanner.network;

public class PortScanResult {
    private int port;
    private String serviceName;
    private String description;
    private boolean isOpen;
    private String status;
    private String targetIP;
    
    public PortScanResult(int port, String serviceName, String description, boolean isOpen, String targetIP) {
        this.port = port;
        this.serviceName = serviceName;
        this.description = description;
        this.isOpen = isOpen;
        this.targetIP = targetIP;
        this.status = isOpen ? "开放" : "关闭";
    }
    
    public int getPort() {
        return port;
    }
    
    public String getServiceName() {
        return serviceName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isOpen() {
        return isOpen;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getTargetIP() {
        return targetIP;
    }
    
    public void setOpen(boolean open) {
        this.isOpen = open;
        this.status = open ? "开放" : "关闭";
    }
}