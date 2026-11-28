package com.moazaziz.raseed.ui.invoice;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.ui.transaction.TransactionAdapter;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.PDFGenerator;
import com.moazaziz.raseed.viewmodel.CustomerProfileViewModel;
import com.google.android.material.appbar.MaterialToolbar;

import java.io.File;
import java.util.List;

public class CustomerStatementActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";

    private CustomerProfileViewModel viewModel;
    private TransactionAdapter transactionAdapter;

    private TextView textCustomerName;
    private TextView textCustomerPhone;
    private TextView textBalance;
    private TextView textBalanceStatus;
    private TextView textTransactionCount;
    private RecyclerView recyclerTransactions;
    private Button btnSharePdf;

    private long customerId;
    private Customer currentCustomer;
    private double currentBalance = 0;
    private List<Transaction> currentTransactions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_statement);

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
        observeViewModel();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        textCustomerName = findViewById(R.id.text_customer_name);
        textCustomerPhone = findViewById(R.id.text_customer_phone);
        textBalance = findViewById(R.id.text_balance);
        textBalanceStatus = findViewById(R.id.text_balance_status);
        textTransactionCount = findViewById(R.id.text_transaction_count);
        recyclerTransactions = findViewById(R.id.recycler_transactions);
        btnSharePdf = findViewById(R.id.btn_share_pdf);

        btnSharePdf.setOnClickListener(v -> sharePdf());
    }

    private void setupRecyclerView() {
        transactionAdapter = new TransactionAdapter(null);
        recyclerTransactions.setLayoutManager(
                new LinearLayoutManager(this));
        recyclerTransactions.setAdapter(transactionAdapter);
        recyclerTransactions.setNestedScrollingEnabled(false);
    }

    private void observeViewModel() {
        viewModel.getCustomerWithBalance().observe(this, cwb -> {
            if (cwb == null) return;

            currentCustomer = cwb.getCustomer();
            currentBalance = cwb.getBalance();

            textCustomerName.setText(currentCustomer.getName());

            if (currentCustomer.hasPhoneNumber()) {
                textCustomerPhone.setText(currentCustomer.getPhone());
                textCustomerPhone.setVisibility(View.VISIBLE);
            }

            textBalance.setText(
                    CurrencyFormatter.format(Math.abs(currentBalance)));

            if (currentBalance > 0) {
                textBalance.setTextColor(getColor(R.color.color_debt));
                textBalanceStatus.setText("مبلغ مستحق عليك");
            } else if (currentBalance < 0) {
                textBalance.setTextColor(getColor(R.color.color_payment));
                textBalanceStatus.setText("رصيد لصالحك");
            } else {
                textBalance.setTextColor(getColor(R.color.text_primary));
                textBalanceStatus.setText("مسدد ✅");
            }
        });

        viewModel.getTransactions().observe(this, transactions -> {
            if (transactions == null) return;
            currentTransactions = transactions;
            transactionAdapter.submitList(transactions);
            textTransactionCount.setText(
                    String.valueOf(transactions.size()));
        });
    }

    private void sharePdf() {
        if (currentCustomer == null || currentTransactions == null) {
            Toast.makeText(this, "لا توجد بيانات",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "جاري إنشاء PDF...",
                Toast.LENGTH_SHORT).show();

        AppDatabase.databaseWriteExecutor.execute(() ->
                PDFGenerator.generateCustomerStatement(
                        this,
                        currentCustomer,
                        currentTransactions,
                        currentBalance,
                        new PDFGenerator.OnPdfGeneratedCallback() {
                            @Override
                            public void onSuccess(File pdfFile) {
                                runOnUiThread(() -> {
                                    Uri uri = PDFGenerator.getShareableUri(
                                            CustomerStatementActivity.this,
                                            pdfFile);

                                    Intent shareIntent =
                                            new Intent(Intent.ACTION_SEND);
                                    shareIntent.setType("application/pdf");
                                    shareIntent.putExtra(
                                            Intent.EXTRA_STREAM, uri);
                                    shareIntent.putExtra(
                                            Intent.EXTRA_SUBJECT,
                                            "كشف حساب - "
                                                    + currentCustomer.getName());
                                    shareIntent.addFlags(
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    startActivity(Intent.createChooser(
                                            shareIntent,
                                            "مشاركة كشف الحساب"));
                                });
                            }

                            @Override
                            public void onError(String message) {
                                runOnUiThread(() ->
                                        Toast.makeText(
                                                CustomerStatementActivity.this,
                                                "فشل إنشاء PDF: " + message,
                                                Toast.LENGTH_SHORT).show());
                            }
                        }));
    }
}
