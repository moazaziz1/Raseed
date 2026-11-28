package com.moazaziz.raseed.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.moazaziz.raseed.R;
import com.google.android.material.appbar.MaterialToolbar;

public class HelpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        setupFaqItems();
        setupAskAssistantCard();
    }

    private void setupFaqItems() {
        setupFaqItem(R.id.faq_add_customer,
                R.id.faq_add_customer_answer);
        setupFaqItem(R.id.faq_add_transaction,
                R.id.faq_add_transaction_answer);
        setupFaqItem(R.id.faq_ai_assistant,
                R.id.faq_ai_assistant_answer);
        setupFaqItem(R.id.faq_qr,
                R.id.faq_qr_answer);
        setupFaqItem(R.id.faq_backup,
                R.id.faq_backup_answer);
        setupFaqItem(R.id.faq_export_all,
                R.id.faq_export_all_answer);
        setupFaqItem(R.id.faq_delete,
                R.id.faq_delete_answer);
        setupFaqItem(R.id.faq_currency,
                R.id.faq_currency_answer);
        setupFaqItem(R.id.faq_pin,
                R.id.faq_pin_answer);
    }

    private void setupFaqItem(int questionId, int answerId) {
        View question = findViewById(questionId);
        View answer = findViewById(answerId);
        if (question == null || answer == null) return;

        question.setOnClickListener(v -> {
            if (answer.getVisibility() == View.VISIBLE) {
                answer.setVisibility(View.GONE);
            } else {
                answer.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupAskAssistantCard() {
        View cardAskAssistant = findViewById(R.id.card_ask_assistant);
        if (cardAskAssistant == null) return;

        cardAskAssistant.setOnClickListener(v ->
                startActivity(new Intent(this,
                        com.moazaziz.raseed.ui.ai
                                .AiAssistantActivity.class)));
    }
}
