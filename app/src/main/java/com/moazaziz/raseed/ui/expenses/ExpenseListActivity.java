package com.moazaziz.raseed.ui.expenses;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.moazaziz.raseed.R;

public class ExpenseListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_list);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new ExpenseListFragment())
                    .commit();
        }
    }
}
