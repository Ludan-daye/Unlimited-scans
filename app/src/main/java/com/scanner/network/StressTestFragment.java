package com.scanner.network;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Locale;

public class StressTestFragment extends Fragment implements ConnectionStressTest.TestListener {
    
    // UI组件
    private EditText etStressTestIP;
    private EditText etStressTestPort;
    private EditText etConcurrentConnections;
    private EditText etTotalConnections;
    private Button btnStartStressTest;
    private Button btnStopStressTest;
    private Button btnClearLog;
    private CardView statsCard;
    
    // 统计显示组件
    private TextView tvTotalAttempts;
    private TextView tvActiveConnections;
    private TextView tvSuccessful;
    private TextView tvFailed;
    private TextView tvSuccessRate;
    private TextView tvConnectionsPerSecond;
    private TextView tvMinResponseTime;
    private TextView tvAvgResponseTime;
    private TextView tvMaxResponseTime;
    
    // 日志组件
    private RecyclerView recyclerViewStressLog;
    private LogAdapter logAdapter;
    
    // 测试相关
    private ConnectionStressTest stressTest;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stress_test, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupRecyclerView();
        setupClickListeners();
    }
    
    private void initViews(View view) {
        // 配置输入组件
        etStressTestIP = view.findViewById(R.id.etStressTestIP);
        etStressTestPort = view.findViewById(R.id.etStressTestPort);
        etConcurrentConnections = view.findViewById(R.id.etConcurrentConnections);
        etTotalConnections = view.findViewById(R.id.etTotalConnections);
        
        // 控制按钮
        btnStartStressTest = view.findViewById(R.id.btnStartStressTest);
        btnStopStressTest = view.findViewById(R.id.btnStopStressTest);
        btnClearLog = view.findViewById(R.id.btnClearLog);
        
        // 统计卡片
        statsCard = view.findViewById(R.id.statsCard);
        
        // 统计显示组件
        tvTotalAttempts = view.findViewById(R.id.tvTotalAttempts);
        tvActiveConnections = view.findViewById(R.id.tvActiveConnections);
        tvSuccessful = view.findViewById(R.id.tvSuccessful);
        tvFailed = view.findViewById(R.id.tvFailed);
        tvSuccessRate = view.findViewById(R.id.tvSuccessRate);
        tvConnectionsPerSecond = view.findViewById(R.id.tvConnectionsPerSecond);
        tvMinResponseTime = view.findViewById(R.id.tvMinResponseTime);
        tvAvgResponseTime = view.findViewById(R.id.tvAvgResponseTime);
        tvMaxResponseTime = view.findViewById(R.id.tvMaxResponseTime);
        
        // 日志组件
        recyclerViewStressLog = view.findViewById(R.id.recyclerViewStressLog);
    }
    
    private void setupRecyclerView() {
        logAdapter = new LogAdapter();
        recyclerViewStressLog.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewStressLog.setAdapter(logAdapter);
    }
    
    private void setupClickListeners() {
        btnStartStressTest.setOnClickListener(v -> startStressTest());
        btnStopStressTest.setOnClickListener(v -> stopStressTest());
        btnClearLog.setOnClickListener(v -> clearLog());
    }
    
    private void startStressTest() {
        // 验证输入
        String host = etStressTestIP.getText().toString().trim();
        String portStr = etStressTestPort.getText().toString().trim();
        String concurrentStr = etConcurrentConnections.getText().toString().trim();
        String totalStr = etTotalConnections.getText().toString().trim();
        
        if (host.isEmpty()) {
            Toast.makeText(requireContext(), "请输入目标主机", Toast.LENGTH_SHORT).show();
            return;
        }
        
        int port, concurrent, total;
        try {
            port = Integer.parseInt(portStr);
            concurrent = Integer.parseInt(concurrentStr);
            total = Integer.parseInt(totalStr);
            
            if (port < 1 || port > 65535) {
                Toast.makeText(requireContext(), "端口范围应为1-65535", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (concurrent < 1 || concurrent > 100) {
                Toast.makeText(requireContext(), "并发连接数应为1-100", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (total < 1 || total > 10000) {
                Toast.makeText(requireContext(), "总连接数应为1-10000", Toast.LENGTH_SHORT).show();
                return;
            }
            
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "请输入有效的数字", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 创建测试配置
        ConnectionStressTest.TestConfig config = new ConnectionStressTest.TestConfig(host, port);
        config.maxConcurrentConnections = concurrent;
        config.totalConnections = total;
        config.connectionTimeout = 5000;
        config.connectionHoldTime = 100; // 短暂保持连接
        config.delayBetweenConnections = 50; // 连接间隔
        
        // 启动测试
        if (stressTest != null) {
            stressTest.cleanup();
        }
        
        stressTest = new ConnectionStressTest(config, this);
        stressTest.startTest();
        
        // 更新UI状态
        btnStartStressTest.setEnabled(false);
        btnStopStressTest.setEnabled(true);
        statsCard.setVisibility(View.VISIBLE);
        
        // 添加开始日志
        logAdapter.addLogEntry(new LogEntry(
            String.format("开始压力测试 - 目标: %s:%d, 并发: %d, 总数: %d", 
                host, port, concurrent, total), 
            LogEntry.LogType.INFO));
    }
    
    private void stopStressTest() {
        if (stressTest != null) {
            stressTest.stopTest();
        }
        
        btnStartStressTest.setEnabled(true);
        btnStopStressTest.setEnabled(false);
        
        logAdapter.addLogEntry(new LogEntry("压力测试已停止", LogEntry.LogType.INFO));
    }
    
    private void clearLog() {
        logAdapter.clearLogs();
    }
    
    @Override
    public void onTestStart() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                logAdapter.addLogEntry(new LogEntry("压力测试开始执行", LogEntry.LogType.INFO));
                statsCard.setVisibility(View.VISIBLE);
            });
        }
    }
    
    @Override
    public void onTestUpdate(ConnectionStressTest.TestStatistics stats) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> updateStatistics(stats));
        }
    }
    
    @Override
    public void onTestComplete(ConnectionStressTest.TestStatistics stats) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                updateStatistics(stats);
                
                btnStartStressTest.setEnabled(true);
                btnStopStressTest.setEnabled(false);
                
                // 添加完成日志
                String summary = String.format(Locale.getDefault(),
                    "测试完成 - 成功: %d/%d (%.1f%%), 平均响应: %.1fms", 
                    stats.successfulConnections, stats.totalAttempts, 
                    stats.successRate, stats.averageResponseTime);
                
                logAdapter.addLogEntry(new LogEntry(summary, LogEntry.LogType.INFO));
                
                Toast.makeText(requireContext(), "压力测试完成", Toast.LENGTH_SHORT).show();
            });
        }
    }
    
    @Override
    public void onTestError(String error) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                logAdapter.addLogEntry(new LogEntry("测试错误: " + error, LogEntry.LogType.ERROR));
                
                btnStartStressTest.setEnabled(true);
                btnStopStressTest.setEnabled(false);
            });
        }
    }
    
    private void updateStatistics(ConnectionStressTest.TestStatistics stats) {
        tvTotalAttempts.setText(String.format("总连接: %d", stats.totalAttempts));
        tvActiveConnections.setText(String.format("活跃: %d", stats.activeConnections));
        tvSuccessful.setText(String.format("成功: %d", stats.successfulConnections));
        tvFailed.setText(String.format("失败: %d", stats.failedConnections + stats.timeoutConnections));
        tvSuccessRate.setText(String.format(Locale.getDefault(), "成功率: %.1f%%", stats.successRate));
        tvConnectionsPerSecond.setText(String.format(Locale.getDefault(), "速率: %.1f/s", stats.connectionsPerSecond));
        
        tvMinResponseTime.setText(String.format("最小: %dms", stats.minResponseTime));
        tvAvgResponseTime.setText(String.format(Locale.getDefault(), "平均: %.0fms", stats.averageResponseTime));
        tvMaxResponseTime.setText(String.format("最大: %dms", stats.maxResponseTime));
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (stressTest != null) {
            stressTest.cleanup();
        }
    }
}