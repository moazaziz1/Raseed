package com.moazaziz.raseed.ui.reports;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.ItemTotal;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ItemsReportActivity extends AppCompatActivity {

    private ItemsReportAdapter adapter;
    private RecyclerView recyclerItems;
    private TextView textEmptyState;
    private TextView textGrandTotal;
    private MaterialButtonToggleGroup togglePeriod;
    private MaterialButtonToggleGroup toggleType;

    private int currentPeriodId = -1;
    private String currentType = "DEBT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items_report);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerItems = findViewById(R.id.recycler_items);
        textEmptyState = findViewById(R.id.text_empty_state);
        textGrandTotal = findViewById(R.id.text_grand_total);
        togglePeriod = findViewById(R.id.toggle_period);
        toggleType = findViewById(R.id.toggle_type);

        adapter = new ItemsReportAdapter();
        recyclerItems.setLayoutManager(new LinearLayoutManager(this));
        recyclerItems.setAdapter(adapter);

        togglePeriod.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    currentPeriodId = checkedId;
                    loadReport();
                });

        toggleType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;
                    if (checkedId == R.id.btn_type_debt) {
                        currentType = "DEBT";
                    } else if (checkedId == R.id.btn_type_payment) {
                        currentType = "PAYMENT";
                    } else {
                        currentType = null; // الكل
                    }
                    loadReport();
                });

        // ضبط الحالة الابتدائية يدوياً قبل أي استدعاء تلقائي
        currentType = "DEBT";
        toggleType.check(R.id.btn_type_debt);
        currentPeriodId = R.id.btn_period_today;
        togglePeriod.check(R.id.btn_period_today);
        loadReport();
    }

    private void loadReport() {
        if (currentPeriodId == -1) return;

        long[] range = getRangeFor(currentPeriodId);
        AppDatabase db = AppDatabase.getInstance(this);

        if (currentType == null) {
            // الكل — دين + دفعة مع بعض
            db.transactionDao()
                    .getItemTotalsBetweenByType(range[0], range[1],
                            "DEBT")
                    .observe(this, debtItems ->
                            db.transactionDao()
                                    .getItemTotalsBetweenByType(
                                            range[0], range[1],
                                            "PAYMENT")
                                    .observe(this, paymentItems ->
                                            render(mergeLists(
                                                    debtItems,
                                                    paymentItems))));
        } else {
            db.transactionDao()
                    .getItemTotalsBetweenByType(
                            range[0], range[1], currentType)
                    .observe(this, this::render);
        }
    }

    private List<ItemTotal> mergeLists(List<ItemTotal> a,
                                       List<ItemTotal> b) {
        Map<String, ItemTotal> map = new LinkedHashMap<>();
        if (a != null) {
            for (ItemTotal item : a) {
                map.put(item.itemName, item);
            }
        }
        if (b != null) {
            for (ItemTotal item : b) {
                ItemTotal existing = map.get(item.itemName);
                if (existing != null) {
                    ItemTotal merged = new ItemTotal();
                    merged.itemName = item.itemName;
                    merged.total = existing.total + item.total;
                    merged.count = existing.count + item.count;
                    map.put(item.itemName, merged);
                } else {
                    map.put(item.itemName, item);
                }
            }
        }
        List<ItemTotal> result = new ArrayList<>(map.values());
        result.sort((x, y) -> Double.compare(y.total, x.total));
        return result;
    }

    private void render(List<ItemTotal> items) {
        adapter.submitList(items);

        boolean isEmpty = items == null || items.isEmpty();
        textEmptyState.setVisibility(
                isEmpty ? View.VISIBLE : View.GONE);
        recyclerItems.setVisibility(
                isEmpty ? View.GONE : View.VISIBLE);

        double grandTotal = 0;
        if (items != null) {
            for (ItemTotal item : items) grandTotal += item.total;
        }
        textGrandTotal.setText(CurrencyFormatter.format(grandTotal));
    }

    private long[] getRangeFor(int buttonId) {
        Calendar start = Calendar.getInstance();
        long endTime = System.currentTimeMillis();

        if (buttonId == R.id.btn_period_today) {
            start.set(Calendar.HOUR_OF_DAY, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
        } else if (buttonId == R.id.btn_period_week) {
            start.add(Calendar.DAY_OF_MONTH, -7);
        } else if (buttonId == R.id.btn_period_month) {
            start.add(Calendar.MONTH, -1);
        } else {
            start.set(2000, Calendar.JANUARY, 1);
        }

        return new long[]{start.getTimeInMillis(), endTime};
    }
}
