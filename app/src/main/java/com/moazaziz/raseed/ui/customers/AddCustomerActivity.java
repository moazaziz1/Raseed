package com.moazaziz.raseed.ui.customers;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.Customer;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddCustomerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_customer);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextInputLayout layoutName =
                findViewById(R.id.layout_customer_name);
        TextInputEditText editName =
                findViewById(R.id.edit_customer_name);
        TextInputEditText editPhone =
                findViewById(R.id.edit_customer_phone);
        Button btnSave = findViewById(R.id.btn_save_customer);

        btnSave.setOnClickListener(v -> {
            String name = editName.getText() != null
                    ? editName.getText().toString().trim() : "";
            String phone = editPhone.getText() != null
                    ? editPhone.getText().toString().trim() : "";

            if (name.isEmpty()) {
                layoutName.setError("اسم العميل مطلوب");
                return;
            }

            Customer customer = new Customer(
                    name,
                    phone.isEmpty() ? null : phone,
                    System.currentTimeMillis());

            AppDatabase.databaseWriteExecutor.execute(() -> {
                long newId = AppDatabase.getInstance(this)
                        .customerDao().insert(customer);

                uploadCustomerToFirestore(newId, customer);

                runOnUiThread(() -> {
                    Intent intent = new Intent(this,
                            CustomerProfileActivity.class);
                    intent.putExtra(
                            CustomerProfileActivity.EXTRA_CUSTOMER_ID,
                            newId);
                    startActivity(intent);
                    finish();
                });
            });
        });
    }

    private void uploadCustomerToFirestore(long id, Customer customer) {
        Map<String, Object> data = new HashMap<>();
        data.put("localId", id);
        data.put("name", customer.getName());
        data.put("phone", customer.getPhone());
        data.put("createdAt", customer.getCreatedAt());

        FirebaseFirestore.getInstance()
                .collection("customers_test")
                .document(String.valueOf(id))
                .set(data)
                .addOnSuccessListener(unused ->
                        runOnUiThread(() -> Toast.makeText(this,
                                "☁️ تم الرفع للسحاب",
                                Toast.LENGTH_SHORT).show()))
                .addOnFailureListener(e ->
                        runOnUiThread(() -> Toast.makeText(this,
                                "❌ فشل الرفع: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()));
    }
}
