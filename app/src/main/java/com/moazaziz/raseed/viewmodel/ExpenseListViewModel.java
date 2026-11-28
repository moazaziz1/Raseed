package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.moazaziz.raseed.data.model.Expense;
import com.moazaziz.raseed.data.repository.ExpenseRepository;

import java.util.List;

public class ExpenseListViewModel extends AndroidViewModel {

    private final ExpenseRepository repository;
    private final LiveData<List<Expense>> expenses;

    public ExpenseListViewModel(@NonNull Application application) {
        super(application);
        repository = new ExpenseRepository(application);
        expenses = repository.getAllExpenses();
    }

    public LiveData<List<Expense>> getExpenses() { return expenses; }

    public void addExpense(String title, double amount, String category,
                           String note) {
        Expense expense = new Expense(title, amount, category, note,
                System.currentTimeMillis());
        repository.insertExpense(expense);
    }

    public void updateExpense(Expense expense) {
        repository.updateExpense(expense);
    }

    public void deleteExpense(Expense expense) {
        repository.deleteExpense(expense);
    }
}
