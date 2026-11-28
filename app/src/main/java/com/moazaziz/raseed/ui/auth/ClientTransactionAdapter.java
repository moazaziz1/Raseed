package com.moazaziz.raseed.ui.auth;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ClientTransactionAdapter
        extends RecyclerView.Adapter<ClientTransactionAdapter.ViewHolder> {

    private List<Map<String, Object>> transactions = new ArrayList<>();

    public void setTransactions(List<Map<String, Object>> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                         int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> t = transactions.get(position);

        String type = (String) t.get("type");
        boolean isDebt = "DEBT".equals(type);

        holder.customerName.setText(
                isDebt ? "دين" : "دفعة");

        Object amountObj = t.get("amount");
        double amount = amountObj instanceof Number
                ? ((Number) amountObj).doubleValue() : 0;

        holder.amount.setText(
                (isDebt ? "+" : "-") + CurrencyFormatter.format(amount));
        holder.amount.setTextColor(holder.itemView.getContext().getColor(
                isDebt ? R.color.color_debt : R.color.color_payment));

        Object dateObj = t.get("date");
        long date = dateObj instanceof Number
                ? ((Number) dateObj).longValue() : 0;
        holder.meta.setText(DateUtils.formatTimeOnly(date));

        holder.typeIndicator.setBackgroundColor(
                holder.itemView.getContext().getColor(
                        isDebt ? R.color.color_debt : R.color.color_payment));
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView customerName, meta, amount;
        View typeIndicator;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            customerName = itemView.findViewById(R.id.text_customer_name);
            meta = itemView.findViewById(R.id.text_transaction_meta);
            amount = itemView.findViewById(R.id.text_amount);
            typeIndicator = itemView.findViewById(R.id.view_type_indicator);
        }
    }
}
