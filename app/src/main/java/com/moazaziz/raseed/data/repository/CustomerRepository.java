package com.moazaziz.raseed.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.moazaziz.raseed.data.dao.CustomerDao;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerRepository {

    private final CustomerDao customerDao;
    private final FirebaseFirestore firestore;
    private final Application application;

    public CustomerRepository(Application application) {
        this.application = application;
        AppDatabase db = AppDatabase.getInstance(application);
        this.customerDao = db.customerDao();
        this.firestore = FirebaseFirestore.getInstance();
    }

    public LiveData<List<CustomerWithBalance>> getAllCustomersWithBalance() {
        return customerDao.getAllCustomersWithBalance();
    }

    public List<CustomerWithBalance> getAllCustomersWithBalanceSync() {
        return customerDao.getAllCustomersWithBalanceSync();
    }

    public LiveData<Customer> getCustomerById(long customerId) {
        return customerDao.getCustomerById(customerId);
    }

    public LiveData<CustomerWithBalance> getCustomerWithBalance(long customerId) {
        return customerDao.getCustomerWithBalance(customerId);
    }

    public LiveData<List<CustomerWithBalance>> searchCustomers(String query) {
        return customerDao.searchCustomersWithBalance(query);
    }

    public LiveData<Integer> getCustomersWithDebtCount() {
        return Transformations.map(
                customerDao.getAllCustomersWithBalance(),
                list -> {
                    int count = 0;
                    if (list != null) {
                        for (CustomerWithBalance c : list) {
                            if (c.getBalance() > 0) count++;
                        }
                    }
                    return count;
                });
    }

    public LiveData<Double> getTotalActiveDebt() {
        return Transformations.map(
                customerDao.getAllCustomersWithBalance(),
                list -> {
                    double total = 0;
                    if (list != null) {
                        for (CustomerWithBalance c : list) {
                            if (c.getBalance() > 0) total += c.getBalance();
                        }
                    }
                    return total;
                });
    }

    public void insert(Customer customer, OnCustomerInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long newId = customerDao.insert(customer);
            if (callback != null) callback.onInserted(newId);

            uploadCustomerToFirestore(newId, customer);
        });
    }

    private void uploadCustomerToFirestore(long id, Customer customer) {
        Map<String, Object> data = new HashMap<>();
        data.put("localId", id);
        data.put("name", customer.getName());
        data.put("phone", customer.getPhone());
        data.put("createdAt", customer.getCreatedAt());

        firestore.collection("customers_test")
                .document(String.valueOf(id))
                .set(data)
                .addOnSuccessListener(unused -> showToast(
                        "☁️ تم الرفع للسحاب بنجاح"))
                .addOnFailureListener(e -> showToast(
                        "❌ فشل الرفع: " + e.getMessage()));
    }

    private void showToast(String message) {
        Handler mainHandler = new Handler(Looper.getMainLooper());
        mainHandler.post(() ->
                Toast.makeText(application, message,
                        Toast.LENGTH_LONG).show());
    }

    public void updateCustomer(Customer customer) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                customerDao.update(customer));
    }

    public void deleteCustomer(Customer customer) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                customerDao.delete(customer));
    }

    public List<Customer> getAllCustomersSyncForBackup() {
        return customerDao.getAllCustomersSync();
    }

    public void insertAllForRestore(List<Customer> customers) {
        for (Customer c : customers) {
            customerDao.insert(c);
        }
    }

    public void deleteAllForRestore() {
        customerDao.deleteAll();
    }

    public interface OnCustomerInsertedCallback {
        void onInserted(long newCustomerId);
    }
}
