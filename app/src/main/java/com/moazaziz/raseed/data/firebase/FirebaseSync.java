package com.moazaziz.raseed.data.firebase;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * نقطة الاتصال المركزية بـ Firestore.
 * كل عمليات المزامنة (رفع/تنزيل بيانات) رح تمر من هون.
 */
public final class FirebaseSync {

    private static final String TAG = "FirebaseSync";
    private static FirebaseFirestore db;

    private FirebaseSync() {}

    public static FirebaseFirestore getDb() {
        if (db == null) {
            db = FirebaseFirestore.getInstance();
        }
        return db;
    }

    /** اختبار بسيط: يكتب وثيقة تجريبية للتأكد من الاتصال */
    public static void testConnection() {
        Map<String, Object> testData = new HashMap<>();
        testData.put("message", "الاتصال شغال ✅");
        testData.put("timestamp", System.currentTimeMillis());

        getDb().collection("test")
                .document("connection_check")
                .set(testData)
                .addOnSuccessListener(unused ->
                        Log.d(TAG, "Firebase متصل بنجاح!"))
                .addOnFailureListener(e ->
                        Log.e(TAG, "فشل الاتصال: " + e.getMessage()));
    }
}
