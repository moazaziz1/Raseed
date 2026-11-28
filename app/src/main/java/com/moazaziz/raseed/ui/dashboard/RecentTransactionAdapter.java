package com.moazaziz.raseed.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.data.model.TransactionWithCustomerName;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;
import java.util.Objects;

public class RecentTransactionAdapter
        extends ListAdapter<TransactionWithCustomerName, RecentTransactionAdapter.TransactionViewHolder> {

    public interface OnTransactionClickListener {
        void onTransactionClick(TransactionWithCustomerName item);
    }

    private final OnTransactionClickListener listener;

    public RecentTransactionAdapter(OnTransactionClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<TransactionWithCustomerName> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TransactionWithCustomerName>() {
                @Override
                public boolean areItemsTheSame(@NonNull TransactionWithCustomerName oldItem,
                                               @NonNull TransactionWithCustomerName newItem) {
                    return oldItem.getTransaction().getId() == newItem.getTransaction().getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull TransactionWithCustomerName oldItem,
                                                  @NonNull TransactionWithCustomerName newItem) {
                    return oldItem.getTransaction().getAmount() == newItem.getTransaction().getAmount()
                            && Objects.equals(oldItem.getTransaction().getType(),
                            newItem.getTransaction().getType())
                            && oldItem.getCustomerName().equals(newItem.getCustomerName());
                }
            };

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {

        private final View typeIndicator;
        private final TextView customerName;
        private final TextView meta;
        private final TextView amount;

        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            typeIndicator = itemView.findViewById(R.id.view_type_indicator);
            customerName = itemView.findViewById(R.id.text_customer_name);
            meta = itemView.findViewById(R.id.text_transaction_meta);
            amount = itemView.findViewById(R.id.text_amount);
        }

        void bind(TransactionWithCustomerName item, OnTransactionClickListener listener) {
            Transaction transaction = item.getTransaction();
            boolean isDebt = transaction.getType() == TransactionType.DEBT;

            customerName.setText(item.getCustomerName());

            String typeLabel = itemView.getContext().getString(
                    isDebt ? R.string.transaction_type_debt : R.string.transaction_type_payment
            );
            meta.setText(typeLabel + " · " + DateUtils.formatTimeOnly(transaction.getDate()));

            int color = itemView.getContext().getColor(
                    isDebt ? R.color.color_debt : R.color.color_payment
            );
            typeIndicator.setBackgroundColor(color);
            amount.setTextColor(color);
            amount.setText(
                    (isDebt ? "+" : "-") + CurrencyFormatter.format(transaction.getAmount())
            );

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTransactionClick(item);
                }
            });
        }
    }
}
