package com.moazaziz.raseed.ui.search;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.utils.CurrencyFormatter;

public class SearchResultAdapter
        extends ListAdapter<SearchResult, SearchResultAdapter.ViewHolder> {

    public interface OnResultClickListener {
        void onClick(SearchResult result);
    }

    private final OnResultClickListener listener;

    public SearchResultAdapter(OnResultClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<SearchResult> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<SearchResult>() {
                @Override
                public boolean areItemsTheSame(@NonNull SearchResult o,
                                               @NonNull SearchResult n) {
                    return o.type == n.type && o.id == n.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull SearchResult o,
                                                  @NonNull SearchResult n) {
                    return o.title.equals(n.title)
                            && o.amount == n.amount;
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView textIcon;
        private final TextView textType;
        private final TextView textTitle;
        private final TextView textSubtitle;
        private final TextView textAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textIcon = itemView.findViewById(R.id.text_icon);
            textType = itemView.findViewById(R.id.text_type);
            textTitle = itemView.findViewById(R.id.text_title);
            textSubtitle = itemView.findViewById(R.id.text_subtitle);
            textAmount = itemView.findViewById(R.id.text_amount);
        }

        void bind(SearchResult result, OnResultClickListener listener) {
            switch (result.type) {
                case CUSTOMER:
                    textIcon.setText("👤");
                    textType.setText("عميل");
                    textType.setTextColor(
                            itemView.getContext().getColor(
                                    R.color.brand_primary));
                    textAmount.setTextColor(
                            itemView.getContext().getColor(
                                    result.isDebt
                                            ? R.color.color_debt
                                            : R.color.color_payment));
                    break;
                case TRANSACTION:
                    textIcon.setText(result.isDebt ? "📋" : "💰");
                    textType.setText(result.isDebt ? "دين" : "دفعة");
                    textType.setTextColor(
                            itemView.getContext().getColor(
                                    result.isDebt
                                            ? R.color.color_debt
                                            : R.color.color_payment));
                    textAmount.setTextColor(
                            itemView.getContext().getColor(
                                    result.isDebt
                                            ? R.color.color_debt
                                            : R.color.color_payment));
                    break;
                case SALE:
                    textIcon.setText("🛒");
                    textType.setText("بيعة");
                    textType.setTextColor(
                            itemView.getContext().getColor(
                                    R.color.color_payment));
                    textAmount.setTextColor(
                            itemView.getContext().getColor(
                                    R.color.brand_primary));
                    break;
            }

            textTitle.setText(result.title);
            textSubtitle.setText(result.subtitle);
            textAmount.setText(CurrencyFormatter.format(Math.abs(result.amount)));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClick(result);
            });
        }
    }
}
