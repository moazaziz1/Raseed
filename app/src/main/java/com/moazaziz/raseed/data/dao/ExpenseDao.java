package com.moazaziz.raseed.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.moazaziz.raseed.data.model.Expense;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    long insert(Expense expense);

    @Update
    void update(Expense expense);

    @Delete
    void delete(Expense expense);

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    LiveData<List<Expense>> getAllExpenses();

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    List<Expense> getAllExpensesSync();

    @Query("SELECT * FROM expenses WHERE date BETWEEN :start AND :end " +
            "ORDER BY date DESC")
    LiveData<List<Expense>> getExpensesBetween(long start, long end);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses " +
            "WHERE date BETWEEN :start AND :end")
    LiveData<Double> getTotalExpensesBetween(long start, long end);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses " +
            "WHERE date BETWEEN :start AND :end")
    double getTotalExpensesBetweenSync(long start, long end);

    @Query("DELETE FROM expenses")
    void deleteAll();
}
