package com.moazaziz.raseed.ui.invoice;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;
import com.moazaziz.raseed.utils.PDFGenerator;
import com.moazaziz.raseed.utils.QRGenerator;
import com.moazaziz.raseed.viewmodel.InvoiceViewModel;
import com.google.android.material.appbar.MaterialToolbar;

import java.io.File;

/**
 * شاشة عرض فاتورة معاملة واحدة، مع إمكانية تصديرها كـ PDF ومشاركتها
 * عبر واتساب أو أي تطبيق آخر يدعم مشاركة الملفات.
 */
public class InvoiceActivity extends AppCompatActivity {

    public static final String EXTRA_TRANSACTION_ID = "extra_transaction_id";

    private InvoiceViewModel viewModel;

    private TextView textInvoiceNumber;
    private TextView textCustomerName;
    private TextView textCustomerPhone;
    private TextView textDate;
    private TextView textTypeLabel;
    private TextView textAmount;
    private TextView textBalanceAfter;
    private ImageView imageQrCode;
    private Button btnExportPdf;
    private Button btnShare;

    private Customer currentCustomer;
    private Transaction currentTransaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice);

        long transactionId = getIntent().getLongExtra(EXTRA_TRANSACTION_ID, -1);
        if (transactionId == -1) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(
                this,
                new InvoiceViewModel.Factory(getApplication(), transactionId)
        ).get(InvoiceViewModel.class);

        setupToolbar();
        bindViews();
        observeViewModel();
        setupActionButtons();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        textInvoiceNumber = findViewById(R.id.text_invoice_number);
        textCustomerName = findViewById(R.id.text_customer_name);
        textCustomerPhone = findViewById(R.id.text_customer_phone);
        textDate = findViewById(R.id.text_date);
        textTypeLabel = findViewById(R.id.text_type_label);
        textAmount = findViewById(R.id.text_amount);
        textBalanceAfter = findViewById(R.id.text_balance_after);
        imageQrCode = findViewById(R.id.image_qr_code);
        btnExportPdf = findViewById(R.id.btn_export_pdf);
        btnShare = findViewById(R.id.btn_share);
    }

    private void observeViewModel() {
        viewModel.getTransaction().observe(this, transaction -> {
            if (transaction == null) {
                return;
            }
            currentTransaction = transaction;
            bindTransaction(transaction);
        });

        viewModel.getCustomer().observe(this, customer -> {
            if (customer == null) {
                return;
            }
            currentCustomer = customer;
            bindCustomer(customer);
        });
    }

    private void bindTransaction(Transaction transaction) {
        boolean isDebt = transaction.getType() == TransactionType.DEBT;

        textInvoiceNumber.setText(transaction.getInvoiceNumber());
        textDate.setText(DateUtils.formatFull(transaction.getDate()));
        textTypeLabel.setText(isDebt ? R.string.transaction_type_debt : R.string.transaction_type_payment);

        int color = getColor(isDebt ? R.color.color_debt : R.color.color_payment);
        textAmount.setTextColor(color);
        textAmount.setText((isDebt ? "+" : "-") + CurrencyFormatter.format(transaction.getAmount()));

        textBalanceAfter.setText(CurrencyFormatter.format(transaction.getBalanceAfter()));

        String qrContent = QRGenerator.buildInvoiceQrContent(transaction);
        Bitmap qrBitmap = QRGenerator.generate(qrContent, 600);
        if (qrBitmap != null) {
            imageQrCode.setImageBitmap(qrBitmap);
        }
    }

    private void bindCustomer(Customer customer) {
        textCustomerName.setText(customer.getName());
        if (customer.hasPhoneNumber()) {
            textCustomerPhone.setText(customer.getPhone());
        } else {
            textCustomerPhone.setText("");
        }
    }

    private void setupActionButtons() {
        btnExportPdf.setOnClickListener(v -> exportPdf(false));
        btnShare.setOnClickListener(v -> exportPdf(true));
    }

    /**
     * يولّد ملف PDF على خيط خلفي (background thread) لأن الرسم على
     * Canvas وكتابة الملف عمليتان قد تستغرقان وقتاً، ولا يجب تنفيذهما
     * على الـ Main Thread.
     */
    private void exportPdf(boolean shareAfterExport) {
        if (currentCustomer == null || currentTransaction == null) {
            Toast.makeText(this, R.string.invoice_not_found, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.invoice_generating, Toast.LENGTH_SHORT).show();

        AppDatabase.databaseWriteExecutor.execute(() ->
                PDFGenerator.generateInvoice(this, currentCustomer, currentTransaction,
                        new PDFGenerator.OnPdfGeneratedCallback() {
                            @Override
                            public void onSuccess(File pdfFile) {
                                runOnUiThread(() -> {
                                    if (shareAfterExport) {
                                        sharePdf(pdfFile);
                                    } else {
                                        Toast.makeText(InvoiceActivity.this,
                                                pdfFile.getName(), Toast.LENGTH_LONG).show();
                                    }
                                });
                            }

                            @Override
                            public void onError(String message) {
                                runOnUiThread(() ->
                                        Toast.makeText(InvoiceActivity.this,
                                                R.string.invoice_pdf_error, Toast.LENGTH_SHORT).show()
                                );
                            }
                        })
        );
    }

    private void sharePdf(File pdfFile) {
        Uri uri = PDFGenerator.getShareableUri(this, pdfFile);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivity(Intent.createChooser(shareIntent, getString(R.string.invoice_share)));
    }
}
