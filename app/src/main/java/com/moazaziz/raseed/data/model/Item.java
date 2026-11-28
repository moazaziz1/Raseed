package com.moazaziz.raseed.data.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "items")
public class Item {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "icon")
    private String icon;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    // ══ حقول المخزون الجديدة ══
    @ColumnInfo(name = "quantity", defaultValue = "0")
    private double quantity;

    @ColumnInfo(name = "purchase_price", defaultValue = "0")
    private double purchasePrice;

    @ColumnInfo(name = "sale_price", defaultValue = "0")
    private double salePrice;

    @ColumnInfo(name = "low_stock_threshold", defaultValue = "0")
    private double lowStockThreshold;

    @ColumnInfo(name = "track_stock", defaultValue = "0")
    private boolean trackStock;

    public Item(@NonNull String name, String icon, long createdAt) {
        this.name = name;
        this.icon = icon;
        this.createdAt = createdAt;
        this.quantity = 0;
        this.purchasePrice = 0;
        this.salePrice = 0;
        this.lowStockThreshold = 0;
        this.trackStock = false;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull
    public String getName() { return name; }
    public void setName(@NonNull String name) { this.name = name; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public double getSalePrice() { return salePrice; }
    public void setSalePrice(double salePrice) {
        this.salePrice = salePrice;
    }

    public double getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(double lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public boolean isTrackStock() { return trackStock; }
    public void setTrackStock(boolean trackStock) {
        this.trackStock = trackStock;
    }

    /** هل الكمية وصلت للحد الأدنى أو أقل؟ */
    public boolean isLowStock() {
        return trackStock && quantity <= lowStockThreshold;
    }

    /** القيمة الحالية للمخزون من هذا الصنف (كمية × سعر الشراء) */
    public double getStockValue() {
        return quantity * purchasePrice;
    }
}
