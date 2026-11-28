package com.moazaziz.raseed.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.CustomerWithBalance;

import java.util.List;

@Dao
public interface CustomerDao {

    @Insert
    long insert(Customer customer);

    @Update
    void update(Customer customer);

    @Delete
    void delete(Customer customer);

    @Query("DELETE FROM customers")
    void deleteAll();

    @Query("SELECT * FROM customers WHERE id = :customerId LIMIT 1")
    Customer getCustomerByIdSync(long customerId);

    @Query("SELECT * FROM customers WHERE id = :customerId LIMIT 1")
    LiveData<Customer> getCustomerById(long customerId);

    @Query("SELECT * FROM customers ORDER BY name ASC")
    LiveData<List<Customer>> getAllCustomers();

    @Query("SELECT * FROM customers ORDER BY name ASC")
    List<Customer> getAllCustomersSync();

    @Query("SELECT * FROM customers ORDER BY name ASC")
    List<Customer> getAllCustomersSyncForBackup();

    @Query("SELECT * FROM customers WHERE name LIKE '%' || :query || '%' " +
            "OR phone LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<Customer>> searchCustomers(String query);

    @Query("SELECT c.*, " +
            "COALESCE((SELECT SUM(CASE WHEN t.type = 'DEBT' THEN t.amount " +
            "ELSE -t.amount END) FROM transactions t " +
            "WHERE t.customerId = c.id), 0) AS balance, " +
            "(SELECT i.name FROM transactions t " +
            "LEFT JOIN items i ON t.itemId = i.id " +
            "WHERE t.customerId = c.id ORDER BY t.date DESC LIMIT 1) " +
            "AS lastItemName, " +
            "(SELECT t.date FROM transactions t " +
            "WHERE t.customerId = c.id " +
            "ORDER BY t.date DESC LIMIT 1) AS lastTransactionDate " +
            "FROM customers c " +
            "WHERE c.name LIKE '%' || :query || '%' " +
            "OR c.phone LIKE '%' || :query || '%' " +
            "ORDER BY c.name ASC")
    LiveData<List<CustomerWithBalance>> searchCustomersWithBalance(String query);

    @Query("SELECT c.*, " +
            "COALESCE((SELECT SUM(CASE WHEN t.type = 'DEBT' THEN t.amount " +
            "ELSE -t.amount END) FROM transactions t " +
            "WHERE t.customerId = c.id), 0) AS balance, " +
            "(SELECT i.name FROM transactions t " +
            "LEFT JOIN items i ON t.itemId = i.id " +
            "WHERE t.customerId = c.id ORDER BY t.date DESC LIMIT 1) " +
            "AS lastItemName, " +
            "(SELECT t.date FROM transactions t " +
            "WHERE t.customerId = c.id " +
            "ORDER BY t.date DESC LIMIT 1) AS lastTransactionDate " +
            "FROM customers c ORDER BY c.name ASC")
    LiveData<List<CustomerWithBalance>> getAllCustomersWithBalance();

    @Query("SELECT c.*, " +
            "COALESCE((SELECT SUM(CASE WHEN t.type = 'DEBT' THEN t.amount " +
            "ELSE -t.amount END) FROM transactions t " +
            "WHERE t.customerId = c.id), 0) AS balance, " +
            "(SELECT i.name FROM transactions t " +
            "LEFT JOIN items i ON t.itemId = i.id " +
            "WHERE t.customerId = c.id ORDER BY t.date DESC LIMIT 1) " +
            "AS lastItemName, " +
            "(SELECT t.date FROM transactions t " +
            "WHERE t.customerId = c.id " +
            "ORDER BY t.date DESC LIMIT 1) AS lastTransactionDate " +
            "FROM customers c ORDER BY c.name ASC")
    List<CustomerWithBalance> getAllCustomersWithBalanceSync();

    @Query("SELECT c.*, " +
            "COALESCE((SELECT SUM(CASE WHEN t.type = 'DEBT' THEN t.amount " +
            "ELSE -t.amount END) FROM transactions t " +
            "WHERE t.customerId = c.id), 0) AS balance, " +
            "(SELECT i.name FROM transactions t " +
            "LEFT JOIN items i ON t.itemId = i.id " +
            "WHERE t.customerId = c.id ORDER BY t.date DESC LIMIT 1) " +
            "AS lastItemName, " +
            "(SELECT t.date FROM transactions t " +
            "WHERE t.customerId = c.id " +
            "ORDER BY t.date DESC LIMIT 1) AS lastTransactionDate " +
            "FROM customers c WHERE c.id = :customerId LIMIT 1")
    LiveData<CustomerWithBalance> getCustomerWithBalance(long customerId);

    @Query("SELECT phone FROM customers WHERE phone = :phone")
    String getByPhoneSync(String phone);

    @Query("SELECT * FROM customers WHERE phone = :phone LIMIT 1")
    Customer findByPhoneSync(String phone);
}
