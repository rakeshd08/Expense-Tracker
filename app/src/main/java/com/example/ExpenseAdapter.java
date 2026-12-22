package com.example;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter displaying monthly expense items with Edit and Delete actions.
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseActionListener {
        void onEditClicked(Expense expense);
        void onDeleteClicked(Expense expense);
    }

    private final List<Expense> items = new ArrayList<>();
    private final OnExpenseActionListener listener;

    public ExpenseAdapter(OnExpenseActionListener listener) {
        this.listener = listener;
    }

    public void setExpenses(List<Expense> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = items.get(position);
        holder.tvItemName.setText(expense.getItemName());

        String formattedDate = ExpenseUtils.formatDateForList(expense.getDate());
        holder.tvItemMeta.setText(formattedDate);

        holder.tvItemAmount.setText(ExpenseUtils.formatCurrencyCompact(expense.getAmount()));

        int bgColor = ContextCompat.getColor(
                holder.itemView.getContext(),
                R.color.lavender_soft
        );
        holder.ivCategoryIcon.setImageResource(R.drawable.ic_tag);
        ViewCompat.setBackgroundTintList(holder.flCategoryBadge, ColorStateList.valueOf(bgColor));

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClicked(expense);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClicked(expense);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout flCategoryBadge;
        final ImageView ivCategoryIcon;
        final TextView tvItemName;
        final TextView tvItemMeta;
        final TextView tvItemAmount;
        final ImageButton btnEdit;
        final ImageButton btnDelete;

        ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            flCategoryBadge = itemView.findViewById(R.id.flCategoryBadge);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemMeta = itemView.findViewById(R.id.tvItemMeta);
            tvItemAmount = itemView.findViewById(R.id.tvItemAmount);
            btnEdit = itemView.findViewById(R.id.btnEditExpense);
            btnDelete = itemView.findViewById(R.id.btnDeleteExpense);
        }
    }
}
