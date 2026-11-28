package com.moazaziz.raseed.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.moazaziz.raseed.data.model.Sale;

import java.util.List;

@Dao
public interface SaleDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Sale sale);

    @Update
    void update(Sale sale);

    @Delete
    void delete(Sale sale);

    @Query("SELECT * FROM sales ORDER BY date DESC")
    LiveData<List<Sale>> getAllSales();

    @Query("SELECT * FROM sales WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<Sale>> getSalesBetween(long startDate, long endDate);

    @Query("SELECT COALESCE(SUM(total_price), 0) FROM sales " +
            "WHERE date BETWEEN :startDate AND :endDate")
    LiveData<Double> getTotalSalesBetween(long startDate, long endDate);

    @Query("SELECT COALESCE(SUM(total_price), 0) FROM sales " +
            "WHERE sale_type = 'WHOLESALE' AND date BETWEEN :startDate AND :endDate")
    LiveData<Double> getTotalWholesaleBetween(long startDate, long endDate);

    @Query("SELECT COALESCE(SUM(total_price), 0) FROM sales " +
            "WHERE sale_type = 'RETAIL' AND date BETWEEN :startDate AND :endDate")
    LiveData<Double> getTotalRetailBetween(long startDate, long endDate);

    @Query("SELECT * FROM sales WHERE customerId = :customerId ORDER BY date DESC")
    LiveData<List<Sale>> getSalesForCustomer(long customerId);

    @Query("SELECT COUNT(*) FROM sales")
    int getSaleCountSync();

    @Query("SELECT * FROM sales ORDER BY id ASC")
    List<Sale> getAllSalesSync();

    @Query("DELETE FROM sales")
    void deleteAll();
}
