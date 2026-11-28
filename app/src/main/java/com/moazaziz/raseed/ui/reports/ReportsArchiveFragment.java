package com.moazaziz.raseed.ui.reports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.viewmodel.ReportsViewModel;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ReportsArchiveFragment extends Fragment {

    private ReportsViewModel viewModel;
    private ArchiveDayAdapter adapter;
    private TextView textEmptyState;
    private TextView textSelectedDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reports_archive,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity())
                .get(ReportsViewModel.class);

        textEmptyState = view.findViewById(R.id.text_empty_state);
        textSelectedDate = view.findViewById(R.id.text_selected_date);
        RecyclerView recycler = view.findViewById(R.id.recycler_archive);

        // تعيين التاريخ الافتراضي — اليوم
        textSelectedDate.setText(new SimpleDateFormat(
                "EEEE، dd MMMM yyyy",
                Locale.getDefault()).format(new Date()));

        // زر اختيار التاريخ
        View rowPickDate = view.findViewById(R.id.row_pick_date);
        rowPickDate.setOnClickListener(v -> showDatePicker());

        adapter = new ArchiveDayAdapter(day -> {
            try {
                SimpleDateFormat fmt =
                        new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                Date date = fmt.parse(day);
                if (date != null) {
                    Calendar start = Calendar.getInstance();
                    start.setTime(date);
                    start.set(Calendar.HOUR_OF_DAY, 0);
                    start.set(Calendar.MINUTE, 0);
                    start.set(Calendar.SECOND, 0);
                    start.set(Calendar.MILLISECOND, 0);

                    Calendar end = Calendar.getInstance();
                    end.setTime(date);
                    end.set(Calendar.HOUR_OF_DAY, 23);
                    end.set(Calendar.MINUTE, 59);
                    end.set(Calendar.SECOND, 59);
                    end.set(Calendar.MILLISECOND, 999);

                    viewModel.selectDay(
                            start.getTimeInMillis(),
                            end.getTimeInMillis());

                    // انتقل لتاب اليوم
                    ViewPager2 pager = requireActivity()
                            .findViewById(R.id.view_pager);
                    if (pager != null) pager.setCurrentItem(0, true);

                    // حدّث العنوان
                    TextView textHeader = requireActivity()
                            .findViewById(R.id.text_selected_day);
                    if (textHeader != null) {
                        textHeader.setText(new SimpleDateFormat(
                                "EEEE، dd MMMM yyyy",
                                Locale.getDefault()).format(date));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        recycler.setAdapter(adapter);

        viewModel.transactionDays.observe(getViewLifecycleOwner(), days -> {
            adapter.submitList(days != null ? days : new ArrayList<>());
            boolean isEmpty = days == null || days.isEmpty();
            textEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            recycler.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });
    }

    private void showDatePicker() {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder
                .datePicker()
                .setTitleText("اختار تاريخ")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            // تحويل UTC لـ local time
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selection);

            // بداية اليوم
            Calendar start = Calendar.getInstance();
            start.set(cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH),
                    0, 0, 0);
            start.set(Calendar.MILLISECOND, 0);

            // نهاية اليوم
            Calendar end = Calendar.getInstance();
            end.set(cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH),
                    23, 59, 59);
            end.set(Calendar.MILLISECOND, 999);

            viewModel.selectDay(
                    start.getTimeInMillis(),
                    end.getTimeInMillis());

            // حدّث label التاريخ المختار
            String dateLabel = new SimpleDateFormat(
                    "EEEE، dd MMMM yyyy",
                    Locale.getDefault()).format(start.getTime());

            textSelectedDate.setText(dateLabel);

            // حدّث header الشاشة
            TextView textHeader = requireActivity()
                    .findViewById(R.id.text_selected_day);
            if (textHeader != null) {
                textHeader.setText(dateLabel);
            }

            // انتقل لتاب اليوم
            ViewPager2 pager = requireActivity()
                    .findViewById(R.id.view_pager);
            if (pager != null) pager.setCurrentItem(0, true);
        });

        datePicker.show(getParentFragmentManager(), "DatePicker");
    }
}
