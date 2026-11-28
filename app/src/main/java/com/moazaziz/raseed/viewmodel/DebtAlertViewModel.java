package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;

import java.util.ArrayList;
import java.util.List;

public class DebtAlertViewModel extends AndroidViewModel {

    private static final long SEVEN_DAYS_MS = 7L * 24 * 60 * 60 * 1000;

    public DebtAlertViewModel(@NonNull Application application) {
        super(application);
    }

    public interface OnOverdueCustomersLoaded {
        void onLoaded(List<CustomerWithBalance> customers);
    }

    public void getOverdueCustomers(OnOverdueCustomersLoaded callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplication());

            List<CustomerWithBalance> allCustomers =
                    db.customerDao().getAllCustomersWithBalanceSync();

            if (allCustomers == null || allCustomers.isEmpty()) {
                callback.onLoaded(new ArrayList<>());
                return;
            }

            List<CustomerWithBalance> overdue = new ArrayList<>();
            long now = System.currentTimeMillis();

            for (CustomerWithBalance cwb : allCustomers) {
                if (cwb.getBalance() <= 0) continue;

                List<Transaction> transactions =
                        db.transactionDao()
                                .getTransactionsForCustomerSync(
                                        cwb.getCustomer().getId());

                if (transactions == null || transactions.isEmpty()) continue;

                for (Transaction t : transactions) {
                    if (t.getType() == TransactionType.DEBT && !t.isPaid()) {
                        long daysSince = now - t.getDate();
                        if (daysSince >= SEVEN_DAYS_MS) {
                            overdue.add(cwb);
                        }
                        break;
                    }
                }
            }

            callback.onLoaded(overdue);
        });
    }
}
