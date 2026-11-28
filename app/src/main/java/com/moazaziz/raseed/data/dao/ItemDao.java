package com.moazaziz.raseed.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.moazaziz.raseed.data.model.Item;

import java.util.List;

@Dao
public interface ItemDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Item item);

    @Update
    void update(Item item);

    @Delete
    void delete(Item item);

    @Query("SELECT * FROM items ORDER BY created_at ASC")
    LiveData<List<Item>> getAllItems();

    @Query("SELECT * FROM items ORDER BY created_at ASC")
    List<Item> getAllItemsSync();

    @Query("SELECT * FROM items WHERE id = :itemId LIMIT 1")
    Item getItemByIdSync(long itemId);

    @Query("SELECT * FROM items WHERE track_stock = 1 " +
            "AND quantity <= low_stock_threshold ORDER BY quantity ASC")
    LiveData<List<Item>> getLowStockItems();

    @Query("SELECT COALESCE(SUM(quantity * purchase_price), 0) " +
            "FROM items WHERE track_stock = 1")
    LiveData<Double> getTotalStockValue();

    @Query("UPDATE items SET quantity = quantity - :amount " +
            "WHERE id = :itemId")
    void decreaseQuantity(long itemId, double amount);

    @Query("UPDATE items SET quantity = quantity + :amount " +
            "WHERE id = :itemId")
    void increaseQuantity(long itemId, double amount);

    @Query("DELETE FROM items")
    void deleteAll();
}
