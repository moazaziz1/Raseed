package com.moazaziz.raseed.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.moazaziz.raseed.data.dao.ExpenseDao;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Expense;

import java.util.List;

public class ExpenseRepository {

    private final ExpenseDao expenseDao;

    public ExpenseRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.expenseDao = db.expenseDao();
    }

    public LiveData<List<Expense>> getAllExpenses() {
        return expenseDao.getAllExpenses();
    }

    public List<Expense> getAllExpensesSync() {
        return expenseDao.getAllExpensesSync();
    }

    public LiveData<Double> getTotalExpensesBetween(long start, long end) {
        return expenseDao.getTotalExpensesBetween(start, end);
    }

    public void insertExpense(Expense expense) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                expenseDao.insert(expense));
    }

    public void updateExpense(Expense expense) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                expenseDao.update(expense));
    }

    public void deleteExpense(Expense expense) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                expenseDao.delete(expense));
    }

    public void deleteAllForRestore() {
        expenseDao.deleteAll();
    }
}
