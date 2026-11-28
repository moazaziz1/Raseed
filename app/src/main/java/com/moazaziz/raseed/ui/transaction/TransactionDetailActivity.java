package com.moazaziz.raseed.ui.transaction;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.data.repository.ItemRepository;
import com.moazaziz.raseed.data.repository.TransactionRepository;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;
import com.moazaziz.raseed.viewmodel.InvoiceViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class TransactionDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TRANSACTION_ID = "extra_transaction_id";

    private TransactionRepository transactionRepository;
    private ItemRepository itemRepository;
    private long currentTransactionId;
    private Transaction currentTransaction;
    private List<Item> currentItems = new ArrayList<>();

    private TextView textPaidStatus;
    private Button btnMarkPaid;
    private Button btnEdit;
    private Button btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_detail);

        currentTransactionId = getIntent().getLongExtra(EXTRA_TRANSACTION_ID, -1);
        if (currentTransactionId == -1) {
            finish();
            return;
        }

        transactionRepository = new TransactionRepository(getApplication());
        itemRepository = new ItemRepository(getApplication());

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView textType = findViewById(R.id.text_transaction_type);
        TextView textAmount = findViewById(R.id.text_amount);
        TextView textItemName = findViewById(R.id.text_item_name);
        TextView textDate = findViewById(R.id.text_date);
        TextView textBalanceAfter = findViewById(R.id.text_balance_after);
        TextView textNote = findViewById(R.id.text_note);
        View layoutNote = findViewById(R.id.layout_note);
        TextView textInvoiceNumber = findViewById(R.id.text_invoice_number);
        textPaidStatus = findViewById(R.id.text_paid_status);
        btnMarkPaid = findViewById(R.id.btn_mark_paid);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);

        // تحميل الأصناف
        itemRepository.getAllItems().observe(this, items ->
                currentItems = items != null ? items : new ArrayList<>());

        InvoiceViewModel viewModel = new ViewModelProvider(
                this,
                new InvoiceViewModel.Factory(getApplication(), currentTransactionId)
        ).get(InvoiceViewModel.class);

        viewModel.getTransaction().observe(this, transaction -> {
            if (transaction == null) return;
            currentTransaction = transaction;

            boolean isDebt = transaction.getType() == TransactionType.DEBT;

            textType.setText(isDebt
                    ? R.string.transaction_type_debt
                    : R.string.transaction_type_payment);

            int color = getColor(isDebt ? R.color.color_debt : R.color.color_payment);
            textAmount.setTextColor(color);
            textAmount.setText(
                    (isDebt ? "+" : "-") + CurrencyFormatter.format(transaction.getAmount()));

            if (isDebt) {
                textPaidStatus.setVisibility(View.VISIBLE);
                if (transaction.isPaid()) {
                    textPaidStatus.setText("✓ مدفوع");
                    textPaidStatus.setTextColor(getColor(R.color.color_payment));
                    btnMarkPaid.setVisibility(View.GONE);
                } else {
                    textPaidStatus.setText("⏳ غير مدفوع");
                    textPaidStatus.setTextColor(getColor(R.color.color_debt));
                    btnMarkPaid.setVisibility(View.VISIBLE);
                }
            } else {
                textPaidStatus.setVisibility(View.GONE);
                btnMarkPaid.setVisibility(View.GONE);
            }

            if (transaction.getItemNameSnapshot() != null
                    && !transaction.getItemNameSnapshot().isEmpty()) {
                textItemName.setText(transaction.getItemNameSnapshot());
            } else {
                textItemName.setText(R.string.item_none);
            }

            textDate.setText(DateUtils.formatFull(transaction.getDate()));
            textBalanceAfter.setText(
                    CurrencyFormatter.format(transaction.getBalanceAfter()));

            if (transaction.getNote() != null && !transaction.getNote().isEmpty()) {
                textNote.setText(transaction.getNote());
                layoutNote.setVisibility(View.VISIBLE);
            } else {
                layoutNote.setVisibility(View.GONE);
            }

            textInvoiceNumber.setText(transaction.getInvoiceNumber());
        });

        // تأكيد الدفع
        btnMarkPaid.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.transaction_mark_paid)
                        .setMessage(R.string.transaction_mark_paid_confirm)
                        .setPositiveButton(R.string.action_save, (dialog, which) -> {
                            transactionRepository.updatePaidStatus(
                                    currentTransactionId, true);
                            Toast.makeText(this,
                                    R.string.transaction_marked_paid_success,
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton(R.string.action_cancel, null)
                        .show()
        );

        // تعديل
        btnEdit.setOnClickListener(v -> showEditDialog());

        // حذف
        btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.action_delete)
                        .setMessage(R.string.transaction_delete_confirm)
                        .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                            transactionRepository.deleteTransaction(currentTransactionId);
                            Toast.makeText(this,
                                    R.string.transaction_deleted_success,
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton(R.string.action_cancel, null)
                        .show()
        );
    }

    private void showEditDialog() {
        if (currentTransaction == null) return;

        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_edit_transaction, null);

        TextInputLayout amountLayout = view.findViewById(R.id.layout_amount);
        TextInputEditText editAmount = view.findViewById(R.id.edit_amount);
        TextInputEditText editNote = view.findViewById(R.id.edit_note);
        AutoCompleteTextView spinnerItem = view.findViewById(R.id.spinner_item_edit);

        // تعبئة القيم الحالية
        editAmount.setText(String.valueOf(currentTransaction.getAmount()));
        if (currentTransaction.getNote() != null) {
            editNote.setText(currentTransaction.getNote());
        }

        // تحميل الأصناف
        final Long[] selectedItemId = {currentTransaction.getItemId()};
        final String[] selectedItemName = {currentTransaction.getItemNameSnapshot()};

        List<String> itemNames = new ArrayList<>();
        itemNames.add(getString(R.string.item_none));
        for (Item item : currentItems) {
            itemNames.add(item.getName());
        }

        ArrayAdapter<String> itemAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, itemNames);
        spinnerItem.setAdapter(itemAdapter);

        // عرض الصنف الحالي
        if (currentTransaction.getItemNameSnapshot() != null
                && !currentTransaction.getItemNameSnapshot().isEmpty()) {
            spinnerItem.setText(currentTransaction.getItemNameSnapshot(), false);
        } else {
            spinnerItem.setText(getString(R.string.item_none), false);
        }

        spinnerItem.setOnItemClickListener((parent, v2, position, id) -> {
            if (position == 0) {
                selectedItemId[0] = null;
                selectedItemName[0] = null;
            } else {
                Item selected = currentItems.get(position - 1);
                selectedItemId[0] = selected.getId();
                selectedItemName[0] = selected.getName();
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnSave = view.findViewById(R.id.btn_save);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String amountText = editAmount.getText() != null
                    ? editAmount.getText().toString().trim() : "";
            String note = editNote.getText() != null
                    ? editNote.getText().toString().trim() : "";

            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException e) {
                amountLayout.setError(getString(
                        R.string.quick_transaction_amount_required_error));
                return;
            }

            if (amount <= 0) {
                amountLayout.setError(getString(
                        R.string.quick_transaction_amount_required_error));
                return;
            }

            currentTransaction.setAmount(amount);
            currentTransaction.setNote(note.isEmpty() ? null : note);
            currentTransaction.setItemId(selectedItemId[0]);
            currentTransaction.setItemNameSnapshot(selectedItemName[0]);

            transactionRepository.updateTransaction(currentTransaction);
            Toast.makeText(this, R.string.transaction_updated_success,
                    Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }
}
