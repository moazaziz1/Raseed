package com.moazaziz.raseed.ui.transaction;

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
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;
import java.util.Objects;

public class TransactionAdapter
        extends ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder> {

    public interface OnTransactionClickListener {
        void onTransactionClick(Transaction transaction);
    }

    private final OnTransactionClickListener listener;

    public TransactionAdapter(OnTransactionClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Transaction>() {
                @Override
                public boolean areItemsTheSame(@NonNull Transaction oldItem,
                                               @NonNull Transaction newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Transaction oldItem,
                                                  @NonNull Transaction newItem) {
                    return oldItem.getAmount() == newItem.getAmount()
                            && Objects.equals(oldItem.getType(), newItem.getType())
                            && oldItem.getDate() == newItem.getDate()
                            && oldItem.isPaid() == newItem.isPaid();
                }
            };

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {

        private final View typeIndicator;
        private final TextView textType;
        private final TextView textMeta;
        private final TextView textAmount;
        private final TextView textPaidBadge;
        private Transaction currentTransaction;

        TransactionViewHolder(@NonNull View itemView,
                              OnTransactionClickListener listener) {
            super(itemView);
            typeIndicator = itemView.findViewById(R.id.view_type_indicator);
            textType = itemView.findViewById(R.id.text_customer_name);
            textMeta = itemView.findViewById(R.id.text_transaction_meta);
            textAmount = itemView.findViewById(R.id.text_amount);
            textPaidBadge = itemView.findViewById(R.id.text_paid_badge);

            // مسجّل مرة وحدة فقط طوال عمر الـ ViewHolder
            itemView.setOnClickListener(v -> {
                if (listener != null && currentTransaction != null) {
                    listener.onTransactionClick(currentTransaction);
                }
            });
        }

        void bind(Transaction transaction) {
            this.currentTransaction = transaction;
            boolean isDebt = transaction.getType() == TransactionType.DEBT;

            // نوع المعاملة
            textType.setText(isDebt
                    ? itemView.getContext().getString(R.string.transaction_type_debt)
                    : itemView.getContext().getString(R.string.transaction_type_payment));

            // الصنف + التاريخ
            String itemName = (transaction.getItemNameSnapshot() != null
                    && !transaction.getItemNameSnapshot().isEmpty())
                    ? transaction.getItemNameSnapshot()
                    : itemView.getContext().getString(R.string.item_none);

            textMeta.setText(itemName + " · "
                    + DateUtils.formatDateOnly(transaction.getDate()));

            // اللون حسب النوع
            int color = itemView.getContext().getColor(
                    isDebt ? R.color.color_debt : R.color.color_payment
            );
            typeIndicator.setBackgroundColor(color);
            textAmount.setTextColor(color);
            textAmount.setText(
                    (isDebt ? "+" : "-") + CurrencyFormatter.format(transaction.getAmount())
            );

            // badge حالة الدفع — يظهر بس للديون
            if (isDebt) {
                textPaidBadge.setVisibility(View.VISIBLE);
                if (transaction.isPaid()) {
                    textPaidBadge.setText("✓ مدفوع");
                    textPaidBadge.setTextColor(
                            itemView.getContext().getColor(R.color.color_payment));
                    textPaidBadge.setBackgroundResource(R.drawable.bg_badge_paid);
                } else {
                    textPaidBadge.setText("⏳ غير مدفوع");
                    textPaidBadge.setTextColor(
                            itemView.getContext().getColor(R.color.color_debt));
                    textPaidBadge.setBackgroundTintList(
                            itemView.getContext().getColorStateList(R.color.color_debt_light));
                    textPaidBadge.setBackgroundResource(R.drawable.bg_badge_paid);
                }
            } else {
                textPaidBadge.setVisibility(View.GONE);
            }
        }
    }
}
