package com.scanner.network;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PortScanFragment extends Fragment {
    
    private Button btnStartScan;
    private Button btnStopScan;
    private Button btnClearResults;
    private Button btnLocalhost;
    private Button btnRouter;
    private Button btnGoogleDNS;
    private EditText etPortScanIP;
    private TextView tvScanProgress;
    private TextView tvOpenPorts;
    private LinearLayout progressLayout;
    private LinearLayout emptyLayout;
    private RecyclerView recyclerViewPorts;
    private PortScanAdapter portAdapter;
    
    private ExecutorService executorService;
    private Handler mainHandler;
    private boolean isScanning = false;
    private List<PortScanResult> scanResults;
    private int scannedCount = 0;
    private int openCount = 0;
    private String currentTargetIP;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_port_scan, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        initializeServices();
    }
    
    private void initViews(View view) {
        btnStartScan = view.findViewById(R.id.btnStartPortScan);
        btnStopScan = view.findViewById(R.id.btnStopPortScan);
        btnClearResults = view.findViewById(R.id.btnClearPortResults);
        btnLocalhost = view.findViewById(R.id.btnLocalhost);
        btnRouter = view.findViewById(R.id.btnRouter);
        btnGoogleDNS = view.findViewById(R.id.btnGoogleDNS);
        etPortScanIP = view.findViewById(R.id.etPortScanIP);
        tvScanProgress = view.findViewById(R.id.tvScanProgress);
        tvOpenPorts = view.findViewById(R.id.tvOpenPorts);
        progressLayout = view.findViewById(R.id.progressLayout);
        emptyLayout = view.findViewById(R.id.emptyLayout);
        recyclerViewPorts = view.findViewById(R.id.recyclerViewPorts);
    }
    
    private void setupRecyclerView() {
        portAdapter = new PortScanAdapter();
        recyclerViewPorts.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewPorts.setAdapter(portAdapter);
    }
    
    private void setupClickListeners() {
        btnStartScan.setOnClickListener(v -> startPortScan());
        btnStopScan.setOnClickListener(v -> stopPortScan());
        btnClearResults.setOnClickListener(v -> clearResults());
        
        // 快捷IP按钮
        btnLocalhost.setOnClickListener(v -> {
            etPortScanIP.setText("127.0.0.1");
            Toast.makeText(requireContext(), "设置为本机地址", Toast.LENGTH_SHORT).show();
        });
        
        btnRouter.setOnClickListener(v -> {
            etPortScanIP.setText("192.168.1.1");
            Toast.makeText(requireContext(), "设置为路由器地址", Toast.LENGTH_SHORT).show();
        });
        
        btnGoogleDNS.setOnClickListener(v -> {
            etPortScanIP.setText("8.8.8.8");
            Toast.makeText(requireContext(), "设置为Google DNS", Toast.LENGTH_SHORT).show();
        });
    }
    
    private void initializeServices() {
        executorService = Executors.newCachedThreadPool();
        mainHandler = new Handler(Looper.getMainLooper());
        scanResults = new ArrayList<>();
    }
    
    private void startPortScan() {
        String targetIP = etPortScanIP.getText().toString().trim();
        
        if (targetIP.isEmpty()) {
            Toast.makeText(requireContext(), R.string.invalid_ip, Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!isValidIP(targetIP)) {
            Toast.makeText(requireContext(), R.string.invalid_ip, Toast.LENGTH_SHORT).show();
            return;
        }
        
        currentTargetIP = targetIP;
        isScanning = true;
        scannedCount = 0;
        openCount = 0;
        
        // 更新UI状态
        btnStartScan.setEnabled(false);
        btnStopScan.setEnabled(true);
        progressLayout.setVisibility(View.VISIBLE);
        emptyLayout.setVisibility(View.GONE);
        
        // 初始化扫描结果
        initializeScanResults();
        
        Toast.makeText(requireContext(), "开始扫描 " + targetIP, Toast.LENGTH_SHORT).show();
        
        // 开始扫描
        scanAllPorts();
    }
    
    private void initializeScanResults() {
        scanResults.clear();
        PortInfo[] allPorts = PortInfo.getAllPorts();
        
        for (PortInfo portInfo : allPorts) {
            PortScanResult result = new PortScanResult(
                portInfo.getPort(),
                portInfo.getServiceName(),
                portInfo.getDescription(),
                false, // 初始状态为关闭
                currentTargetIP
            );
            scanResults.add(result);
        }
        
        portAdapter.setPortResults(scanResults);
        updateProgress();
    }
    
    private void scanAllPorts() {
        PortInfo[] allPorts = PortInfo.getAllPorts();
        
        // 首先测试主机连通性
        executorService.execute(() -> {
            boolean hostReachable = testHostReachability(currentTargetIP);
            
            mainHandler.post(() -> {
                if (!isScanning) return;
                
                if (hostReachable) {
                    Toast.makeText(requireContext(), 
                        "主机 " + currentTargetIP + " 可达，开始端口扫描", 
                        Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), 
                        "主机 " + currentTargetIP + " 不响应ping，但会继续端口扫描", 
                        Toast.LENGTH_LONG).show();
                }
                
                // 开始端口扫描
                for (PortInfo portInfo : allPorts) {
                    if (!isScanning) break;
                    
                    executorService.execute(() -> {
                        if (!isScanning) return;
                        
                        boolean isOpen = scanSinglePort(currentTargetIP, portInfo.getPort());
                        
                        mainHandler.post(() -> {
                            if (!isScanning) return;
                            
                            // 更新扫描结果
                            PortScanResult result = new PortScanResult(
                                portInfo.getPort(),
                                portInfo.getServiceName(),
                                portInfo.getDescription(),
                                isOpen,
                                currentTargetIP
                            );
                            
                            updateScanResult(result);
                            scannedCount++;
                            if (isOpen) openCount++;
                            
                            updateProgress();
                            
                            // 检查是否扫描完成
                            if (scannedCount >= allPorts.length) {
                                completeScan();
                            }
                        });
                    });
                }
            });
        });
    }
    
    private boolean testHostReachability(String host) {
        try {
            java.net.InetAddress address = java.net.InetAddress.getByName(host);
            // 尝试ping主机，3秒超时
            return address.isReachable(3000);
        } catch (Exception e) {
            android.util.Log.e("PortScan", "测试主机连通性失败: " + e.getMessage());
            return false;
        }
    }
    
    private boolean scanSinglePort(String host, int port) {
        try {
            java.net.Socket socket = new java.net.Socket();
            socket.connect(new java.net.InetSocketAddress(host, port), 3000); // 增加超时时间到3秒
            socket.close();
            
            // 添加调试日志
            mainHandler.post(() -> {
                if (getActivity() != null) {
                    android.util.Log.d("PortScan", "端口 " + port + " 开放");
                }
            });
            
            return true;
        } catch (java.net.ConnectException e) {
            // 连接被拒绝，端口关闭但主机可达
            return false;
        } catch (java.net.SocketTimeoutException e) {
            // 超时，可能被防火墙阻止
            return false;
        } catch (java.net.NoRouteToHostException e) {
            // 无法到达主机
            mainHandler.post(() -> {
                if (getActivity() != null) {
                    android.util.Log.e("PortScan", "无法到达主机: " + host);
                }
            });
            return false;
        } catch (Exception e) {
            // 其他异常
            mainHandler.post(() -> {
                if (getActivity() != null) {
                    android.util.Log.e("PortScan", "扫描端口 " + port + " 出错: " + e.getMessage());
                }
            });
            return false;
        }
    }
    
    private void updateScanResult(PortScanResult result) {
        for (int i = 0; i < scanResults.size(); i++) {
            if (scanResults.get(i).getPort() == result.getPort()) {
                scanResults.set(i, result);
                portAdapter.updatePortResult(result);
                break;
            }
        }
    }
    
    private void updateProgress() {
        PortInfo[] allPorts = PortInfo.getAllPorts();
        tvScanProgress.setText("扫描进度: " + scannedCount + "/" + allPorts.length);
        tvOpenPorts.setText("开放: " + openCount);
    }
    
    private void completeScan() {
        isScanning = false;
        btnStartScan.setEnabled(true);
        btnStopScan.setEnabled(false);
        
        String message = "扫描完成！目标: " + currentTargetIP + 
                        "\n开放端口: " + openCount + "/" + PortInfo.getAllPorts().length;
        
        if (openCount == 0) {
            message += "\n提示: 主机可能有防火墙或服务未启动";
        }
        
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
        
        // 添加调试日志
        android.util.Log.i("PortScan", "扫描完成 - 目标: " + currentTargetIP + ", 开放端口: " + openCount);
    }
    
    private void stopPortScan() {
        isScanning = false;
        btnStartScan.setEnabled(true);
        btnStopScan.setEnabled(false);
        
        Toast.makeText(requireContext(), "扫描已停止", Toast.LENGTH_SHORT).show();
    }
    
    private void clearResults() {
        scanResults.clear();
        portAdapter.clearResults();
        scannedCount = 0;
        openCount = 0;
        updateProgress();
        
        emptyLayout.setVisibility(View.VISIBLE);
        progressLayout.setVisibility(View.GONE);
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
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        isScanning = false;
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}