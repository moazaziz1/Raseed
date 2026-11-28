package com.moazaziz.raseed.ui.expenses;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.Expense;
import com.moazaziz.raseed.data.model.ExpenseCategory;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;

public class ExpenseAdapter extends ListAdapter<Expense, ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
    }

    public interface OnExpenseLongClickListener {
        void onExpenseLongClick(Expense expense);
    }

    private final OnExpenseClickListener clickListener;
    private final OnExpenseLongClickListener longClickListener;

    public ExpenseAdapter(OnExpenseClickListener clickListener,
                          OnExpenseLongClickListener longClickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    private static final DiffUtil.ItemCallback<Expense> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Expense>() {
                @Override
                public boolean areItemsTheSame(@NonNull Expense o, @NonNull Expense n) {
                    return o.getId() == n.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Expense o, @NonNull Expense n) {
                    return o.getTitle().equals(n.getTitle())
                            && o.getAmount() == n.getAmount()
                            && o.getCategory().equals(n.getCategory());
                }
            };

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        holder.bind(getItem(position), clickListener, longClickListener);
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {

        private final TextView textIcon;
        private final TextView textTitle;
        private final TextView textMeta;
        private final TextView textAmount;

        ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            textIcon = itemView.findViewById(R.id.text_expense_icon);
            textTitle = itemView.findViewById(R.id.text_expense_title);
            textMeta = itemView.findViewById(R.id.text_expense_meta);
            textAmount = itemView.findViewById(R.id.text_expense_amount);
        }

        void bind(Expense expense, OnExpenseClickListener clickListener,
                  OnExpenseLongClickListener longClickListener) {
            textIcon.setText(ExpenseCategory.getIconFor(expense.getCategory()));
            textTitle.setText(expense.getTitle());
            textMeta.setText(expense.getCategory() + " — "
                    + DateUtils.formatDateOnly(expense.getDate()));
            textAmount.setText(CurrencyFormatter.format(expense.getAmount()));

            itemView.setOnClickListener(v -> {
                if (clickListener != null) clickListener.onExpenseClick(expense);
            });

            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onExpenseLongClick(expense);
                    return true;
                }
                return false;
            });
        }
    }
}
