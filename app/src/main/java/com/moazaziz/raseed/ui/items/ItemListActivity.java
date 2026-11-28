package com.moazaziz.raseed.ui.items;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.moazaziz.raseed.R;

public class ItemListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_list);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new ItemListFragment())
                    .commit();
        }
    }
}
