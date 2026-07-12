package com.activity.labtechattendancemonitoringsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class AttendanceLogAdapter extends RecyclerView.Adapter<AttendanceLogAdapter.LogViewHolder> {

    private List<TodayLogItem> items = new ArrayList<>();

    public void setItems(List<TodayLogItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        TodayLogItem item = items.get(position);

        holder.tvLogName.setText(item.getStaffName());

        String timeIn = item.getTimeIn() != null ? item.getTimeIn() : "—";
        String timeOut = item.getTimeOut() != null ? item.getTimeOut() : "—";
        holder.tvLogTimes.setText("In " + timeIn + " · Out " + timeOut);

        if ("late".equals(item.getStatus())) {
            holder.tvLogStatus.setText("Late");
        } else if ("absent".equals(item.getStatus())) {
            holder.tvLogStatus.setText("Absent");
        } else {
            holder.tvLogStatus.setText("On time");
        }

        if (item.getProfilePictureUrl() != null) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getProfilePictureUrl())
                    .circleCrop()
                    .placeholder(R.drawable.ic_camera)
                    .into(holder.ivLogAvatar);
        } else {
            holder.ivLogAvatar.setImageResource(R.drawable.ic_camera);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        ImageView ivLogAvatar;
        TextView tvLogName, tvLogTimes, tvLogStatus;

        LogViewHolder(@NonNull View itemView) {
            super(itemView);
            ivLogAvatar = itemView.findViewById(R.id.ivLogAvatar);
            tvLogName = itemView.findViewById(R.id.tvLogName);
            tvLogTimes = itemView.findViewById(R.id.tvLogTimes);
            tvLogStatus = itemView.findViewById(R.id.tvLogStatus);
        }
    }
}