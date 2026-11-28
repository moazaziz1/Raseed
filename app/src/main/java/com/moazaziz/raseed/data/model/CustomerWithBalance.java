package com.moazaziz.raseed.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;

public class CustomerWithBalance {

    @Embedded
    public Customer customer;

    @ColumnInfo(name = "balance")
    public double balance;

    @ColumnInfo(name = "lastTransactionDate")
    public long lastTransactionDate;

    /**
     * آخر صنف مرتبط بمعاملة لهاد العميل (من item_name_snapshot).
     */
    @ColumnInfo(name = "lastItemName")
    public String lastItemName;

    public Customer getCustomer() { return customer; }
    public double getBalance() { return balance; }
    public long getLastTransactionDate() { return lastTransactionDate; }
    public String getLastItemName() { return lastItemName; }
    public boolean hasDebt() { return balance > 0; }
}
