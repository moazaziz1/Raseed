package com.moazaziz.raseed.ui.reports;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.data.model.TransactionWithCustomerName;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;
import java.util.Objects;

public class TransactionWithNameAdapter
        extends ListAdapter<TransactionWithCustomerName,
        TransactionWithNameAdapter.ViewHolder> {

    public TransactionWithNameAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<TransactionWithCustomerName> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TransactionWithCustomerName>() {
                @Override
                public boolean areItemsTheSame(@NonNull TransactionWithCustomerName o,
                                               @NonNull TransactionWithCustomerName n) {
                    return o.getId() == n.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull TransactionWithCustomerName o,
                                                  @NonNull TransactionWithCustomerName n) {
                    return o.getAmount() == n.getAmount()
                            && Objects.equals(o.getType(), n.getType());
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction_with_name, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final View typeIndicator;
        private final TextView textCustomerName;
        private final TextView textMeta;
        private final TextView textAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            typeIndicator = itemView.findViewById(R.id.view_type_indicator);
            textCustomerName = itemView.findViewById(R.id.text_customer_name);
            textMeta = itemView.findViewById(R.id.text_meta);
            textAmount = itemView.findViewById(R.id.text_amount);
        }

        void bind(TransactionWithCustomerName t) {
            boolean isDebt = t.getType() == TransactionType.DEBT;
            int color = itemView.getContext().getColor(
                    isDebt ? R.color.color_debt : R.color.color_payment);

            typeIndicator.setBackgroundColor(color);
            textCustomerName.setText(t.getCustomerName());

            String itemName = (t.getItemNameSnapshot() != null
                    && !t.getItemNameSnapshot().isEmpty())
                    ? t.getItemNameSnapshot() : "";
            String time = DateUtils.formatTimeOnly(t.getDate());
            textMeta.setText(itemName.isEmpty() ? time : itemName + " · " + time);

            textAmount.setTextColor(color);
            textAmount.setText(
                    (isDebt ? "+" : "-") + CurrencyFormatter.format(t.getAmount()));
        }
    }
}
