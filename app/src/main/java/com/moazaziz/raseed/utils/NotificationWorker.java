package com.moazaziz.raseed.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.moazaziz.raseed.data.dao.CustomerDao;
import com.moazaziz.raseed.data.dao.ExpenseDao;
import com.moazaziz.raseed.data.dao.ItemDao;
import com.moazaziz.raseed.data.dao.SaleDao;
import com.moazaziz.raseed.data.dao.TransactionDao;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.data.model.Expense;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;

import java.util.Calendar;
import java.util.List;

public class NotificationWorker extends Worker {

    private static final long SEVEN_DAYS_MS = 7L * 24 * 60 * 60 * 1000;

    public NotificationWorker(@NonNull Context context,
                              @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(context);

        NotificationHelper.createNotificationChannels(context);

        checkDebtsAndDailySummary(context, db);
        checkFullDailySummary(context, db);
        checkLowStock(context, db);
        checkWeeklyProfitSummary(context, db);

        return Result.success();
    }

    // ══════════ 1 + 2. الديون المتأخرة + الملخص اليومي البسيط ══════════
    private void checkDebtsAndDailySummary(Context context, AppDatabase db) {
        CustomerDao customerDao = db.customerDao();
        TransactionDao transactionDao = db.transactionDao();

        List<CustomerWithBalance> customers =
                customerDao.getAllCustomersWithBalanceSync();

        if (customers == null || customers.isEmpty()) return;

        int customersWithDebt = 0;
        double totalDebt = 0;
        long now = System.currentTimeMillis();

        for (CustomerWithBalance cwb : customers) {
            if (cwb.getBalance() <= 0) continue;

            customersWithDebt++;
            totalDebt += cwb.getBalance();

            List<Transaction> transactions = transactionDao
                    .getTransactionsForCustomerSync(cwb.getCustomer().getId());

            if (transactions == null || transactions.isEmpty()) continue;

            for (Transaction t : transactions) {
                if (t.getType() == TransactionType.DEBT && !t.isPaid()) {
                    long daysSinceMs = now - t.getDate();
                    if (daysSinceMs >= SEVEN_DAYS_MS) {
                        int daysSince = (int) (daysSinceMs / (24 * 60 * 60 * 1000));
                        NotificationHelper.showDebtReminder(
                                context,
                                cwb.getCustomer().getName(),
                                cwb.getBalance(),
                                daysSince
                        );
                    }
                    break;
                }
            }
        }
    }

    // ══════════ 3. ملخص اليوم الشامل (دخل/مصروف/ربح) ══════════
    private void checkFullDailySummary(Context context, AppDatabase db) {
        long[] todayRange = getTodayRange();

        SaleDao saleDao = db.saleDao();
        TransactionDao transactionDao = db.transactionDao();
        ExpenseDao expenseDao = db.expenseDao();

        double salesTotal = safeSum(saleDao.getAllSalesSync(),
                todayRange, s -> s.getDate(), s -> s.getTotalPrice());

        double paymentsTotal = transactionDao
                .getTotalPaymentsBetweenSync(todayRange[0], todayRange[1]);

        double expensesTotal = 0;
        List<Expense> expenses = expenseDao.getAllExpensesSync();
        if (expenses != null) {
            for (Expense e : expenses) {
                if (e.getDate() >= todayRange[0] && e.getDate() <= todayRange[1]) {
                    expensesTotal += e.getAmount();
                }
            }
        }

        double income = salesTotal + paymentsTotal;
        double netProfit = income - expensesTotal;

        if (income > 0 || expensesTotal > 0) {
            NotificationHelper.showFullDailySummary(
                    context, income, expensesTotal, netProfit);
        }
    }

    // ══════════ 4. تنبيه مخزون منخفض ══════════
    private void checkLowStock(Context context, AppDatabase db) {
        ItemDao itemDao = db.itemDao();
        List<Item> allItems = itemDao.getAllItemsSync();

        if (allItems == null) return;

        for (Item item : allItems) {
            if (item.isTrackStock() && item.isLowStock()) {
                NotificationHelper.showLowStockAlert(
                        context, item.getName(), item.getQuantity());
            }
        }
    }

    // ══════════ 5. ملخص أسبوعي للأرباح (يعمل بس يوم الجمعة) ══════════
    private void checkWeeklyProfitSummary(Context context, AppDatabase db) {
        Calendar now = Calendar.getInstance();
        if (now.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY) return;

        long[] thisWeek = getLastNDaysRange(7);
        long[] lastWeek = getLastNDaysRangeOffset(7, 7);

        SaleDao saleDao = db.saleDao();
        TransactionDao transactionDao = db.transactionDao();
        ExpenseDao expenseDao = db.expenseDao();

        double thisWeekProfit = calculateProfitForRange(
                saleDao, transactionDao, expenseDao, thisWeek);
        double lastWeekProfit = calculateProfitForRange(
                saleDao, transactionDao, expenseDao, lastWeek);

        NotificationHelper.showWeeklyProfitSummary(
                context, thisWeekProfit, lastWeekProfit);
    }

    private double calculateProfitForRange(SaleDao saleDao,
                                           TransactionDao transactionDao,
                                           ExpenseDao expenseDao,
                                           long[] range) {
        double salesTotal = safeSum(saleDao.getAllSalesSync(),
                range, s -> s.getDate(), s -> s.getTotalPrice());
        double paymentsTotal = transactionDao
                .getTotalPaymentsBetweenSync(range[0], range[1]);

        double expensesTotal = 0;
        List<Expense> expenses = expenseDao.getAllExpensesSync();
        if (expenses != null) {
            for (Expense e : expenses) {
                if (e.getDate() >= range[0] && e.getDate() <= range[1]) {
                    expensesTotal += e.getAmount();
                }
            }
        }

        return (salesTotal + paymentsTotal) - expensesTotal;
    }

    // ══════════ أدوات مساعدة ══════════
    private interface DateExtractor<T> { long getDate(T item); }
    private interface AmountExtractor<T> { double getAmount(T item); }

    private <T> double safeSum(List<T> list, long[] range,
                               DateExtractor<T> dateExtractor,
                               AmountExtractor<T> amountExtractor) {
        if (list == null) return 0;
        double total = 0;
        for (T item : list) {
            long date = dateExtractor.getDate(item);
            if (date >= range[0] && date <= range[1]) {
                total += amountExtractor.getAmount(item);
            }
        }
        return total;
    }

    private long[] getTodayRange() {
        Calendar start = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = Calendar.getInstance();
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);

        return new long[]{start.getTimeInMillis(), end.getTimeInMillis()};
    }

    private long[] getLastNDaysRange(int days) {
        long end = System.currentTimeMillis();
        long start = end - (days * 24L * 60 * 60 * 1000);
        return new long[]{start, end};
    }

    private long[] getLastNDaysRangeOffset(int days, int offsetDays) {
        long end = System.currentTimeMillis() - (offsetDays * 24L * 60 * 60 * 1000);
        long start = end - (days * 24L * 60 * 60 * 1000);
        return new long[]{start, end};
    }
}
