package com.moazaziz.raseed.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;

public class TransactionWithCustomerName {

    @Embedded
    public Transaction transaction;

    @ColumnInfo(name = "customer_name")
    public String customerName;

    public Transaction getTransaction() { return transaction; }
    public String getCustomerName() { return customerName; }

    // Convenience methods
    public long getId() { return transaction.getId(); }
    public double getAmount() { return transaction.getAmount(); }
    public TransactionType getType() { return transaction.getType(); }
    public long getDate() { return transaction.getDate(); }
    public String getItemNameSnapshot() { return transaction.getItemNameSnapshot(); }
    public boolean isPaid() { return transaction.isPaid(); }
    public String getInvoiceNumber() { return transaction.getInvoiceNumber(); }
    public double getBalanceAfter() { return transaction.getBalanceAfter(); }
}
