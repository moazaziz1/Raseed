package com.moazaziz.raseed.ui.dashboard;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.ui.customers.CustomerProfileActivity;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;

public class DebtAlertBottomSheet extends BottomSheetDialogFragment {

    private List<CustomerWithBalance> overdueCustomers;

    public static DebtAlertBottomSheet newInstance(
            List<CustomerWithBalance> customers) {
        DebtAlertBottomSheet sheet = new DebtAlertBottomSheet();
        sheet.overdueCustomers = customers;
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_debt_alert,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView textTitle = view.findViewById(R.id.text_alert_title);
        TextView textSubtitle = view.findViewById(R.id.text_alert_subtitle);
        RecyclerView recycler = view.findViewById(R.id.recycler_overdue);
        Button btnDismiss = view.findViewById(R.id.btn_dismiss);
        Button btnViewAll = view.findViewById(R.id.btn_view_all);

        if (overdueCustomers == null || overdueCustomers.isEmpty()) {
            dismiss();
            return;
        }

        textTitle.setText("⚠️ تنبيه ديون متأخرة");
        textSubtitle.setText(overdueCustomers.size()
                + " عميل ما دفعوا من أكثر من 7 أيام");

        DebtAlertAdapter adapter = new DebtAlertAdapter(
                overdueCustomers,
                customer -> {
                    // فتح ملف العميل
                    Intent intent = new Intent(getActivity(),
                            CustomerProfileActivity.class);
                    intent.putExtra(
                            CustomerProfileActivity.EXTRA_CUSTOMER_ID,
                            customer.getCustomer().getId());
                    startActivity(intent);
                    dismiss();
                },
                customer -> {
                    // اتصال مباشر
                    if (customer.getCustomer().hasPhoneNumber()) {
                        Intent callIntent = new Intent(Intent.ACTION_DIAL,
                                Uri.parse("tel:"
                                        + customer.getCustomer().getPhone()));
                        startActivity(callIntent);
                    }
                }
        );

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        recycler.setAdapter(adapter);

        btnDismiss.setOnClickListener(v -> dismiss());

        btnViewAll.setOnClickListener(v -> {
            // نروح لتاب العملاء
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
            dismiss();
        });
    }
}
