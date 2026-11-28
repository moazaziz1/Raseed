package com.moazaziz.raseed.ui.reports;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.utils.CurrencyFormatter;

import java.util.ArrayList;
import java.util.List;

public class TopDebtorsAdapter
        extends RecyclerView.Adapter<TopDebtorsAdapter.ViewHolder> {

    private List<CustomerWithBalance> items = new ArrayList<>();

    public void submitList(List<CustomerWithBalance> newItems) {
        items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                         int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_top_debtor, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomerWithBalance item = items.get(position);
        holder.textRank.setText(String.valueOf(position + 1));
        holder.textName.setText(item.getCustomer().getName());
        holder.textAmount.setText(
                CurrencyFormatter.format(item.getBalance()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textRank;
        TextView textName;
        TextView textAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textRank = itemView.findViewById(R.id.text_rank);
            textName = itemView.findViewById(R.id.text_debtor_name);
            textAmount = itemView.findViewById(R.id.text_debtor_amount);
        }
    }
}
