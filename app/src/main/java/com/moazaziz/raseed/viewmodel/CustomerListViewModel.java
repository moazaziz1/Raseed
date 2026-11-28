package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.data.repository.CustomerRepository;
import com.moazaziz.raseed.utils.OverdueSettings;

import java.util.ArrayList;
import java.util.List;

public class CustomerListViewModel extends AndroidViewModel {

    public enum SortType { NAME, MOST_DEBT, RECENT }
    public enum FilterType { ALL, WITH_DEBT, OVERDUE, PAID }

    private final CustomerRepository customerRepository;
    private final Application application;

    private final MutableLiveData<String> searchQuery =
            new MutableLiveData<>("");
    private final MutableLiveData<SortType> sortType =
            new MutableLiveData<>(SortType.NAME);
    private final MutableLiveData<FilterType> filterType =
            new MutableLiveData<>(FilterType.ALL);

    private final LiveData<List<CustomerWithBalance>> customers;

    public CustomerListViewModel(@NonNull Application application) {
        super(application);
        this.application = application;
        customerRepository = new CustomerRepository(application);

        LiveData<List<CustomerWithBalance>> searchAndSort =
                Transformations.switchMap(searchQuery, query ->
                        Transformations.switchMap(sortType, sort -> {
                            LiveData<List<CustomerWithBalance>> source;

                            if (query != null && !query.isEmpty()) {
                                source = customerRepository
                                        .searchCustomers(query);
                            } else {
                                source = customerRepository
                                        .getAllCustomersWithBalance();
                            }

                            return Transformations.map(source, list ->
                                    applySort(list, sort));
                        }));

        customers = Transformations.switchMap(searchAndSort, list ->
                Transformations.map(filterType, filter ->
                        applyFilter(list, filter)));
    }

    private List<CustomerWithBalance> applySort(
            List<CustomerWithBalance> list, SortType sort) {

        if (list == null) return new ArrayList<>();

        List<CustomerWithBalance> result = new ArrayList<>(list);

        if (sort == SortType.MOST_DEBT) {
            result.sort((a, b) -> Double.compare(
                    b.getBalance(), a.getBalance()));
        } else if (sort == SortType.RECENT) {
            result.sort((a, b) -> Long.compare(
                    b.getLastTransactionDate(),
                    a.getLastTransactionDate()));
        } else {
            result.sort((a, b) -> a.getCustomer().getName()
                    .compareToIgnoreCase(b.getCustomer().getName()));
        }

        return result;
    }

    private List<CustomerWithBalance> applyFilter(
            List<CustomerWithBalance> list, FilterType filter) {

        if (list == null) return new ArrayList<>();
        if (filter == null || filter == FilterType.ALL) return list;

        List<CustomerWithBalance> result = new ArrayList<>();

        for (CustomerWithBalance c : list) {
            boolean isOverdue = OverdueSettings.isOverdue(
                    application, c.getBalance(),
                    c.getLastTransactionDate());

            switch (filter) {
                case WITH_DEBT:
                    if (c.getBalance() > 0) result.add(c);
                    break;
                case OVERDUE:
                    if (isOverdue) result.add(c);
                    break;
                case PAID:
                    if (c.getBalance() <= 0) result.add(c);
                    break;
                default:
                    result.add(c);
            }
        }

        return result;
    }

    public LiveData<List<CustomerWithBalance>> getCustomers() {
        return customers;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void setSort(SortType type) {
        sortType.setValue(type);
    }

    public void setFilter(FilterType type) {
        filterType.setValue(type);
    }

    public void addCustomer(String name, String phone,
                            OnCustomerAddedCallback callback) {
        Customer customer = new Customer(name, phone,
                System.currentTimeMillis());
        customerRepository.insert(customer, callback::onAdded);
    }

    public interface OnCustomerAddedCallback {
        void onAdded(long newCustomerId);
    }
}
