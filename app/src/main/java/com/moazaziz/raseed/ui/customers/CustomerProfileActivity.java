package com.moazaziz.raseed.ui.customers;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.BalanceXApp;
import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.ui.invoice.CustomerStatementActivity;
import com.moazaziz.raseed.ui.transaction.AddTransactionActivity;
import com.moazaziz.raseed.ui.transaction.TransactionAdapter;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.QrCodeGenerator;
import com.moazaziz.raseed.viewmodel.CustomerProfileViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.ArrayList;
import java.util.List;

public class CustomerProfileActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";

    private CustomerProfileViewModel viewModel;
    private TransactionAdapter transactionAdapter;

    private TextView textAvatar;
    private TextView textCustomerName;
    private TextView textCustomerPhone;
    private TextView textBalance;
    private TextView textBalanceStatusLabel;
    private TextView textEmptyState;
    private RecyclerView recyclerTransactions;
    private View layoutContactButtons;

    private long customerId;
    private Customer currentCustomer;
    private List<Item> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_profile);

        customerId = getIntent().getLongExtra(EXTRA_CUSTOMER_ID, -1);
        if (customerId == -1) {
            finish();
            return;
        }

        CustomerProfileViewModel.Factory factory =
                new CustomerProfileViewModel.Factory(
                        getApplication(), customerId);
        viewModel = new ViewModelProvider(this, factory)
                .get(CustomerProfileViewModel.class);

        setupToolbar();
        bindViews();
        setupRecyclerView();
        setupButtons();
        observeViewModel();
        loadItemsThenOpen();
    }

    // ══════════ التولبار ══════════
    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle("");

        toolbar.getMenu().clear();
        toolbar.getMenu().add(0, R.id.action_edit_customer, 0, "تعديل")
                .setIcon(android.R.drawable.ic_menu_edit)
                .setShowAsAction(
                        android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);
        toolbar.getMenu().add(0, R.id.action_delete_customer, 1, "حذف")
                .setIcon(android.R.drawable.ic_menu_delete)
                .setShowAsAction(
                        android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);

        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit_customer) {
                showEditCustomerDialog();
                return true;
            } else if (item.getItemId() == R.id.action_delete_customer) {
                showDeleteCustomerDialog();
                return true;
            }
            return false;
        });
    }

    // ══════════ تعديل العميل ══════════
    private void showEditCustomerDialog() {
        if (currentCustomer == null) return;

        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_edit_customer, null);

        EditText editName = view.findViewById(R.id.edit_name);
        EditText editPhone = view.findViewById(R.id.edit_phone);

        editName.setText(currentCustomer.getName());
        if (currentCustomer.getPhone() != null) {
            editPhone.setText(currentCustomer.getPhone());
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        View btnCancel = view.findViewById(R.id.btn_cancel);
        View btnSave = view.findViewById(R.id.btn_save);

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String name = editName.getText() != null
                        ? editName.getText().toString().trim() : "";
                String phone = editPhone.getText() != null
                        ? editPhone.getText().toString().trim() : "";

                if (name.isEmpty()) {
                    Toast.makeText(this, "اسم العميل مطلوب",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                currentCustomer.setName(name);
                currentCustomer.setPhone(
                        phone.isEmpty() ? null : phone);
                viewModel.updateCustomer(currentCustomer);
                Toast.makeText(this, "تم التعديل ✅",
                        Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    // ══════════ حذف العميل ══════════
    private void showDeleteCustomerDialog() {
        new AlertDialog.Builder(this)
                .setTitle("حذف العميل")
                .setMessage("هل تريد حذف هذا العميل وكل معاملاته؟")
                .setPositiveButton("حذف", (d, w) -> {
                    if (currentCustomer == null) return;
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        AppDatabase db =
                                AppDatabase.getInstance(getApplication());
                        db.transactionDao()
                                .deleteTransactionsForCustomer(customerId);
                        db.customerDao().delete(currentCustomer);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "تم حذف العميل",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    });
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void bindViews() {
        textAvatar = findViewById(R.id.text_avatar);
        textCustomerName = findViewById(R.id.text_customer_name);
        textCustomerPhone = findViewById(R.id.text_customer_phone);
        textBalance = findViewById(R.id.text_balance);
        textBalanceStatusLabel =
                findViewById(R.id.text_balance_status_label);
        textEmptyState = findViewById(R.id.text_empty_state);
        recyclerTransactions =
                findViewById(R.id.recycler_transactions);
        layoutContactButtons =
                findViewById(R.id.layout_contact_buttons);
    }

    private void setupRecyclerView() {
        transactionAdapter = new TransactionAdapter(
                this::showTransactionOptions);
        recyclerTransactions.setLayoutManager(
                new LinearLayoutManager(this));
        recyclerTransactions.setAdapter(transactionAdapter);
        recyclerTransactions.setNestedScrollingEnabled(false);
    }

    // ══════════ خيارات المعاملة ══════════
    private void showTransactionOptions(Transaction transaction) {
        new AlertDialog.Builder(this)
                .setTitle(transaction.getType() == TransactionType.DEBT
                        ? "دين" : "دفعة")
                .setItems(new String[]{"تعديل", "حذف"},
                        (dialog, which) -> {
                            if (which == 0) {
                                showEditTransactionDialog(transaction);
                            } else {
                                showDeleteTransactionDialog(transaction);
                            }
                        })
                .show();
    }

    private void showEditTransactionDialog(Transaction transaction) {
        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_quick_transaction, null);

        TextView textTitle = view.findViewById(R.id.text_dialog_title);
        EditText editAmount = view.findViewById(R.id.edit_amount);
        EditText editNote = view.findViewById(R.id.edit_note);
        View btnCancel = view.findViewById(R.id.btn_cancel);
        View btnSave = view.findViewById(R.id.btn_save);

        if (editAmount == null) return;

        if (textTitle != null) {
            textTitle.setText("تعديل المعاملة");
        }

        editAmount.setText(String.valueOf(transaction.getAmount()));
        if (editNote != null && transaction.getNote() != null) {
            editNote.setText(transaction.getNote());
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String amountStr = editAmount.getText() != null
                        ? editAmount.getText().toString().trim() : "";
                String note = editNote != null
                        && editNote.getText() != null
                        ? editNote.getText().toString().trim() : "";

                try {
                    double amount = Double.parseDouble(amountStr);
                    if (amount <= 0) return;

                    transaction.setAmount(amount);
                    transaction.setNote(
                            note.isEmpty() ? null : note);

                    AppDatabase.databaseWriteExecutor.execute(() ->
                            AppDatabase.getInstance(getApplication())
                                    .transactionDao()
                                    .update(transaction));

                    Toast.makeText(this, "تم التعديل ✅",
                            Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "أدخل مبلغ صحيح",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        dialog.show();
    }

    private void showDeleteTransactionDialog(Transaction transaction) {
        new AlertDialog.Builder(this)
                .setTitle("حذف المعاملة")
                .setMessage("هل تريد حذف هذه المعاملة؟")
                .setPositiveButton("حذف", (d, w) -> {
                    viewModel.deleteTransaction(transaction.getId());
                    Toast.makeText(this, "تم الحذف",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    // ══════════ الأزرار ══════════
    private void setupButtons() {
        findViewById(R.id.btn_quick_debt).setOnClickListener(v -> {
            Intent intent = new Intent(this,
                    AddTransactionActivity.class);
            intent.putExtra(AddTransactionActivity.EXTRA_CUSTOMER_ID,
                    customerId);
            intent.putExtra(
                    AddTransactionActivity.EXTRA_TRANSACTION_TYPE,
                    TransactionType.DEBT.name());
            startActivity(intent);
        });

        findViewById(R.id.btn_quick_payment).setOnClickListener(v -> {
            Intent intent = new Intent(this,
                    AddTransactionActivity.class);
            intent.putExtra(AddTransactionActivity.EXTRA_CUSTOMER_ID,
                    customerId);
            intent.putExtra(
                    AddTransactionActivity.EXTRA_TRANSACTION_TYPE,
                    TransactionType.PAYMENT.name());
            startActivity(intent);
        });

        findViewById(R.id.btn_share_statement).setOnClickListener(v ->
                shareStatement());

        findViewById(R.id.btn_show_qr).setOnClickListener(v ->
                showQrCode());

        findViewById(R.id.btn_scan_qr).setOnClickListener(v ->
                scanQrCode());
    }

    // ══════════ QR ══════════
    private void showQrCode() {
        if (currentCustomer == null) return;

        String qrContent = "balancex://customer/" + customerId;
        Bitmap qrBitmap = QrCodeGenerator.generate(qrContent, 600);

        if (qrBitmap == null) {
            Toast.makeText(this, "فشل توليد الـ QR Code",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_qr_code, null);

        ImageView imageQr = dialogView.findViewById(R.id.image_qr);
        TextView textName =
                dialogView.findViewById(R.id.text_customer_name);
        TextView textPhone =
                dialogView.findViewById(R.id.text_customer_phone);

        imageQr.setImageBitmap(qrBitmap);
        textName.setText(currentCustomer.getName());
        if (currentCustomer.getPhone() != null) {
            textPhone.setText(currentCustomer.getPhone());
            textPhone.setVisibility(View.VISIBLE);
        }

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("مشاركة",
                        (d, w) -> shareQrCode(qrBitmap))
                .setNegativeButton("إغلاق", null)
                .show();
    }

    private void shareQrCode(Bitmap bitmap) {
        Uri uri = QrCodeGenerator.saveBitmapAndGetUri(this, bitmap,
                "QR_" + currentCustomer.getName());
        if (uri == null) {
            Toast.makeText(this, "فشل مشاركة الـ QR",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("image/png");
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.putExtra(Intent.EXTRA_TEXT,
                "QR Code للعميل: " + currentCustomer.getName());
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent,
                "مشاركة QR Code"));
    }

    private final androidx.activity.result.ActivityResultLauncher<ScanOptions>
            scanLauncher = registerForActivityResult(
            new ScanContract(), result -> {
                if (result.getContents() != null) {
                    String content = result.getContents();
                    if (content.startsWith("balancex://customer/")) {
                        String idStr = content.replace(
                                "balancex://customer/", "");
                        try {
                            long scannedId = Long.parseLong(idStr);
                            Intent intent = new Intent(this,
                                    AddTransactionActivity.class);
                            intent.putExtra(
                                    AddTransactionActivity.EXTRA_CUSTOMER_ID,
                                    scannedId);
                            startActivity(intent);
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "QR غير صالح",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

    private void scanQrCode() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("صوّر الـ QR Code للعميل");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        scanLauncher.launch(options);
    }

    private void loadItemsThenOpen() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            items = AppDatabase.getInstance(getApplication())
                    .itemDao().getAllItemsSync();
        });
    }

    private void shareStatement() {
        if (currentCustomer == null) return;
        Intent intent = new Intent(this,
                CustomerStatementActivity.class);
        intent.putExtra(
                CustomerStatementActivity.EXTRA_CUSTOMER_ID,
                customerId);
        startActivity(intent);
    }

    // ══════════ المراقبة ══════════
    private void observeViewModel() {
        viewModel.getCustomerWithBalance().observe(this, cwb -> {
            if (cwb == null) return;
            currentCustomer = cwb.getCustomer();

            String name = currentCustomer.getName();
            textAvatar.setText(name.isEmpty() ? "?"
                    : String.valueOf(name.charAt(0)));
            textCustomerName.setText(name);

            if (currentCustomer.hasPhoneNumber()) {
                textCustomerPhone.setText(currentCustomer.getPhone());
                textCustomerPhone.setVisibility(View.VISIBLE);
                updateContactButtonsVisibility(true);
            } else {
                textCustomerPhone.setVisibility(View.GONE);
                updateContactButtonsVisibility(false);
            }

            double balance = cwb.getBalance();
            textBalance.setText(
                    CurrencyFormatter.format(Math.abs(balance)));

            if (balance > 0) {
                textBalance.setTextColor(
                        getColor(R.color.color_debt));
                textBalanceStatusLabel.setText("عليه دين");
            } else if (balance < 0) {
                textBalance.setTextColor(
                        getColor(R.color.color_payment));
                textBalanceStatusLabel.setText("له رصيد");
            } else {
                textBalance.setTextColor(
                        getColor(R.color.brand_gold));
                textBalanceStatusLabel.setText("مسدد ✅");
            }
        });

        viewModel.getTransactions().observe(this, transactions -> {
            transactionAdapter.submitList(transactions);
            boolean isEmpty = transactions == null
                    || transactions.isEmpty();
            textEmptyState.setVisibility(
                    isEmpty ? View.VISIBLE : View.GONE);
            recyclerTransactions.setVisibility(
                    isEmpty ? View.GONE : View.VISIBLE);
        });
    }

    // ══════════ واتساب / SMS ══════════
    private void updateContactButtonsVisibility(boolean show) {
        layoutContactButtons.setVisibility(
                show ? View.VISIBLE : View.GONE);

        if (show && currentCustomer != null) {
            String phone = currentCustomer.getPhone();
            String shopName = BalanceXApp.getShopName(this);

            findViewById(R.id.btn_whatsapp).setOnClickListener(v -> {
                String message = buildStatementMessage(shopName);

                String url = "https://wa.me/970"
                        + phone.replaceAll("[^0-9]", "")
                        .replaceFirst("^0", "")
                        + "?text=" + Uri.encode(message);
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse(url)));
            });

            findViewById(R.id.btn_sms).setOnClickListener(v -> {
                String message = buildStatementMessage(shopName);

                Intent smsIntent = new Intent(Intent.ACTION_SENDTO,
                        Uri.parse("smsto:" + phone));
                smsIntent.putExtra("sms_body", message);
                startActivity(smsIntent);
            });
        }
    }

    /** يبني نص الرسالة الموحّد حسب حالة العميل الحالية */
    private String buildStatementMessage(String shopName) {
        double balance = viewModel.getCustomerWithBalance()
                .getValue() != null
                ? viewModel.getCustomerWithBalance()
                .getValue().getBalance() : 0;

        String status;
        if (balance > 0) {
            status = "💳 المستحق: "
                    + CurrencyFormatter.format(balance);
        } else if (balance < 0) {
            status = "💰 رصيدكم المتوفر: "
                    + CurrencyFormatter.format(Math.abs(balance));
        } else {
            status = "✅ حسابكم مسدد بالكامل";
        }

        return "🌙 السلام عليكم " + currentCustomer.getName()
                + "\n\n"
                + "كشف حسابكم لدى *" + shopName + "*:\n"
                + status + "\n\n"
                + "شكراً لثقتكم 🙏";
    }
}
