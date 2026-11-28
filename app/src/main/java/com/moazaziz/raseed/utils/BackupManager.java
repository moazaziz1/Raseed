package com.moazaziz.raseed.utils;

import android.app.Application;
import android.net.Uri;

import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.data.model.Sale;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.repository.CustomerRepository;
import com.moazaziz.raseed.data.repository.ItemRepository;
import com.moazaziz.raseed.data.repository.SaleRepository;
import com.moazaziz.raseed.data.repository.TransactionRepository;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class BackupManager {

    private static final String KEY_CUSTOMERS = "customers";
    private static final String KEY_TRANSACTIONS = "transactions";
    private static final String KEY_ITEMS = "items";
    private static final String KEY_SALES = "sales";
    private static final String KEY_BACKUP_VERSION = "backup_version";
    private static final int CURRENT_BACKUP_VERSION = 2;

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final ItemRepository itemRepository;
    private final SaleRepository saleRepository;
    private final Application application;

    public BackupManager(Application application) {
        this.application = application;
        this.customerRepository = new CustomerRepository(application);
        this.transactionRepository = new TransactionRepository(application);
        this.itemRepository = new ItemRepository(application);
        this.saleRepository = new SaleRepository(application);
    }

    public interface BackupCallback {
        void onSuccess(String message);
        void onError(String errorMessage);
    }

    public void exportBackup(Uri destinationUri, BackupCallback callback) {
        try {
            List<Customer> customers =
                    customerRepository.getAllCustomersSyncForBackup();
            List<Transaction> transactions =
                    transactionRepository.getAllTransactionsSyncForBackup();
            List<Item> items = itemRepository.getAllItemsSync();
            List<Sale> sales = saleRepository.getAllSalesSync();

            JSONObject root = new JSONObject();
            root.put(KEY_BACKUP_VERSION, CURRENT_BACKUP_VERSION);
            root.put(KEY_CUSTOMERS, customersToJsonArray(customers));
            root.put(KEY_TRANSACTIONS, transactionsToJsonArray(transactions));
            root.put(KEY_ITEMS, itemsToJsonArray(items));
            root.put(KEY_SALES, salesToJsonArray(sales));

            try (OutputStream out = application.getContentResolver()
                    .openOutputStream(destinationUri)) {
                if (out == null) {
                    callback.onError("تعذّر فتح الملف للكتابة");
                    return;
                }
                out.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
                out.flush();
            }

            callback.onSuccess("تم تصدير النسخة الاحتياطية بنجاح (" +
                    customers.size() + " عميل، " +
                    transactions.size() + " معاملة، " +
                    sales.size() + " بيعة)");

        } catch (JSONException | IOException e) {
            callback.onError("فشل التصدير: " + e.getMessage());
        }
    }

    public void importBackup(Uri sourceUri, BackupCallback callback) {
        try {
            String jsonText = readUriAsString(sourceUri);
            if (jsonText == null) {
                callback.onError("تعذّر قراءة الملف");
                return;
            }

            JSONObject root = new JSONObject(jsonText);

            if (!root.has(KEY_CUSTOMERS) || !root.has(KEY_TRANSACTIONS)) {
                callback.onError("ملف النسخة الاحتياطية غير صالح أو تالف");
                return;
            }

            JSONArray customersArray = root.getJSONArray(KEY_CUSTOMERS);
            JSONArray transactionsArray = root.getJSONArray(KEY_TRANSACTIONS);
            JSONArray itemsArray = root.has(KEY_ITEMS)
                    ? root.getJSONArray(KEY_ITEMS) : new JSONArray();
            JSONArray salesArray = root.has(KEY_SALES)
                    ? root.getJSONArray(KEY_SALES) : new JSONArray();

            // مسح كل البيانات القديمة
            saleRepository.deleteAllForRestore();
            transactionRepository.deleteAllForRestore();
            customerRepository.deleteAllForRestore();
            itemRepository.deleteAllForRestore();

            AppDatabase db = AppDatabase.getInstance(application);

            // استعادة العملاء بالـ id الأصلي
            for (int i = 0; i < customersArray.length(); i++) {
                JSONObject obj = customersArray.getJSONObject(i);
                db.getOpenHelper().getWritableDatabase().execSQL(
                        "INSERT OR REPLACE INTO customers " +
                                "(id, name, phone, created_at) " +
                                "VALUES (?, ?, ?, ?)",
                        new Object[]{
                                obj.getLong("id"),
                                obj.getString("name"),
                                obj.isNull("phone") ? null : obj.getString("phone"),
                                obj.getLong("created_at")
                        }
                );
            }

            // استعادة الأصناف بالـ id الأصلي
            for (int i = 0; i < itemsArray.length(); i++) {
                JSONObject obj = itemsArray.getJSONObject(i);
                db.getOpenHelper().getWritableDatabase().execSQL(
                        "INSERT OR REPLACE INTO items " +
                                "(id, name, icon, created_at) " +
                                "VALUES (?, ?, ?, ?)",
                        new Object[]{
                                obj.getLong("id"),
                                obj.getString("name"),
                                obj.isNull("icon") ? "🛒" : obj.getString("icon"),
                                obj.getLong("created_at")
                        }
                );
            }

            // استعادة المعاملات بالـ id الأصلي
            for (int i = 0; i < transactionsArray.length(); i++) {
                JSONObject obj = transactionsArray.getJSONObject(i);
                db.getOpenHelper().getWritableDatabase().execSQL(
                        "INSERT OR REPLACE INTO transactions " +
                                "(id, customerId, amount, type, note, date, " +
                                "invoice_number, balance_after, is_paid, " +
                                "itemId, item_name_snapshot) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new Object[]{
                                obj.getLong("id"),
                                obj.getLong("customerId"),
                                obj.getDouble("amount"),
                                obj.getString("type"),
                                obj.isNull("note") ? null : obj.getString("note"),
                                obj.getLong("date"),
                                obj.getString("invoice_number"),
                                obj.getDouble("balance_after"),
                                obj.optBoolean("is_paid", false) ? 1 : 0,
                                obj.isNull("itemId") ? null : obj.getLong("itemId"),
                                obj.isNull("item_name_snapshot") ? null
                                        : obj.getString("item_name_snapshot")
                        }
                );
            }

            // استعادة المبيعات بالـ id الأصلي
            for (int i = 0; i < salesArray.length(); i++) {
                JSONObject obj = salesArray.getJSONObject(i);
                db.getOpenHelper().getWritableDatabase().execSQL(
                        "INSERT OR REPLACE INTO sales " +
                                "(id, product_name, quantity, unit_price, total_price, " +
                                "sale_type, payment_type, customerId, " +
                                "customer_name_snapshot, note, date) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new Object[]{
                                obj.getLong("id"),
                                obj.getString("product_name"),
                                obj.getDouble("quantity"),
                                obj.getDouble("unit_price"),
                                obj.getDouble("total_price"),
                                obj.getString("sale_type"),
                                obj.getString("payment_type"),
                                obj.isNull("customerId") ? null
                                        : obj.getLong("customerId"),
                                obj.isNull("customer_name_snapshot") ? null
                                        : obj.getString("customer_name_snapshot"),
                                obj.isNull("note") ? null : obj.getString("note"),
                                obj.getLong("date")
                        }
                );
            }

            callback.onSuccess("تم استعادة النسخة الاحتياطية بنجاح (" +
                    customersArray.length() + " عميل، " +
                    transactionsArray.length() + " معاملة، " +
                    salesArray.length() + " بيعة)");

        } catch (JSONException e) {
            callback.onError("ملف النسخة الاحتياطية تالف: " + e.getMessage());
        }
    }

    // ======== Customers ========
    private JSONArray customersToJsonArray(List<Customer> customers)
            throws JSONException {
        JSONArray array = new JSONArray();
        for (Customer c : customers) {
            JSONObject obj = new JSONObject();
            obj.put("id", c.getId());
            obj.put("name", c.getName());
            obj.put("phone", c.getPhone() == null
                    ? JSONObject.NULL : c.getPhone());
            obj.put("created_at", c.getCreatedAt());
            array.put(obj);
        }
        return array;
    }

    // ======== Transactions ========
    private JSONArray transactionsToJsonArray(List<Transaction> transactions)
            throws JSONException {
        JSONArray array = new JSONArray();
        for (Transaction t : transactions) {
            JSONObject obj = new JSONObject();
            obj.put("id", t.getId());
            obj.put("customerId", t.getCustomerId());
            obj.put("amount", t.getAmount());
            obj.put("type", t.getType().name());
            obj.put("note", t.getNote() == null
                    ? JSONObject.NULL : t.getNote());
            obj.put("date", t.getDate());
            obj.put("invoice_number", t.getInvoiceNumber());
            obj.put("balance_after", t.getBalanceAfter());
            obj.put("is_paid", t.isPaid());
            obj.put("itemId", t.getItemId() == null
                    ? JSONObject.NULL : t.getItemId());
            obj.put("item_name_snapshot", t.getItemNameSnapshot() == null
                    ? JSONObject.NULL : t.getItemNameSnapshot());
            array.put(obj);
        }
        return array;
    }

    // ======== Items ========
    private JSONArray itemsToJsonArray(List<Item> items) throws JSONException {
        JSONArray array = new JSONArray();
        for (Item item : items) {
            JSONObject obj = new JSONObject();
            obj.put("id", item.getId());
            obj.put("name", item.getName());
            obj.put("icon", item.getIcon() == null
                    ? JSONObject.NULL : item.getIcon());
            obj.put("created_at", item.getCreatedAt());
            array.put(obj);
        }
        return array;
    }

    // ======== Sales ========
    private JSONArray salesToJsonArray(List<Sale> sales) throws JSONException {
        JSONArray array = new JSONArray();
        for (Sale s : sales) {
            JSONObject obj = new JSONObject();
            obj.put("id", s.getId());
            obj.put("product_name", s.getProductName());
            obj.put("quantity", s.getQuantity());
            obj.put("unit_price", s.getUnitPrice());
            obj.put("total_price", s.getTotalPrice());
            obj.put("sale_type", s.getSaleType().name());
            obj.put("payment_type", s.getPaymentType().name());
            obj.put("customerId", s.getCustomerId() == null
                    ? JSONObject.NULL : s.getCustomerId());
            obj.put("customer_name_snapshot",
                    s.getCustomerNameSnapshot() == null
                            ? JSONObject.NULL : s.getCustomerNameSnapshot());
            obj.put("note", s.getNote() == null
                    ? JSONObject.NULL : s.getNote());
            obj.put("date", s.getDate());
            array.put(obj);
        }
        return array;
    }

    private String readUriAsString(Uri uri) {
        StringBuilder builder = new StringBuilder();
        try (InputStream in = application.getContentResolver()
                .openInputStream(uri)) {
            if (in == null) return null;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
            }
        } catch (IOException e) {
            return null;
        }
        return builder.toString();
    }
}
