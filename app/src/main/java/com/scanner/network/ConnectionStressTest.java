package com.scanner.network;

import android.os.Handler;
import android.os.Looper;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ConnectionStressTest {
    
    public interface TestListener {
        void onTestStart();
        void onTestUpdate(TestStatistics stats);
        void onTestComplete(TestStatistics stats);
        void onTestError(String error);
    }
    
    public static class TestStatistics {
        public int totalAttempts = 0;
        public int successfulConnections = 0;
        public int failedConnections = 0;
        public int timeoutConnections = 0;
        public int activeConnections = 0;
        public long totalResponseTime = 0;
        public long minResponseTime = Long.MAX_VALUE;
        public long maxResponseTime = 0;
        public long testDuration = 0;
        public double connectionsPerSecond = 0;
        public double successRate = 0;
        public double averageResponseTime = 0;
        
        public void updateStats() {
            if (totalAttempts > 0) {
                successRate = (double) successfulConnections / totalAttempts * 100;
                connectionsPerSecond = totalAttempts / (testDuration / 1000.0);
                if (successfulConnections > 0) {
                    averageResponseTime = (double) totalResponseTime / successfulConnections;
                }
            }
        }
    }
    
    public static class TestConfig {
        public String targetHost;
        public int targetPort;
        public int maxConcurrentConnections = 10;
        public int totalConnections = 100;
        public int connectionTimeout = 5000;
        public int connectionHoldTime = 1000; // 连接保持时间（毫秒）
        public int delayBetweenConnections = 100; // 连接间隔（毫秒）
        public boolean keepConnectionsOpen = false;
        
        public TestConfig(String host, int port) {
            this.targetHost = host;
            this.targetPort = port;
        }
    }
    
    private TestConfig config;
    private TestListener listener;
    private ExecutorService executorService;
    private Handler mainHandler;
    private volatile boolean isRunning = false;
    
    private AtomicInteger totalAttempts = new AtomicInteger(0);
    private AtomicInteger successfulConnections = new AtomicInteger(0);
    private AtomicInteger failedConnections = new AtomicInteger(0);
    private AtomicInteger timeoutConnections = new AtomicInteger(0);
    private AtomicInteger activeConnections = new AtomicInteger(0);
    private AtomicLong totalResponseTime = new AtomicLong(0);
    private AtomicLong minResponseTime = new AtomicLong(Long.MAX_VALUE);
    private AtomicLong maxResponseTime = new AtomicLong(0);
    
    private long testStartTime;
    
    public ConnectionStressTest(TestConfig config, TestListener listener) {
        this.config = config;
        this.listener = listener;
        this.executorService = Executors.newFixedThreadPool(config.maxConcurrentConnections);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }
    
    public void startTest() {
        if (isRunning) return;
        
        isRunning = true;
        testStartTime = System.currentTimeMillis();
        resetCounters();
        
        mainHandler.post(() -> {
            if (listener != null) listener.onTestStart();
        });
        
        // 开始连接测试
        for (int i = 0; i < config.totalConnections && isRunning; i++) {
            final int connectionId = i;
            
            executorService.execute(() -> {
                if (!isRunning) return;
                performConnection(connectionId);
            });
            
            // 连接间隔控制
            if (config.delayBetweenConnections > 0) {
                try {
                    Thread.sleep(config.delayBetweenConnections);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
        
        // 开始统计更新任务
        startStatisticsUpdater();
    }
    
    private void performConnection(int connectionId) {
        Socket socket = null;
        long startTime = System.currentTimeMillis();
        
        try {
            totalAttempts.incrementAndGet();
            activeConnections.incrementAndGet();
            
            socket = new Socket();
            socket.connect(new InetSocketAddress(config.targetHost, config.targetPort), 
                          config.connectionTimeout);
            
            long responseTime = System.currentTimeMillis() - startTime;
            successfulConnections.incrementAndGet();
            totalResponseTime.addAndGet(responseTime);
            
            // 更新最小/最大响应时间
            updateMinResponseTime(responseTime);
            updateMaxResponseTime(responseTime);
            
            // 保持连接一段时间（如果配置要求）
            if (config.connectionHoldTime > 0) {
                Thread.sleep(config.connectionHoldTime);
            }
            
        } catch (java.net.SocketTimeoutException e) {
            timeoutConnections.incrementAndGet();
        } catch (Exception e) {
            failedConnections.incrementAndGet();
        } finally {
            activeConnections.decrementAndGet();
            
            if (socket != null && !socket.isClosed()) {
                try {
                    socket.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
            
            // 检查测试是否完成
            checkTestCompletion();
        }
    }
    
    private void updateMinResponseTime(long responseTime) {
        long current = minResponseTime.get();
        while (responseTime < current) {
            if (minResponseTime.compareAndSet(current, responseTime)) {
                break;
            }
            current = minResponseTime.get();
        }
    }
    
    private void updateMaxResponseTime(long responseTime) {
        long current = maxResponseTime.get();
        while (responseTime > current) {
            if (maxResponseTime.compareAndSet(current, responseTime)) {
                break;
            }
            current = maxResponseTime.get();
        }
    }
    
    private void startStatisticsUpdater() {
        executorService.execute(() -> {
            while (isRunning) {
                try {
                    Thread.sleep(1000); // 每秒更新一次统计
                    updateStatistics();
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
    }
    
    private void updateStatistics() {
        TestStatistics stats = getCurrentStatistics();
        mainHandler.post(() -> {
            if (listener != null && isRunning) {
                listener.onTestUpdate(stats);
            }
        });
    }
    
    private void checkTestCompletion() {
        int completed = successfulConnections.get() + failedConnections.get() + timeoutConnections.get();
        if (completed >= config.totalConnections || !isRunning) {
            completeTest();
        }
    }
    
    private void completeTest() {
        if (!isRunning) return;
        
        isRunning = false;
        TestStatistics finalStats = getCurrentStatistics();
        
        mainHandler.post(() -> {
            if (listener != null) {
                listener.onTestComplete(finalStats);
            }
        });
    }
    
    private TestStatistics getCurrentStatistics() {
        TestStatistics stats = new TestStatistics();
        stats.totalAttempts = totalAttempts.get();
        stats.successfulConnections = successfulConnections.get();
        stats.failedConnections = failedConnections.get();
        stats.timeoutConnections = timeoutConnections.get();
        stats.activeConnections = activeConnections.get();
        stats.totalResponseTime = totalResponseTime.get();
        stats.minResponseTime = minResponseTime.get() == Long.MAX_VALUE ? 0 : minResponseTime.get();
        stats.maxResponseTime = maxResponseTime.get();
        stats.testDuration = System.currentTimeMillis() - testStartTime;
        stats.updateStats();
        return stats;
    }
    
    private void resetCounters() {
        totalAttempts.set(0);
        successfulConnections.set(0);
        failedConnections.set(0);
        timeoutConnections.set(0);
        activeConnections.set(0);
        totalResponseTime.set(0);
        minResponseTime.set(Long.MAX_VALUE);
        maxResponseTime.set(0);
    }
    
    public void stopTest() {
        isRunning = false;
        mainHandler.post(() -> {
            if (listener != null) {
                TestStatistics stats = getCurrentStatistics();
                listener.onTestComplete(stats);
            }
        });
    }
    
    public boolean isRunning() {
        return isRunning;
    }
    
    public void cleanup() {
        isRunning = false;
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}