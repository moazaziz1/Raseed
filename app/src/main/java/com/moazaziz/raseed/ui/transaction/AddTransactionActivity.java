package com.moazaziz.raseed.ui.transaction;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.ui.MainActivity;
import com.moazaziz.raseed.viewmodel.AddTransactionViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class AddTransactionActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";
    public static final String EXTRA_TRANSACTION_TYPE = "transaction_type";

    private AddTransactionViewModel viewModel;
    private SelectableCustomerAdapter customerAdapter;

    private MaterialButtonToggleGroup toggleCustomerMode;
    private MaterialButtonToggleGroup toggleTransactionType;

    private View groupExistingCustomer;
    private View groupNewCustomer;
    private View cardCustomerSection;

    private TextInputEditText editSearchCustomer;
    private RecyclerView recyclerCustomers;
    private TextView textSelectedCustomer;

    private TextInputEditText editNewName;
    private TextInputEditText editNewPhone;

    private TextInputLayout layoutAmount;
    private TextInputEditText editAmount;
    private TextInputEditText editNote;

    private AutoCompleteTextView spinnerItem;
    private List<Item> itemsList = new ArrayList<>();
    private Long selectedItemId = null;
    private String selectedItemName = null;

    private Button btnSave;

    private Long selectedExistingCustomerId = null;
    private String selectedExistingCustomerName = null;
    private boolean isSearching = false;
    private boolean isNewCustomerMode = false;
    private TransactionType selectedType = TransactionType.DEBT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        viewModel = new ViewModelProvider(this)
                .get(AddTransactionViewModel.class);

        bindViews();
        setupToolbar();
        setupCustomerModeToggle();
        setupTransactionTypeToggle();
        setupCustomerSearch();
        setupSaveButton();
        setupSwitchToSaleButton();
        observeAllCustomersInitially();
        observeItems();
        handleIncomingExtras();
    }

    private void handleIncomingExtras() {
        long incomingCustomerId = getIntent()
                .getLongExtra(EXTRA_CUSTOMER_ID, -1);
        String incomingType = getIntent()
                .getStringExtra(EXTRA_TRANSACTION_TYPE);

        if (incomingCustomerId != -1) {
            selectedExistingCustomerId = incomingCustomerId;

            if (incomingType != null) {
                if (incomingType.equals(TransactionType.PAYMENT.name())) {
                    selectedType = TransactionType.PAYMENT;
                    toggleTransactionType.check(R.id.btn_type_payment);
                } else {
                    selectedType = TransactionType.DEBT;
                    toggleTransactionType.check(R.id.btn_type_debt);
                }
            }

            if (cardCustomerSection != null) {
                cardCustomerSection.setVisibility(View.GONE);
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                Customer customer = AppDatabase.getInstance(this)
                        .customerDao()
                        .getCustomerByIdSync(incomingCustomerId);
                if (customer != null) {
                    runOnUiThread(() -> {
                        selectedExistingCustomerName = customer.getName();
                        textSelectedCustomer.setText(
                                "العميل: " + customer.getName());
                        textSelectedCustomer.setVisibility(View.VISIBLE);
                    });
                }
            });
        }
    }

    private void bindViews() {
        toggleCustomerMode = findViewById(R.id.toggle_customer_mode);
        toggleTransactionType =
                findViewById(R.id.toggle_transaction_type);

        groupExistingCustomer =
                findViewById(R.id.group_existing_customer);
        groupNewCustomer = findViewById(R.id.group_new_customer);
        cardCustomerSection =
                findViewById(R.id.card_customer_section);

        editSearchCustomer = findViewById(R.id.edit_search_customer);
        recyclerCustomers = findViewById(R.id.recycler_customers);
        textSelectedCustomer =
                findViewById(R.id.text_selected_customer);

        editNewName = findViewById(R.id.edit_new_name);
        editNewPhone = findViewById(R.id.edit_new_phone);

        layoutAmount = findViewById(R.id.layout_amount);
        editAmount = findViewById(R.id.edit_amount);
        editNote = findViewById(R.id.edit_note);
        spinnerItem = findViewById(R.id.spinner_item);

        btnSave = findViewById(R.id.btn_save_transaction);

        customerAdapter = new SelectableCustomerAdapter(item -> {
            selectedExistingCustomerId = item.getCustomer().getId();
            selectedExistingCustomerName =
                    item.getCustomer().getName();

            isSearching = true;
            editSearchCustomer.setText(selectedExistingCustomerName);
            isSearching = false;

            textSelectedCustomer.setText(selectedExistingCustomerName);
            textSelectedCustomer.setVisibility(View.VISIBLE);
            recyclerCustomers.setVisibility(View.GONE);
        });

        recyclerCustomers.setLayoutManager(
                new LinearLayoutManager(this));
        recyclerCustomers.setAdapter(customerAdapter);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupCustomerModeToggle() {
        toggleCustomerMode.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    isNewCustomerMode = checkedId == R.id.btn_mode_new;
                    groupExistingCustomer.setVisibility(
                            isNewCustomerMode
                                    ? View.GONE : View.VISIBLE);
                    groupNewCustomer.setVisibility(
                            isNewCustomerMode
                                    ? View.VISIBLE : View.GONE);

                    selectedExistingCustomerId = null;
                    selectedExistingCustomerName = null;
                    textSelectedCustomer.setVisibility(View.GONE);
                });
        toggleCustomerMode.check(R.id.btn_mode_existing);
    }

    private void setupTransactionTypeToggle() {
        toggleTransactionType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    selectedType = checkedId == R.id.btn_type_debt
                            ? TransactionType.DEBT
                            : TransactionType.PAYMENT;
                });
        toggleTransactionType.check(R.id.btn_type_debt);
    }

    private void setupCustomerSearch() {
        editSearchCustomer.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s,
                                                  int start, int count,
                                                  int after) {}

                    @Override
                    public void onTextChanged(CharSequence s,
                                              int start, int before,
                                              int count) {
                        if (isSearching) return;

                        selectedExistingCustomerId = null;
                        selectedExistingCustomerName = null;
                        textSelectedCustomer.setVisibility(View.GONE);
                        recyclerCustomers.setVisibility(View.VISIBLE);

                        String query = s.toString().trim();
                        if (query.isEmpty()) {
                            observeAllCustomersInitially();
                        } else {
                            viewModel.searchCustomers(query).observe(
                                    AddTransactionActivity.this,
                                    customerAdapter::submitList);
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });
    }

    private void observeAllCustomersInitially() {
        viewModel.getAllCustomers().observe(this,
                customerAdapter::submitList);
    }

    private void observeItems() {
        viewModel.getAllItems().observe(this, items -> {
            itemsList = items != null
                    ? items : new ArrayList<>();

            List<String> itemNames = new ArrayList<>();
            itemNames.add(getString(R.string.item_none));
            for (Item item : itemsList) {
                itemNames.add(item.getName());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    itemNames);
            spinnerItem.setAdapter(adapter);
            spinnerItem.setText(
                    getString(R.string.item_none), false);

            spinnerItem.setOnItemClickListener(
                    (parent, view, position, id) -> {
                        if (position == 0) {
                            selectedItemId = null;
                            selectedItemName = null;
                        } else {
                            Item selected =
                                    itemsList.get(position - 1);
                            selectedItemId = selected.getId();
                            selectedItemName = selected.getName();
                        }
                    });
        });
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> attemptSave());
    }

    /** رابط سريع للتنقل لشاشة إضافة بيعة */
    private void setupSwitchToSaleButton() {
        View btnSwitch = findViewById(R.id.btn_switch_to_sale);
        if (btnSwitch != null) {
            btnSwitch.setOnClickListener(v -> {
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("open_tab", "sales");
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }
    }

    private void attemptSave() {
        if (layoutAmount == null || editAmount == null) return;

        String amountText = editAmount.getText() != null
                ? editAmount.getText().toString().trim() : "";
        String note = editNote != null
                && editNote.getText() != null
                ? editNote.getText().toString().trim() : "";

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            layoutAmount.setError(getString(
                    R.string.quick_transaction_amount_required_error));
            return;
        }

        if (amount <= 0) {
            layoutAmount.setError(getString(
                    R.string.quick_transaction_amount_required_error));
            return;
        }
        layoutAmount.setError(null);

        if (isNewCustomerMode) {
            String name = editNewName.getText() != null
                    ? editNewName.getText().toString().trim() : "";
            String phone = editNewPhone.getText() != null
                    ? editNewPhone.getText().toString().trim() : "";

            if (name.isEmpty()) {
                Toast.makeText(this,
                        R.string.customers_name_required_error,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.createNewCustomer(name,
                    phone.isEmpty() ? null : phone,
                    new AddTransactionViewModel
                            .OnCustomerReadyCallback() {
                        @Override
                        public void onReady(long customerId) {
                            saveTransactionFor(
                                    customerId, amount, note);
                        }

                        @Override
                        public void onError(String message) {
                            runOnUiThread(() -> Toast.makeText(
                                    AddTransactionActivity.this,
                                    message,
                                    Toast.LENGTH_SHORT).show());
                        }
                    });
        } else {
            if (selectedExistingCustomerId == null) {
                Toast.makeText(this,
                        R.string.add_transaction_customer_required_error,
                        Toast.LENGTH_SHORT).show();
                return;
            }
            saveTransactionFor(
                    selectedExistingCustomerId, amount, note);
        }
    }

    private void saveTransactionFor(long customerId, double amount,
                                    String note) {
        viewModel.addTransaction(
                customerId,
                amount,
                selectedType,
                note.isEmpty() ? null : note,
                selectedItemId,
                selectedItemName,
                new AddTransactionViewModel
                        .OnTransactionAddedCallback() {
                    @Override
                    public void onAdded(String invoiceNumber) {
                        runOnUiThread(() -> {
                            Toast.makeText(
                                    AddTransactionActivity.this,
                                    R.string.add_transaction_success,
                                    Toast.LENGTH_SHORT).show();

                            if (selectedType == TransactionType.PAYMENT) {
                                offerSendMessage(customerId);
                            } else {
                                finish();
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> Toast.makeText(
                                AddTransactionActivity.this,
                                message,
                                Toast.LENGTH_SHORT).show());
                    }
                });
    }

    /** يعرض خيار إرسال رسالة SMS تلقائية بعد تسجيل دفعة */
    private void offerSendMessage(long customerId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Customer customer = AppDatabase.getInstance(this)
                    .customerDao().getCustomerByIdSync(customerId);

            if (customer == null || !customer.hasPhoneNumber()) {
                runOnUiThread(this::finish);
                return;
            }

            runOnUiThread(() -> showSendMessageDialog(customer));
        });
    }

    private void showSendMessageDialog(Customer customer) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<com.moazaziz.raseed.data.model.CustomerWithBalance>
                    all = AppDatabase.getInstance(this)
                    .customerDao().getAllCustomersWithBalanceSync();

            double balance = 0;
            for (com.moazaziz.raseed.data.model.CustomerWithBalance c
                    : all) {
                if (c.getCustomer().getId() == customer.getId()) {
                    balance = c.getBalance();
                    break;
                }
            }

            final double finalBalance = balance;

            runOnUiThread(() -> {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("إرسال رسالة للعميل؟")
                        .setMessage("بدك تبعت رسالة SMS تأكيد للعميل "
                                + customer.getName() + "؟")
                        .setPositiveButton("إرسال", (d, w) -> {
                            sendSmsMessage(customer, finalBalance);
                            finish();
                        })
                        .setNegativeButton("تجاهل", (d, w) -> finish())
                        .setCancelable(false)
                        .show();
            });
        });
    }

    private void sendSmsMessage(Customer customer, double balance) {
        String shopName = com.moazaziz.raseed.BalanceXApp
                .getShopName(this);

        String status;
        if (balance > 0) {
            status = "المستحق: "
                    + com.moazaziz.raseed.utils.CurrencyFormatter
                    .format(balance);
        } else if (balance < 0) {
            status = "رصيدكم المتوفر: "
                    + com.moazaziz.raseed.utils.CurrencyFormatter
                    .format(Math.abs(balance));
        } else {
            status = "حسابكم مسدد بالكامل";
        }

        String message = "السلام عليكم " + customer.getName()
                + "، كشف حسابكم لدى " + shopName + ": "
                + status + " - شكراً لثقتكم";

        Intent smsIntent = new Intent(Intent.ACTION_SENDTO,
                android.net.Uri.parse("smsto:" + customer.getPhone()));
        smsIntent.putExtra("sms_body", message);
        startActivity(smsIntent);
    }
}
