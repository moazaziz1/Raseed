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
import com.moazaziz.raseed.data.model.CustomerWithBalance;

import java.util.Locale;

/**
 * قائمة اختيار عميل موجود بشاشة "إضافة معاملة" العامة.
 * مختلف عن CustomerAdapter لأنه لا يعرض الرصيد، بل يُستخدم فقط للاختيار.
 */
public class SelectableCustomerAdapter
        extends ListAdapter<CustomerWithBalance, SelectableCustomerAdapter.ViewHolder> {

    public interface OnCustomerSelectedListener {
        void onCustomerSelected(CustomerWithBalance item);
    }

    private final OnCustomerSelectedListener listener;

    public SelectableCustomerAdapter(OnCustomerSelectedListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<CustomerWithBalance> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CustomerWithBalance>() {
                @Override
                public boolean areItemsTheSame(@NonNull CustomerWithBalance oldItem,
                                               @NonNull CustomerWithBalance newItem) {
                    return oldItem.getCustomer().getId() == newItem.getCustomer().getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull CustomerWithBalance oldItem,
                                                  @NonNull CustomerWithBalance newItem) {
                    return oldItem.getCustomer().getName().equals(newItem.getCustomer().getName());
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer_selectable, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView avatar;
        private final TextView name;
        private final TextView phone;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            avatar = itemView.findViewById(R.id.text_avatar);
            name = itemView.findViewById(R.id.text_customer_name);
            phone = itemView.findViewById(R.id.text_customer_phone);
        }

        void bind(CustomerWithBalance item, OnCustomerSelectedListener listener) {
            String customerName = item.getCustomer().getName();
            name.setText(customerName);
            avatar.setText(customerName.isEmpty()
                    ? "?"
                    : customerName.substring(0, 1).toUpperCase(Locale.getDefault()));

            if (item.getCustomer().hasPhoneNumber()) {
                phone.setVisibility(View.VISIBLE);
                phone.setText(item.getCustomer().getPhone());
            } else {
                phone.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCustomerSelected(item);
                }
            });
        }
    }
}
