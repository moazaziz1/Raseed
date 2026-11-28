package com.moazaziz.raseed.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.moazaziz.raseed.data.dao.SaleDao;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Sale;
import com.moazaziz.raseed.data.model.SalePaymentType;
import com.moazaziz.raseed.data.model.SaleType;

import java.util.List;

public class SaleRepository {

    private final SaleDao saleDao;

    public SaleRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.saleDao = db.saleDao();
    }

    public LiveData<List<Sale>> getAllSales() {
        return saleDao.getAllSales();
    }

    public LiveData<List<Sale>> getSalesBetween(long startDate, long endDate) {
        return saleDao.getSalesBetween(startDate, endDate);
    }

    public LiveData<Double> getTotalSalesBetween(long startDate, long endDate) {
        return saleDao.getTotalSalesBetween(startDate, endDate);
    }

    public LiveData<Double> getTotalWholesaleBetween(long startDate, long endDate) {
        return saleDao.getTotalWholesaleBetween(startDate, endDate);
    }

    public LiveData<Double> getTotalRetailBetween(long startDate, long endDate) {
        return saleDao.getTotalRetailBetween(startDate, endDate);
    }

    public LiveData<List<Sale>> getSalesForCustomer(long customerId) {
        return saleDao.getSalesForCustomer(customerId);
    }

    public interface OnSaleAddedCallback {
        void onAdded(long newSaleId);
        void onError(String message);
    }

    public void addSale(String productName, double quantity, double unitPrice,
                        SaleType saleType, SalePaymentType paymentType,
                        Long customerId, String customerNameSnapshot,
                        String note, OnSaleAddedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Sale sale = new Sale(
                    productName, quantity, unitPrice,
                    saleType, paymentType,
                    customerId, customerNameSnapshot,
                    note, System.currentTimeMillis()
            );
            long newId = saleDao.insert(sale);
            if (callback != null) callback.onAdded(newId);
        });
    }

    public void updateSale(Sale sale) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                saleDao.update(sale));
    }

    public void deleteSale(Sale sale) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                saleDao.delete(sale));
    }

    public List<Sale> getAllSalesSync() {
        return saleDao.getAllSalesSync();
    }

    public void insertAllForRestore(List<Sale> sales) {
        for (Sale sale : sales) {
            saleDao.insert(sale);
        }
    }

    public void deleteAllForRestore() {
        saleDao.deleteAll();
    }
}
