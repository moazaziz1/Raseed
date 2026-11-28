package com.moazaziz.raseed.data.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "sales",
        foreignKeys = {
                @ForeignKey(
                        entity = Customer.class,
                        parentColumns = "id",
                        childColumns = "customerId",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {@Index("customerId")}
)
public class Sale {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "product_name")
    @NonNull
    private String productName;

    @ColumnInfo(name = "quantity")
    private double quantity;

    @ColumnInfo(name = "unit_price")
    private double unitPrice;

    @ColumnInfo(name = "total_price")
    private double totalPrice;

    @ColumnInfo(name = "sale_type")
    @NonNull
    private SaleType saleType; // WHOLESALE جملة / RETAIL مفرق

    @ColumnInfo(name = "payment_type")
    @NonNull
    private SalePaymentType paymentType; // CASH نقدي / DEBT دين

    @ColumnInfo(name = "customerId")
    private Long customerId; // null لو نقدي

    @ColumnInfo(name = "customer_name_snapshot")
    private String customerNameSnapshot;

    @ColumnInfo(name = "note")
    private String note;

    @ColumnInfo(name = "date")
    private long date;

    public Sale(@NonNull String productName, double quantity, double unitPrice,
                @NonNull SaleType saleType, @NonNull SalePaymentType paymentType,
                Long customerId, String customerNameSnapshot, String note, long date) {
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = quantity * unitPrice;
        this.saleType = saleType;
        this.paymentType = paymentType;
        this.customerId = customerId;
        this.customerNameSnapshot = customerNameSnapshot;
        this.note = note;
        this.date = date;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull
    public String getProductName() { return productName; }
    public void setProductName(@NonNull String productName) { this.productName = productName; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    @NonNull
    public SaleType getSaleType() { return saleType; }
    public void setSaleType(@NonNull SaleType saleType) { this.saleType = saleType; }

    @NonNull
    public SalePaymentType getPaymentType() { return paymentType; }
    public void setPaymentType(@NonNull SalePaymentType paymentType) { this.paymentType = paymentType; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerNameSnapshot() { return customerNameSnapshot; }
    public void setCustomerNameSnapshot(String customerNameSnapshot) {
        this.customerNameSnapshot = customerNameSnapshot;
    }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
}
