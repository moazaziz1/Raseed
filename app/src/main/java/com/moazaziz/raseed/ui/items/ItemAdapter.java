package com.moazaziz.raseed.ui.items;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.utils.CurrencyFormatter;

public class ItemAdapter extends ListAdapter<Item, ItemAdapter.ItemViewHolder> {

    public interface OnItemDeleteListener {
        void onDeleteClick(Item item);
    }

    public interface OnItemClickListener {
        void onItemClick(Item item);
    }

    private final OnItemDeleteListener deleteListener;
    private final OnItemClickListener clickListener;

    public ItemAdapter(OnItemDeleteListener deleteListener,
                       OnItemClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.deleteListener = deleteListener;
        this.clickListener = clickListener;
    }

    private static final DiffUtil.ItemCallback<Item> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Item>() {
                @Override
                public boolean areItemsTheSame(@NonNull Item o, @NonNull Item n) {
                    return o.getId() == n.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Item o, @NonNull Item n) {
                    return o.getName().equals(n.getName())
                            && o.getQuantity() == n.getQuantity()
                            && o.getSalePrice() == n.getSalePrice()
                            && o.isTrackStock() == n.isTrackStock();
                }
            };

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_item, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(getItem(position), deleteListener, clickListener);
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {

        private final View layoutRoot;
        private final TextView textIcon;
        private final TextView textName;
        private final TextView textStockInfo;
        private final TextView badgeLowStock;
        private final TextView btnDelete;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutRoot = itemView.findViewById(R.id.layout_item_root);
            textIcon = itemView.findViewById(R.id.text_item_icon);
            textName = itemView.findViewById(R.id.text_item_name);
            textStockInfo = itemView.findViewById(R.id.text_item_stock_info);
            badgeLowStock = itemView.findViewById(R.id.badge_low_stock);
            btnDelete = itemView.findViewById(R.id.btn_delete_item);
        }

        void bind(Item item, OnItemDeleteListener deleteListener,
                  OnItemClickListener clickListener) {
            textIcon.setText(item.getIcon() != null ? item.getIcon() : "🛒");
            textName.setText(item.getName());

            if (item.isTrackStock()) {
                textStockInfo.setVisibility(View.VISIBLE);
                textStockInfo.setText("الكمية: "
                        + formatQuantity(item.getQuantity())
                        + " — بيع: "
                        + CurrencyFormatter.format(item.getSalePrice()));

                badgeLowStock.setVisibility(
                        item.isLowStock() ? View.VISIBLE : View.GONE);
            } else {
                textStockInfo.setVisibility(View.GONE);
                badgeLowStock.setVisibility(View.GONE);
            }

            btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDeleteClick(item);
            });

            layoutRoot.setOnClickListener(v -> {
                if (clickListener != null) clickListener.onItemClick(item);
            });
        }

        private String formatQuantity(double quantity) {
            if (quantity == Math.floor(quantity)) {
                return String.valueOf((long) quantity);
            }
            return String.valueOf(quantity);
        }
    }
}
