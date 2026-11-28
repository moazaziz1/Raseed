package com.moazaziz.raseed.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.data.model.Sale;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.ui.customers.CustomerProfileActivity;
import com.moazaziz.raseed.ui.transaction.TransactionDetailActivity;
import com.moazaziz.raseed.utils.DateUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EditText editSearch;
    private RecyclerView recyclerResults;
    private TextView textEmptyState;
    private TextView textSearchHint;
    private SearchResultAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editSearch = findViewById(R.id.edit_search);
        recyclerResults = findViewById(R.id.recycler_results);
        textEmptyState = findViewById(R.id.text_empty_state);
        textSearchHint = findViewById(R.id.text_search_hint);

        adapter = new SearchResultAdapter(result -> {
            if (result.type == SearchResult.Type.CUSTOMER) {
                Intent intent = new Intent(this,
                        CustomerProfileActivity.class);
                intent.putExtra(CustomerProfileActivity.EXTRA_CUSTOMER_ID,
                        result.id);
                startActivity(intent);
            } else if (result.type == SearchResult.Type.TRANSACTION) {
                Intent intent = new Intent(this,
                        TransactionDetailActivity.class);
                intent.putExtra(
                        TransactionDetailActivity.EXTRA_TRANSACTION_ID,
                        result.id);
                startActivity(intent);
            }
        });

        recyclerResults.setLayoutManager(new LinearLayoutManager(this));
        recyclerResults.setAdapter(adapter);

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i,
                                          int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence s, int i,
                                      int i1, int i2) {
                String query = s.toString().trim();
                if (query.length() >= 2) {
                    search(query);
                } else {
                    adapter.submitList(new ArrayList<>());
                    textEmptyState.setVisibility(View.GONE);
                    textSearchHint.setVisibility(View.VISIBLE);
                    recyclerResults.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        editSearch.requestFocus();
    }

    private void search(String query) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            List<SearchResult> results = new ArrayList<>();
            String lowerQuery = query.toLowerCase();

            // البحث بالعملاء
            List<CustomerWithBalance> customers =
                    db.customerDao().getAllCustomersWithBalanceSync();
            if (customers != null) {
                for (CustomerWithBalance cwb : customers) {
                    Customer c = cwb.getCustomer();
                    boolean nameMatch = c.getName().toLowerCase()
                            .contains(lowerQuery);
                    boolean phoneMatch = c.getPhone() != null
                            && c.getPhone().contains(query);

                    if (nameMatch || phoneMatch) {
                        SearchResult result = new SearchResult();
                        result.type = SearchResult.Type.CUSTOMER;
                        result.id = c.getId();
                        result.title = c.getName();
                        result.subtitle = c.hasPhoneNumber()
                                ? c.getPhone() : "بدون رقم";
                        result.amount = cwb.getBalance();
                        result.isDebt = cwb.getBalance() > 0;
                        results.add(result);
                    }
                }
            }

            // البحث بالمعاملات
            List<Transaction> transactions =
                    db.transactionDao().getAllTransactionsSync();
            if (transactions != null) {
                for (Transaction t : transactions) {
                    boolean itemMatch = t.getItemNameSnapshot() != null
                            && t.getItemNameSnapshot().toLowerCase()
                            .contains(lowerQuery);
                    boolean noteMatch = t.getNote() != null
                            && t.getNote().toLowerCase()
                            .contains(lowerQuery);
                    boolean amountMatch = String.valueOf(t.getAmount())
                            .contains(query);
                    boolean invoiceMatch = t.getInvoiceNumber() != null
                            && t.getInvoiceNumber().toLowerCase()
                            .contains(lowerQuery);

                    if (itemMatch || noteMatch || amountMatch
                            || invoiceMatch) {
                        Customer customer = db.customerDao()
                                .getCustomerByIdSync(t.getCustomerId());
                        String customerName = customer != null
                                ? customer.getName() : "عميل محذوف";

                        SearchResult result = new SearchResult();
                        result.type = SearchResult.Type.TRANSACTION;
                        result.id = t.getId();
                        result.title = customerName;
                        result.subtitle =
                                (t.getItemNameSnapshot() != null
                                        && !t.getItemNameSnapshot().isEmpty()
                                        ? t.getItemNameSnapshot() + " · "
                                        : "")
                                        + DateUtils.formatDateOnly(
                                        t.getDate());
                        result.amount = t.getAmount();
                        result.isDebt =
                                t.getType() == TransactionType.DEBT;
                        results.add(result);
                    }
                }
            }

            // البحث بالمبيعات
            List<Sale> sales = db.saleDao().getAllSalesSync();
            if (sales != null) {
                for (Sale s : sales) {
                    boolean productMatch = s.getProductName()
                            .toLowerCase().contains(lowerQuery);
                    boolean customerMatch =
                            s.getCustomerNameSnapshot() != null
                                    && s.getCustomerNameSnapshot()
                                    .toLowerCase().contains(lowerQuery);
                    boolean amountMatch =
                            String.valueOf(s.getTotalPrice())
                                    .contains(query);

                    if (productMatch || customerMatch || amountMatch) {
                        SearchResult result = new SearchResult();
                        result.type = SearchResult.Type.SALE;
                        result.id = s.getId();
                        result.title = s.getProductName();
                        result.subtitle =
                                (s.getCustomerNameSnapshot() != null
                                        ? s.getCustomerNameSnapshot()
                                        + " · " : "")
                                        + DateUtils.formatDateOnly(
                                        s.getDate());
                        result.amount = s.getTotalPrice();
                        result.isDebt = false;
                        results.add(result);
                    }
                }
            }

            runOnUiThread(() -> {
                adapter.submitList(results);
                boolean isEmpty = results.isEmpty();
                textEmptyState.setVisibility(
                        isEmpty ? View.VISIBLE : View.GONE);
                textSearchHint.setVisibility(View.GONE);
                recyclerResults.setVisibility(
                        isEmpty ? View.GONE : View.VISIBLE);
            });
        });
    }
}
