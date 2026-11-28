package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.data.repository.ItemRepository;

import java.util.List;

public class ItemListViewModel extends AndroidViewModel {

    private final ItemRepository repository;
    private final LiveData<List<Item>> items;

    public ItemListViewModel(@NonNull Application application) {
        super(application);
        repository = new ItemRepository(application);
        items = repository.getAllItems();
    }

    public LiveData<List<Item>> getItems() { return items; }

    public interface OnItemAddedCallback {
        void onAdded(long newItemId);
    }

    public void addItem(String name, OnItemAddedCallback callback) {
        addItemWithIcon(name, "🛒", callback);
    }

    public void addItemWithIcon(String name, String icon, OnItemAddedCallback callback) {
        Item item = new Item(name, icon, System.currentTimeMillis());
        repository.insertItem(item, callback::onAdded);
    }

    public void insertFullItem(Item item) {
        repository.insertItem(item, id -> {});
    }

    public void updateItem(Item item) {
        repository.updateItem(item);
    }

    public void deleteItem(Item item) {
        repository.deleteItem(item);
    }
}
