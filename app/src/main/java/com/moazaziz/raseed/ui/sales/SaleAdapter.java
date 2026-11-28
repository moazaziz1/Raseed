package com.moazaziz.raseed.ui.sales;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.Sale;
import com.moazaziz.raseed.data.model.SalePaymentType;
import com.moazaziz.raseed.data.model.SaleType;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;

public class SaleAdapter extends ListAdapter<Sale, SaleAdapter.SaleViewHolder> {

    public interface OnSaleLongClickListener {
        void onSaleLongClick(Sale sale);
    }

    private final OnSaleLongClickListener listener;

    public SaleAdapter(OnSaleLongClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Sale> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Sale>() {
                @Override
                public boolean areItemsTheSame(@NonNull Sale o, @NonNull Sale n) {
                    return o.getId() == n.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Sale o, @NonNull Sale n) {
                    return o.getTotalPrice() == n.getTotalPrice()
                            && o.getProductName().equals(n.getProductName());
                }
            };

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sale, parent, false);
        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class SaleViewHolder extends RecyclerView.ViewHolder {

        private final TextView textIcon;
        private final TextView textProductName;
        private final TextView textSaleTypeBadge;
        private final TextView textQuantity;
        private final TextView textDate;
        private final TextView textPaymentBadge;
        private final TextView textTotal;

        SaleViewHolder(@NonNull View itemView) {
            super(itemView);
            textIcon = itemView.findViewById(R.id.text_sale_icon);
            textProductName = itemView.findViewById(R.id.text_product_name);
            textSaleTypeBadge = itemView.findViewById(R.id.text_sale_type_badge);
            textQuantity = itemView.findViewById(R.id.text_quantity);
            textDate = itemView.findViewById(R.id.text_date);
            textPaymentBadge = itemView.findViewById(R.id.text_payment_badge);
            textTotal = itemView.findViewById(R.id.text_total);
        }

        void bind(Sale sale, OnSaleLongClickListener listener) {
            boolean isWholesale = sale.getSaleType() == SaleType.WHOLESALE;
            boolean isCash = sale.getPaymentType() == SalePaymentType.CASH;

            textIcon.setText(isWholesale ? "📦" : "🛒");
            textProductName.setText(sale.getProductName());

            textSaleTypeBadge.setText(isWholesale ? "جملة" : "مفرق");
            textSaleTypeBadge.setTextColor(itemView.getContext().getColor(
                    isWholesale ? R.color.color_payment : R.color.color_debt));

            textQuantity.setText(
                    formatNumber(sale.getQuantity()) + " × "
                            + CurrencyFormatter.format(sale.getUnitPrice()));

            textDate.setText(DateUtils.formatTimeOnly(sale.getDate()));

            textPaymentBadge.setText(isCash ? "💵 نقدي" : "📋 دين");
            textPaymentBadge.setTextColor(itemView.getContext().getColor(
                    isCash ? R.color.color_payment : R.color.color_debt));

            textTotal.setText(CurrencyFormatter.format(sale.getTotalPrice()));

            itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onSaleLongClick(sale);
                return true;
            });
        }

        private String formatNumber(double number) {
            if (number == Math.floor(number)) {
                return String.valueOf((int) number);
            }
            return String.valueOf(number);
        }
    }
}
