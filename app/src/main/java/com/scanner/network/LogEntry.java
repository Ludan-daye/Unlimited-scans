package com.scanner.network;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LogEntry {
    private String timestamp;
    private String content;
    private LogType type;
    
    public enum LogType {
        NETWORK_PACKET,
        BLUETOOTH_DEVICE,
        INFO,
        ERROR
    }
    
    public LogEntry(String content, LogType type) {
        this.timestamp = new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(new Date());
        this.content = content;
        this.type = type;
    }
    
    public String getTimestamp() {
        return timestamp;
    }
    
    public String getContent() {
        return content;
    }
    
    public LogType getType() {
        return type;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
}