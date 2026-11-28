package com.moazaziz.raseed.ui.items;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.viewmodel.ItemListViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ItemListFragment extends Fragment {

    private static final String[] ICONS = {
            "🥤", "💧", "🧴", "🍶", "🫙", "🛒", "📦", "🍬",
            "🍪", "🥨", "🧇", "🥐", "🍕", "⚡", "🔋", "📱"
    };

    private ItemListViewModel viewModel;
    private ItemAdapter adapter;
    private String selectedIcon = ICONS[0];

    private RecyclerView recyclerItems;
    private View layoutEmptyState;
    private EditText editSearchItem;
    private TextView textItemsCount;

    private List<Item> allItems = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_item_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ItemListViewModel.class);

        setupToolbar(view);
        bindViews(view);
        setupRecyclerView();
        setupSearch();
        setupFab(view);
        observeViewModel();
    }

    private void setupToolbar(View view) {
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> requireActivity().onBackPressed());
    }

    private void bindViews(View view) {
        recyclerItems = view.findViewById(R.id.recycler_items);
        layoutEmptyState = view.findViewById(R.id.layout_empty_state);
        editSearchItem = view.findViewById(R.id.edit_search_item);
        textItemsCount = view.findViewById(R.id.text_items_count);
    }

    private void setupRecyclerView() {
        adapter = new ItemAdapter(
                item -> new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.items_delete_confirm_title)
                        .setMessage(R.string.items_delete_confirm_message)
                        .setPositiveButton(R.string.action_delete, (dialog, which) ->
                                viewModel.deleteItem(item))
                        .setNegativeButton(R.string.action_cancel, null)
                        .show(),
                item -> showEditItemDialog(item)
        );
        recyclerItems.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerItems.setAdapter(adapter);
        recyclerItems.setHasFixedSize(true);
    }

    private void setupSearch() {
        editSearchItem.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                filterItems(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterItems(String query) {
        if (query.trim().isEmpty()) {
            applySortedList(allItems);
            return;
        }

        List<Item> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase().trim();
        for (Item item : allItems) {
            if (item.getName().toLowerCase().contains(lowerQuery)) {
                filtered.add(item);
            }
        }
        applySortedList(filtered);
    }

    private void applySortedList(List<Item> items) {
        List<Item> sorted = new ArrayList<>(items);
        Collections.sort(sorted, Comparator.comparing(
                Item::getName, String.CASE_INSENSITIVE_ORDER));

        adapter.submitList(sorted);

        boolean isEmpty = sorted.isEmpty();
        layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerItems.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        textItemsCount.setText(sorted.size() + " صنف");
    }

    private void setupFab(View root) {
        FloatingActionButton fab = root.findViewById(R.id.fab_add_item);
        fab.setOnClickListener(v -> showAddItemDialog());
    }

    private void showAddItemDialog() {
        showItemDialog(null);
    }

    private void showEditItemDialog(Item item) {
        showItemDialog(item);
    }

    /** ديالوج موحّد للإضافة والتعديل. existingItem == null يعني إضافة جديدة */
    private void showItemDialog(@Nullable Item existingItem) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_item, null);

        TextView textTitle = dialogView.findViewById(R.id.text_dialog_title);
        TextInputLayout layoutName = dialogView.findViewById(R.id.layout_item_name);
        TextInputEditText editName = dialogView.findViewById(R.id.edit_item_name);
        LinearLayout layoutIcons = dialogView.findViewById(R.id.layout_icons);

        SwitchCompat switchTrackStock =
                dialogView.findViewById(R.id.switch_track_stock);
        View layoutStockFields =
                dialogView.findViewById(R.id.layout_stock_fields);
        TextInputEditText editQuantity =
                dialogView.findViewById(R.id.edit_quantity);
        TextInputEditText editLowStockThreshold =
                dialogView.findViewById(R.id.edit_low_stock_threshold);
        TextInputEditText editPurchasePrice =
                dialogView.findViewById(R.id.edit_purchase_price);
        TextInputEditText editSalePrice =
                dialogView.findViewById(R.id.edit_sale_price);

        boolean isEditMode = existingItem != null;
        textTitle.setText(isEditMode ? "تعديل الصنف" : getString(R.string.items_add_title));

        selectedIcon = isEditMode && existingItem.getIcon() != null
                ? existingItem.getIcon() : ICONS[0];

        if (isEditMode) {
            editName.setText(existingItem.getName());
            switchTrackStock.setChecked(existingItem.isTrackStock());
            layoutStockFields.setVisibility(
                    existingItem.isTrackStock() ? View.VISIBLE : View.GONE);
            editQuantity.setText(formatNumber(existingItem.getQuantity()));
            editLowStockThreshold.setText(
                    formatNumber(existingItem.getLowStockThreshold()));
            editPurchasePrice.setText(formatNumber(existingItem.getPurchasePrice()));
            editSalePrice.setText(formatNumber(existingItem.getSalePrice()));
        }

        switchTrackStock.setOnCheckedChangeListener(
                (CompoundButton buttonView, boolean isChecked) ->
                        layoutStockFields.setVisibility(
                                isChecked ? View.VISIBLE : View.GONE));

        TextView[] iconViews = new TextView[ICONS.length];

        for (int idx = 0; idx < ICONS.length; idx++) {
            final String icon = ICONS[idx];

            TextView iconView = new TextView(requireContext());
            int size = (int) (48 * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(4, 0, 4, 0);
            iconView.setLayoutParams(params);
            iconView.setGravity(android.view.Gravity.CENTER);
            iconView.setText(icon);
            iconView.setTextSize(22);
            iconView.setBackgroundResource(R.drawable.bg_icon_circle_light);

            if (icon.equals(selectedIcon)) {
                iconView.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.violet_accent));
            }

            iconViews[idx] = iconView;

            iconView.setOnClickListener(v -> {
                selectedIcon = icon;
                for (TextView iv : iconViews) {
                    iv.setBackgroundResource(R.drawable.bg_icon_circle_light);
                }
                iconView.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.violet_accent));
            });

            layoutIcons.addView(iconView);
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        Button btnSave = dialogView.findViewById(R.id.btn_save);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = editName.getText() != null
                    ? editName.getText().toString().trim() : "";

            if (name.isEmpty()) {
                layoutName.setError(getString(R.string.items_name_required_error));
                return;
            }

            boolean trackStock = switchTrackStock.isChecked();
            double quantity = parseOrZero(editQuantity);
            double threshold = parseOrZero(editLowStockThreshold);
            double purchasePrice = parseOrZero(editPurchasePrice);
            double salePrice = parseOrZero(editSalePrice);

            if (isEditMode) {
                existingItem.setName(name);
                existingItem.setIcon(selectedIcon);
                existingItem.setTrackStock(trackStock);
                existingItem.setQuantity(trackStock ? quantity : 0);
                existingItem.setLowStockThreshold(trackStock ? threshold : 0);
                existingItem.setPurchasePrice(trackStock ? purchasePrice : 0);
                existingItem.setSalePrice(trackStock ? salePrice : 0);
                viewModel.updateItem(existingItem);
            } else {
                Item newItem = new Item(name, selectedIcon, System.currentTimeMillis());
                newItem.setTrackStock(trackStock);
                newItem.setQuantity(trackStock ? quantity : 0);
                newItem.setLowStockThreshold(trackStock ? threshold : 0);
                newItem.setPurchasePrice(trackStock ? purchasePrice : 0);
                newItem.setSalePrice(trackStock ? salePrice : 0);
                viewModel.insertFullItem(newItem);
            }

            dialog.dismiss();
        });

        dialog.show();
    }

    private double parseOrZero(TextInputEditText editText) {
        try {
            String text = editText.getText() != null
                    ? editText.getText().toString().trim() : "";
            return text.isEmpty() ? 0 : Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatNumber(double value) {
        if (value == 0) return "";
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private void observeViewModel() {
        viewModel.getItems().observe(getViewLifecycleOwner(), items -> {
            allItems = items != null ? items : new ArrayList<>();
            String currentQuery = editSearchItem.getText() != null
                    ? editSearchItem.getText().toString() : "";
            filterItems(currentQuery);
        });
    }
}
