package com.activity.labtechattendancemonitoringsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.DayViewHolder> {

    private List<ScheduleDayItem> items = new ArrayList<>();

    public void setItems(List<ScheduleDayItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        ScheduleDayItem item = items.get(position);
        holder.tvDayName.setText(item.getDayName());

        if (item.isDuty() && item.getStartTime() != null && item.getEndTime() != null) {
            holder.tvDayTimes.setText(item.getStartTime() + " – " + item.getEndTime());
            holder.tvDayTimes.setBackgroundResource(R.drawable.bg_pill_on);
            holder.tvDayTimes.setTextColor(holder.itemView.getContext().getColor(R.color.primary_dark));
        } else {
            holder.tvDayTimes.setText("Day off");
            holder.tvDayTimes.setBackgroundResource(R.drawable.bg_input_field);
            holder.tvDayTimes.setTextColor(holder.itemView.getContext().getColor(R.color.muted));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayName, tvDayTimes;

        DayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayName = itemView.findViewById(R.id.tvDayName);
            tvDayTimes = itemView.findViewById(R.id.tvDayTimes);
        }
    }
}