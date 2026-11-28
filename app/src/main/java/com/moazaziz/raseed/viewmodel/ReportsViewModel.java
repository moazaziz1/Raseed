package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.moazaziz.raseed.data.model.TransactionWithCustomerName;
import com.moazaziz.raseed.data.repository.TransactionRepository;

import java.util.Calendar;
import java.util.List;

public class ReportsViewModel extends AndroidViewModel {

    private final TransactionRepository repository;

    // اليوم المختار بالأرشيف
    private final MutableLiveData<Long[]> selectedDayRange = new MutableLiveData<>();

    // معاملات اليوم المختار
    public final LiveData<List<TransactionWithCustomerName>> selectedDayTransactions;
    public final LiveData<Double> selectedDayDebt;
    public final LiveData<Double> selectedDayPayments;

    // أيام موجود فيها معاملات
    public final LiveData<List<String>> transactionDays;

    // اليوم الحالي
    private final LiveData<List<TransactionWithCustomerName>> todayTransactions;
    private final LiveData<Double> todayDebt;
    private final LiveData<Double> todayPayments;

    public ReportsViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);

        transactionDays = repository.getDistinctTransactionDays();

        long[] today = getTodayRange();
        todayTransactions = repository.getTransactionsWithNameBetween(
                today[0], today[1]);
        todayDebt = repository.getTotalDebtBetween(today[0], today[1]);
        todayPayments = repository.getTotalPaymentsBetween(today[0], today[1]);

        selectedDayTransactions = Transformations.switchMap(selectedDayRange, range -> {
            if (range == null) return todayTransactions;
            return repository.getTransactionsWithNameBetween(range[0], range[1]);
        });

        selectedDayDebt = Transformations.switchMap(selectedDayRange, range -> {
            if (range == null) return todayDebt;
            return repository.getTotalDebtBetween(range[0], range[1]);
        });

        selectedDayPayments = Transformations.switchMap(selectedDayRange, range -> {
            if (range == null) return todayPayments;
            return repository.getTotalPaymentsBetween(range[0], range[1]);
        });

        // إجبار selectedDayRange ياخذ قيمة (null) فوراً — وإلا switchMap ما بيشتغل أبداً
        selectedDayRange.setValue(null);
    }

    public void selectDay(long startOfDay, long endOfDay) {
        selectedDayRange.setValue(new Long[]{startOfDay, endOfDay});
    }

    public void selectToday() {
        selectedDayRange.setValue(null);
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
}
