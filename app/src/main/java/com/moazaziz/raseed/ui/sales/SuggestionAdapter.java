package com.moazaziz.raseed.ui.sales;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;

import java.util.ArrayList;
import java.util.List;

public class SuggestionAdapter extends
        RecyclerView.Adapter<SuggestionAdapter.ViewHolder> {

    public static class Suggestion {
        public final String icon;
        public final String title;
        public final String subtitle;
        public final Object data;

        public Suggestion(String icon, String title, String subtitle,
                          Object data) {
            this.icon = icon;
            this.title = title;
            this.subtitle = subtitle;
            this.data = data;
        }
    }

    public interface OnSuggestionClickListener {
        void onClick(Suggestion suggestion);
    }

    private List<Suggestion> suggestions = new ArrayList<>();
    private final OnSuggestionClickListener listener;

    public SuggestionAdapter(OnSuggestionClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Suggestion> newList) {
        suggestions = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                         int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_suggestion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Suggestion s = suggestions.get(position);
        holder.icon.setText(s.icon);
        holder.title.setText(s.title);
        holder.subtitle.setText(s.subtitle);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(s);
        });
    }

    @Override
    public int getItemCount() {
        return suggestions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView icon, title, subtitle;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.text_suggestion_icon);
            title = itemView.findViewById(R.id.text_suggestion_title);
            subtitle = itemView.findViewById(R.id.text_suggestion_subtitle);
        }
    }
}
