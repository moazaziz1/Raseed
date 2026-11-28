package com.moazaziz.raseed.ui.sales;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.BalanceXApp;
import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.Sale;
import com.moazaziz.raseed.data.model.SalePaymentType;
import com.moazaziz.raseed.data.model.SaleType;
import com.moazaziz.raseed.data.repository.SaleRepository;
import com.moazaziz.raseed.ui.transaction.AddTransactionActivity;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.PDFGenerator;
import com.moazaziz.raseed.viewmodel.SalesViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SalesFragment extends Fragment {

    private SalesViewModel viewModel;
    private SaleAdapter adapter;
    private List<Sale> currentSales = new ArrayList<>();

    private TextView textTodaySales;
    private TextView textTodayWholesale;
    private TextView textTodayRetail;
    private TextView textEmptyState;
    private TextView textShopName;
    private RecyclerView recyclerSales;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sales, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(SalesViewModel.class);

        bindViews(view);
        setupRecyclerView();
        setupExportButton(view);
        setupSwitchToTransactionButton(view);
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
        textTodaySales = view.findViewById(R.id.text_today_sales);
        textTodayWholesale = view.findViewById(R.id.text_today_wholesale);
        textTodayRetail = view.findViewById(R.id.text_today_retail);
        textEmptyState = view.findViewById(R.id.text_empty_state);
        textShopName = view.findViewById(R.id.text_shop_name);
        recyclerSales = view.findViewById(R.id.recycler_sales);
    }

    private void setupRecyclerView() {
        adapter = new SaleAdapter(sale ->
                new AlertDialog.Builder(requireContext())
                        .setTitle(sale.getProductName())
                        .setItems(new String[]{
                                getString(R.string.action_edit),
                                getString(R.string.action_delete)
                        }, (dialog, which) -> {
                            if (which == 0) showEditSaleDialog(sale);
                            else showDeleteConfirmDialog(sale);
                        })
                        .show()
        );
        recyclerSales.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerSales.setAdapter(adapter);
    }

    private void setupExportButton(View root) {
        View btnExport = root.findViewById(R.id.btn_export_sales_pdf);
        if (btnExport == null) return;
        btnExport.setOnClickListener(v -> exportSalesPdf());
    }

    private void setupSwitchToTransactionButton(View root) {
        View btnSwitch = root.findViewById(R.id.btn_switch_to_transaction);
        if (btnSwitch == null) return;
        btnSwitch.setOnClickListener(v ->
                startActivity(new Intent(requireContext(),
                        AddTransactionActivity.class)));
    }

    private void exportSalesPdf() {
        if (currentSales.isEmpty()) {
            Toast.makeText(requireContext(),
                    "لا توجد مبيعات للتصدير",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(requireContext(),
                R.string.invoice_generating, Toast.LENGTH_SHORT).show();

        long startDate = 0;
        long endDate = System.currentTimeMillis();

        if (!currentSales.isEmpty()) {
            startDate = currentSales.get(currentSales.size() - 1).getDate();
        }

        final long finalStartDate = startDate;

        new Thread(() -> PDFGenerator.generateSalesReport(
                requireContext(),
                currentSales,
                finalStartDate,
                endDate,
                new PDFGenerator.OnPdfGeneratedCallback() {
                    @Override
                    public void onSuccess(File pdfFile) {
                        requireActivity().runOnUiThread(() -> {
                            try {
                                Uri uri = FileProvider.getUriForFile(
                                        requireContext(),
                                        requireContext().getPackageName()
                                                + ".fileprovider",
                                        pdfFile);

                                Intent shareIntent =
                                        new Intent(Intent.ACTION_SEND);
                                shareIntent.setType("application/pdf");
                                shareIntent.putExtra(
                                        Intent.EXTRA_STREAM, uri);
                                shareIntent.putExtra(Intent.EXTRA_TEXT,
                                        "تقرير مبيعات");
                                shareIntent.addFlags(
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION);

                                startActivity(Intent.createChooser(
                                        shareIntent,
                                        getString(R.string.action_share)));

                            } catch (Exception e) {
                                Toast.makeText(requireContext(),
                                        "خطأ: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        requireActivity().runOnUiThread(() ->
                                Toast.makeText(requireContext(),
                                        "فشل: " + message,
                                        Toast.LENGTH_LONG).show());
                    }
                }
        )).start();
    }

    private void showDeleteConfirmDialog(Sale sale) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.action_delete)
                .setMessage(R.string.sales_delete_confirm)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    viewModel.deleteSale(sale);
                    Toast.makeText(requireContext(),
                            R.string.sales_deleted_success,
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showEditSaleDialog(Sale sale) {
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_sale, null);

        TextInputLayout layoutProductName =
                view.findViewById(R.id.layout_product_name);
        TextInputLayout layoutQuantity =
                view.findViewById(R.id.layout_quantity);
        TextInputLayout layoutCustomerName =
                view.findViewById(R.id.layout_customer_name);

        TextInputEditText editProductName =
                view.findViewById(R.id.edit_product_name);
        TextInputEditText editQuantity =
                view.findViewById(R.id.edit_quantity);
        TextInputEditText editUnitPrice =
                view.findViewById(R.id.edit_unit_price);
        TextInputEditText editCustomerName =
                view.findViewById(R.id.edit_customer_name);
        TextInputEditText editNote =
                view.findViewById(R.id.edit_note);

        TextView textTotalPreview =
                view.findViewById(R.id.text_total_preview);
        MaterialButtonToggleGroup toggleSaleType =
                view.findViewById(R.id.toggle_sale_type);
        MaterialButtonToggleGroup togglePaymentType =
                view.findViewById(R.id.toggle_payment_type);

        editProductName.setText(sale.getProductName());
        editQuantity.setText(String.valueOf(sale.getQuantity()));
        editUnitPrice.setText(String.valueOf(sale.getUnitPrice()));
        if (sale.getNote() != null) editNote.setText(sale.getNote());
        if (sale.getCustomerNameSnapshot() != null) {
            editCustomerName.setText(sale.getCustomerNameSnapshot());
        }

        final SaleType[] selectedSaleType = {sale.getSaleType()};
        final SalePaymentType[] selectedPaymentType =
                {sale.getPaymentType()};

        if (sale.getSaleType() == SaleType.WHOLESALE) {
            toggleSaleType.check(R.id.btn_wholesale);
        } else {
            toggleSaleType.check(R.id.btn_retail);
        }

        if (sale.getPaymentType() == SalePaymentType.DEBT) {
            togglePaymentType.check(R.id.btn_debt);
            layoutCustomerName.setVisibility(View.VISIBLE);
        } else {
            togglePaymentType.check(R.id.btn_cash);
            layoutCustomerName.setVisibility(View.GONE);
        }

        textTotalPreview.setText(
                getString(R.string.sales_total_preview) + " "
                        + CurrencyFormatter.format(sale.getTotalPrice()));

        toggleSaleType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    selectedSaleType[0] = checkedId == R.id.btn_wholesale
                            ? SaleType.WHOLESALE : SaleType.RETAIL;
                });

        togglePaymentType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    selectedPaymentType[0] = checkedId == R.id.btn_debt
                            ? SalePaymentType.DEBT : SalePaymentType.CASH;
                    layoutCustomerName.setVisibility(
                            checkedId == R.id.btn_debt
                                    ? View.VISIBLE : View.GONE);
                });

        TextWatcher totalWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i,
                                          int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int i,
                                      int i1, int i2) {
                try {
                    double qty = Double.parseDouble(
                            editQuantity.getText() != null
                                    ? editQuantity.getText().toString()
                                    : "0");
                    double price = Double.parseDouble(
                            editUnitPrice.getText() != null
                                    ? editUnitPrice.getText().toString()
                                    : "0");
                    textTotalPreview.setText(
                            getString(R.string.sales_total_preview)
                                    + " "
                                    + CurrencyFormatter.format(qty * price));
                } catch (NumberFormatException e) {
                    textTotalPreview.setText(
                            getString(R.string.sales_total_preview));
                }
            }
        };
        editQuantity.addTextChangedListener(totalWatcher);
        editUnitPrice.addTextChangedListener(totalWatcher);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(view)
                .create();

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        Button btnSave = view.findViewById(R.id.btn_save_sale);

        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> dialog.dismiss());
        }

        btnSave.setOnClickListener(v -> {
            String productName = editProductName.getText() != null
                    ? editProductName.getText().toString().trim() : "";
            String quantityStr = editQuantity.getText() != null
                    ? editQuantity.getText().toString().trim() : "";
            String priceStr = editUnitPrice.getText() != null
                    ? editUnitPrice.getText().toString().trim() : "";
            String customerName = editCustomerName.getText() != null
                    ? editCustomerName.getText().toString().trim() : "";
            String note = editNote.getText() != null
                    ? editNote.getText().toString().trim() : "";

            if (productName.isEmpty()) {
                layoutProductName.setError(
                        getString(R.string.sales_product_required));
                return;
            }

            double quantity;
            double unitPrice;
            try {
                quantity = Double.parseDouble(quantityStr);
                unitPrice = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                layoutQuantity.setError(
                        getString(R.string.sales_quantity_required));
                return;
            }

            if (quantity <= 0 || unitPrice <= 0) {
                layoutQuantity.setError(
                        getString(R.string.sales_quantity_required));
                return;
            }

            if (selectedPaymentType[0] == SalePaymentType.DEBT
                    && customerName.isEmpty()) {
                layoutCustomerName.setError(
                        getString(R.string.customers_name_required_error));
                return;
            }

            sale.setProductName(productName);
            sale.setQuantity(quantity);
            sale.setUnitPrice(unitPrice);
            sale.setTotalPrice(quantity * unitPrice);
            sale.setSaleType(selectedSaleType[0]);
            sale.setPaymentType(selectedPaymentType[0]);
            sale.setCustomerNameSnapshot(
                    customerName.isEmpty() ? null : customerName);
            sale.setNote(note.isEmpty() ? null : note);

            viewModel.updateSale(sale);
            Toast.makeText(requireContext(),
                    R.string.sales_updated_success,
                    Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    /** يُستدعى من MainActivity عند الضغط على الزر العائم العام */
    public void openAddSaleDialog() {
        showAddSaleDialog();
    }

    private void showAddSaleDialog() {
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_sale, null);

        TextInputLayout layoutProductName =
                view.findViewById(R.id.layout_product_name);
        TextInputLayout layoutQuantity =
                view.findViewById(R.id.layout_quantity);
        TextInputLayout layoutCustomerName =
                view.findViewById(R.id.layout_customer_name);

        TextInputEditText editProductName =
                view.findViewById(R.id.edit_product_name);
        TextInputEditText editQuantity =
                view.findViewById(R.id.edit_quantity);
        TextInputEditText editUnitPrice =
                view.findViewById(R.id.edit_unit_price);
        TextInputEditText editCustomerName =
                view.findViewById(R.id.edit_customer_name);
        TextInputEditText editNote =
                view.findViewById(R.id.edit_note);

        TextView textTotalPreview =
                view.findViewById(R.id.text_total_preview);
        MaterialButtonToggleGroup toggleSaleType =
                view.findViewById(R.id.toggle_sale_type);
        MaterialButtonToggleGroup togglePaymentType =
                view.findViewById(R.id.toggle_payment_type);

        final SaleType[] selectedSaleType = {SaleType.RETAIL};
        final SalePaymentType[] selectedPaymentType =
                {SalePaymentType.CASH};

        toggleSaleType.check(R.id.btn_retail);
        togglePaymentType.check(R.id.btn_cash);

        toggleSaleType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    selectedSaleType[0] = checkedId == R.id.btn_wholesale
                            ? SaleType.WHOLESALE : SaleType.RETAIL;
                });

        togglePaymentType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    selectedPaymentType[0] = checkedId == R.id.btn_debt
                            ? SalePaymentType.DEBT : SalePaymentType.CASH;
                    layoutCustomerName.setVisibility(
                            checkedId == R.id.btn_debt
                                    ? View.VISIBLE : View.GONE);
                });

        TextWatcher totalWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i,
                                          int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int i,
                                      int i1, int i2) {
                try {
                    double qty = Double.parseDouble(
                            editQuantity.getText() != null
                                    ? editQuantity.getText().toString()
                                    : "0");
                    double price = Double.parseDouble(
                            editUnitPrice.getText() != null
                                    ? editUnitPrice.getText().toString()
                                    : "0");
                    textTotalPreview.setText(
                            getString(R.string.sales_total_preview)
                                    + " "
                                    + CurrencyFormatter.format(qty * price));
                } catch (NumberFormatException e) {
                    textTotalPreview.setText(
                            getString(R.string.sales_total_preview));
                }
            }
        };
        editQuantity.addTextChangedListener(totalWatcher);
        editUnitPrice.addTextChangedListener(totalWatcher);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(view)
                .create();

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        Button btnSave = view.findViewById(R.id.btn_save_sale);

        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> dialog.dismiss());
        }

        btnSave.setOnClickListener(v -> {
            String productName = editProductName.getText() != null
                    ? editProductName.getText().toString().trim() : "";
            String quantityStr = editQuantity.getText() != null
                    ? editQuantity.getText().toString().trim() : "";
            String priceStr = editUnitPrice.getText() != null
                    ? editUnitPrice.getText().toString().trim() : "";
            String customerName = editCustomerName.getText() != null
                    ? editCustomerName.getText().toString().trim() : "";
            String note = editNote.getText() != null
                    ? editNote.getText().toString().trim() : "";

            if (productName.isEmpty()) {
                layoutProductName.setError(
                        getString(R.string.sales_product_required));
                return;
            }

            double quantity;
            double unitPrice;
            try {
                quantity = Double.parseDouble(quantityStr);
                unitPrice = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                layoutQuantity.setError(
                        getString(R.string.sales_quantity_required));
                return;
            }

            if (quantity <= 0 || unitPrice <= 0) {
                layoutQuantity.setError(
                        getString(R.string.sales_quantity_required));
                return;
            }

            if (selectedPaymentType[0] == SalePaymentType.DEBT
                    && customerName.isEmpty()) {
                layoutCustomerName.setError(
                        getString(R.string.customers_name_required_error));
                return;
            }

            viewModel.addSale(
                    productName, quantity, unitPrice,
                    selectedSaleType[0], selectedPaymentType[0],
                    null,
                    customerName.isEmpty() ? null : customerName,
                    note.isEmpty() ? null : note,
                    new SaleRepository.OnSaleAddedCallback() {
                        @Override
                        public void onAdded(long newSaleId) {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(),
                                        R.string.sales_added_success,
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            });
                        }

                        @Override
                        public void onError(String message) {
                            requireActivity().runOnUiThread(() ->
                                    Toast.makeText(requireContext(),
                                            message,
                                            Toast.LENGTH_SHORT).show());
                        }
                    }
            );
        });

        dialog.show();
    }

    private void observeViewModel() {
        viewModel.getAllSales().observe(getViewLifecycleOwner(), sales -> {
            currentSales = sales != null ? sales : new ArrayList<>();
            adapter.submitList(currentSales);
            boolean isEmpty = currentSales.isEmpty();
            textEmptyState.setVisibility(
                    isEmpty ? View.VISIBLE : View.GONE);
            recyclerSales.setVisibility(
                    isEmpty ? View.GONE : View.VISIBLE);
        });

        viewModel.getTodayTotal().observe(getViewLifecycleOwner(), total ->
                textTodaySales.setText(CurrencyFormatter.format(
                        total != null ? total : 0)));

        viewModel.getTodayWholesale().observe(getViewLifecycleOwner(),
                total -> textTodayWholesale.setText(
                        CurrencyFormatter.format(
                                total != null ? total : 0)));

        viewModel.getTodayRetail().observe(getViewLifecycleOwner(), total ->
                textTodayRetail.setText(CurrencyFormatter.format(
                        total != null ? total : 0)));
    }
}
