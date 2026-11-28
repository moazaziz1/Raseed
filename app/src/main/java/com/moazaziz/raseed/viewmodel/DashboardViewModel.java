package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.data.model.TransactionWithCustomerName;
import com.moazaziz.raseed.data.repository.CustomerRepository;
import com.moazaziz.raseed.data.repository.TransactionRepository;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardViewModel extends AndroidViewModel {

    private static final int RECENT_TRANSACTIONS_LIMIT = 15;

    private final LiveData<Double> totalActiveDebt;
    private final LiveData<Integer> customersWithDebtCount;
    private final LiveData<List<TransactionWithCustomerName>> recentTransactions;

    // إجمالي كل المعاملات (دين + دفعة) لليوم والأسبوع والشهر
    private final MediatorLiveData<Double> totalCollectedToday =
            new MediatorLiveData<>();
    private final MediatorLiveData<Double> totalCollectedThisWeek =
            new MediatorLiveData<>();
    private final MediatorLiveData<Double> totalCollectedThisMonth =
            new MediatorLiveData<>();

    private final LiveData<Double>[] last7DaysDebt;
    private final LiveData<Double>[] last7DaysPayment;

    private final MutableLiveData<String> topDebtCustomer =
            new MutableLiveData<>();
    private final MutableLiveData<Double> topDebtAmount =
            new MutableLiveData<>(0.0);
    private final MutableLiveData<String> topItem =
            new MutableLiveData<>();
    private final MutableLiveData<Integer> topItemCount =
            new MutableLiveData<>(0);
    private final MutableLiveData<Double> lastMonthPayments =
            new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> thisMonthPayments =
            new MutableLiveData<>(0.0);

    public DashboardViewModel(@NonNull Application application) {
        super(application);

        CustomerRepository customerRepository =
                new CustomerRepository(application);
        TransactionRepository transactionRepository =
                new TransactionRepository(application);

        totalActiveDebt = customerRepository.getTotalActiveDebt();
        customersWithDebtCount =
                customerRepository.getCustomersWithDebtCount();
        recentTransactions = transactionRepository
                .getRecentTransactionsWithCustomerName(
                        RECENT_TRANSACTIONS_LIMIT);

        long now = System.currentTimeMillis();
        long todayStart = startOfToday();
        long weekStart = startOfThisWeek();
        long monthStart = startOfThisMonth();

        // اليوم — دين + دفعة
        LiveData<Double> debtToday = transactionRepository
                .getTotalDebtBetween(todayStart, now);
        LiveData<Double> paymentToday = transactionRepository
                .getTotalPaymentsBetween(todayStart, now);
        combineLiveData(totalCollectedToday, debtToday, paymentToday);

        // الأسبوع — دين + دفعة
        LiveData<Double> debtWeek = transactionRepository
                .getTotalDebtBetween(weekStart, now);
        LiveData<Double> paymentWeek = transactionRepository
                .getTotalPaymentsBetween(weekStart, now);
        combineLiveData(totalCollectedThisWeek, debtWeek, paymentWeek);

        // الشهر — دين + دفعة
        LiveData<Double> debtMonth = transactionRepository
                .getTotalDebtBetween(monthStart, now);
        LiveData<Double> paymentMonth = transactionRepository
                .getTotalPaymentsBetween(monthStart, now);
        combineLiveData(totalCollectedThisMonth, debtMonth, paymentMonth);

        last7DaysDebt = new LiveData[7];
        last7DaysPayment = new LiveData[7];
        for (int i = 0; i < 7; i++) {
            long[] range = getDayRange(i);
            last7DaysDebt[i] = transactionRepository
                    .getTotalDebtBetween(range[0], range[1]);
            last7DaysPayment[i] = transactionRepository
                    .getTotalPaymentsBetween(range[0], range[1]);
        }

        loadExtraStats(application);
    }

    private void combineLiveData(MediatorLiveData<Double> result,
                                 LiveData<Double> debt,
                                 LiveData<Double> payment) {
        final Double[] values = {0.0, 0.0};

        result.addSource(debt, d -> {
            values[0] = d != null ? d : 0.0;
            result.setValue(values[0] + values[1]);
        });

        result.addSource(payment, p -> {
            values[1] = p != null ? p : 0.0;
            result.setValue(values[0] + values[1]);
        });
    }

    private void loadExtraStats(Application application) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(application);

            // أكثر عميل دين
            List<CustomerWithBalance> customers =
                    db.customerDao().getAllCustomersWithBalanceSync();
            if (customers != null && !customers.isEmpty()) {
                CustomerWithBalance top = customers.get(0);
                for (CustomerWithBalance c : customers) {
                    if (c.getBalance() > top.getBalance()) top = c;
                }
                if (top.getBalance() > 0) {
                    final String name = top.getCustomer().getName();
                    final double balance = top.getBalance();
                    topDebtCustomer.postValue(name);
                    topDebtAmount.postValue(balance);
                }
            }

            // أكثر صنف مطلوب
            List<Transaction> allTrans =
                    db.transactionDao().getAllTransactionsSync();
            if (allTrans != null && !allTrans.isEmpty()) {
                Map<String, Integer> itemCount = new HashMap<>();
                for (Transaction t : allTrans) {
                    if (t.getType() == TransactionType.DEBT
                            && t.getItemNameSnapshot() != null
                            && !t.getItemNameSnapshot().isEmpty()) {
                        String item = t.getItemNameSnapshot();
                        itemCount.put(item,
                                itemCount.getOrDefault(item, 0) + 1);
                    }
                }

                String bestItem = null;
                int bestCount = 0;
                for (Map.Entry<String, Integer> entry :
                        itemCount.entrySet()) {
                    if (entry.getValue() > bestCount) {
                        bestCount = entry.getValue();
                        bestItem = entry.getKey();
                    }
                }

                if (bestItem != null) {
                    topItem.postValue(bestItem);
                    topItemCount.postValue(bestCount);
                }
            }

            // مقارنة هاد الشهر مع الشهر اللي قبله
            long[] thisMonth = getThisMonthRange();
            long[] lastMonth = getLastMonthRange();

            double thisMonthTotal =
                    db.transactionDao().getTotalPaymentsBetweenSync(
                            thisMonth[0], thisMonth[1]);
            double lastMonthTotal =
                    db.transactionDao().getTotalPaymentsBetweenSync(
                            lastMonth[0], lastMonth[1]);

            thisMonthPayments.postValue(thisMonthTotal);
            lastMonthPayments.postValue(lastMonthTotal);
        });
    }

    public LiveData<Double> getTotalActiveDebt() {
        return totalActiveDebt;
    }

    public LiveData<Integer> getCustomersWithDebtCount() {
        return customersWithDebtCount;
    }

    public LiveData<List<TransactionWithCustomerName>> getRecentTransactions() {
        return recentTransactions;
    }

    public LiveData<Double> getTotalCollectedToday() {
        return totalCollectedToday;
    }

    public LiveData<Double> getTotalCollectedThisWeek() {
        return totalCollectedThisWeek;
    }

    public LiveData<Double> getTotalCollectedThisMonth() {
        return totalCollectedThisMonth;
    }

    public LiveData<Double>[] getLast7DaysDebt() {
        return last7DaysDebt;
    }

    public LiveData<Double>[] getLast7DaysPayment() {
        return last7DaysPayment;
    }

    public LiveData<String> getTopDebtCustomer() {
        return topDebtCustomer;
    }

    public LiveData<Double> getTopDebtAmount() {
        return topDebtAmount;
    }

    public LiveData<String> getTopItem() {
        return topItem;
    }

    public LiveData<Integer> getTopItemCount() {
        return topItemCount;
    }

    public LiveData<Double> getLastMonthPayments() {
        return lastMonthPayments;
    }

    public LiveData<Double> getThisMonthPayments() {
        return thisMonthPayments;
    }

    private long[] getDayRange(int daysAgo) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -daysAgo);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long end = cal.getTimeInMillis();

        return new long[]{start, end};
    }

    private long startOfToday() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private long startOfThisWeek() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK,
                calendar.getFirstDayOfWeek());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private long startOfThisMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private long[] getThisMonthRange() {
        Calendar start = Calendar.getInstance();
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = Calendar.getInstance();
        end.set(Calendar.DAY_OF_MONTH,
                end.getActualMaximum(Calendar.DAY_OF_MONTH));
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);

        return new long[]{start.getTimeInMillis(),
                end.getTimeInMillis()};
    }

    private long[] getLastMonthRange() {
        Calendar start = Calendar.getInstance();
        start.add(Calendar.MONTH, -1);
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = Calendar.getInstance();
        end.add(Calendar.MONTH, -1);
        end.set(Calendar.DAY_OF_MONTH,
                end.getActualMaximum(Calendar.DAY_OF_MONTH));
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);

        return new long[]{start.getTimeInMillis(),
                end.getTimeInMillis()};
    }
}
