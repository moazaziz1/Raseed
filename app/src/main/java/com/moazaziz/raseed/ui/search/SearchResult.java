package com.moazaziz.raseed.ui.search;

public class SearchResult {

    public enum Type {
        CUSTOMER,
        TRANSACTION,
        SALE
    }

    public Type type;
    public long id;
    public String title;
    public String subtitle;
    public double amount;
    public boolean isDebt;
}
