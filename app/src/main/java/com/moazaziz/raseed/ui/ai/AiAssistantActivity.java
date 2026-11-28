package com.moazaziz.raseed.ui.ai;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.BalanceXApp;
import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.utils.AiAssistantService;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class AiAssistantActivity extends AppCompatActivity {

    private RecyclerView recyclerMessages;
    private ChatAdapter chatAdapter;
    private EditText editQuestion;
    private ImageButton btnSend;
    private ProgressBar progressLoading;

    private AiAssistantService aiService;
    private String cachedContext = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_assistant);

        aiService = new AiAssistantService();

        bindViews();
        setupToolbar();
        setupRecyclerView();
        setupSendButton();
        loadContext();

        chatAdapter.addMessage(new ChatMessage(
                "أهلاً! أنا مساعدك الذكي. اسألني عن ديونك، عملائك، أو أي شي يخص حسابك 👋",
                false));
    }

    private void bindViews() {
        recyclerMessages = findViewById(R.id.recycler_messages);
        editQuestion = findViewById(R.id.edit_question);
        btnSend = findViewById(R.id.btn_send);
        progressLoading = findViewById(R.id.progress_loading);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        chatAdapter = new ChatAdapter();
        recyclerMessages.setLayoutManager(new LinearLayoutManager(this));
        recyclerMessages.setAdapter(chatAdapter);
    }

    private void setupSendButton() {
        btnSend.setOnClickListener(v -> sendQuestion());
    }

    /** يجهّز سياق شامل: صاحب المحل + كل عميل + آخر معاملات وبيعات + حسابات جاهزة */
    private void loadContext() {
        String shopName = BalanceXApp.getShopName(this);
        String adminName = BalanceXApp.getAdminName(this);
        String adminPhone = BalanceXApp.getAdminPhone(this);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);

            List<CustomerWithBalance> customers =
                    db.customerDao().getAllCustomersWithBalanceSync();

            List<com.moazaziz.raseed.data.model.Transaction>
                    allTransactionsFull = db.transactionDao()
                    .getAllTransactionsSync();
            List<com.moazaziz.raseed.data.model.Transaction>
                    allTransactions = allTransactionsFull.size() > 150
                    ? allTransactionsFull.subList(
                    allTransactionsFull.size() - 150,
                    allTransactionsFull.size())
                    : allTransactionsFull;

            List<com.moazaziz.raseed.data.model.Sale> allSalesFull =
                    db.saleDao().getAllSalesSync();
            List<com.moazaziz.raseed.data.model.Sale> allSales =
                    allSalesFull.size() > 150
                            ? allSalesFull.subList(
                            allSalesFull.size() - 150, allSalesFull.size())
                            : allSalesFull;

            List<com.moazaziz.raseed.data.model.Item> allItems =
                    db.itemDao().getAllItemsSync();

            StringBuilder sb = new StringBuilder();

            // ══ بيانات صاحب المحل ══
            sb.append("بيانات صاحب المحل:\n");
            sb.append("- اسم النشاط: ").append(shopName).append("\n");
            sb.append("- اسم صاحب الحساب: ")
                    .append(adminName.isEmpty() ? "غير محدد" : adminName)
                    .append("\n");
            sb.append("- رقم الجوال: ")
                    .append(adminPhone.isEmpty() ? "غير محدد" : adminPhone)
                    .append("\n\n");

            // ══ ملخص عام ══
            int totalCustomers = customers != null ? customers.size() : 0;
            int withDebt = 0;
            double totalDebt = 0;
            if (customers != null) {
                for (CustomerWithBalance c : customers) {
                    if (c.getBalance() > 0) {
                        withDebt++;
                        totalDebt += c.getBalance();
                    }
                }
            }
            sb.append("ملخص عام:\n");
            sb.append("- إجمالي عدد العملاء: ").append(totalCustomers)
                    .append("\n");
            sb.append("- عدد العملاء عليهم دين: ").append(withDebt)
                    .append("\n");
            sb.append("- إجمالي الديون المستحقة: ")
                    .append(CurrencyFormatter.format(totalDebt))
                    .append("\n\n");

            // ══ حسابات جاهزة مسبقاً (شهر/أسبوع) — الذكاء الاصطناعي ما يحسبها بنفسه ══
            long now = System.currentTimeMillis();
            long oneMonthAgo = now - (30L * 24 * 60 * 60 * 1000);
            long twoMonthsAgo = now - (60L * 24 * 60 * 60 * 1000);
            long oneWeekAgo = now - (7L * 24 * 60 * 60 * 1000);

            double paymentsLastMonth = 0;
            double paymentsLastTwoMonths = 0;
            double paymentsLastWeek = 0;
            double debtLastMonth = 0;

            for (com.moazaziz.raseed.data.model.Transaction t
                    : allTransactionsFull) {
                boolean isPayment = t.getType().name().equals("PAYMENT");
                boolean isDebt = t.getType().name().equals("DEBT");

                if (t.getDate() >= oneMonthAgo) {
                    if (isPayment) paymentsLastMonth += t.getAmount();
                    if (isDebt) debtLastMonth += t.getAmount();
                }
                if (t.getDate() >= twoMonthsAgo) {
                    if (isPayment) paymentsLastTwoMonths += t.getAmount();
                }
                if (t.getDate() >= oneWeekAgo) {
                    if (isPayment) paymentsLastWeek += t.getAmount();
                }
            }

            sb.append("حسابات محسوبة مسبقاً بدقة (استخدم هذه الأرقام "
                    + "مباشرة عند السؤال عنها، لا تحاول إعادة حسابها):\n");
            sb.append("- إجمالي الدفعات المستلمة آخر أسبوع: ")
                    .append(CurrencyFormatter.format(paymentsLastWeek))
                    .append("\n");
            sb.append("- إجمالي الدفعات المستلمة آخر شهر (30 يوم): ")
                    .append(CurrencyFormatter.format(paymentsLastMonth))
                    .append("\n");
            sb.append("- إجمالي الدفعات المستلمة آخر شهرين (60 يوم): ")
                    .append(CurrencyFormatter.format(
                            paymentsLastTwoMonths))
                    .append("\n");
            sb.append("- إجمالي الديون الجديدة المسجلة آخر شهر: ")
                    .append(CurrencyFormatter.format(debtLastMonth))
                    .append("\n\n");

            // ══ تفاصيل كل عميل ══
            sb.append("تفاصيل كل عميل:\n");
            if (customers != null) {
                for (CustomerWithBalance c : customers) {
                    double balance = c.getBalance();
                    String status;
                    if (balance > 0) {
                        status = "عليه دين "
                                + CurrencyFormatter.format(balance);
                    } else if (balance < 0) {
                        status = "له رصيد "
                                + CurrencyFormatter.format(
                                Math.abs(balance));
                    } else {
                        status = "حسابه مسدد";
                    }
                    sb.append("- ").append(c.getCustomer().getName())
                            .append(" (هاتف: ")
                            .append(c.getCustomer().hasPhoneNumber()
                                    ? c.getCustomer().getPhone()
                                    : "غير مسجل")
                            .append("): ").append(status).append("\n");
                }
            }
            sb.append("\n");

            // ══ آخر المعاملات بالتفصيل ══
            sb.append("سجل آخر المعاملات (دين/دفعة):\n");
            for (com.moazaziz.raseed.data.model.Transaction t
                    : allTransactions) {
                String customerName = findCustomerName(
                        customers, t.getCustomerId());
                sb.append("- [")
                        .append(DateUtils.formatDateOnly(t.getDate()))
                        .append("] ").append(customerName)
                        .append(" - ")
                        .append(t.getType().name().equals("DEBT")
                                ? "دين" : "دفعة")
                        .append(": ")
                        .append(CurrencyFormatter.format(t.getAmount()));
                if (t.getItemNameSnapshot() != null
                        && !t.getItemNameSnapshot().isEmpty()) {
                    sb.append(" (صنف: ")
                            .append(t.getItemNameSnapshot())
                            .append(")");
                }
                if (t.getNote() != null && !t.getNote().isEmpty()) {
                    sb.append(" (ملاحظة: ").append(t.getNote())
                            .append(")");
                }
                sb.append("\n");
            }
            sb.append("\n");

            // ══ آخر المبيعات بالتفصيل ══
            sb.append("سجل آخر المبيعات:\n");
            for (com.moazaziz.raseed.data.model.Sale s : allSales) {
                sb.append("- [")
                        .append(DateUtils.formatDateOnly(s.getDate()))
                        .append("] ").append(s.getProductName())
                        .append(" × ").append(s.getQuantity())
                        .append(" بسعر ")
                        .append(CurrencyFormatter.format(
                                s.getUnitPrice()))
                        .append(" = ")
                        .append(CurrencyFormatter.format(
                                s.getTotalPrice()))
                        .append(" (")
                        .append(s.getSaleType().name()
                                .equals("WHOLESALE") ? "جملة" : "مفرق")
                        .append(", ")
                        .append(s.getPaymentType().name()
                                .equals("CASH") ? "نقدي" : "دين")
                        .append(")");
                if (s.getCustomerNameSnapshot() != null
                        && !s.getCustomerNameSnapshot().isEmpty()) {
                    sb.append(" - العميل: ")
                            .append(s.getCustomerNameSnapshot());
                }
                sb.append("\n");
            }
            sb.append("\n");

            // ══ قائمة الأصناف ══
            sb.append("قائمة الأصناف المسجلة:\n");
            if (allItems != null) {
                for (com.moazaziz.raseed.data.model.Item item
                        : allItems) {
                    sb.append("- ").append(item.getName()).append("\n");
                }
            }

            cachedContext = sb.toString();
        });
    }

    /** يبحث عن اسم عميل من رقمه ضمن قائمة العملاء المحمّلة */
    private String findCustomerName(
            List<CustomerWithBalance> customers, long customerId) {
        if (customers == null) return "عميل غير معروف";
        for (CustomerWithBalance c : customers) {
            if (c.getCustomer().getId() == customerId) {
                return c.getCustomer().getName();
            }
        }
        return "عميل غير معروف";
    }

    private void sendQuestion() {
        String question = editQuestion.getText() != null
                ? editQuestion.getText().toString().trim() : "";

        if (question.isEmpty()) return;

        chatAdapter.addMessage(new ChatMessage(question, true));
        recyclerMessages.scrollToPosition(chatAdapter.getItemCount() - 1);
        editQuestion.setText("");

        progressLoading.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);

        aiService.ask(cachedContext, question,
                new AiAssistantService.OnResponseCallback() {
                    @Override
                    public void onSuccess(String response) {
                        runOnUiThread(() -> {
                            progressLoading.setVisibility(View.GONE);
                            btnSend.setEnabled(true);
                            chatAdapter.addMessage(
                                    new ChatMessage(response, false));
                            recyclerMessages.scrollToPosition(
                                    chatAdapter.getItemCount() - 1);
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> {
                            progressLoading.setVisibility(View.GONE);
                            btnSend.setEnabled(true);
                            Toast.makeText(AiAssistantActivity.this,
                                    "خطأ: " + message,
                                    Toast.LENGTH_LONG).show();
                        });
                    }
                });
    }
}
