package com.scanner.network;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class BluetoothScanFragment extends Fragment implements BluetoothScanner.ScanListener {
    
    private Button btnStartScan;
    private Button btnStopScan;
    private Button btnClearLog;
    private RecyclerView recyclerView;
    private LogAdapter logAdapter;
    private BluetoothScanner bluetoothScanner;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bluetooth_scan, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        
        bluetoothScanner = new BluetoothScanner(requireContext(), this);
    }
    
    private void initViews(View view) {
        btnStartScan = view.findViewById(R.id.btnStartBluetoothScan);
        btnStopScan = view.findViewById(R.id.btnStopBluetoothScan);
        btnClearLog = view.findViewById(R.id.btnClearBluetoothLog);
        recyclerView = view.findViewById(R.id.recyclerViewBluetoothLog);
    }
    
    private void setupRecyclerView() {
        logAdapter = new LogAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(logAdapter);
    }
    
    private void setupClickListeners() {
        btnStartScan.setOnClickListener(v -> startBluetoothScan());
        btnStopScan.setOnClickListener(v -> stopBluetoothScan());
        btnClearLog.setOnClickListener(v -> clearLog());
    }
    
    private void startBluetoothScan() {
        btnStartScan.setEnabled(false);
        btnStopScan.setEnabled(true);
        bluetoothScanner.startScanning();
    }
    
    private void stopBluetoothScan() {
        btnStartScan.setEnabled(true);
        btnStopScan.setEnabled(false);
        bluetoothScanner.stopScanning();
    }
    
    private void clearLog() {
        logAdapter.clearLogs();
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
        if (bluetoothScanner != null) {
            bluetoothScanner.cleanup();
        }
    }
}