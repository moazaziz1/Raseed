    package com.moazaziz.raseed.data.dao;
    
    import androidx.lifecycle.LiveData;
    import androidx.room.Dao;
    import androidx.room.Insert;
    import androidx.room.OnConflictStrategy;
    import androidx.room.Query;
    import androidx.room.Update;
    
    import com.moazaziz.raseed.data.model.Transaction;
    import com.moazaziz.raseed.data.model.TransactionWithCustomerName;
    
    import java.util.List;
    
    @Dao
    public interface TransactionDao {
    
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        long insert(Transaction transaction);
    
        @Update
        void update(Transaction transaction);
    
        @Query("UPDATE transactions SET is_paid = :isPaid WHERE id = :transactionId")
        void updatePaidStatus(long transactionId, boolean isPaid);
    
        @Query("DELETE FROM transactions WHERE id = :transactionId")
        void deleteById(long transactionId);
    
        @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
        LiveData<Transaction> getTransactionById(long transactionId);
    
        @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
        Transaction getTransactionByIdSync(long transactionId);
    
        @Query("SELECT * FROM transactions WHERE invoice_number = :invoiceNumber LIMIT 1")
        Transaction getTransactionByInvoiceNumber(String invoiceNumber);
    
        @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY date DESC")
        LiveData<List<Transaction>> getTransactionsForCustomer(long customerId);
    
        @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY date DESC")
        List<Transaction> getTransactionsForCustomerSync(long customerId);
    
        @Query("SELECT * FROM transactions ORDER BY date DESC LIMIT :limit")
        LiveData<List<Transaction>> getRecentTransactions(int limit);
    
        @Query("SELECT t.*, c.name AS customer_name " +
                "FROM transactions t " +
                "INNER JOIN customers c ON c.id = t.customerId " +
                "ORDER BY t.date DESC LIMIT :limit")
        LiveData<List<TransactionWithCustomerName>> getRecentTransactionsWithCustomerName(int limit);
    
        @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
        LiveData<List<Transaction>> getTransactionsBetween(long startDate, long endDate);
    
        @Query("SELECT t.*, c.name AS customer_name " +
                "FROM transactions t " +
                "INNER JOIN customers c ON c.id = t.customerId " +
                "WHERE t.date BETWEEN :startDate AND :endDate " +
                "ORDER BY t.date DESC")
        LiveData<List<TransactionWithCustomerName>> getTransactionsWithNameBetween(
                long startDate, long endDate);
    
        @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
                "WHERE type = 'PAYMENT' AND date BETWEEN :startDate AND :endDate")
        LiveData<Double> getTotalPaymentsBetween(long startDate, long endDate);
    
        @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
                "WHERE type = 'DEBT' AND date BETWEEN :startDate AND :endDate")
        LiveData<Double> getTotalDebtBetween(long startDate, long endDate);
    
        @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
                "WHERE type = 'PAYMENT' AND date BETWEEN :startDate AND :endDate")
        double getTotalPaymentsBetweenSync(long startDate, long endDate);
    
        @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
                "WHERE type = 'DEBT' AND date BETWEEN :startDate AND :endDate")
        double getTotalDebtBetweenSync(long startDate, long endDate);
    
        @Query("SELECT COUNT(*) FROM transactions")
        int getTransactionCountSync();
    
        @Query("SELECT DISTINCT strftime('%Y-%m-%d', date / 1000, 'unixepoch') AS day " +
                "FROM transactions " +
                "ORDER BY day DESC")
        LiveData<List<String>> getDistinctTransactionDays();
    
        @Query("SELECT * FROM transactions ORDER BY id ASC")
        List<Transaction> getAllTransactionsSync();
    
        @Query("DELETE FROM transactions")
        void deleteAll();
        @Query("DELETE FROM transactions WHERE customerId = :customerId")
        void deleteTransactionsForCustomer(long customerId);
        @Query("SELECT COALESCE(item_name_snapshot, 'بدون صنف') AS itemName, " +
                "COALESCE(SUM(amount), 0) AS total, COUNT(*) AS count " +
                "FROM transactions " +
                "WHERE date BETWEEN :start AND :end " +
                "GROUP BY itemName ORDER BY total DESC")
        LiveData<List<com.moazaziz.raseed.data.model.ItemTotal>>
        getItemTotalsBetween(long start, long end);
        @Query("SELECT COALESCE(item_name_snapshot, 'بدون صنف') AS itemName, " +
                "COALESCE(SUM(amount), 0) AS total, COUNT(*) AS count " +
                "FROM transactions " +
                "WHERE date BETWEEN :start AND :end AND type = :type " +
                "GROUP BY itemName ORDER BY total DESC")
        LiveData<List<com.moazaziz.raseed.data.model.ItemTotal>>
        getItemTotalsBetweenByType(long start, long end, String type);
    }
    
