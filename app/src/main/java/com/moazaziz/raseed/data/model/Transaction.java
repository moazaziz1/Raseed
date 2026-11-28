package com.moazaziz.raseed.data.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "transactions",
        foreignKeys = {
                @ForeignKey(
                        entity = Customer.class,
                        parentColumns = "id",
                        childColumns = "customerId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Item.class,
                        parentColumns = "id",
                        childColumns = "itemId",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {
                @Index("customerId"),
                @Index("date"),
                @Index("itemId")
        }
)
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "customerId")
    private long customerId;

    @ColumnInfo(name = "amount")
    private double amount;

    @NonNull
    @ColumnInfo(name = "type")
    private TransactionType type;

    @ColumnInfo(name = "note")
    private String note;

    @ColumnInfo(name = "date")
    private long date;

    @ColumnInfo(name = "invoice_number")
    private String invoiceNumber;

    @ColumnInfo(name = "balance_after")
    private double balanceAfter;

    @ColumnInfo(name = "itemId")
    private Long itemId;

    @ColumnInfo(name = "item_name_snapshot")
    private String itemNameSnapshot;

    /**
     * حالة الدفع — افتراضياً false (غير مدفوع) للديون.
     * للدفعات (PAYMENT) دايماً true تلقائياً لأنها دفعة فعلية.
     */
    @ColumnInfo(name = "is_paid")
    private boolean isPaid;

    /** مسار صورة اختيارية مرتبطة بالمعاملة (مثلاً صورة الجوال قبل الشحن) */
    @ColumnInfo(name = "image_path")
    private String imagePath;

    public Transaction(long customerId, double amount,
                       @NonNull TransactionType type,
                       String note, long date, String invoiceNumber,
                       double balanceAfter) {
        this.customerId = customerId;
        this.amount = amount;
        this.type = type;
        this.note = note;
        this.date = date;
        this.invoiceNumber = invoiceNumber;
        this.balanceAfter = balanceAfter;
        // الدفعات مدفوعة تلقائياً، الديون غير مدفوعة افتراضياً
        this.isPaid = (type == TransactionType.PAYMENT);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    @NonNull
    public TransactionType getType() { return type; }
    public void setType(@NonNull TransactionType type) {
        this.type = type;
    }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public double getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(double balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public String getItemNameSnapshot() { return itemNameSnapshot; }
    public void setItemNameSnapshot(String itemNameSnapshot) {
        this.itemNameSnapshot = itemNameSnapshot;
    }

    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public double getSignedAmount() {
        return type == TransactionType.DEBT ? amount : -amount;
    }
}
