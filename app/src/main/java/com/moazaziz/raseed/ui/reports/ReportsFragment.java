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
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.viewmodel.ReportsViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReportsFragment extends Fragment {

    private ReportsViewModel viewModel;
    private TextView textSelectedDay;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity())
                .get(ReportsViewModel.class);

        textSelectedDay = view.findViewById(R.id.text_selected_day);
        textSelectedDay.setText(getTodayLabel());

        ViewPager2 viewPager = view.findViewById(R.id.view_pager);
        TabLayout tabLayout = view.findViewById(R.id.tab_layout);

        viewPager.setAdapter(new ReportsPagerAdapter(this));

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(position == 0
                    ? getString(R.string.reports_today)
                    : getString(R.string.reports_archive));
        }).attach();
    }

    private String getTodayLabel() {
        return new SimpleDateFormat("EEEE، dd MMMM yyyy",
                Locale.getDefault()).format(new Date());
    }

    static class ReportsPagerAdapter extends FragmentStateAdapter {

        ReportsPagerAdapter(Fragment fragment) {
            super(fragment);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return position == 0
                    ? new ReportsDayFragment()
                    : new ReportsArchiveFragment();
        }

        @Override
        public int getItemCount() {
            return 2;
        }
    }
}
