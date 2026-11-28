package com.moazaziz.raseed.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.moazaziz.raseed.data.dao.ItemDao;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Item;

import java.util.List;

public class ItemRepository {

    private final ItemDao itemDao;

    public ItemRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.itemDao = db.itemDao();
    }

    public LiveData<List<Item>> getAllItems() {
        return itemDao.getAllItems();
    }

    public List<Item> getAllItemsSync() {
        return itemDao.getAllItemsSync();
    }

    public void insertItem(Item item, OnItemInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long newId = itemDao.insert(item);
            if (callback != null) callback.onInserted(newId);
        });
    }

    public void updateItem(Item item) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                itemDao.update(item));
    }

    public void insertAllForRestore(List<Item> items) {
        for (Item item : items) {
            itemDao.insert(item);
        }
    }

    public void deleteItem(Item item) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                itemDao.delete(item));
    }

    public void deleteAllForRestore() {
        itemDao.deleteAll();
    }

    public interface OnItemInsertedCallback {
        void onInserted(long newItemId);
    }
}
