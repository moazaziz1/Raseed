package com.moazaziz.raseed.ui.customers;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.OverdueSettings;

public class CustomerAdapter
        extends ListAdapter<CustomerWithBalance, CustomerAdapter.CustomerViewHolder> {

    public interface OnCustomerClickListener {
        void onCustomerClick(CustomerWithBalance customer);
    }

    private final OnCustomerClickListener listener;

    public CustomerAdapter(OnCustomerClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<CustomerWithBalance> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CustomerWithBalance>() {
                @Override
                public boolean areItemsTheSame(@NonNull CustomerWithBalance o,
                                               @NonNull CustomerWithBalance n) {
                    return o.getCustomer().getId() == n.getCustomer().getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull CustomerWithBalance o,
                                                  @NonNull CustomerWithBalance n) {
                    return o.getBalance() == n.getBalance()
                            && o.getCustomer().getName().equals(n.getCustomer().getName());
                }
            };

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer, parent, false);
        return new CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class CustomerViewHolder extends RecyclerView.ViewHolder {

        private final TextView textAvatar;
        private final TextView textName;
        private final TextView textPhone;
        private final TextView textLastItem;
        private final TextView textBalance;
        private final TextView textBalanceLabel;
        private final TextView textTypeBadge;
        private final TextView textOverdueBadge;

        CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            textAvatar = itemView.findViewById(R.id.text_avatar);
            textName = itemView.findViewById(R.id.text_customer_name);
            textPhone = itemView.findViewById(R.id.text_customer_phone);
            textLastItem = itemView.findViewById(R.id.text_last_item);
            textBalance = itemView.findViewById(R.id.text_balance);
            textBalanceLabel = itemView.findViewById(R.id.text_balance_label);
            textTypeBadge = itemView.findViewById(R.id.text_customer_type_badge);
            textOverdueBadge = itemView.findViewById(R.id.text_overdue_badge);
        }

        void bind(CustomerWithBalance item, OnCustomerClickListener listener) {
            String name = item.getCustomer().getName();

            textAvatar.setText(name.isEmpty() ? "?" :
                    String.valueOf(name.charAt(0)));
            textName.setText(name);

            if (textTypeBadge != null) {
                textTypeBadge.setVisibility(View.GONE);
            }

            // رقم الهاتف
            if (item.getCustomer().hasPhoneNumber()) {
                textPhone.setText(item.getCustomer().getPhone());
                textPhone.setVisibility(View.VISIBLE);
            } else {
                textPhone.setVisibility(View.GONE);
            }

            // آخر صنف
            if (item.getLastItemName() != null
                    && !item.getLastItemName().isEmpty()) {
                textLastItem.setText(item.getLastItemName());
                textLastItem.setVisibility(View.VISIBLE);
            } else {
                textLastItem.setVisibility(View.GONE);
            }

            // الرصيد
            double balance = item.getBalance();
            textBalance.setText(CurrencyFormatter.format(Math.abs(balance)));

            boolean isOverdue = OverdueSettings.isOverdue(
                    itemView.getContext(), balance,
                    item.getLastTransactionDate());

            if (isOverdue) {
                textBalance.setTextColor(Color.parseColor("#FF9F43"));
                textBalanceLabel.setText(R.string.balance_status_owes);

                long daysSince = OverdueSettings.getDaysSince(
                        item.getLastTransactionDate());
                if (textOverdueBadge != null) {
                    textOverdueBadge.setVisibility(View.VISIBLE);
                    textOverdueBadge.setText("⚠️ متأخر منذ " + daysSince + " يوم");
                }
            } else {
                if (textOverdueBadge != null) {
                    textOverdueBadge.setVisibility(View.GONE);
                }

                if (balance > 0) {
                    textBalance.setTextColor(
                            itemView.getContext().getColor(R.color.color_debt));
                    textBalanceLabel.setText(R.string.balance_status_owes);
                } else if (balance < 0) {
                    textBalance.setTextColor(
                            itemView.getContext().getColor(R.color.color_payment));
                    textBalanceLabel.setText(R.string.balance_status_credit);
                } else {
                    textBalance.setTextColor(
                            itemView.getContext().getColor(R.color.text_hint));
                    textBalanceLabel.setText(R.string.balance_status_settled);
                }
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onCustomerClick(item);
            });
        }
    }
}
