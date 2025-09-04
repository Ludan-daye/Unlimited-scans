package com.scanner.network;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class PortScanAdapter extends RecyclerView.Adapter<PortScanAdapter.PortViewHolder> {
    
    private List<PortScanResult> portResults = new ArrayList<>();
    
    @NonNull
    @Override
    public PortViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_port_result, parent, false);
        return new PortViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PortViewHolder holder, int position) {
        PortScanResult result = portResults.get(position);
        
        holder.tvPortNumber.setText(String.valueOf(result.getPort()));
        holder.tvServiceName.setText(result.getServiceName());
        holder.tvDescription.setText(result.getDescription());
        holder.tvStatus.setText(result.getStatus());
        
        // 根据端口状态设置颜色
        if (result.isOpen()) {
            holder.statusIndicator.setBackgroundColor(Color.parseColor("#4CAF50")); // 绿色
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
            holder.tvStatus.setText("开放");
        } else {
            holder.statusIndicator.setBackgroundColor(Color.parseColor("#F44336")); // 红色
            holder.tvStatus.setTextColor(Color.parseColor("#F44336"));
            holder.tvStatus.setText("关闭");
        }
        
        // 设置分类标签
        PortInfo portInfo = PortInfo.getPortInfo(result.getPort());
        holder.tvCategory.setText(portInfo.getCategory());
        
        // 根据分类设置不同颜色
        switch (portInfo.getCategory()) {
            case "Web服务":
                holder.tvCategory.setBackgroundColor(Color.parseColor("#E3F2FD"));
                holder.tvCategory.setTextColor(Color.parseColor("#1976D2"));
                break;
            case "数据库":
                holder.tvCategory.setBackgroundColor(Color.parseColor("#FFF3E0"));
                holder.tvCategory.setTextColor(Color.parseColor("#F57C00"));
                break;
            case "远程访问":
                holder.tvCategory.setBackgroundColor(Color.parseColor("#F3E5F5"));
                holder.tvCategory.setTextColor(Color.parseColor("#7B1FA2"));
                break;
            case "邮件服务":
                holder.tvCategory.setBackgroundColor(Color.parseColor("#E8F5E8"));
                holder.tvCategory.setTextColor(Color.parseColor("#388E3C"));
                break;
            case "文件共享":
                holder.tvCategory.setBackgroundColor(Color.parseColor("#FFF8E1"));
                holder.tvCategory.setTextColor(Color.parseColor("#F9A825"));
                break;
            default:
                holder.tvCategory.setBackgroundColor(Color.parseColor("#F5F5F5"));
                holder.tvCategory.setTextColor(Color.parseColor("#616161"));
                break;
        }
    }
    
    @Override
    public int getItemCount() {
        return portResults.size();
    }
    
    public void setPortResults(List<PortScanResult> results) {
        this.portResults = results;
        notifyDataSetChanged();
    }
    
    public void updatePortResult(PortScanResult result) {
        for (int i = 0; i < portResults.size(); i++) {
            if (portResults.get(i).getPort() == result.getPort()) {
                portResults.set(i, result);
                notifyItemChanged(i);
                return;
            }
        }
    }
    
    public void clearResults() {
        portResults.clear();
        notifyDataSetChanged();
    }
    
    public static class PortViewHolder extends RecyclerView.ViewHolder {
        TextView tvPortNumber;
        TextView tvServiceName;
        TextView tvDescription;
        TextView tvStatus;
        TextView tvCategory;
        View statusIndicator;
        
        public PortViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPortNumber = itemView.findViewById(R.id.tvPortNumber);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);
        }
    }
}