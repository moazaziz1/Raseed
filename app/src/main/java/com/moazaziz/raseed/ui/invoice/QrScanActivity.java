package com.moazaziz.raseed.ui.invoice;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.database.AppDatabase;
import com.moazaziz.raseed.data.dao.TransactionDao;
import com.moazaziz.raseed.data.model.Transaction;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * شاشة مسح رمز QR لفتح فاتورة موجودة مباشرة. تستخدم مكتبة
 * zxing-android-embedded لفتح الكاميرا ومسح الكود تلقائياً،
 * ثم تستخرج رقم الفاتورة من محتوى JSON المُشفّر بالرمز،
 * وتبحث عنها بقاعدة البيانات لفتح InvoiceActivity المطابقة.
 */
public class QrScanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startScanner();
    }

    private void startScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats("QR_CODE");
        integrator.setPrompt(getString(R.string.invoice_title));
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(true);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result == null) {
            finish();
            return;
        }

        if (result.getContents() == null) {
            finish();
            return;
        }

        handleScannedContent(result.getContents());
    }

    private void handleScannedContent(String content) {
        String invoiceNumber = extractInvoiceNumber(content);

        if (invoiceNumber == null) {
            Toast.makeText(this, R.string.invoice_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            TransactionDao dao = AppDatabase.getInstance(getApplicationContext()).transactionDao();
            Transaction transaction = dao.getTransactionByInvoiceNumber(invoiceNumber);

            runOnUiThread(() -> {
                if (transaction == null) {
                    Toast.makeText(this, R.string.invoice_not_found, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                Intent intent = new Intent(this, InvoiceActivity.class);
                intent.putExtra(InvoiceActivity.EXTRA_TRANSACTION_ID, transaction.getId());
                startActivity(intent);
                finish();
            });
        });
    }

    private String extractInvoiceNumber(String content) {
        try {
            JSONObject json = new JSONObject(content);
            if (json.has("invoiceNumber")) {
                return json.getString("invoiceNumber");
            }
        } catch (JSONException e) {
            if (content.startsWith("INV-")) {
                return content;
            }
        }
        return null;
    }
}
