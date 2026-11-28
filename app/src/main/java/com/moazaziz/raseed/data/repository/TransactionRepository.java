package com.moazaziz.raseed.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.moazaziz.raseed.data.dao.CustomerDao;
import com.moazaziz.raseed.data.dao.TransactionDao;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.data.model.TransactionWithCustomerName;

import java.util.List;
import java.util.Locale;

public class TransactionRepository {

    private final TransactionDao transactionDao;
    private final CustomerDao customerDao;

    public TransactionRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.transactionDao = db.transactionDao();
        this.customerDao = db.customerDao();
    }

    public LiveData<List<Transaction>> getTransactionsForCustomer(long customerId) {
        return transactionDao.getTransactionsForCustomer(customerId);
    }

    public LiveData<List<Transaction>> getRecentTransactions(int limit) {
        return transactionDao.getRecentTransactions(limit);
    }

    public LiveData<List<TransactionWithCustomerName>> getRecentTransactionsWithCustomerName(int limit) {
        return transactionDao.getRecentTransactionsWithCustomerName(limit);
    }

    public LiveData<List<Transaction>> getTransactionsBetween(long startDate, long endDate) {
        return transactionDao.getTransactionsBetween(startDate, endDate);
    }

    public LiveData<List<TransactionWithCustomerName>> getTransactionsWithNameBetween(
            long startDate, long endDate) {
        return transactionDao.getTransactionsWithNameBetween(startDate, endDate);
    }

    public LiveData<Double> getTotalPaymentsBetween(long startDate, long endDate) {
        return transactionDao.getTotalPaymentsBetween(startDate, endDate);
    }

    public LiveData<Double> getTotalDebtBetween(long startDate, long endDate) {
        return transactionDao.getTotalDebtBetween(startDate, endDate);
    }

    public LiveData<Transaction> getTransactionById(long transactionId) {
        return transactionDao.getTransactionById(transactionId);
    }

    public LiveData<List<String>> getDistinctTransactionDays() {
        return transactionDao.getDistinctTransactionDays();
    }

    public interface OnTransactionAddedCallback {
        void onAdded(long newTransactionId, String invoiceNumber, double newBalance);
        void onError(String message);
    }

    public void addTransaction(long customerId, double amount, TransactionType type,
                               String note, Long itemId, String itemNameSnapshot,
                               OnTransactionAddedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Customer customer = customerDao.getCustomerByIdSync(customerId);
            if (customer == null) {
                if (callback != null) callback.onError("العميل غير موجود");
                return;
            }

            double currentBalance = calculateCurrentBalanceSync(customerId);
            double signedAmount = (type == TransactionType.DEBT) ? amount : -amount;
            double newBalance = currentBalance + signedAmount;

            String invoiceNumber = generateNextInvoiceNumber();
            long now = System.currentTimeMillis();

            Transaction transaction = new Transaction(
                    customerId, amount, type, note, now, invoiceNumber, newBalance
            );
            transaction.setItemId(itemId);
            transaction.setItemNameSnapshot(itemNameSnapshot);

            long newId = transactionDao.insert(transaction);

            if (callback != null) callback.onAdded(newId, invoiceNumber, newBalance);
        });
    }

    public void addTransaction(long customerId, double amount, TransactionType type,
                               String note, OnTransactionAddedCallback callback) {
        addTransaction(customerId, amount, type, note, null, null, callback);
    }

    public void updatePaidStatus(long transactionId, boolean isPaid) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                transactionDao.updatePaidStatus(transactionId, isPaid)
        );
    }

    public void deleteTransaction(long transactionId) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                transactionDao.deleteById(transactionId)
        );
    }

    public void updateTransaction(Transaction transaction) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                transactionDao.update(transaction)
        );
    }

    private double calculateCurrentBalanceSync(long customerId) {
        List<Transaction> all = transactionDao.getTransactionsForCustomerSync(customerId);
        double balance = 0;
        for (Transaction t : all) {
            balance += t.getSignedAmount();
        }
        return balance;
    }

    private String generateNextInvoiceNumber() {
        int nextNumber = transactionDao.getTransactionCountSync() + 1;
        return String.format(Locale.US, "INV-%06d", nextNumber);
    }

    public List<Transaction> getAllTransactionsSyncForBackup() {
        return transactionDao.getAllTransactionsSync();
    }

    public void insertAllForRestore(List<Transaction> transactions) {
        for (Transaction t : transactions) {
            transactionDao.insert(t);
        }
    }

    public void deleteAllForRestore() {
        transactionDao.deleteAll();
    }
}
