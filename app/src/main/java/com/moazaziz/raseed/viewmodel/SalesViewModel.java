package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.moazaziz.raseed.data.model.Sale;
import com.moazaziz.raseed.data.model.SalePaymentType;
import com.moazaziz.raseed.data.model.SaleType;
import com.moazaziz.raseed.data.repository.SaleRepository;

import java.util.Calendar;
import java.util.List;

public class SalesViewModel extends AndroidViewModel {

    private final SaleRepository repository;

    private final LiveData<List<Sale>> allSales;
    private final LiveData<Double> todayTotal;
    private final LiveData<Double> todayWholesale;
    private final LiveData<Double> todayRetail;

    public SalesViewModel(@NonNull Application application) {
        super(application);
        repository = new SaleRepository(application);

        allSales = repository.getAllSales();

        long[] today = getTodayRange();
        todayTotal = repository.getTotalSalesBetween(today[0], today[1]);
        todayWholesale = repository.getTotalWholesaleBetween(today[0], today[1]);
        todayRetail = repository.getTotalRetailBetween(today[0], today[1]);
    }

    public LiveData<List<Sale>> getAllSales() { return allSales; }
    public LiveData<Double> getTodayTotal() { return todayTotal; }
    public LiveData<Double> getTodayWholesale() { return todayWholesale; }
    public LiveData<Double> getTodayRetail() { return todayRetail; }

    public void addSale(String productName, double quantity, double unitPrice,
                        SaleType saleType, SalePaymentType paymentType,
                        Long customerId, String customerName, String note,
                        SaleRepository.OnSaleAddedCallback callback) {
        repository.addSale(productName, quantity, unitPrice, saleType,
                paymentType, customerId, customerName, note, callback);
    }

    public void updateSale(Sale sale) {
        repository.updateSale(sale);
    }

    public void deleteSale(Sale sale) {
        repository.deleteSale(sale);
    }

    private long[] getTodayRange() {
        Calendar start = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = Calendar.getInstance();
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);

        return new long[]{start.getTimeInMillis(), end.getTimeInMillis()};
    }
}
