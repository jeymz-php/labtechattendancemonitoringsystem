package com.activity.labtechattendancemonitoringsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoryLogAdapter extends RecyclerView.Adapter<HistoryLogAdapter.HistViewHolder> {

    private List<HistoryLogItem> items = new ArrayList<>();

    public void setItems(List<HistoryLogItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_log, parent, false);
        return new HistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistViewHolder holder, int position) {
        HistoryLogItem item = items.get(position);

        holder.tvHistDate.setText(item.getLogDate());

        String timeIn = item.getTimeIn() != null ? item.getTimeIn() : "—";
        String timeOut = item.getTimeOut() != null ? item.getTimeOut() : "—";
        holder.tvHistTimes.setText("In " + timeIn + " · Out " + timeOut);

        if ("late".equals(item.getStatus())) {
            holder.tvHistStatus.setText("Late");
        } else if ("absent".equals(item.getStatus())) {
            holder.tvHistStatus.setText("Absent");
        } else {
            holder.tvHistStatus.setText("On time");
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HistViewHolder extends RecyclerView.ViewHolder {
        TextView tvHistDate, tvHistTimes, tvHistStatus;

        HistViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHistDate = itemView.findViewById(R.id.tvHistDate);
            tvHistTimes = itemView.findViewById(R.id.tvHistTimes);
            tvHistStatus = itemView.findViewById(R.id.tvHistStatus);
        }
    }
}