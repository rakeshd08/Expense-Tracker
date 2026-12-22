package com.example;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView adapter for the Switch Month dialog list with select and delete actions.
 */
public class MonthOptionAdapter extends RecyclerView.Adapter<MonthOptionAdapter.MonthViewHolder> {

    public interface OnMonthActionListener {
        void onMonthSelected(MonthRecord record);
        void onMonthDeleteClicked(MonthRecord record);
    }

    private final List<MonthRecord> months;
    private final long selectedMonthId;
    private final OnMonthActionListener listener;

    public MonthOptionAdapter(List<MonthRecord> months, long selectedMonthId, OnMonthActionListener listener) {
        this.months = months;
        this.selectedMonthId = selectedMonthId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MonthViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_month_option, parent, false);
        return new MonthViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MonthViewHolder holder, int position) {
        MonthRecord record = months.get(position);
        boolean isSelected = record.getId() == selectedMonthId;

        holder.tvLabel.setText(record.getLabel());
        if (isSelected) {
            holder.llRow.setBackgroundResource(R.drawable.bg_dropdown_item_selected);
            holder.tvLabel.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.white));
            holder.ivCheck.setVisibility(View.VISIBLE);
            int whiteColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.white);
            ImageViewCompat.setImageTintList(holder.btnDelete, ColorStateList.valueOf(whiteColor));
        } else {
            holder.llRow.setBackgroundResource(R.drawable.bg_dropdown_item);
            holder.tvLabel.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_primary));
            holder.ivCheck.setVisibility(View.GONE);
            int redColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.red_delete);
            ImageViewCompat.setImageTintList(holder.btnDelete, ColorStateList.valueOf(redColor));
        }

        holder.llRow.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMonthSelected(record);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMonthDeleteClicked(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return months.size();
    }

    static class MonthViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout llRow;
        final TextView tvLabel;
        final ImageView ivCheck;
        final ImageButton btnDelete;

        MonthViewHolder(@NonNull View itemView) {
            super(itemView);
            llRow = itemView.findViewById(R.id.llMonthRow);
            tvLabel = itemView.findViewById(R.id.tvMonthOptionLabel);
            ivCheck = itemView.findViewById(R.id.ivMonthCheck);
            btnDelete = itemView.findViewById(R.id.btnDeleteMonthRow);
        }
    }
}
