package com.moazaziz.raseed.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.biometric.BiometricManager;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.moazaziz.raseed.BalanceXApp;
import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.model.CustomerWithBalance;
import com.moazaziz.raseed.ui.OnboardingActivity;
import com.moazaziz.raseed.ui.dashboard.DebtAlertBottomSheet;
import com.moazaziz.raseed.ui.expenses.ExpenseListActivity;
import com.moazaziz.raseed.ui.items.ItemListActivity;
import com.moazaziz.raseed.utils.CurrencyManager;
import com.moazaziz.raseed.utils.NotificationHelper;
import com.moazaziz.raseed.utils.PDFGenerator;
import com.moazaziz.raseed.utils.PinManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SettingsFragment extends Fragment {

    private PinManager pinManager;
    private SwitchCompat switchPinLock;
    private View rowChangePin;
    private View dividerChangePin;
    private View rowBiometricLock;
    private View dividerBiometric;
    private SwitchCompat switchBiometricLock;
    private View rowAutoLock;
    private View dividerAutoLock;
    private TextView textAutoLockValue;
    private View rowHideBalances;
    private View dividerHideBalances;
    private SwitchCompat switchHideBalances;
    private TextView textShopName;
    private TextView textCurrentCurrency;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pinManager = new PinManager(
                requireContext().getApplicationContext());

        bindViews(view);
        setupPinLockSwitch();
        setupChangePinRow();
        setupBiometricRow();
        setupAutoLockRow();
        setupHideBalancesRow();
        setupCurrencyRow(view);
        setupShopTypeRow(view);
        setupBackupRestoreRow(view);
        setupManageItemsRow(view);
        setupEditShopInfoRow(view);
        setupExportAllCustomersRow(view);
        setupExpensesRow(view);
        setupClearDataRow(view);
        setupPrivacyPolicyRow(view);
        setupHelpRow(view);
        setupTestNotificationLongPress(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (textShopName != null) {
            textShopName.setText(
                    BalanceXApp.getShopName(requireContext()));
        }
        if (textCurrentCurrency != null) {
            textCurrentCurrency.setText(
                    CurrencyManager.getCurrencyName(requireContext()));
        }
    }

    private void bindViews(View view) {
        switchPinLock = view.findViewById(R.id.switch_pin_lock);
        rowChangePin = view.findViewById(R.id.row_change_pin);
        dividerChangePin = view.findViewById(R.id.divider_change_pin);
        rowBiometricLock = view.findViewById(R.id.row_biometric_lock);
        dividerBiometric = view.findViewById(R.id.divider_biometric);
        switchBiometricLock =
                view.findViewById(R.id.switch_biometric_lock);
        rowAutoLock = view.findViewById(R.id.row_auto_lock);
        dividerAutoLock = view.findViewById(R.id.divider_auto_lock);
        textAutoLockValue = view.findViewById(R.id.text_auto_lock_value);
        rowHideBalances = view.findViewById(R.id.row_hide_balances);
        dividerHideBalances = view.findViewById(R.id.divider_hide_balances);
        switchHideBalances = view.findViewById(R.id.switch_hide_balances);
        textShopName = view.findViewById(R.id.text_shop_name);
        textCurrentCurrency =
                view.findViewById(R.id.text_current_currency);
    }

    private void setupPinLockSwitch() {
        switchPinLock.setChecked(pinManager.isLockEnabled());
        updateChangePinVisibility();

        switchPinLock.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    if (isChecked) {
                        if (pinManager.hasPinSet()) {
                            pinManager.enableLockWithExistingPin();
                            updateChangePinVisibility();
                        } else {
                            showSetPinDialog(false);
                        }
                    } else {
                        pinManager.disableLock();
                        updateChangePinVisibility();
                        switchBiometricLock.setChecked(false);
                        switchHideBalances.setChecked(false);
                    }
                });
    }

    private void updateChangePinVisibility() {
        boolean enabled = pinManager.isLockEnabled();
        rowChangePin.setVisibility(
                enabled ? View.VISIBLE : View.GONE);
        dividerChangePin.setVisibility(
                enabled ? View.VISIBLE : View.GONE);
        updateBiometricRowVisibility();
        updateAutoLockRowVisibility();
        updateHideBalancesRowVisibility();
    }

    private void setupChangePinRow() {
        rowChangePin.setOnClickListener(
                v -> showSetPinDialog(true));
    }

    // ══════════ البصمة ══════════
    private void setupBiometricRow() {
        if (rowBiometricLock == null) return;

        updateBiometricRowVisibility();
        switchBiometricLock.setChecked(pinManager.isBiometricEnabled());

        switchBiometricLock.setOnCheckedChangeListener(
                (buttonView, isChecked) ->
                        pinManager.setBiometricEnabled(isChecked));
    }

    private void updateBiometricRowVisibility() {
        boolean show = pinManager.isLockEnabled() && isBiometricAvailable();
        rowBiometricLock.setVisibility(show ? View.VISIBLE : View.GONE);
        dividerBiometric.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private boolean isBiometricAvailable() {
        BiometricManager biometricManager =
                BiometricManager.from(requireContext());
        int result = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG);
        return result == BiometricManager.BIOMETRIC_SUCCESS;
    }

    // ══════════ القفل التلقائي ══════════
    private void setupAutoLockRow() {
        if (rowAutoLock == null) return;

        updateAutoLockRowVisibility();
        updateAutoLockValueText();

        rowAutoLock.setOnClickListener(v -> showAutoLockDialog());
    }

    private void updateAutoLockRowVisibility() {
        boolean show = pinManager.isLockEnabled();
        rowAutoLock.setVisibility(show ? View.VISIBLE : View.GONE);
        dividerAutoLock.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void updateAutoLockValueText() {
        if (textAutoLockValue == null) return;
        int minutes = pinManager.getAutoLockMinutes();
        textAutoLockValue.setText(autoLockLabelFor(minutes));
    }

    private String autoLockLabelFor(int minutes) {
        if (minutes < 0) return "معطّل";
        if (minutes == 0) return "فوري عند الخروج";
        if (minutes == 1) return "بعد دقيقة واحدة";
        return "بعد " + minutes + " دقائق";
    }

    private void showAutoLockDialog() {
        String[] labels = {
                "فوري عند الخروج",
                "بعد دقيقة واحدة",
                "بعد 5 دقائق",
                "بعد 15 دقيقة",
                "معطّل"
        };
        int[] values = {0, 1, 5, 15, -1};

        int currentMinutes = pinManager.getAutoLockMinutes();
        int currentIndex = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == currentMinutes) {
                currentIndex = i;
                break;
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("القفل التلقائي")
                .setSingleChoiceItems(labels, currentIndex,
                        (dialog, which) -> {
                            pinManager.setAutoLockMinutes(values[which]);
                            updateAutoLockValueText();
                            dialog.dismiss();
                        })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    // ══════════ إخفاء الأرصدة ══════════
    private void setupHideBalancesRow() {
        if (rowHideBalances == null) return;

        updateHideBalancesRowVisibility();
        switchHideBalances.setChecked(pinManager.isHideBalancesEnabled());

        switchHideBalances.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    pinManager.setHideBalancesEnabled(isChecked);
                    com.moazaziz.raseed.utils.CurrencyFormatter
                            .setHideBalances(isChecked);
                });
    }

    private void updateHideBalancesRowVisibility() {
        boolean show = pinManager.isLockEnabled();
        rowHideBalances.setVisibility(show ? View.VISIBLE : View.GONE);
        dividerHideBalances.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showSetPinDialog(boolean isChangeMode) {
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_set_pin, null);

        TextInputEditText editPin =
                view.findViewById(R.id.edit_pin);
        TextInputEditText editPinConfirm =
                view.findViewById(R.id.edit_pin_confirm);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(isChangeMode
                        ? R.string.pin_dialog_change_title
                        : R.string.pin_dialog_set_title)
                .setView(view)
                .create();

        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnSave = view.findViewById(R.id.btn_save);

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            if (!isChangeMode) switchPinLock.setChecked(false);
        });

        btnSave.setOnClickListener(v -> {
            String pin = editPin.getText() != null
                    ? editPin.getText().toString().trim() : "";
            String confirm = editPinConfirm.getText() != null
                    ? editPinConfirm.getText().toString().trim() : "";

            if (pin.length() != 4 || !pin.matches("\\d{4}")) return;
            if (!pin.equals(confirm)) return;

            pinManager.setPin(pin);
            switchPinLock.setChecked(true);
            updateChangePinVisibility();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void setupCurrencyRow(View root) {
        View rowCurrency = root.findViewById(R.id.row_currency);
        if (rowCurrency == null) return;
        rowCurrency.setOnClickListener(
                v -> showCurrencyPickerDialog());
    }

    private void showCurrencyPickerDialog() {
        String currentCurrency =
                CurrencyManager.getSavedCurrency(requireContext());

        int currentIndex = 0;
        for (int i = 0; i < CurrencyManager.CURRENCIES.length; i++) {
            if (CurrencyManager.CURRENCIES[i].equals(currentCurrency)) {
                currentIndex = i;
                break;
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("اختر العملة")
                .setSingleChoiceItems(
                        CurrencyManager.CURRENCY_NAMES,
                        currentIndex,
                        (dialog, which) -> {
                            CurrencyManager.saveCurrency(
                                    requireContext(),
                                    CurrencyManager.CURRENCIES[which]);
                            if (textCurrentCurrency != null) {
                                textCurrentCurrency.setText(
                                        CurrencyManager.getCurrencyName(
                                                requireContext()));
                            }
                        })
                .setPositiveButton(R.string.action_save,
                        (dialog, which) -> dialog.dismiss())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void setupShopTypeRow(View root) {
        View rowShopType = root.findViewById(R.id.row_shop_type);
        TextView textCurrentShopType =
                root.findViewById(R.id.text_current_shop_type);
        if (rowShopType == null) return;

        String currentType = requireContext().getSharedPreferences(
                        OnboardingActivity.PREFS_NAME,
                        Context.MODE_PRIVATE)
                .getString(OnboardingActivity.KEY_SHOP_TYPE,
                        OnboardingActivity.SHOP_TYPE_GENERAL);

        if (textCurrentShopType != null) {
            textCurrentShopType.setText(
                    getShopTypeLabel(currentType));
        }

        rowShopType.setOnClickListener(v ->
                showShopTypeDialog(textCurrentShopType));
    }

    private String getShopTypeLabel(String type) {
        switch (type) {
            case OnboardingActivity.SHOP_TYPE_CHARGING:
                return "⚡ محل شحن";
            case OnboardingActivity.SHOP_TYPE_DRINKS:
                return "🥤 محل مشروبات";
            case OnboardingActivity.SHOP_TYPE_GROCERY:
                return "🛒 بقالة";
            case OnboardingActivity.SHOP_TYPE_RESTAURANT:
                return "🍕 مطعم";
            case OnboardingActivity.SHOP_TYPE_PHARMACY:
                return "💊 صيدلية";
            case "barber":
                return "💇 صالون حلاقة";
            case "car_workshop":
                return "🔧 ورشة سيارات";
            case "clothing":
                return "👕 محل ملابس";
            case OnboardingActivity.SHOP_TYPE_GENERAL:
                return "🏪 نشاط عام";
            default:
                return "🏷️ " + type;
        }
    }

    private void showShopTypeDialog(TextView textCurrentShopType) {
        String[] labels = {
                "⚡ محل شحن",
                "🥤 محل مشروبات",
                "🛒 بقالة",
                "🍕 مطعم",
                "💊 صيدلية",
                "💇 صالون حلاقة",
                "🔧 ورشة سيارات",
                "👕 محل ملابس",
                "🏪 نشاط عام",
                "🏷️ نشاط آخر"
        };

        String[] typeKeys = {
                OnboardingActivity.SHOP_TYPE_CHARGING,
                OnboardingActivity.SHOP_TYPE_DRINKS,
                OnboardingActivity.SHOP_TYPE_GROCERY,
                OnboardingActivity.SHOP_TYPE_RESTAURANT,
                OnboardingActivity.SHOP_TYPE_PHARMACY,
                "barber",
                "car_workshop",
                "clothing",
                OnboardingActivity.SHOP_TYPE_GENERAL,
                OnboardingActivity.SHOP_TYPE_OTHER
        };

        new AlertDialog.Builder(requireContext())
                .setTitle("نوع النشاط")
                .setItems(labels, (dialog, which) -> {
                    if (typeKeys[which].equals(
                            OnboardingActivity.SHOP_TYPE_OTHER)) {
                        showCustomShopTypeDialog(textCurrentShopType);
                    } else {
                        saveShopType(typeKeys[which], textCurrentShopType);
                    }
                })
                .show();
    }

    private void showCustomShopTypeDialog(TextView textCurrentShopType) {
        androidx.appcompat.widget.AppCompatEditText input =
                new androidx.appcompat.widget.AppCompatEditText(
                        requireContext());
        input.setHint("اكتب نوع نشاطك");
        int padding = (int) (16 * getResources()
                .getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);

        new AlertDialog.Builder(requireContext())
                .setTitle("نشاط آخر")
                .setView(input)
                .setPositiveButton(R.string.action_save, (d, w) -> {
                    String custom = input.getText() != null
                            ? input.getText().toString().trim() : "";
                    if (custom.isEmpty()) {
                        Toast.makeText(requireContext(),
                                "اكتب نوع نشاطك",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    saveShopType(custom, textCurrentShopType);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void saveShopType(String type, TextView textCurrentShopType) {
        requireContext().getSharedPreferences(
                        OnboardingActivity.PREFS_NAME,
                        Context.MODE_PRIVATE)
                .edit()
                .putString(OnboardingActivity.KEY_SHOP_TYPE, type)
                .apply();
        if (textCurrentShopType != null) {
            textCurrentShopType.setText(getShopTypeLabel(type));
        }
        Toast.makeText(requireContext(),
                "تم تغيير نوع النشاط ✅",
                Toast.LENGTH_SHORT).show();
    }

    private void setupBackupRestoreRow(View root) {
        View rowBackupRestore =
                root.findViewById(R.id.row_backup_restore);
        rowBackupRestore.setOnClickListener(v ->
                startActivity(new Intent(getActivity(),
                        BackupRestoreActivity.class)));
    }

    private void setupManageItemsRow(View root) {
        View rowManageItems =
                root.findViewById(R.id.row_manage_items);
        rowManageItems.setOnClickListener(v ->
                startActivity(new Intent(getActivity(),
                        ItemListActivity.class)));
    }

    private void setupEditShopInfoRow(View root) {
        View rowShopInfo = root.findViewById(R.id.row_shop_info);
        if (rowShopInfo == null) return;
        rowShopInfo.setOnClickListener(
                v -> showEditShopInfoDialog());
    }

    private void showEditShopInfoDialog() {
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_shop_info, null);

        TextInputLayout layoutShopName =
                view.findViewById(R.id.layout_shop_name);
        TextInputEditText editShopName =
                view.findViewById(R.id.edit_shop_name);
        TextInputEditText editAdminName =
                view.findViewById(R.id.edit_admin_name);
        TextInputEditText editAdminPhone =
                view.findViewById(R.id.edit_admin_phone);

        SharedPreferences prefs =
                requireContext().getSharedPreferences(
                        OnboardingActivity.PREFS_NAME,
                        Context.MODE_PRIVATE);

        editShopName.setText(prefs.getString(
                OnboardingActivity.KEY_SHOP_NAME, ""));
        editAdminName.setText(prefs.getString(
                OnboardingActivity.KEY_ADMIN_NAME, ""));
        editAdminPhone.setText(prefs.getString(
                OnboardingActivity.KEY_ADMIN_PHONE, ""));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("تعديل بيانات النقطة")
                .setView(view)
                .create();

        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnSave = view.findViewById(R.id.btn_save);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String shopName = editShopName.getText() != null
                    ? editShopName.getText().toString().trim() : "";
            String adminName = editAdminName.getText() != null
                    ? editAdminName.getText().toString().trim() : "";
            String adminPhone = editAdminPhone.getText() != null
                    ? editAdminPhone.getText().toString().trim() : "";

            if (shopName.isEmpty()) {
                layoutShopName.setError("اسم النقطة مطلوب");
                return;
            }

            prefs.edit()
                    .putString(OnboardingActivity.KEY_SHOP_NAME,
                            shopName)
                    .putString(OnboardingActivity.KEY_ADMIN_NAME,
                            adminName)
                    .putString(OnboardingActivity.KEY_ADMIN_PHONE,
                            adminPhone)
                    .apply();

            if (textShopName != null) {
                textShopName.setText(shopName);
            }

            Toast.makeText(requireContext(), "تم حفظ البيانات ✅",
                    Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    // ══════════ كشف حساب جميع العملاء ══════════
    private void setupExportAllCustomersRow(View root) {
        View row = root.findViewById(R.id.row_export_all_customers);
        if (row == null) return;
        row.setOnClickListener(v -> exportAllCustomersStatement());
    }

    private void exportAllCustomersStatement() {
        Toast.makeText(requireContext(), "جاري التحضير...",
                Toast.LENGTH_SHORT).show();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CustomerWithBalance> customers =
                    AppDatabase.getInstance(requireContext())
                            .customerDao().getAllCustomersWithBalanceSync();

            if (getActivity() == null) return;

            if (customers == null || customers.isEmpty()) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(),
                                "لا يوجد عملاء لعرضهم",
                                Toast.LENGTH_SHORT).show());
                return;
            }

            PDFGenerator.generateAllCustomersStatement(
                    requireContext(), customers,
                    new PDFGenerator.OnPdfGeneratedCallback() {
                        @Override
                        public void onSuccess(File pdfFile) {
                            requireActivity().runOnUiThread(() ->
                                    sharePdfFile(pdfFile));
                        }

                        @Override
                        public void onError(String message) {
                            requireActivity().runOnUiThread(() ->
                                    Toast.makeText(requireContext(),
                                            "فشل: " + message,
                                            Toast.LENGTH_LONG).show());
                        }
                    });
        });
    }

    private void sharePdfFile(File pdfFile) {
        try {
            Uri uri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    pdfFile);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "كشف حساب جميع العملاء");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(
                    shareIntent, "مشاركة كشف الحساب"));

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "خطأ بالمشاركة: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    // ══════════ المصروفات ══════════
    private void setupExpensesRow(View root) {
        View row = root.findViewById(R.id.row_expenses);
        if (row == null) return;
        row.setOnClickListener(v ->
                startActivity(new Intent(getActivity(),
                        ExpenseListActivity.class)));
    }

    private void setupPrivacyPolicyRow(View root) {
        View rowPrivacy =
                root.findViewById(R.id.row_privacy_policy);
        if (rowPrivacy == null) return;
        rowPrivacy.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse(
                                "https://moazaziz1.github.io/balancex-privacy/"));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(requireContext(),
                        "لا يوجد متصفح متاح",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupHelpRow(View root) {
        View rowHelp = root.findViewById(R.id.row_help);
        if (rowHelp == null) return;
        rowHelp.setOnClickListener(v ->
                startActivity(new Intent(getActivity(),
                        HelpActivity.class)));
    }

    private void setupClearDataRow(View root) {
        View rowClearData = root.findViewById(R.id.row_clear_data);
        if (rowClearData == null) return;
        rowClearData.setOnClickListener(
                v -> showClearDataConfirmDialog());
    }

    private void showClearDataConfirmDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.settings_clear_data)
                .setMessage(R.string.settings_clear_data_confirm)
                .setPositiveButton(R.string.action_delete,
                        (dialog, which) ->
                                showClearDataSecondConfirm())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showClearDataSecondConfirm() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.settings_clear_data)
                .setMessage(R.string.settings_clear_data_confirm2)
                .setPositiveButton(
                        R.string.settings_clear_data_yes,
                        (dialog, which) -> clearAllData())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void clearAllData() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db =
                    AppDatabase.getInstance(requireContext());
            db.transactionDao().deleteAll();
            db.customerDao().deleteAll();
            db.itemDao().deleteAll();
            db.saleDao().deleteAll();

            requireActivity().runOnUiThread(() ->
                    Toast.makeText(requireContext(),
                            R.string.settings_clear_data_success,
                            Toast.LENGTH_SHORT).show());
        });
    }

    private void setupTestNotificationLongPress(View root) {
        View rowBackupRestore =
                root.findViewById(R.id.row_backup_restore);
        rowBackupRestore.setOnLongClickListener(v -> {
            showTestMenu();
            return true;
        });
    }

    private void showTestMenu() {
        new AlertDialog.Builder(requireContext())
                .setTitle("اختبار")
                .setItems(new String[]{
                        "اختبار الإشعار",
                        "اختبار تنبيه الديون"
                }, (dialog, which) -> {
                    if (which == 0) testNotification();
                    else testDebtAlert();
                })
                .show();
    }

    private void testNotification() {
        NotificationHelper.createNotificationChannels(
                requireContext());

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db =
                    AppDatabase.getInstance(requireContext());
            List<CustomerWithBalance> all =
                    db.customerDao().getAllCustomersWithBalanceSync();

            int count = 0;
            double total = 0;
            if (all != null) {
                for (CustomerWithBalance c : all) {
                    if (c.getBalance() > 0) {
                        count++;
                        total += c.getBalance();
                    }
                }
            }

            final int finalCount = count;
            final double finalTotal = total;

            if (getActivity() == null) return;

            requireActivity().runOnUiThread(() -> {
                if (finalCount == 0) {
                    Toast.makeText(requireContext(),
                            "ما في عملاء عندهم دين",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                NotificationHelper.showDailySummary(
                        requireContext(), finalCount, finalTotal);
                Toast.makeText(requireContext(),
                        "تم إرسال الإشعار ✅",
                        Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void testDebtAlert() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db =
                    AppDatabase.getInstance(requireContext());
            List<CustomerWithBalance> allCustomers =
                    db.customerDao().getAllCustomersWithBalanceSync();

            List<CustomerWithBalance> withDebt = new ArrayList<>();
            if (allCustomers != null) {
                for (CustomerWithBalance c : allCustomers) {
                    if (c.getBalance() > 0) withDebt.add(c);
                }
            }

            if (getActivity() == null) return;

            requireActivity().runOnUiThread(() -> {
                if (withDebt.isEmpty()) {
                    Toast.makeText(requireContext(),
                            "ما في عملاء عندهم دين",
                            Toast.LENGTH_SHORT).show();
                } else {
                    DebtAlertBottomSheet sheet =
                            DebtAlertBottomSheet.newInstance(withDebt);
                    sheet.show(getParentFragmentManager(),
                            "TestAlert");
                }
            });
        });
    }
}
