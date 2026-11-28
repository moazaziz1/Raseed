package com.moazaziz.raseed.ui.settings;

import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.utils.BackupManager;
import com.moazaziz.raseed.utils.DriveBackupManager;
import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BackupRestoreActivity extends AppCompatActivity {

    private BackupManager backupManager;
    private DriveBackupManager driveBackupManager;

    private Button btnExport;
    private Button btnImport;
    private View layoutProgress;

    private View rowDriveBackup;
    private TextView textDriveStatus;

    private final ActivityResultLauncher<String> createDocumentLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"),
                    this::onExportDestinationSelected);

    private final ActivityResultLauncher<String[]> openDocumentLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                    this::onImportSourceSelected);

    private final ActivityResultLauncher<Intent> googleSignInLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            onGoogleSignInSuccess();
                        } else {
                            Toast.makeText(this,
                                    "تم إلغاء تسجيل الدخول",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup_restore);

        backupManager = new BackupManager((Application) getApplicationContext());
        driveBackupManager = new DriveBackupManager(this);

        setupToolbar();
        bindViews();
        setupButtons();
        setupDriveRow();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        btnExport = findViewById(R.id.btn_export);
        btnImport = findViewById(R.id.btn_import);
        layoutProgress = findViewById(R.id.layout_progress);
        rowDriveBackup = findViewById(R.id.row_drive_backup);
        textDriveStatus = findViewById(R.id.text_drive_status);
    }

    private void setupButtons() {
        btnExport.setOnClickListener(v -> {
            String fileName = "balancex_backup_" + buildTimestampSuffix() + ".json";
            createDocumentLauncher.launch(fileName);
        });

        btnImport.setOnClickListener(v -> showImportConfirmationDialog());
    }

    // ══════════ Google Drive ══════════
    private void setupDriveRow() {
        if (rowDriveBackup == null) return;

        updateDriveStatusText();

        rowDriveBackup.setOnClickListener(v -> {
            if (driveBackupManager.isSignedIn()) {
                startDriveUpload();
            } else {
                googleSignInLauncher.launch(
                        driveBackupManager.getSignInIntent());
            }
        });

        rowDriveBackup.setOnLongClickListener(v -> {
            if (driveBackupManager.isSignedIn()) {
                showChangeAccountDialog();
            }
            return true;
        });
    }

    private void showChangeAccountDialog() {
        new AlertDialog.Builder(this)
                .setTitle("تغيير الحساب")
                .setMessage("هل تريد تسجيل الخروج من "
                        + driveBackupManager.getSignedInEmail()
                        + " واختيار حساب آخر؟")
                .setPositiveButton("تغيير", (d, w) -> {
                    driveBackupManager.signOut();
                    updateDriveStatusText();
                    googleSignInLauncher.launch(
                            driveBackupManager.getSignInIntent());
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void updateDriveStatusText() {
        if (textDriveStatus == null) return;
        if (driveBackupManager.isSignedIn()) {
            textDriveStatus.setText(
                    "متصل: " + driveBackupManager.getSignedInEmail());
        } else {
            textDriveStatus.setText("اضغط لتسجيل الدخول وحفظ نسخة");
        }
    }

    private void onGoogleSignInSuccess() {
        updateDriveStatusText();
        Toast.makeText(this, "تم تسجيل الدخول ✅",
                Toast.LENGTH_SHORT).show();
        startDriveUpload();
    }

    private void startDriveUpload() {
        Toast.makeText(this, "جاري الرفع على Drive...",
                Toast.LENGTH_SHORT).show();

        driveBackupManager.uploadBackup(backupManager,
                new DriveBackupManager.DriveCallback() {
                    @Override
                    public void onSuccess(String message) {
                        runOnUiThread(() ->
                                Toast.makeText(BackupRestoreActivity.this,
                                        message, Toast.LENGTH_LONG).show());
                    }

                    @Override
                    public void onError(String errorMessage) {
                        runOnUiThread(() ->
                                Toast.makeText(BackupRestoreActivity.this,
                                        errorMessage, Toast.LENGTH_LONG).show());
                    }
                });
    }

    private String buildTimestampSuffix() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
    }

    private void onExportDestinationSelected(Uri uri) {
        if (uri == null) {
            return;
        }
        setLoading(true);

        AppDatabase.databaseWriteExecutor.execute(() ->
                backupManager.exportBackup(uri, new BackupManager.BackupCallback() {
                    @Override
                    public void onSuccess(String message) {
                        runOnUiThread(() -> {
                            setLoading(false);
                            Toast.makeText(BackupRestoreActivity.this, message, Toast.LENGTH_LONG).show();
                        });
                    }

                    @Override
                    public void onError(String errorMessage) {
                        runOnUiThread(() -> {
                            setLoading(false);
                            Toast.makeText(BackupRestoreActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        });
                    }
                })
        );
    }

    private void showImportConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.backup_import_confirm_title)
                .setMessage(R.string.backup_import_confirm_message)
                .setPositiveButton(R.string.backup_import_button, (dialog, which) ->
                        openDocumentLauncher.launch(new String[]{"application/json"})
                )
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void onImportSourceSelected(Uri uri) {
        if (uri == null) {
            return;
        }
        setLoading(true);

        AppDatabase.databaseWriteExecutor.execute(() ->
                backupManager.importBackup(uri, new BackupManager.BackupCallback() {
                    @Override
                    public void onSuccess(String message) {
                        runOnUiThread(() -> {
                            setLoading(false);
                            Toast.makeText(BackupRestoreActivity.this, message, Toast.LENGTH_LONG).show();
                        });
                    }

                    @Override
                    public void onError(String errorMessage) {
                        runOnUiThread(() -> {
                            setLoading(false);
                            Toast.makeText(BackupRestoreActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        });
                    }
                })
        );
    }

    private void setLoading(boolean loading) {
        layoutProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnExport.setEnabled(!loading);
        btnImport.setEnabled(!loading);
    }
}
