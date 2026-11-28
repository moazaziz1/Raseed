package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.repository.CustomerRepository;
import com.moazaziz.raseed.data.repository.TransactionRepository;

public class InvoiceViewModel extends AndroidViewModel {

    private final LiveData<Transaction> transaction;
    private final MediatorLiveData<Customer> customer = new MediatorLiveData<>();

    public InvoiceViewModel(@NonNull Application application, long transactionId) {
        super(application);

        TransactionRepository transactionRepository = new TransactionRepository(application);
        CustomerRepository customerRepository = new CustomerRepository(application);

        this.transaction = transactionRepository.getTransactionById(transactionId);

        customer.addSource(this.transaction, t -> {
            if (t == null) return;
            LiveData<Customer> customerSource =
                    customerRepository.getCustomerById(t.getCustomerId());
            customer.addSource(customerSource, customer::setValue);
        });
    }

    public LiveData<Transaction> getTransaction() { return transaction; }
    public LiveData<Customer> getCustomer() { return customer; }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application application;
        private final long transactionId;

        public Factory(Application application, long transactionId) {
            this.application = application;
            this.transactionId = transactionId;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(InvoiceViewModel.class)) {
                return (T) new InvoiceViewModel(application, transactionId);
            }
            throw new IllegalArgumentException("Unknown ViewModel class: "
                    + modelClass.getName());
        }
    }
}
