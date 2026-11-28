package com.moazaziz.raseed.ui.ai;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;

import java.util.ArrayList;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private final List<ChatMessage> messages = new ArrayList<>();

    public void addMessage(ChatMessage message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                         int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        holder.textMessage.setText(msg.getText());

        if (msg.isUser()) {
            holder.container.setGravity(Gravity.END);
            holder.textMessage.setBackgroundResource(
                    R.drawable.bg_chat_bubble_user);
            holder.textMessage.setTextColor(0xFFFFFFFF);
        } else {
            holder.container.setGravity(Gravity.START);
            holder.textMessage.setBackgroundResource(
                    R.drawable.bg_chat_bubble_ai);
            holder.textMessage.setTextColor(0xFF1A1A2E);
        }

        holder.textMessage.setOnLongClickListener(v -> {
            showMessageOptions(v.getContext(), msg.getText());
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    private void showMessageOptions(android.content.Context context,
                                    String text) {
        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setItems(new String[]{"📋 نسخ", "📤 مشاركة"},
                        (dialog, which) -> {
                            if (which == 0) {
                                copyToClipboard(context, text);
                            } else {
                                shareText(context, text);
                            }
                        })
                .show();
    }

    private void copyToClipboard(android.content.Context context,
                                 String text) {
        android.content.ClipboardManager clipboard =
                (android.content.ClipboardManager) context
                        .getSystemService(
                                android.content.Context.CLIPBOARD_SERVICE);
        android.content.ClipData clip =
                android.content.ClipData.newPlainText("رسالة", text);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            android.widget.Toast.makeText(context, "تم النسخ ✅",
                    android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void shareText(android.content.Context context, String text) {
        android.content.Intent shareIntent =
                new android.content.Intent(
                        android.content.Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, text);
        context.startActivity(
                android.content.Intent.createChooser(
                        shareIntent, "مشاركة عبر"));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout container;
        TextView textMessage;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = (LinearLayout) itemView;
            textMessage = itemView.findViewById(R.id.text_message);
        }
    }
}
