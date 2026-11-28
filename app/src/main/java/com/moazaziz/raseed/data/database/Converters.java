package com.moazaziz.raseed.data.database;

import androidx.room.TypeConverter;

import com.moazaziz.raseed.data.model.SalePaymentType;
import com.moazaziz.raseed.data.model.SaleType;
import com.moazaziz.raseed.data.model.TransactionType;

public class Converters {

    @TypeConverter
    public static TransactionType toTransactionType(String value) {
        return value == null ? null : TransactionType.valueOf(value);
    }

    @TypeConverter
    public static String fromTransactionType(TransactionType type) {
        return type == null ? null : type.name();
    }

    @TypeConverter
    public static SaleType toSaleType(String value) {
        return value == null ? null : SaleType.valueOf(value);
    }

    @TypeConverter
    public static String fromSaleType(SaleType type) {
        return type == null ? null : type.name();
    }

    @TypeConverter
    public static SalePaymentType toSalePaymentType(String value) {
        return value == null ? null : SalePaymentType.valueOf(value);
    }

    @TypeConverter
    public static String fromSalePaymentType(SalePaymentType type) {
        return type == null ? null : type.name();
    }
}
