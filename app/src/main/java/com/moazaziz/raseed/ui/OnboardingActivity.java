package com.moazaziz.raseed.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.moazaziz.raseed.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "balancex_prefs";
    public static final String KEY_SHOP_NAME = "shop_name";
    public static final String KEY_ADMIN_NAME = "admin_name";
    public static final String KEY_ADMIN_PHONE = "admin_phone";
    public static final String KEY_SHOP_TYPE = "shop_type";
    public static final String KEY_ONBOARDING_DONE = "onboarding_done";

    public static final String SHOP_TYPE_CHARGING = "charging";
    public static final String SHOP_TYPE_DRINKS = "drinks";
    public static final String SHOP_TYPE_GROCERY = "grocery";
    public static final String SHOP_TYPE_RESTAURANT = "restaurant";
    public static final String SHOP_TYPE_PHARMACY = "pharmacy";
    public static final String SHOP_TYPE_GENERAL = "general";
    public static final String SHOP_TYPE_OTHER = "other";

    private static final String OTHER_LABEL = "🏷️ نشاط آخر";

    private final String[] displayLabels = {
            "⚡ محل شحن",
            "🥤 محل مشروبات",
            "🛒 بقالة",
            "🍕 مطعم",
            "💊 صيدلية",
            "💇 صالون حلاقة",
            "🔧 ورشة سيارات",
            "👕 محل ملابس",
            "🏪 نشاط عام",
            OTHER_LABEL
    };

    private final String[] typeKeys = {
            SHOP_TYPE_CHARGING,
            SHOP_TYPE_DRINKS,
            SHOP_TYPE_GROCERY,
            SHOP_TYPE_RESTAURANT,
            SHOP_TYPE_PHARMACY,
            "barber",
            "car_workshop",
            "clothing",
            SHOP_TYPE_GENERAL,
            SHOP_TYPE_OTHER
    };

    private String selectedTypeKey = "";

    private TextInputLayout layoutCustomBusinessType;
    private TextInputEditText editCustomBusinessType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        TextInputLayout layoutShopName =
                findViewById(R.id.layout_shop_name);
        TextInputLayout layoutAdminName =
                findViewById(R.id.layout_admin_name);
        TextInputLayout layoutBusinessType =
                findViewById(R.id.layout_business_type);

        TextInputEditText editShopName =
                findViewById(R.id.edit_shop_name);
        TextInputEditText editAdminName =
                findViewById(R.id.edit_admin_name);
        TextInputEditText editAdminPhone =
                findViewById(R.id.edit_admin_phone);

        AutoCompleteTextView dropdownBusinessType =
                findViewById(R.id.dropdown_business_type);
        layoutCustomBusinessType =
                findViewById(R.id.layout_custom_business_type);
        editCustomBusinessType =
                findViewById(R.id.edit_custom_business_type);

        setupBusinessTypeDropdown(dropdownBusinessType);

        Button btnStart = findViewById(R.id.btn_start);

        btnStart.setOnClickListener(v -> {
            String shopName = editShopName.getText() != null
                    ? editShopName.getText().toString().trim() : "";
            String adminName = editAdminName.getText() != null
                    ? editAdminName.getText().toString().trim() : "";
            String adminPhone = editAdminPhone.getText() != null
                    ? editAdminPhone.getText().toString().trim() : "";
            String customType = editCustomBusinessType.getText() != null
                    ? editCustomBusinessType.getText().toString().trim() : "";

            if (selectedTypeKey.isEmpty()) {
                layoutBusinessType.setError("اختر نوع نشاطك");
                return;
            }
            layoutBusinessType.setError(null);

            if (selectedTypeKey.equals(SHOP_TYPE_OTHER)
                    && customType.isEmpty()) {
                layoutCustomBusinessType.setError("اكتب نوع نشاطك");
                return;
            }
            layoutCustomBusinessType.setError(null);

            if (shopName.isEmpty()) {
                layoutShopName.setError("اسم المحل مطلوب");
                return;
            }

            if (adminName.isEmpty()) {
                layoutAdminName.setError("اسمك مطلوب");
                return;
            }

            String finalShopType = selectedTypeKey.equals(SHOP_TYPE_OTHER)
                    ? customType
                    : selectedTypeKey;

            SharedPreferences prefs = getSharedPreferences(
                    PREFS_NAME, MODE_PRIVATE);
            prefs.edit()
                    .putString(KEY_SHOP_NAME, shopName)
                    .putString(KEY_ADMIN_NAME, adminName)
                    .putString(KEY_ADMIN_PHONE, adminPhone)
                    .putString(KEY_SHOP_TYPE, finalShopType)
                    .putBoolean(KEY_ONBOARDING_DONE, true)
                    .apply();

            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private void setupBusinessTypeDropdown(AutoCompleteTextView dropdown) {
        List<String> labels = new ArrayList<>();
        for (String label : displayLabels) labels.add(label);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                labels);
        dropdown.setAdapter(adapter);
        dropdown.setThreshold(0);

        dropdown.setOnClickListener(v -> dropdown.showDropDown());

        dropdown.setOnItemClickListener((parent, view, position, id) -> {
            selectedTypeKey = typeKeys[position];
            boolean isOther = selectedTypeKey.equals(SHOP_TYPE_OTHER);
            layoutCustomBusinessType.setVisibility(
                    isOther ? View.VISIBLE : View.GONE);
        });
    }
}
