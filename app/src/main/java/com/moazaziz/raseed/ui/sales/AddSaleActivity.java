package com.moazaziz.raseed.ui.sales;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.data.model.SalePaymentType;
import com.moazaziz.raseed.data.model.SaleType;
import com.moazaziz.raseed.data.repository.SaleRepository;
import com.moazaziz.raseed.data.repository.TransactionRepository;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.viewmodel.SalesViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class AddSaleActivity extends AppCompatActivity {

    private SalesViewModel viewModel;

    private TextInputLayout layoutProductName;
    private TextInputLayout layoutQuantity;
    private TextInputLayout layoutCustomerName;
    private View layoutCustomerSection;

    private TextInputEditText editProductName;
    private TextInputEditText editQuantity;
    private TextInputEditText editUnitPrice;
    private TextInputEditText editCustomerName;
    private TextInputEditText editNote;

    private RecyclerView recyclerProductSuggestions;
    private RecyclerView recyclerCustomerSuggestions;
    private SuggestionAdapter productAdapter;
    private SuggestionAdapter customerAdapter;

    private TextView textTotalPreview;
    private TextView textStockInfo;
    private MaterialButtonToggleGroup toggleSaleType;
    private MaterialButtonToggleGroup togglePaymentType;

    private SaleType selectedSaleType = SaleType.RETAIL;
    private SalePaymentType selectedPaymentType = SalePaymentType.CASH;

    private List<Item> allItems = new ArrayList<>();
    private Item selectedItem = null;

    private List<Customer> allCustomers = new ArrayList<>();
    private Long selectedCustomerId = null;
    private String selectedCustomerName = null;

    private boolean isSearchingProduct = false;
    private boolean isSearchingCustomer = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_sale);

        viewModel = new ViewModelProvider(this)
                .get(SalesViewModel.class);

        setupToolbar();
        bindViews();
        setupToggles();
        setupTotalWatcher();
        setupProductSearch();
        setupCustomerSearch();
        setupSaveButton();
        loadItemsAndCustomers();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        layoutProductName = findViewById(R.id.layout_product_name);
        layoutQuantity = findViewById(R.id.layout_quantity);
        layoutCustomerName = findViewById(R.id.layout_customer_name);
        layoutCustomerSection = findViewById(R.id.layout_customer_section);

        editProductName = findViewById(R.id.edit_product_name);
        editQuantity = findViewById(R.id.edit_quantity);
        editUnitPrice = findViewById(R.id.edit_unit_price);
        editCustomerName = findViewById(R.id.edit_customer_name);
        editNote = findViewById(R.id.edit_note);

        recyclerProductSuggestions =
                findViewById(R.id.recycler_product_suggestions);
        recyclerCustomerSuggestions =
                findViewById(R.id.recycler_customer_suggestions);

        textTotalPreview = findViewById(R.id.text_total_preview);
        textStockInfo = findViewById(R.id.text_stock_info);
        toggleSaleType = findViewById(R.id.toggle_sale_type);
        togglePaymentType = findViewById(R.id.toggle_payment_type);
    }

    private void loadItemsAndCustomers() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            allItems = AppDatabase.getInstance(this)
                    .itemDao().getAllItemsSync();
            allCustomers = AppDatabase.getInstance(this)
                    .customerDao().getAllCustomersSyncForBackup();
        });
    }

    // ══════════ بحث المنتج ══════════
    private void setupProductSearch() {
        productAdapter = new SuggestionAdapter(suggestion -> {
            selectedItem = (Item) suggestion.data;
            isSearchingProduct = true;
            editProductName.setText(selectedItem.getName());
            isSearchingProduct = false;
            recyclerProductSuggestions.setVisibility(View.GONE);

            if (selectedItem.getSalePrice() > 0) {
                editUnitPrice.setText(
                        formatNumber(selectedItem.getSalePrice()));
            }

            if (selectedItem.isTrackStock()) {
                textStockInfo.setVisibility(View.VISIBLE);
                textStockInfo.setText("📦 الكمية المتوفرة: "
                        + formatNumber(selectedItem.getQuantity()));
            } else {
                textStockInfo.setVisibility(View.GONE);
            }
        });
        recyclerProductSuggestions.setLayoutManager(
                new LinearLayoutManager(this));
        recyclerProductSuggestions.setAdapter(productAdapter);

        editProductName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if (isSearchingProduct) return;
                selectedItem = null;
                textStockInfo.setVisibility(View.GONE);
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterProducts(String query) {
        if (query.trim().isEmpty()) {
            recyclerProductSuggestions.setVisibility(View.GONE);
            return;
        }

        List<SuggestionAdapter.Suggestion> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase().trim();

        for (Item item : allItems) {
            if (item.getName().toLowerCase().contains(lowerQuery)) {
                String subtitle = item.getSalePrice() > 0
                        ? CurrencyFormatter.format(item.getSalePrice())
                        : "";
                results.add(new SuggestionAdapter.Suggestion(
                        item.getIcon() != null ? item.getIcon() : "🛒",
                        item.getName(), subtitle, item));
            }
        }

        productAdapter.submitList(results);
        recyclerProductSuggestions.setVisibility(
                results.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // ══════════ بحث العميل ══════════
    private void setupCustomerSearch() {
        customerAdapter = new SuggestionAdapter(suggestion -> {
            Customer customer = (Customer) suggestion.data;
            selectedCustomerId = customer.getId();
            selectedCustomerName = customer.getName();
            isSearchingCustomer = true;
            editCustomerName.setText(customer.getName());
            isSearchingCustomer = false;
            recyclerCustomerSuggestions.setVisibility(View.GONE);
        });
        recyclerCustomerSuggestions.setLayoutManager(
                new LinearLayoutManager(this));
        recyclerCustomerSuggestions.setAdapter(customerAdapter);

        editCustomerName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if (isSearchingCustomer) return;
                selectedCustomerId = null;
                selectedCustomerName = null;
                filterCustomers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterCustomers(String query) {
        if (query.trim().isEmpty()) {
            recyclerCustomerSuggestions.setVisibility(View.GONE);
            return;
        }

        List<SuggestionAdapter.Suggestion> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase().trim();

        for (Customer customer : allCustomers) {
            if (customer.getName().toLowerCase().contains(lowerQuery)) {
                results.add(new SuggestionAdapter.Suggestion(
                        "👤", customer.getName(),
                        customer.getPhone() != null
                                ? customer.getPhone() : "",
                        customer));
            }
        }

        customerAdapter.submitList(results);
        recyclerCustomerSuggestions.setVisibility(
                results.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void setupToggles() {
        toggleSaleType.check(R.id.btn_retail);
        togglePaymentType.check(R.id.btn_cash);

        toggleSaleType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    selectedSaleType = checkedId == R.id.btn_wholesale
                            ? SaleType.WHOLESALE : SaleType.RETAIL;
                });

        togglePaymentType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    selectedPaymentType = checkedId == R.id.btn_debt
                            ? SalePaymentType.DEBT : SalePaymentType.CASH;
                    layoutCustomerSection.setVisibility(
                            checkedId == R.id.btn_debt
                                    ? View.VISIBLE : View.GONE);
                });
    }

    private void setupTotalWatcher() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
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
                            "الإجمالي: "
                                    + CurrencyFormatter.format(qty * price));
                } catch (NumberFormatException e) {
                    textTotalPreview.setText("الإجمالي: 0.00");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        editQuantity.addTextChangedListener(watcher);
        editUnitPrice.addTextChangedListener(watcher);
    }

    private void setupSaveButton() {
        Button btnSave = findViewById(R.id.btn_save_sale);
        btnSave.setOnClickListener(v -> saveSale());
    }

    private void saveSale() {
        String productName = editProductName.getText() != null
                ? editProductName.getText().toString().trim() : "";
        String quantityStr = editQuantity.getText() != null
                ? editQuantity.getText().toString().trim() : "";
        String priceStr = editUnitPrice.getText() != null
                ? editUnitPrice.getText().toString().trim() : "";
        String note = editNote.getText() != null
                ? editNote.getText().toString().trim() : "";

        if (productName.isEmpty()) {
            layoutProductName.setError("اسم المنتج مطلوب");
            return;
        }
        layoutProductName.setError(null);

        double quantity;
        double unitPrice;
        try {
            quantity = Double.parseDouble(quantityStr);
            unitPrice = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            layoutQuantity.setError("أدخل كمية وسعر صحيحين");
            return;
        }

        if (quantity <= 0 || unitPrice <= 0) {
            layoutQuantity.setError("الكمية والسعر يجب أن يكونا أكبر من صفر");
            return;
        }
        layoutQuantity.setError(null);

        if (selectedItem != null && selectedItem.isTrackStock()
                && quantity > selectedItem.getQuantity()) {
            layoutQuantity.setError("الكمية المطلوبة أكبر من المتوفر بالمخزون ("
                    + formatNumber(selectedItem.getQuantity()) + ")");
            return;
        }

        if (selectedPaymentType == SalePaymentType.DEBT
                && selectedCustomerId == null) {
            layoutCustomerName.setError("اختر عميلاً من القائمة");
            return;
        }
        layoutCustomerName.setError(null);

        final Long itemId = selectedItem != null
                ? selectedItem.getId() : null;
        final boolean shouldDecreaseStock = selectedItem != null
                && selectedItem.isTrackStock();
        final double finalQuantity = quantity;
        final double finalUnitPrice = unitPrice;
        final String finalProductName = productName;
        final Long finalCustomerId = selectedCustomerId;

        viewModel.addSale(
                productName, quantity, unitPrice,
                selectedSaleType, selectedPaymentType,
                selectedCustomerId, selectedCustomerName,
                note.isEmpty() ? null : note,
                new SaleRepository.OnSaleAddedCallback() {
                    @Override
                    public void onAdded(long newSaleId) {

                        // ══ تنقيص المخزون تلقائياً ══
                        if (itemId != null && shouldDecreaseStock) {
                            AppDatabase.databaseWriteExecutor.execute(() ->
                                    AppDatabase.getInstance(AddSaleActivity.this)
                                            .itemDao()
                                            .decreaseQuantity(itemId,
                                                    finalQuantity));
                        }

                        // ══ تسجيل دين فعلي بحساب العميل عبر Repository ══
                        if (selectedPaymentType == SalePaymentType.DEBT
                                && finalCustomerId != null) {
                            double total = finalQuantity * finalUnitPrice;

                            TransactionRepository transactionRepo =
                                    new TransactionRepository(
                                            getApplication());

                            transactionRepo.addTransaction(
                                    finalCustomerId,
                                    total,
                                    com.moazaziz.raseed.data.model
                                            .TransactionType.DEBT,
                                    "بيع: " + finalProductName,
                                    itemId,
                                    finalProductName,
                                    new TransactionRepository
                                            .OnTransactionAddedCallback() {
                                        @Override
                                        public void onAdded(
                                                long newTransactionId,
                                                String invoiceNumber,
                                                double newBalance) {
                                            // تم التسجيل بنجاح
                                        }

                                        @Override
                                        public void onError(String message) {
                                            runOnUiThread(() ->
                                                    Toast.makeText(
                                                                    AddSaleActivity.this,
                                                                    "تم حفظ البيعة لكن فشل تسجيل الدين: "
                                                                            + message,
                                                                    Toast.LENGTH_LONG)
                                                            .show());
                                        }
                                    });
                        }

                        runOnUiThread(() -> {
                            Toast.makeText(AddSaleActivity.this,
                                    "تمت إضافة البيعة ✅",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() ->
                                Toast.makeText(AddSaleActivity.this,
                                        message,
                                        Toast.LENGTH_SHORT).show());
                    }
                });
    }

    private String formatNumber(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
