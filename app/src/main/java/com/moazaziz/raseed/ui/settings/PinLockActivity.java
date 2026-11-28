package com.moazaziz.raseed.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.ui.MainActivity;
import com.moazaziz.raseed.utils.PinManager;

public class PinLockActivity extends AppCompatActivity {

    private static final int PIN_LENGTH = 4;

    private PinManager pinManager;
    private final StringBuilder enteredPin = new StringBuilder();

    private String firstEntryForConfirmation = null;

    private TextView textTitle;
    private TextView textError;
    private View[] dots;
    private View btnUseBiometric;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        pinManager = new PinManager(getApplicationContext());

        if (!pinManager.isLockEnabled()) {
            goToMainActivity();
            return;
        }

        setContentView(R.layout.activity_pin_lock);
        bindViews();
        setupKeypad();
        updateTitleForCurrentMode();
        setupBiometricIfAvailable();
        btnUseBiometric = findViewById(R.id.btn_use_biometric);

    }


    private void bindViews() {
        textTitle = findViewById(R.id.text_pin_title);
        textError = findViewById(R.id.text_pin_error);
        dots = new View[]{
                findViewById(R.id.dot_1),
                findViewById(R.id.dot_2),
                findViewById(R.id.dot_3),
                findViewById(R.id.dot_4)
        };
        btnUseBiometric = findViewById(R.id.btn_use_biometric);
        setupForgotPinButton();
    }

    // ══════════ البصمة ══════════
    private void setupBiometricIfAvailable() {
        if (btnUseBiometric == null) return;

        boolean isVerificationMode = pinManager.hasPinSet();
        boolean biometricEnabled = pinManager.isBiometricEnabled();
        boolean biometricAvailable = canUseBiometric();

        if (isVerificationMode && biometricEnabled && biometricAvailable) {
            btnUseBiometric.setVisibility(View.VISIBLE);
            btnUseBiometric.setOnClickListener(v -> showBiometricPrompt());
            showBiometricPrompt();
        } else {
            btnUseBiometric.setVisibility(View.GONE);
        }
    }

    private boolean canUseBiometric() {
        BiometricManager biometricManager = BiometricManager.from(this);
        int result = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG);
        return result == BiometricManager.BIOMETRIC_SUCCESS;
    }

    private void showBiometricPrompt() {
        BiometricPrompt.PromptInfo promptInfo =
                new BiometricPrompt.PromptInfo.Builder()
                        .setTitle("تسجيل الدخول ببصمتك")
                        .setSubtitle("ضع إصبعك على المستشعر للمتابعة")
                        .setNegativeButtonText("استخدم رمز PIN")
                        .build();

        BiometricPrompt biometricPrompt = new BiometricPrompt(
                this,
                ContextCompat.getMainExecutor(this),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(
                            BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        goToMainActivity();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode,
                                                      CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        // المستخدم اختار "استخدم رمز PIN" أو ألغى — يضل بشاشة الأرقام
                    }
                });

        biometricPrompt.authenticate(promptInfo);
    }

    private void setupKeypad() {
        int[] digitButtonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        };
        for (int id : digitButtonIds) {
            Button button = findViewById(id);
            button.setOnClickListener(v -> onDigitPressed(((Button) v).getText().toString()));
        }

        Button deleteButton = findViewById(R.id.btn_delete);
        deleteButton.setOnClickListener(v -> onDeletePressed());
    }
    private void setupForgotPinButton() {
        View textForgotPin = findViewById(R.id.text_forgot_pin);
        if (textForgotPin == null) return;

        boolean isVerificationMode = pinManager.hasPinSet();
        textForgotPin.setVisibility(
                isVerificationMode ? View.VISIBLE : View.GONE);

        textForgotPin.setOnClickListener(v -> showForgotPinConfirmDialog());
    }

    private void showForgotPinConfirmDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("نسيت الرمز؟")
                .setMessage("سيتم إلغاء قفل PIN بالكامل، ويمكنك تفعيله من جديد بعد الدخول عبر الإعدادات. بياناتك (العملاء، المعاملات) لن تتأثر إطلاقاً. متابعة؟")
                .setPositiveButton("نعم، إلغاء القفل", (dialog, which) -> {
                    pinManager.clearPin();
                    goToMainActivity();
                })
                .setNegativeButton("رجوع", null)
                .show();
    }

    private void onDigitPressed(String digit) {
        if (enteredPin.length() >= PIN_LENGTH) {
            return;
        }
        textError.setVisibility(View.INVISIBLE);
        enteredPin.append(digit);
        refreshDots();

        if (enteredPin.length() == PIN_LENGTH) {
            new Handler(Looper.getMainLooper()).postDelayed(this::onPinComplete, 150);
        }
    }

    private void onDeletePressed() {
        if (enteredPin.length() > 0) {
            enteredPin.deleteCharAt(enteredPin.length() - 1);
            refreshDots();
        }
    }

    private void refreshDots() {
        for (int i = 0; i < dots.length; i++) {
            boolean filled = i < enteredPin.length();
            dots[i].setBackgroundResource(
                    filled ? R.drawable.bg_pin_dot_filled : R.drawable.bg_pin_dot_empty
            );
        }
    }

    private void onPinComplete() {
        boolean isSettingNewPin = !pinManager.hasPinSet();

        if (isSettingNewPin) {
            handleSetupFlow();
        } else {
            handleVerificationFlow();
        }
    }

    private void handleSetupFlow() {
        String currentEntry = enteredPin.toString();

        if (firstEntryForConfirmation == null) {
            firstEntryForConfirmation = currentEntry;
            resetEntryUi();
            textTitle.setText(R.string.pin_continue);
            return;
        }

        if (firstEntryForConfirmation.equals(currentEntry)) {
            pinManager.setPin(currentEntry);
            goToMainActivity();
        } else {
            firstEntryForConfirmation = null;
            showError();
            updateTitleForCurrentMode();
        }
    }

    private void handleVerificationFlow() {
        String currentEntry = enteredPin.toString();

        if (pinManager.verifyPin(currentEntry)) {
            goToMainActivity();
        } else {
            showError();
        }
    }

    private void showError() {
        textError.setVisibility(View.VISIBLE);
        resetEntryUi();
    }

    private void resetEntryUi() {
        enteredPin.setLength(0);
        refreshDots();
    }

    private void updateTitleForCurrentMode() {
        boolean isSettingNewPin = !pinManager.hasPinSet();
        textTitle.setText(isSettingNewPin ? R.string.pin_set_title : R.string.pin_enter_title);
    }

    private void goToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
