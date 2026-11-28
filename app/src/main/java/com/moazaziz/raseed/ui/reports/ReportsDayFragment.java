package com.moazaziz.raseed.ui.reports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.viewmodel.ReportsViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReportsDayFragment extends Fragment {

    private ReportsViewModel viewModel;
    private TransactionWithNameAdapter adapter;
    private TopDebtorsAdapter topDebtorsAdapter;

    private TextView textDayDebt;
    private TextView textDayPayments;
    private TextView textDayNet;
    private TextView textEmptyState;
    private RecyclerView recycler;

    private RecyclerView recyclerTopDebtors;
    private TextView textNoDebtors;

    private double debt = 0;
    private double payments = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reports_day, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity())
                .get(ReportsViewModel.class);

        textDayDebt = view.findViewById(R.id.text_day_debt);
        textDayPayments = view.findViewById(R.id.text_day_payments);
        textDayNet = view.findViewById(R.id.text_day_net);
        textEmptyState = view.findViewById(R.id.text_empty_state);
        recycler = view.findViewById(R.id.recycler_day_transactions);

        recyclerTopDebtors = view.findViewById(R.id.recycler_top_debtors);
        textNoDebtors = view.findViewById(R.id.text_no_debtors);

        adapter = new TransactionWithNameAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        recycler.setAdapter(adapter);

        topDebtorsAdapter = new TopDebtorsAdapter();
        recyclerTopDebtors.setLayoutManager(
                new LinearLayoutManager(getContext()));
        recyclerTopDebtors.setAdapter(topDebtorsAdapter);

        observeViewModel();
        loadTopDebtors();
    }

    private void loadTopDebtors() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CustomerWithBalance> all = AppDatabase
                    .getInstance(requireContext())
                    .customerDao().getAllCustomersWithBalanceSync();

            List<CustomerWithBalance> withDebt = new ArrayList<>();
            if (all != null) {
                for (CustomerWithBalance c : all) {
                    if (c.getBalance() > 0) withDebt.add(c);
                }
            }

            Collections.sort(withDebt, (a, b) ->
                    Double.compare(b.getBalance(), a.getBalance()));

            List<CustomerWithBalance> top = withDebt.size() > 5
                    ? withDebt.subList(0, 5) : withDebt;

            if (getActivity() == null) return;

            requireActivity().runOnUiThread(() -> {
                topDebtorsAdapter.submitList(top);
                boolean isEmpty = top.isEmpty();
                recyclerTopDebtors.setVisibility(
                        isEmpty ? View.GONE : View.VISIBLE);
                textNoDebtors.setVisibility(
                        isEmpty ? View.VISIBLE : View.GONE);
            });
        });
    }

    private void observeViewModel() {
        viewModel.selectedDayTransactions.observe(getViewLifecycleOwner(), transactions -> {
            adapter.submitList(transactions != null ? transactions : new ArrayList<>());
            boolean isEmpty = transactions == null || transactions.isEmpty();
            textEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            recycler.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        viewModel.selectedDayDebt.observe(getViewLifecycleOwner(), value -> {
            debt = value != null ? value : 0;
            textDayDebt.setText(CurrencyFormatter.format(debt));
            updateNet();
        });

        viewModel.selectedDayPayments.observe(getViewLifecycleOwner(), value -> {
            payments = value != null ? value : 0;
            textDayPayments.setText(CurrencyFormatter.format(payments));
            updateNet();
        });
    }

    private void updateNet() {
        double net = payments - debt;
        textDayNet.setText(CurrencyFormatter.format(Math.abs(net)));
        textDayNet.setTextColor(getResources().getColor(
                net >= 0 ? R.color.color_payment : R.color.color_debt, null));
    }
}
