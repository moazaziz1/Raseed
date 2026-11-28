package com.moazaziz.raseed.ui.reports;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ArchiveDayAdapter
        extends ListAdapter<String, ArchiveDayAdapter.DayViewHolder> {

    public interface OnDayClickListener {
        void onDayClick(String day);
    }

    private final OnDayClickListener listener;

    public ArchiveDayAdapter(OnDayClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<String> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<String>() {
                @Override
                public boolean areItemsTheSame(@NonNull String oldItem,
                                               @NonNull String newItem) {
                    return oldItem.equals(newItem);
                }

                @Override
                public boolean areContentsTheSame(@NonNull String oldItem,
                                                  @NonNull String newItem) {
                    return oldItem.equals(newItem);
                }
            };

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_archive_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {

        private final TextView textDayNumber;
        private final TextView textMonthShort;
        private final TextView textFullDate;
        private final TextView textTransactionCount;

        DayViewHolder(@NonNull View itemView) {
            super(itemView);
            textDayNumber = itemView.findViewById(R.id.text_day_number);
            textMonthShort = itemView.findViewById(R.id.text_month_short);
            textFullDate = itemView.findViewById(R.id.text_full_date);
            textTransactionCount = itemView.findViewById(R.id.text_transaction_count);
        }

        void bind(String day, OnDayClickListener listener) {
            try {
                SimpleDateFormat inputFormat =
                        new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                Date date = inputFormat.parse(day);

                if (date != null) {
                    textDayNumber.setText(
                            new SimpleDateFormat("dd", Locale.US).format(date));
                    textMonthShort.setText(
                            new SimpleDateFormat("MMM", Locale.getDefault()).format(date));
                    textFullDate.setText(
                            new SimpleDateFormat("EEEE، dd MMMM yyyy",
                                    Locale.getDefault()).format(date));
                }
            } catch (Exception e) {
                textFullDate.setText(day);
            }

            textTransactionCount.setText("");

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onDayClick(day);
            });
        }
    }
}
