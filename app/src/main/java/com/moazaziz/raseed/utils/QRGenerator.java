package com.moazaziz.raseed.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import com.moazaziz.raseed.data.model.Transaction;

import org.json.JSONException;
import org.json.JSONObject;

public class QRGenerator {

    private static final int DEFAULT_SIZE = 512;

    private QRGenerator() {
    }

    public static String buildInvoiceQrContent(Transaction transaction) {
        try {
            JSONObject json = new JSONObject();
            json.put("invoiceNumber", transaction.getInvoiceNumber());
            json.put("customerId", transaction.getCustomerId());
            json.put("amount", transaction.getAmount());
            json.put("date", transaction.getDate());
            return json.toString();
        } catch (JSONException e) {
            return transaction.getInvoiceNumber();
        }
    }

    public static Bitmap generate(String content) {
        return generate(content, DEFAULT_SIZE);
    }

    public static Bitmap generate(String content, int size) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size);

            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return bitmap;
        } catch (WriterException e) {
            return null;
        }
    }
}
