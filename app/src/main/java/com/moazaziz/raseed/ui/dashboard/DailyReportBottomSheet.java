package com.moazaziz.raseed.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class DailyReportBottomSheet extends BottomSheetDialogFragment {

    private double totalDebtToday;
    private double totalPaymentToday;
    private int transactionCount;

    public static DailyReportBottomSheet newInstance(
            double totalDebtToday,
            double totalPaymentToday,
            int transactionCount) {
        DailyReportBottomSheet sheet = new DailyReportBottomSheet();
        sheet.totalDebtToday = totalDebtToday;
        sheet.totalPaymentToday = totalPaymentToday;
        sheet.transactionCount = transactionCount;
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_daily_report,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView textDate = view.findViewById(R.id.text_date);
        TextView textDebt = view.findViewById(R.id.text_debt_today);
        TextView textPayment = view.findViewById(R.id.text_payment_today);
        TextView textNet = view.findViewById(R.id.text_net_today);
        TextView textCount = view.findViewById(R.id.text_transaction_count);
        TextView textStatus = view.findViewById(R.id.text_day_status);
        Button btnClose = view.findViewById(R.id.btn_close);

        // التاريخ
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                "EEEE، dd MMMM yyyy", java.util.Locale.getDefault());
        textDate.setText(sdf.format(new java.util.Date()));

        // الأرقام
        textDebt.setText(CurrencyFormatter.format(totalDebtToday));
        textPayment.setText(CurrencyFormatter.format(totalPaymentToday));

        double net = totalPaymentToday - totalDebtToday;
        textNet.setText(CurrencyFormatter.format(Math.abs(net)));
        textNet.setTextColor(requireContext().getColor(
                net >= 0 ? R.color.color_payment : R.color.color_debt));

        textCount.setText(transactionCount + " معاملة اليوم");

        // حالة اليوم
        if (transactionCount == 0) {
            textStatus.setText("😴 ما في معاملات اليوم بعد");
            textStatus.setTextColor(requireContext().getColor(R.color.text_hint));
        } else if (net > 0) {
            textStatus.setText("✅ يوم ممتاز — استلمت أكثر مما أعطيت");
            textStatus.setTextColor(requireContext().getColor(R.color.color_payment));
        } else if (net < 0) {
            textStatus.setText("📋 يوم ديون — أعطيت أكثر مما استلمت");
            textStatus.setTextColor(requireContext().getColor(R.color.color_debt));
        } else {
            textStatus.setText("⚖️ يوم متوازن");
            textStatus.setTextColor(requireContext().getColor(R.color.text_secondary));
        }

        btnClose.setOnClickListener(v -> dismiss());
    }
}
