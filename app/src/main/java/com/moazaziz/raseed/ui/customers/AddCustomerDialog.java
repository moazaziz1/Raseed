package com.moazaziz.raseed.ui.customers;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddCustomerDialog extends DialogFragment {

    public interface OnCustomerAddedListener {
        void onCustomerAdded(long newCustomerId);
    }

    private OnCustomerAddedListener listener;

    public void setOnCustomerAddedListener(OnCustomerAddedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_customer, null);

        return new MaterialAlertDialogBuilder(requireContext())
                .setView(view)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();
        androidx.appcompat.app.AlertDialog dialog =
                (androidx.appcompat.app.AlertDialog) getDialog();
        if (dialog == null) return;

        Button positiveButton = dialog.getButton(Dialog.BUTTON_POSITIVE);

        TextInputLayout layoutName =
                dialog.findViewById(R.id.layout_customer_name);
        TextInputEditText editName =
                dialog.findViewById(R.id.edit_customer_name);
        TextInputEditText editPhone =
                dialog.findViewById(R.id.edit_customer_phone);

        if (positiveButton == null || layoutName == null
                || editName == null || editPhone == null) return;

        positiveButton.setOnClickListener(v -> {
            String name = editName.getText() != null
                    ? editName.getText().toString().trim() : "";
            String phone = editPhone.getText() != null
                    ? editPhone.getText().toString().trim() : "";

            if (name.isEmpty()) {
                layoutName.setError(getString(
                        R.string.customers_name_required_error));
                return;
            }

            Customer customer = new Customer(
                    name,
                    phone.isEmpty() ? null : phone,
                    System.currentTimeMillis());

            AppDatabase.databaseWriteExecutor.execute(() -> {
                long newId = AppDatabase.getInstance(requireContext())
                        .customerDao().insert(customer);
                if (listener != null) {
                    requireActivity().runOnUiThread(() ->
                            listener.onCustomerAdded(newId));
                }
            });
            dismiss();
        });
    }
}
