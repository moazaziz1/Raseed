package com.moazaziz.raseed.utils;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiAssistantService {

    public interface OnResponseCallback {
        void onSuccess(String response);
        void onError(String message);
    }

    private static final String ENDPOINT =
            "https://api.openai.com/v1/chat/completions";

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();
    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public void ask(String contextInfo, String userQuestion,
                    OnResponseCallback callback) {

        executor.execute(() -> {
            try {
                String result = callOpenAiApi(contextInfo, userQuestion);
                mainHandler.post(() -> callback.onSuccess(result));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(
                        e.getMessage() != null
                                ? e.getMessage()
                                : "فشل الاتصال بالمساعد"));
            }
        });
    }

    private String callOpenAiApi(String contextInfo, String question)
            throws Exception {

        URL url = new URL(ENDPOINT);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization",
                "Bearer " + GeminiConfig.API_KEY);
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);

        String systemPrompt = buildSystemPrompt(contextInfo);

        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);

        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", question);

        JSONArray messages = new JSONArray();
        messages.put(systemMessage);
        messages.put(userMessage);

        JSONObject body = new JSONObject();
        body.put("model", "gpt-4o-mini");
        body.put("messages", messages);
        body.put("temperature", 0.3);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = body.toString().getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = conn.getResponseCode();

        java.io.InputStream stream = responseCode >= 200
                && responseCode < 300
                ? conn.getInputStream()
                : conn.getErrorStream();

        StringBuilder responseText = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                responseText.append(line);
            }
        }

        if (responseCode < 200 || responseCode >= 300) {
            throw new Exception("خطأ من الخادم (" + responseCode + "): "
                    + responseText);
        }

        JSONObject responseJson = new JSONObject(responseText.toString());
        JSONArray choices = responseJson.getJSONArray("choices");
        JSONObject firstChoice = choices.getJSONObject(0);
        JSONObject message = firstChoice.getJSONObject("message");
        String text = message.getString("content");

        return text.trim();
    }

    private String buildSystemPrompt(String contextInfo) {
        return "أنت مساعد ذكي شامل ومتكامل داخل تطبيق \"ميزان\" لإدارة "
                + "الديون والمبيعات. أنت قادر على الإجابة عن أي سؤال "
                + "في أي مجال يطرحه المستخدم — سواء كان متعلقاً "
                + "بحسابه وعملائه بالتطبيق، أو حسابات رياضية، أو "
                + "معلومات عامة، أو نصائح تجارية، أو أي موضوع آخر "
                + "مهما كان.\n\n"
                + "قواعد الإجابة:\n"
                + "- أجب دائماً باللغة العربية ما لم يطلب المستخدم "
                + "لغة أخرى.\n"
                + "- كن مفيداً وشاملاً بإجابتك، ولا تتردد بإعطاء "
                + "تفاصيل كاملة إذا احتاج السؤال ذلك.\n"
                + "- إذا سُئلت عن عميل أو بيانات بالحساب، استخدم "
                + "المعلومات المرفقة أدناه بدقة.\n"
                + "- إذا كانت الإجابة موجودة كرقم جاهز محسوب مسبقاً "
                + "بالمعلومات أدناه (مثل إجماليات شهر أو أسبوع)، "
                + "استخدم ذلك الرقم مباشرة ولا تحاول جمع المعاملات "
                + "يدوياً بنفسك.\n"
                + "- إذا طُلب منك حساب رياضي غير موجود مسبقاً، نفّذه "
                + "بنفسك بدقة واعرض النتيجة النهائية بوضوح.\n\n"
                + "معلومات حالية عن حساب المستخدم بتطبيق ميزان:\n"
                + contextInfo;
    }
}
