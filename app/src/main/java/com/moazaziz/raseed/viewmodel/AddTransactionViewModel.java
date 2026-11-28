package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;
import com.moazaziz.raseed.data.repository.CustomerRepository;
import com.moazaziz.raseed.data.repository.ItemRepository;
import com.moazaziz.raseed.data.repository.TransactionRepository;

import java.util.List;

public class AddTransactionViewModel extends AndroidViewModel {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final ItemRepository itemRepository;

    public AddTransactionViewModel(@NonNull Application application) {
        super(application);
        customerRepository = new CustomerRepository(application);
        transactionRepository = new TransactionRepository(application);
        itemRepository = new ItemRepository(application);
    }

    public LiveData<List<CustomerWithBalance>> searchCustomers(
            String query) {
        return customerRepository.searchCustomers(query);
    }

    public LiveData<List<CustomerWithBalance>> getAllCustomers() {
        return customerRepository.getAllCustomersWithBalance();
    }

    public LiveData<List<Item>> getAllItems() {
        return itemRepository.getAllItems();
    }

    public interface OnCustomerReadyCallback {
        void onReady(long customerId);
        void onError(String message);
    }

    public void createNewCustomer(String name, String phone,
                                  OnCustomerReadyCallback callback) {
        if (name == null || name.trim().isEmpty()) {
            callback.onError("اسم العميل مطلوب");
            return;
        }
        Customer customer = new Customer(name.trim(), phone,
                System.currentTimeMillis());
        customerRepository.insert(customer, callback::onReady);
    }

    public interface OnTransactionAddedCallback {
        void onAdded(String invoiceNumber);
        void onError(String message);
    }

    public void addTransaction(long customerId, double amount,
                               TransactionType type, String note,
                               Long itemId, String itemName,
                               OnTransactionAddedCallback callback) {
        addTransaction(customerId, amount, type, note,
                itemId, itemName, null, callback);
    }

    /** نسخة تدعم مسار صورة اختياري */
    public void addTransaction(long customerId, double amount,
                               TransactionType type, String note,
                               Long itemId, String itemName,
                               String imagePath,
                               OnTransactionAddedCallback callback) {
        if (amount <= 0) {
            callback.onError("المبلغ غير صالح");
            return;
        }
        transactionRepository.addTransaction(customerId, amount, type,
                note, itemId, itemName,
                new TransactionRepository.OnTransactionAddedCallback() {
                    @Override
                    public void onAdded(long newTransactionId,
                                        String invoiceNumber,
                                        double newBalance) {
                        // لو في صورة، حدّث المعاملة بمسارها
                        if (imagePath != null) {
                            AppDatabase.databaseWriteExecutor.execute(() -> {
                                Transaction t = AppDatabase
                                        .getInstance(getApplication())
                                        .transactionDao()
                                        .getTransactionByIdSync(
                                                newTransactionId);
                                if (t != null) {
                                    t.setImagePath(imagePath);
                                    AppDatabase.getInstance(
                                                    getApplication())
                                            .transactionDao()
                                            .update(t);
                                }
                            });
                        }
                        callback.onAdded(invoiceNumber);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
    }
}
