package com.moazaziz.raseed.ui.dashboard;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.moazaziz.raseed.BalanceXApp;
import com.moazaziz.raseed.R;
import com.moazaziz.raseed.ui.reports.ItemsReportActivity;
import com.moazaziz.raseed.ui.search.SearchActivity;
import com.moazaziz.raseed.utils.CountUpAnimator;
import com.moazaziz.raseed.viewmodel.DashboardViewModel;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private DashboardViewModel viewModel;
    private RecentTransactionAdapter adapter;

    private SwipeRefreshLayout swipeRefresh;

    private TextView textTotalDebt;
    private TextView textCustomersWithDebt;
    private TextView textCollectedToday;
    private TextView textCollectedWeek;
    private TextView textCollectedMonth;
    private TextView textEmptyState;
    private TextView textTopDebtCustomer;
    private TextView textTopDebtAmount;
    private TextView textTopItem;
    private TextView textTopItemCount;
    private TextView textLastMonth;
    private TextView textThisMonth;
    private TextView textMonthComparison;
    private TextView textShopName;
    private RecyclerView recyclerTransactions;
    private BarChart barChart;

    private final float[] debtValues = new float[7];
    private final float[] paymentValues = new float[7];
    private int loadedCount = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this)
                .get(DashboardViewModel.class);

        bindViews(view);
        setupRecyclerView();
        setupChart();
        setupSearchButton(view);
        setupSwipeRefresh(view);
        observeViewModel();
        animateCardsIn(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (textShopName != null) {
            textShopName.setText(
                    BalanceXApp.getShopName(requireContext()));
        }
        loadExpensesTotal();
    }

    // ══════════ حركة دخول الكروت ══════════
    private void animateCardsIn(View root) {
        if (!(root instanceof SwipeRefreshLayout)) return;

        View scroll = ((SwipeRefreshLayout) root).getChildAt(0);
        if (!(scroll instanceof NestedScrollView)) return;

        View content = ((NestedScrollView) scroll).getChildAt(0);
        if (!(content instanceof ViewGroup)) return;

        ViewGroup group = (ViewGroup) content;

        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(70f);
            child.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(i * 90L)
                    .setDuration(520)
                    .setInterpolator(
                            new DecelerateInterpolator(1.8f))
                    .start();
        }
    }

    private void bindViews(View view) {
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        textTotalDebt =
                view.findViewById(R.id.text_total_active_debt);
        textCustomersWithDebt =
                view.findViewById(R.id.text_customers_with_debt);
        textCollectedToday =
                view.findViewById(R.id.text_collected_today);
        textCollectedWeek =
                view.findViewById(R.id.text_collected_week);
        textCollectedMonth =
                view.findViewById(R.id.text_collected_month);
        textEmptyState =
                view.findViewById(R.id.text_empty_state);
        textTopDebtCustomer =
                view.findViewById(R.id.text_top_debt_customer);
        textTopDebtAmount =
                view.findViewById(R.id.text_top_debt_amount);
        textTopItem =
                view.findViewById(R.id.text_top_item);
        textTopItemCount =
                view.findViewById(R.id.text_top_item_count);
        textLastMonth =
                view.findViewById(R.id.text_last_month);
        textThisMonth =
                view.findViewById(R.id.text_this_month);
        textMonthComparison =
                view.findViewById(R.id.text_month_comparison);
        textShopName =
                view.findViewById(R.id.text_shop_name);
        recyclerTransactions =
                view.findViewById(R.id.recycler_recent_transactions);
        barChart = view.findViewById(R.id.bar_chart);

        // ══ فتح تقرير الأصناف ══
        View cardTopItem = view.findViewById(R.id.card_top_item);
        if (cardTopItem != null) {
            cardTopItem.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(),
                            ItemsReportActivity.class)));
        }

        // ══ الإجراءات السريعة ══
        setupQuickActions(view);

        // ══ حركة الترحيب والرقم ══
        setupWelcomeAnimation(view);

        // ══ بطاقة المصروفات ══
        setupExpensesCard(view);
    }

    private void setupQuickActions(View view) {
        View btnAddCustomer =
                view.findViewById(R.id.btn_quick_add_customer);
        View btnAddDebt =
                view.findViewById(R.id.btn_quick_add_debt);
        View btnAddPayment =
                view.findViewById(R.id.btn_quick_add_payment);
        View btnAddSale =
                view.findViewById(R.id.btn_quick_add_sale);

        if (btnAddCustomer != null) {
            btnAddCustomer.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(),
                            com.moazaziz.raseed.ui.customers
                                    .AddCustomerActivity.class)));
        }

        if (btnAddDebt != null) {
            btnAddDebt.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(),
                        com.moazaziz.raseed.ui.transaction
                                .AddTransactionActivity.class);
                intent.putExtra(
                        com.moazaziz.raseed.ui.transaction
                                .AddTransactionActivity.EXTRA_TRANSACTION_TYPE,
                        com.moazaziz.raseed.data.model
                                .TransactionType.DEBT.name());
                startActivity(intent);
            });
        }

        if (btnAddPayment != null) {
            btnAddPayment.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(),
                        com.moazaziz.raseed.ui.transaction
                                .AddTransactionActivity.class);
                intent.putExtra(
                        com.moazaziz.raseed.ui.transaction
                                .AddTransactionActivity.EXTRA_TRANSACTION_TYPE,
                        com.moazaziz.raseed.data.model
                                .TransactionType.PAYMENT.name());
                startActivity(intent);
            });
        }

        if (btnAddSale != null) {
            btnAddSale.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(),
                        com.moazaziz.raseed.ui.MainActivity.class);
                intent.putExtra("open_tab", "sales");
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            });
        }
    }

    /** بطاقة المصروفات — تفتح الشاشة وتعرض إجمالي الشهر */
    private void setupExpensesCard(View root) {
        View cardExpenses = root.findViewById(R.id.card_expenses);
        if (cardExpenses == null) return;

        cardExpenses.setOnClickListener(v ->
                startActivity(new Intent(getActivity(),
                        com.moazaziz.raseed.ui.expenses
                                .ExpenseListActivity.class)));

        loadExpensesTotal();
    }

    private void loadExpensesTotal() {
        com.moazaziz.raseed.data.database.AppDatabase.databaseWriteExecutor
                .execute(() -> {
                    if (getContext() == null) return;

                    java.util.List<com.moazaziz.raseed.data.model.Expense>
                            allExpenses = com.moazaziz.raseed.data.database
                            .AppDatabase.getInstance(requireContext())
                            .expenseDao().getAllExpensesSync();

                    java.util.Calendar now = java.util.Calendar.getInstance();
                    int currentMonth = now.get(java.util.Calendar.MONTH);
                    int currentYear = now.get(java.util.Calendar.YEAR);

                    double total = 0;
                    java.util.Calendar cal = java.util.Calendar.getInstance();

                    for (com.moazaziz.raseed.data.model.Expense e
                            : allExpenses) {
                        cal.setTimeInMillis(e.getDate());
                        if (cal.get(java.util.Calendar.MONTH) == currentMonth
                                && cal.get(java.util.Calendar.YEAR)
                                == currentYear) {
                            total += e.getAmount();
                        }
                    }

                    final double finalTotal = total;

                    if (getActivity() == null) return;
                    requireActivity().runOnUiThread(() -> {
                        TextView textExpenses = getView() != null
                                ? getView().findViewById(
                                R.id.text_dashboard_expenses) : null;
                        if (textExpenses != null) {
                            textExpenses.setText(
                                    com.moazaziz.raseed.utils
                                            .CurrencyFormatter.format(
                                                    finalTotal)
                                            + " هذا الشهر");
                        }
                    });
                });
    }

    /** حركة تلويح مستمرة على إيموجي الترحيب */
    private void setupWelcomeAnimation(View root) {
        View welcomeEmoji = root.findViewById(R.id.text_welcome_emoji);
        if (welcomeEmoji != null) {
            welcomeEmoji.postDelayed(this::waveAnimation, 1200);
        }
    }

    private void waveAnimation() {
        View emoji = getView() != null
                ? getView().findViewById(R.id.text_welcome_emoji) : null;
        if (emoji == null || !isAdded()) return;

        emoji.setPivotX(emoji.getWidth() * 0.75f);
        emoji.setPivotY(emoji.getHeight());

        android.animation.ValueAnimator wave =
                android.animation.ValueAnimator.ofFloat(0f, 1f);
        wave.setDuration(900);
        wave.addUpdateListener(a -> {
            float progress = (float) a.getAnimatedValue();
            float angle = (float) (Math.sin(progress * Math.PI * 4) * 14);
            emoji.setRotation(angle);
        });
        wave.start();
        wave.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                emoji.setRotation(0f);
            }
        });

        emoji.postDelayed(this::waveAnimation, 6000);
    }

    /** حركة نبضة ثلاثية الأبعاد على رقم إجمالي الدين */
    private void animateDebtNumberEntrance(TextView textView) {
        if (textView == null) return;

        textView.setScaleX(0.7f);
        textView.setScaleY(0.7f);
        textView.animate()
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(380)
                .setInterpolator(new OvershootInterpolator(3f))
                .withEndAction(() -> textView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(220)
                        .withEndAction(() ->
                                startBreathingEffect(textView))
                        .start())
                .start();
    }

    /** نبضة تنفّس مستمرة وخفيفة على الرقم */
    private void startBreathingEffect(TextView textView) {
        android.animation.ValueAnimator breathe =
                android.animation.ValueAnimator.ofFloat(1f, 1.035f);
        breathe.setDuration(1600);
        breathe.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        breathe.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        breathe.setInterpolator(new DecelerateInterpolator());
        breathe.addUpdateListener(a -> {
            float scale = (float) a.getAnimatedValue();
            textView.setScaleX(scale);
            textView.setScaleY(scale);
        });
        breathe.start();
    }

    // ══════════ Pull to Refresh ══════════
    private void setupSwipeRefresh(View root) {
        if (swipeRefresh == null) return;

        swipeRefresh.setColorSchemeColors(
                requireContext().getColor(R.color.brand_gold),
                requireContext().getColor(R.color.color_payment),
                requireContext().getColor(R.color.color_debt));
        swipeRefresh.setProgressBackgroundColorSchemeColor(
                requireContext().getColor(R.color.brand_night));

        swipeRefresh.setDistanceToTriggerSync(220);
        swipeRefresh.setSlingshotDistance(280);
        swipeRefresh.setProgressViewOffset(false, 40, 220);
        swipeRefresh.setSize(SwipeRefreshLayout.LARGE);

        swipeRefresh.setOnRefreshListener(() -> {
            replayAnimations();
            loadExpensesTotal();
            swipeRefresh.postDelayed(
                    () -> swipeRefresh.setRefreshing(false), 1400);
        });
    }

    private void replayAnimations() {
        if (viewModel.getTotalActiveDebt().getValue() != null) {
            CountUpAnimator.animateMoney(textTotalDebt,
                    viewModel.getTotalActiveDebt().getValue());
        }
        if (viewModel.getTotalCollectedToday().getValue() != null) {
            CountUpAnimator.animateMoney(textCollectedToday,
                    viewModel.getTotalCollectedToday().getValue());
        }
        if (viewModel.getTotalCollectedThisWeek().getValue() != null) {
            CountUpAnimator.animateMoney(textCollectedWeek,
                    viewModel.getTotalCollectedThisWeek().getValue());
        }
        if (viewModel.getTotalCollectedThisMonth().getValue() != null) {
            CountUpAnimator.animateMoney(textCollectedMonth,
                    viewModel.getTotalCollectedThisMonth().getValue());
        }
        if (barChart != null) {
            barChart.animateY(700, Easing.EaseOutCubic);
        }
    }

    private void setupSearchButton(View root) {
        View btnSearch = root.findViewById(R.id.btn_search);
        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> {
                v.animate()
                        .scaleX(0.85f).scaleY(0.85f)
                        .setDuration(90)
                        .withEndAction(() -> v.animate()
                                .scaleX(1f).scaleY(1f)
                                .setDuration(90).start())
                        .start();
                startActivity(new Intent(getActivity(),
                        SearchActivity.class));
            });
        }

        View btnAiAssistant = root.findViewById(R.id.btn_ai_assistant);
        if (btnAiAssistant != null) {
            btnAiAssistant.setOnClickListener(v -> {
                v.animate()
                        .scaleX(0.85f).scaleY(0.85f)
                        .setDuration(90)
                        .withEndAction(() -> v.animate()
                                .scaleX(1f).scaleY(1f)
                                .setDuration(90).start())
                        .start();
                startActivity(new Intent(getActivity(),
                        com.moazaziz.raseed.ui.ai
                                .AiAssistantActivity.class));
            });
        }
    }

    private void setupRecyclerView() {
        adapter = new RecentTransactionAdapter(transaction -> {});
        recyclerTransactions.setLayoutManager(
                new LinearLayoutManager(getContext()));
        recyclerTransactions.setAdapter(adapter);
        recyclerTransactions.setNestedScrollingEnabled(false);
    }

    private void setupChart() {
        barChart.setDrawGridBackground(false);
        barChart.setDrawBorders(false);
        barChart.getDescription().setEnabled(false);
        barChart.setTouchEnabled(false);
        barChart.setDragEnabled(false);
        barChart.setScaleEnabled(false);
        barChart.setPinchZoom(false);
        barChart.setExtraBottomOffset(8f);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(Color.parseColor("#A0A5C0"));
        xAxis.setTextSize(10f);
        xAxis.setGranularity(1f);

        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#14000000"));
        leftAxis.setTextColor(Color.parseColor("#A0A5C0"));
        leftAxis.setTextSize(9f);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawAxisLine(false);

        barChart.getAxisRight().setEnabled(false);

        Legend legend = barChart.getLegend();
        legend.setTextColor(Color.parseColor("#6B7099"));
        legend.setTextSize(11f);
        legend.setForm(Legend.LegendForm.CIRCLE);
    }

    private void updateChart() {
        String[] dayLabels = new String[7];
        SimpleDateFormat sdf = new SimpleDateFormat("EEE",
                Locale.getDefault());
        for (int i = 6; i >= 0; i--) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -i);
            dayLabels[6 - i] = sdf.format(cal.getTime());
        }

        List<BarEntry> debtEntries = new ArrayList<>();
        List<BarEntry> paymentEntries = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            int index = 6 - i;
            debtEntries.add(new BarEntry(i, debtValues[index]));
            paymentEntries.add(new BarEntry(i, paymentValues[index]));
        }

        BarDataSet debtSet = new BarDataSet(debtEntries,
                getString(R.string.transaction_type_debt));
        debtSet.setColor(Color.parseColor("#FF5470"));
        debtSet.setDrawValues(false);

        BarDataSet paymentSet = new BarDataSet(paymentEntries,
                getString(R.string.transaction_type_payment));
        paymentSet.setColor(Color.parseColor("#F5C518"));
        paymentSet.setDrawValues(false);

        BarData data = new BarData(debtSet, paymentSet);
        float groupSpace = 0.2f;
        float barSpace = 0.05f;
        float barWidth = 0.35f;
        data.setBarWidth(barWidth);

        barChart.setData(data);
        barChart.groupBars(0f, groupSpace, barSpace);

        barChart.getXAxis().setValueFormatter(
                new IndexAxisValueFormatter(dayLabels));
        barChart.getXAxis().setAxisMinimum(0f);
        barChart.getXAxis().setAxisMaximum(
                data.getGroupWidth(groupSpace, barSpace) * 7);

        barChart.animateY(900, Easing.EaseOutCubic);
        barChart.invalidate();
    }

    private void observeViewModel() {

        viewModel.getTotalActiveDebt().observe(
                getViewLifecycleOwner(), debt -> {
                    CountUpAnimator.animateMoney(
                            textTotalDebt,
                            debt != null ? debt : 0);
                    textTotalDebt.postDelayed(
                            () -> animateDebtNumberEntrance(textTotalDebt),
                            900);
                });

        viewModel.getCustomersWithDebtCount().observe(
                getViewLifecycleOwner(), count ->
                        CountUpAnimator.animateInt(
                                textCustomersWithDebt,
                                count != null ? count : 0,
                                " " + getString(
                                        R.string.dashboard_customers_with_debt)));

        viewModel.getTotalCollectedToday().observe(
                getViewLifecycleOwner(), total ->
                        CountUpAnimator.animateMoney(
                                textCollectedToday,
                                total != null ? total : 0));

        viewModel.getTotalCollectedThisWeek().observe(
                getViewLifecycleOwner(), total ->
                        CountUpAnimator.animateMoney(
                                textCollectedWeek,
                                total != null ? total : 0));

        viewModel.getTotalCollectedThisMonth().observe(
                getViewLifecycleOwner(), total ->
                        CountUpAnimator.animateMoney(
                                textCollectedMonth,
                                total != null ? total : 0));

        viewModel.getRecentTransactions().observe(
                getViewLifecycleOwner(), transactions -> {
                    adapter.submitList(transactions);
                    boolean isEmpty = transactions == null
                            || transactions.isEmpty();
                    textEmptyState.setVisibility(
                            isEmpty ? View.VISIBLE : View.GONE);
                    recyclerTransactions.setVisibility(
                            isEmpty ? View.GONE : View.VISIBLE);
                });

        viewModel.getTopDebtCustomer().observe(
                getViewLifecycleOwner(), name ->
                        textTopDebtCustomer.setText(
                                name != null ? name : "—"));

        viewModel.getTopDebtAmount().observe(
                getViewLifecycleOwner(), amount ->
                        CountUpAnimator.animateMoney(
                                textTopDebtAmount,
                                amount != null ? amount : 0));

        viewModel.getTopItem().observe(
                getViewLifecycleOwner(), item ->
                        textTopItem.setText(
                                item != null ? item : "—"));

        viewModel.getTopItemCount().observe(
                getViewLifecycleOwner(), count ->
                        CountUpAnimator.animateInt(
                                textTopItemCount,
                                count != null ? count : 0,
                                " مرة"));

        viewModel.getLastMonthPayments().observe(
                getViewLifecycleOwner(), last -> {
                    CountUpAnimator.animateMoney(
                            textLastMonth,
                            last != null ? last : 0);
                    updateMonthComparison();
                });

        viewModel.getThisMonthPayments().observe(
                getViewLifecycleOwner(), current -> {
                    CountUpAnimator.animateMoney(
                            textThisMonth,
                            current != null ? current : 0);
                    updateMonthComparison();
                });

        for (int i = 0; i < 7; i++) {
            final int index = i;
            viewModel.getLast7DaysDebt()[i].observe(
                    getViewLifecycleOwner(), value -> {
                        debtValues[index] =
                                value != null ? value.floatValue() : 0f;
                        loadedCount++;
                        if (loadedCount >= 14) updateChart();
                    });
        }

        for (int i = 0; i < 7; i++) {
            final int index = i;
            viewModel.getLast7DaysPayment()[i].observe(
                    getViewLifecycleOwner(), value -> {
                        paymentValues[index] =
                                value != null ? value.floatValue() : 0f;
                        loadedCount++;
                        if (loadedCount >= 14) updateChart();
                    });
        }
    }

    private void updateMonthComparison() {
        try {
            double last = Double.parseDouble(
                    textLastMonth.getText().toString()
                            .replaceAll("[^0-9.]", ""));
            double current = Double.parseDouble(
                    textThisMonth.getText().toString()
                            .replaceAll("[^0-9.]", ""));

            if (last == 0 && current == 0) {
                textMonthComparison.setText(
                        "لا توجد بيانات كافية للمقارنة");
                textMonthComparison.setTextColor(
                        requireContext().getColor(R.color.text_hint));
                return;
            }

            if (last == 0) {
                textMonthComparison.setText("🆕 أول شهر مع بيانات");
                textMonthComparison.setTextColor(
                        requireContext().getColor(
                                R.color.color_payment));
                return;
            }

            double diff = ((current - last) / last) * 100;
            if (diff > 0) {
                textMonthComparison.setText(
                        String.format(Locale.getDefault(),
                                "📈 تحسن بنسبة %.0f%% عن الشهر الماضي",
                                diff));
                textMonthComparison.setTextColor(
                        requireContext().getColor(
                                R.color.color_payment));
            } else if (diff < 0) {
                textMonthComparison.setText(
                        String.format(Locale.getDefault(),
                                "📉 انخفاض بنسبة %.0f%% عن الشهر الماضي",
                                Math.abs(diff)));
                textMonthComparison.setTextColor(
                        requireContext().getColor(R.color.color_debt));
            } else {
                textMonthComparison.setText("➡️ نفس الشهر الماضي");
                textMonthComparison.setTextColor(
                        requireContext().getColor(
                                R.color.text_secondary));
            }
        } catch (Exception e) {
            textMonthComparison.setText("");
        }
    }
}
