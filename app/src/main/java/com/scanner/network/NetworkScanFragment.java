package com.scanner.network;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class NetworkScanFragment extends Fragment implements NetworkScanner.ScanListener {
    
    private Button btnStartScan;
    private Button btnStopScan;
    private Button btnClearLog;
    private Button btnScanPorts;
    private EditText etTargetIP;
    private RecyclerView recyclerView;
    private LogAdapter logAdapter;
    private NetworkScanner networkScanner;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_network_scan, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        
        networkScanner = new NetworkScanner(requireContext(), this);
    }
    
    private void initViews(View view) {
        btnStartScan = view.findViewById(R.id.btnStartNetworkScan);
        btnStopScan = view.findViewById(R.id.btnStopNetworkScan);
        btnClearLog = view.findViewById(R.id.btnClearNetworkLog);
        btnScanPorts = view.findViewById(R.id.btnScanPorts);
        etTargetIP = view.findViewById(R.id.etTargetIP);
        recyclerView = view.findViewById(R.id.recyclerViewNetworkLog);
    }
    
    private void setupRecyclerView() {
        logAdapter = new LogAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(logAdapter);
    }
    
    private void setupClickListeners() {
        btnStartScan.setOnClickListener(v -> startNetworkScan());
        btnStopScan.setOnClickListener(v -> stopNetworkScan());
        btnClearLog.setOnClickListener(v -> clearLog());
        btnScanPorts.setOnClickListener(v -> scanSpecificIPPorts());
    }
    
    private void startNetworkScan() {
        btnStartScan.setEnabled(false);
        btnStopScan.setEnabled(true);
        networkScanner.startScanning();
    }
    
    private void stopNetworkScan() {
        btnStartScan.setEnabled(true);
        btnStopScan.setEnabled(false);
        networkScanner.stopScanning();
    }
    
    private void clearLog() {
        logAdapter.clearLogs();
    }
    
    private void scanSpecificIPPorts() {
        String targetIP = etTargetIP.getText().toString().trim();
        
        if (targetIP.isEmpty()) {
            Toast.makeText(requireContext(), R.string.invalid_ip, Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 显示开始扫描的提示
        Toast.makeText(requireContext(), R.string.port_scan_started, Toast.LENGTH_SHORT).show();
        
        // 调用网络扫描器的特定IP扫描方法
        networkScanner.scanSpecificIP(targetIP);
    }
    
    @Override
    public void onScanResult(LogEntry logEntry) {
        if (getActivity() != null && !getActivity().isFinishing()) {
            logAdapter.addLogEntry(logEntry);
            recyclerView.scrollToPosition(0);
        }
    }
    
    @Override
    public void onScanError(String error) {
        if (getActivity() != null && !getActivity().isFinishing()) {
            LogEntry errorEntry = new LogEntry(error, LogEntry.LogType.ERROR);
            logAdapter.addLogEntry(errorEntry);
        }
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (networkScanner != null) {
            networkScanner.cleanup();
        }
    }
}