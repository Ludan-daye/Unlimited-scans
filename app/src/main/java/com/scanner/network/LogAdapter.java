package com.scanner.network;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {
    
    private List<LogEntry> logEntries = new ArrayList<>();
    
    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_log_entry, parent, false);
        return new LogViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        LogEntry entry = logEntries.get(position);
        holder.tvTimestamp.setText(entry.getTimestamp());
        holder.tvContent.setText(entry.getContent());
        
        int textColor = getColorForType(entry.getType());
        holder.tvContent.setTextColor(textColor);
    }
    
    private int getColorForType(LogEntry.LogType type) {
        switch (type) {
            case ERROR:
                return 0xFFFF0000; // Red
            case INFO:
                return 0xFF0000FF; // Blue
            case NETWORK_PACKET:
                return 0xFF008000; // Green
            case BLUETOOTH_DEVICE:
                return 0xFF800080; // Purple
            default:
                return 0xFF000000; // Black
        }
    }
    
    @Override
    public int getItemCount() {
        return logEntries.size();
    }
    
    public void addLogEntry(LogEntry entry) {
        logEntries.add(0, entry); // Add to top
        notifyItemInserted(0);
    }
    
    public void clearLogs() {
        int size = logEntries.size();
        logEntries.clear();
        notifyItemRangeRemoved(0, size);
    }
    
    public static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvTimestamp;
        TextView tvContent;
        
        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvContent = itemView.findViewById(R.id.tvContent);
        }
    }
}