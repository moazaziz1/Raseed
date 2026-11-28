package com.moazaziz.raseed.ui.reports;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.ItemTotal;
import com.moazaziz.raseed.utils.CurrencyFormatter;

import java.util.ArrayList;
import java.util.List;

public class ItemsReportAdapter extends
        RecyclerView.Adapter<ItemsReportAdapter.RowHolder> {

    private List<ItemTotal> items = new ArrayList<>();

    public void submitList(List<ItemTotal> newItems) {
        items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                        int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report_row, parent, false);
        return new RowHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder,
                                 int position) {
        ItemTotal item = items.get(position);
        holder.name.setText(item.itemName);
        holder.count.setText(item.count + " عملية");
        holder.total.setText(CurrencyFormatter.format(item.total));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RowHolder extends RecyclerView.ViewHolder {
        TextView name, count, total;

        RowHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.text_item_name);
            count = itemView.findViewById(R.id.text_item_count);
            total = itemView.findViewById(R.id.text_item_total);
        }
    }
}
