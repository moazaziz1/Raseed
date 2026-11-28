package com.moazaziz.raseed.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import com.google.android.gms.auth.GoogleAuthUtil;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.Scope;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DriveBackupManager {

    private static final String FOLDER_NAME = "ميزان - النسخ الاحتياطية";
    private static final String BACKUP_FILE_NAME = "mizan_backup.json";
    private static final String DRIVE_API = "https://www.googleapis.com/drive/v3";
    private static final String DRIVE_UPLOAD_API =
            "https://www.googleapis.com/upload/drive/v3";
    private static final String DRIVE_FILE_SCOPE =
            "https://www.googleapis.com/auth/drive.file";

    public interface DriveCallback {
        void onSuccess(String message);
        void onError(String errorMessage);
    }

    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public DriveBackupManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public Intent getSignInIntent() {
        GoogleSignInOptions options = new GoogleSignInOptions
                .Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope(DRIVE_FILE_SCOPE))
                .build();

        GoogleSignInClient client = GoogleSignIn.getClient(context, options);
        return client.getSignInIntent();
    }

    public boolean isSignedIn() {
        return GoogleSignIn.getLastSignedInAccount(context) != null;
    }

    public String getSignedInEmail() {
        GoogleSignInAccount account =
                GoogleSignIn.getLastSignedInAccount(context);
        return account != null ? account.getEmail() : null;
    }

    public void signOut() {
        GoogleSignInOptions options = new GoogleSignInOptions
                .Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .build();
        GoogleSignIn.getClient(context, options).signOut();
    }

    public void uploadBackup(BackupManager backupManager,
                             DriveCallback callback) {

        GoogleSignInAccount account =
                GoogleSignIn.getLastSignedInAccount(context);
        if (account == null || account.getAccount() == null) {
            callback.onError("لم يتم تسجيل الدخول بحساب Google بعد");
            return;
        }

        executor.execute(() -> {
            try {
                // 1. جيب access token فعلي (نداء شبكة، لازم يكون بخيط منفصل)
                String scope = "oauth2:" + DRIVE_FILE_SCOPE;
                String token = GoogleAuthUtil.getToken(
                        context, account.getAccount(), scope);

                // 2. جهّز ملف مؤقت بالبيانات
                File tempFile = new File(
                        context.getCacheDir(), BACKUP_FILE_NAME);

                final Exception[] exportError = {null};
                final boolean[] exportDone = {false};

                backupManager.exportBackup(
                        Uri.fromFile(tempFile),
                        new BackupManager.BackupCallback() {
                            @Override
                            public void onSuccess(String message) {
                                exportDone[0] = true;
                            }

                            @Override
                            public void onError(String errorMessage) {
                                exportError[0] =
                                        new Exception(errorMessage);
                                exportDone[0] = true;
                            }
                        });

                int waited = 0;
                while (!exportDone[0] && waited < 8000) {
                    Thread.sleep(50);
                    waited += 50;
                }

                if (exportError[0] != null) {
                    throw exportError[0];
                }

                // 3. ابحث عن المجلد أو أنشئه
                String folderId = findOrCreateFolder(token);

                // 4. ابحث عن ملف موجود سابقاً بنفس المجلد
                String existingFileId = findExistingFile(token, folderId);

                if (existingFileId != null) {
                    updateFile(token, existingFileId, tempFile);
                } else {
                    createFile(token, folderId, tempFile);
                }

                callback.onSuccess(
                        "تم حفظ النسخة الاحتياطية على Drive بنجاح ✅");

            } catch (Exception e) {
                callback.onError("فشل الرفع: "
                        + (e.getMessage() != null
                        ? e.getMessage() : "خطأ غير معروف"));
            }
        });
    }

    private String findOrCreateFolder(String token) throws Exception {
        String query = "mimeType='application/vnd.google-apps.folder' "
                + "and name='" + FOLDER_NAME + "' and trashed=false";
        String url = DRIVE_API + "/files?q=" + Uri.encode(query)
                + "&spaces=drive&fields=files(id,name)";

        JSONObject result = doGetRequest(url, token);
        JSONArray files = result.getJSONArray("files");

        if (files.length() > 0) {
            return files.getJSONObject(0).getString("id");
        }

        JSONObject metadata = new JSONObject();
        metadata.put("name", FOLDER_NAME);
        metadata.put("mimeType", "application/vnd.google-apps.folder");

        JSONObject created = doPostJson(
                DRIVE_API + "/files", token, metadata);
        return created.getString("id");
    }

    private String findExistingFile(String token, String folderId)
            throws Exception {
        String query = "name='" + BACKUP_FILE_NAME + "' and '"
                + folderId + "' in parents and trashed=false";
        String url = DRIVE_API + "/files?q=" + Uri.encode(query)
                + "&spaces=drive&fields=files(id,name)";

        JSONObject result = doGetRequest(url, token);
        JSONArray files = result.getJSONArray("files");

        if (files.length() > 0) {
            return files.getJSONObject(0).getString("id");
        }
        return null;
    }

    private void createFile(String token, String folderId, File file)
            throws Exception {
        JSONObject metadata = new JSONObject();
        metadata.put("name", BACKUP_FILE_NAME);
        metadata.put("parents", new JSONArray().put(folderId));

        uploadMultipart(DRIVE_UPLOAD_API
                + "/files?uploadType=multipart", token, metadata, file);
    }

    private void updateFile(String token, String fileId, File file)
            throws Exception {
        JSONObject metadata = new JSONObject();

        uploadMultipart(DRIVE_UPLOAD_API + "/files/" + fileId
                + "?uploadType=multipart", token, metadata, file);
    }

    private void uploadMultipart(String urlStr, String token,
                                 JSONObject metadata, File file)
            throws Exception {

        String boundary = "mizan_backup_boundary";
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(urlStr.contains("/files/") ? "PATCH" : "POST");
        conn.setRequestProperty("Authorization", "Bearer " + token);
        conn.setRequestProperty("Content-Type",
                "multipart/related; boundary=" + boundary);
        conn.setDoOutput(true);
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(30000);

        try (DataOutputStream out =
                     new DataOutputStream(conn.getOutputStream())) {

            out.writeBytes("--" + boundary + "\r\n");
            out.writeBytes("Content-Type: application/json; charset=UTF-8\r\n\r\n");
            out.write(metadata.toString().getBytes(StandardCharsets.UTF_8));
            out.writeBytes("\r\n--" + boundary + "\r\n");
            out.writeBytes("Content-Type: application/json\r\n\r\n");

            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[4096];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }

            out.writeBytes("\r\n--" + boundary + "--");
        }

        int code = conn.getResponseCode();
        if (code < 200 || code >= 300) {
            String error = readStream(conn.getErrorStream());
            throw new Exception("رفع الملف فشل (" + code + "): " + error);
        }
        readStream(conn.getInputStream());
    }

    private JSONObject doGetRequest(String urlStr, String token)
            throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + token);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);

        int code = conn.getResponseCode();
        InputStream stream = code >= 200 && code < 300
                ? conn.getInputStream() : conn.getErrorStream();
        String response = readStream(stream);

        if (code < 200 || code >= 300) {
            throw new Exception("خطأ Drive (" + code + "): " + response);
        }
        return new JSONObject(response);
    }

    private JSONObject doPostJson(String urlStr, String token,
                                  JSONObject body) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + token);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);

        try (DataOutputStream out =
                     new DataOutputStream(conn.getOutputStream())) {
            out.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        InputStream stream = code >= 200 && code < 300
                ? conn.getInputStream() : conn.getErrorStream();
        String response = readStream(stream);

        if (code < 200 || code >= 300) {
            throw new Exception("خطأ Drive (" + code + "): " + response);
        }
        return new JSONObject(response);
    }

    private String readStream(InputStream stream) throws Exception {
        if (stream == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
