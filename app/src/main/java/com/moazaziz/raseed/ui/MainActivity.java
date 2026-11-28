package com.moazaziz.raseed.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.ui.customers.AddCustomerActivity;
import com.moazaziz.raseed.ui.sales.AddSaleActivity;
import com.moazaziz.raseed.ui.settings.PinLockActivity;
import com.moazaziz.raseed.ui.transaction.AddTransactionActivity;
import com.moazaziz.raseed.utils.PinManager;
import com.moazaziz.raseed.utils.SecurityManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private PinManager pinManager;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        // سواء وافق أو رفض، التطبيق يستمر عادي
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        android.util.Log.d("PIN_DEBUG", "MainActivity onCreate CALLED");

        if (SecurityManager.isDeviceRooted()) {
            new AlertDialog.Builder(this)
                    .setTitle("تحذير أمني")
                    .setMessage("هذا الجهاز معدّل (Rooted). لا يمكن تشغيل التطبيق لأسباب أمنية.")
                    .setPositiveButton("حسناً", (d, w) -> finish())
                    .setCancelable(false)
                    .show();
            return;
        }

        setContentView(R.layout.activity_main);

        pinManager = new PinManager(getApplicationContext());

        requestNotificationPermissionIfNeeded();

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment == null) return;

        navController = navHostFragment.getNavController();
        BottomNavigationView bottomNav =
                findViewById(R.id.bottom_navigation);
        NavigationUI.setupWithNavController(bottomNav, navController);

        FloatingActionButton fab =
                findViewById(R.id.fab_add_transaction);

        // ══ إظهار/إخفاء الزر حسب التبويب الحالي ══
        navController.addOnDestinationChangedListener(
                (controller, destination, arguments) -> {
                    int id = destination.getId();
                    boolean shouldShow =
                            id == R.id.dashboardFragment
                                    || id == R.id.customerListFragment
                                    || id == R.id.salesFragment;

                    if (shouldShow) {
                        fab.show();
                    } else {
                        fab.hide();
                    }
                });

        // ══ حركة التبويبات ══
        bottomNav.setOnItemSelectedListener(item -> {
            View v = bottomNav.findViewById(item.getItemId());
            if (v != null) {
                v.performHapticFeedback(
                        HapticFeedbackConstants.KEYBOARD_TAP);

                v.setScaleX(0.7f);
                v.setScaleY(0.7f);
                v.setRotation(-12f);
                v.animate()
                        .scaleX(1f).scaleY(1f)
                        .rotation(0f)
                        .translationY(-8f)
                        .setDuration(280)
                        .setInterpolator(
                                new OvershootInterpolator(3.5f))
                        .withEndAction(() -> v.animate()
                                .translationY(0f)
                                .setDuration(160)
                                .start())
                        .start();
            }
            return NavigationUI.onNavDestinationSelected(
                    item, navController);
        });

        // ══ الـ FAB ══
        fab.setOnClickListener(v -> {
            v.performHapticFeedback(
                    HapticFeedbackConstants.KEYBOARD_TAP);

            v.animate()
                    .scaleX(0.82f).scaleY(0.82f)
                    .rotation(90f)
                    .setDuration(120)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f).scaleY(1f)
                            .rotation(0f)
                            .setDuration(180)
                            .setInterpolator(
                                    new OvershootInterpolator(2.5f))
                            .start())
                    .start();

            int currentDest =
                    navController.getCurrentDestination() != null
                            ? navController.getCurrentDestination()
                            .getId() : -1;

            if (currentDest == R.id.customerListFragment) {
                startActivity(new Intent(this,
                        AddCustomerActivity.class));
            } else if (currentDest == R.id.salesFragment) {
                startActivity(new Intent(this,
                        AddSaleActivity.class));
            } else {
                startActivity(new Intent(this,
                        AddTransactionActivity.class));
            }
        });

        // ══ فتح تبويب معيّن عند القدوم من رابط سريع ══
        handleOpenTabExtra(getIntent());
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (pinManager != null) {
            pinManager.recordBackgroundTime();
            android.util.Log.d("PIN_DEBUG", "MainActivity onPause - recorded background time");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean shouldLock = pinManager != null && pinManager.shouldLockNow();
        android.util.Log.d("PIN_DEBUG", "MainActivity onResume - shouldLock=" + shouldLock);
        if (shouldLock) {
            startActivity(new Intent(this, PinLockActivity.class));
        }
    }

    /** طلب صلاحية الإشعارات (إلزامي بأندرويد 13+) */
    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return; // ما محتاجة قبل أندرويد 13
        }

        boolean alreadyGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;

        if (!alreadyGranted) {
            notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void handleOpenTabExtra(Intent intent) {
        if (intent == null) return;
        String openTab = intent.getStringExtra("open_tab");
        if ("sales".equals(openTab) && navController != null) {
            navController.navigate(R.id.salesFragment);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleOpenTabExtra(intent);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
