package com.moazaziz.raseed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.repository.CustomerRepository;
import com.moazaziz.raseed.data.repository.TransactionRepository;

import java.util.List;

public class CustomerProfileViewModel extends AndroidViewModel {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    private final MutableLiveData<Long> customerIdLiveData =
            new MutableLiveData<>();

    private final LiveData<CustomerWithBalance> customerWithBalance;
    private final LiveData<List<Transaction>> transactions;

    public CustomerProfileViewModel(@NonNull Application application) {
        super(application);
        customerRepository = new CustomerRepository(application);
        transactionRepository = new TransactionRepository(application);

        customerWithBalance = Transformations.switchMap(
                customerIdLiveData,
                id -> customerRepository.getCustomerWithBalance(id));

        transactions = Transformations.switchMap(
                customerIdLiveData,
                id -> transactionRepository.getTransactionsForCustomer(id));
    }

    public void loadCustomer(long customerId) {
        customerIdLiveData.setValue(customerId);
    }

    public LiveData<CustomerWithBalance> getCustomerWithBalance() {
        return customerWithBalance;
    }

    public LiveData<List<Transaction>> getTransactions() {
        return transactions;
    }

    public void deleteTransaction(long transactionId) {
        transactionRepository.deleteTransaction(transactionId);
    }

    public void updateCustomer(Customer customer) {
        customerRepository.updateCustomer(customer);
    }

    public static class Factory
            extends androidx.lifecycle.ViewModelProvider
            .AndroidViewModelFactory {

        private final Application app;
        private final long customerId;

        public Factory(Application app, long customerId) {
            super(app);
            this.app = app;
            this.customerId = customerId;
        }

        @NonNull
        @Override
        public <T extends androidx.lifecycle.ViewModel> T create(
                @NonNull Class<T> modelClass) {
            CustomerProfileViewModel vm =
                    new CustomerProfileViewModel(app);
            vm.loadCustomer(customerId);
            return (T) vm;
        }
    }
}
