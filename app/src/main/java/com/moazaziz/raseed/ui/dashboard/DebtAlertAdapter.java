package com.moazaziz.raseed.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.utils.CurrencyFormatter;

import java.util.List;

public class DebtAlertAdapter extends RecyclerView.Adapter<DebtAlertAdapter.ViewHolder> {

    public interface OnCustomerClickListener {
        void onClick(CustomerWithBalance customer);
    }

    private final List<CustomerWithBalance> customers;
    private final OnCustomerClickListener onProfileClick;
    private final OnCustomerClickListener onCallClick;

    public DebtAlertAdapter(List<CustomerWithBalance> customers,
                            OnCustomerClickListener onProfileClick,
                            OnCustomerClickListener onCallClick) {
        this.customers = customers;
        this.onProfileClick = onProfileClick;
        this.onCallClick = onCallClick;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_debt_alert, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(customers.get(position), onProfileClick, onCallClick);
    }

    @Override
    public int getItemCount() { return customers.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView textAvatar;
        private final TextView textName;
        private final TextView textBalance;
        private final TextView textPhone;
        private final TextView btnCall;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textAvatar = itemView.findViewById(R.id.text_avatar);
            textName = itemView.findViewById(R.id.text_customer_name);
            textBalance = itemView.findViewById(R.id.text_balance);
            textPhone = itemView.findViewById(R.id.text_phone);
            btnCall = itemView.findViewById(R.id.btn_call);
        }

        void bind(CustomerWithBalance item,
                  OnCustomerClickListener onProfileClick,
                  OnCustomerClickListener onCallClick) {
            String name = item.getCustomer().getName();
            textAvatar.setText(name.isEmpty() ? "?" :
                    String.valueOf(name.charAt(0)));
            textName.setText(name);
            textBalance.setText(CurrencyFormatter.format(item.getBalance()));

            if (item.getCustomer().hasPhoneNumber()) {
                textPhone.setText(item.getCustomer().getPhone());
                textPhone.setVisibility(View.VISIBLE);
                btnCall.setVisibility(View.VISIBLE);
                btnCall.setOnClickListener(v -> onCallClick.onClick(item));
            } else {
                textPhone.setVisibility(View.GONE);
                btnCall.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> onProfileClick.onClick(item));
        }
    }
}
