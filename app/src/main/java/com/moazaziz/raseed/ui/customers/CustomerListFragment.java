package com.moazaziz.raseed.ui.customers;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.BalanceXApp;
import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.viewmodel.CustomerListViewModel;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class CustomerListFragment extends Fragment {

    private CustomerListViewModel viewModel;
    private CustomerAdapter adapter;

    private RecyclerView recyclerCustomers;
    private View layoutEmptyState;
    private TextView textShopName;
    private EditText editSearch;
    private TextView textTotalCustomers;
    private TextView textCustomersWithDebt;
    private TextView textTotalDebt;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_customer_list,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this)
                .get(CustomerListViewModel.class);

        bindViews(view);
        setupRecyclerView();
        setupSearch();
        setupSort();
        setupFab(view);
        observeViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (textShopName != null) {
            textShopName.setText(
                    BalanceXApp.getShopName(requireContext()));
        }
    }

    private void bindViews(View view) {
        recyclerCustomers =
                view.findViewById(R.id.recycler_customers);
        layoutEmptyState =
                view.findViewById(R.id.text_empty_state);
        textShopName =
                view.findViewById(R.id.text_shop_name);
        editSearch =
                view.findViewById(R.id.edit_search);
        textTotalCustomers =
                view.findViewById(R.id.text_total_customers);
        textCustomersWithDebt =
                view.findViewById(R.id.text_customers_with_debt);
        textTotalDebt =
                view.findViewById(R.id.text_total_debt);
    }

    private void setupRecyclerView() {
        adapter = new CustomerAdapter(item -> {
            Intent intent = new Intent(getActivity(),
                    CustomerProfileActivity.class);
            intent.putExtra(
                    CustomerProfileActivity.EXTRA_CUSTOMER_ID,
                    item.getCustomer().getId());
            startActivity(intent);
        });
        recyclerCustomers.setLayoutManager(
                new LinearLayoutManager(getContext()));
        recyclerCustomers.setAdapter(adapter);
        recyclerCustomers.setHasFixedSize(false);

        // Animation
        LayoutAnimationController animation =
                AnimationUtils.loadLayoutAnimation(
                        requireContext(),
                        R.anim.layout_animation_fall_down);
        recyclerCustomers.setLayoutAnimation(animation);
    }

    private void setupSearch() {
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupSort() {
        ChipGroup chipSort =
                requireView().findViewById(R.id.chip_group_sort);
        chipSort.setOnCheckedStateChangeListener(
                (group, checkedIds) -> {
                    if (checkedIds.isEmpty()) return;
                    int id = checkedIds.get(0);
                    if (id == R.id.chip_sort_name) {
                        viewModel.setSort(
                                CustomerListViewModel.SortType.NAME);
                    } else if (id == R.id.chip_sort_debt) {
                        viewModel.setSort(
                                CustomerListViewModel.SortType.MOST_DEBT);
                    } else if (id == R.id.chip_sort_recent) {
                        viewModel.setSort(
                                CustomerListViewModel.SortType.RECENT);
                    }
                });

        ChipGroup chipFilter =
                requireView().findViewById(R.id.chip_group_filter);
        if (chipFilter == null) return;

        chipFilter.setOnCheckedStateChangeListener(
                (group, checkedIds) -> {
                    if (checkedIds.isEmpty()) return;
                    int id = checkedIds.get(0);
                    if (id == R.id.chip_filter_all) {
                        viewModel.setFilter(
                                CustomerListViewModel.FilterType.ALL);
                    } else if (id == R.id.chip_filter_debt) {
                        viewModel.setFilter(
                                CustomerListViewModel.FilterType.WITH_DEBT);
                    } else if (id == R.id.chip_filter_overdue) {
                        viewModel.setFilter(
                                CustomerListViewModel.FilterType.OVERDUE);
                    } else if (id == R.id.chip_filter_paid) {
                        viewModel.setFilter(
                                CustomerListViewModel.FilterType.PAID);
                    }
                });
    }

    private void setupFab(View root) {
        FloatingActionButton fab =
                root.findViewById(R.id.fab_add_customer);

        // FAB pulse animation
        fab.startAnimation(AnimationUtils.loadAnimation(
                requireContext(), R.anim.fab_pulse));

        fab.setOnClickListener(v -> {
            fab.clearAnimation();
            startActivity(new Intent(getActivity(),
                    AddCustomerActivity.class));
        });
    }

    private void observeViewModel() {
        viewModel.getCustomers().observe(getViewLifecycleOwner(),
                customers -> {
                    adapter.submitList(customers);
                    boolean isEmpty = customers == null
                            || customers.isEmpty();
                    layoutEmptyState.setVisibility(
                            isEmpty ? View.VISIBLE : View.GONE);
                    recyclerCustomers.setVisibility(
                            isEmpty ? View.GONE : View.VISIBLE);

                    if (!isEmpty) {
                        recyclerCustomers.scheduleLayoutAnimation();
                    }

                    updateStats(customers);
                });
    }

    private void updateStats(List<CustomerWithBalance> customers) {
        if (customers == null) {
            if (textTotalCustomers != null)
                textTotalCustomers.setText("0");
            if (textCustomersWithDebt != null)
                textCustomersWithDebt.setText("0");
            if (textTotalDebt != null)
                textTotalDebt.setText(
                        CurrencyFormatter.format(0));
            return;
        }

        int total = customers.size();
        int withDebt = 0;
        double totalDebt = 0;

        for (CustomerWithBalance c : customers) {
            if (c.getBalance() > 0) {
                withDebt++;
                totalDebt += c.getBalance();
            }
        }

        if (textTotalCustomers != null)
            textTotalCustomers.setText(String.valueOf(total));
        if (textCustomersWithDebt != null)
            textCustomersWithDebt.setText(
                    String.valueOf(withDebt));
        if (textTotalDebt != null)
            textTotalDebt.setText(
                    CurrencyFormatter.format(totalDebt));
    }
}
