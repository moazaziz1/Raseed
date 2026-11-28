package com.moazaziz.raseed.ui.expenses;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.data.model.Expense;
import com.moazaziz.raseed.data.model.ExpenseCategory;
import com.moazaziz.raseed.utils.CurrencyFormatter;
import com.moazaziz.raseed.utils.DateUtils;
import com.moazaziz.raseed.viewmodel.ExpenseListViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExpenseListFragment extends Fragment {

    private static final String[] CATEGORY_COLORS = {
            "#F5A623", "#8B5FE8", "#00B894", "#4A90D9",
            "#FF5470", "#50C9C3", "#B8A6E8", "#999AAA"
    };

    private ExpenseListViewModel viewModel;
    private String selectedCategory = ExpenseCategory.CATEGORIES[0];

    private LinearLayout layoutExpensesContainer;
    private LinearLayout layoutCategoryBreakdown;
    private View cardCategoryBreakdown;
    private View layoutEmptyState;
    private TextView textMonthTotal;
    private TextView textMonthComparison;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expense_list,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ExpenseListViewModel.class);

        setupToolbar(view);
        bindViews(view);
        setupFab(view);
        observeViewModel();
    }

    private void setupToolbar(View view) {
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> requireActivity().onBackPressed());
    }

    private void bindViews(View view) {
        layoutExpensesContainer = view.findViewById(R.id.layout_expenses_container);
        layoutCategoryBreakdown = view.findViewById(R.id.layout_category_breakdown);
        cardCategoryBreakdown = view.findViewById(R.id.card_category_breakdown);
        layoutEmptyState = view.findViewById(R.id.layout_empty_state);
        textMonthTotal = view.findViewById(R.id.text_month_total);
        textMonthComparison = view.findViewById(R.id.text_month_comparison);
    }

    private void setupFab(View root) {
        FloatingActionButton fab = root.findViewById(R.id.fab_add_expense);
        fab.setOnClickListener(v -> showAddExpenseDialog());
    }

    private void showAddExpenseDialog() {
        showExpenseDialog(null);
    }

    private void showEditExpenseDialog(Expense expense) {
        showExpenseDialog(expense);
    }

    private void showExpenseOptionsDialog(Expense expense) {
        new AlertDialog.Builder(requireContext())
                .setTitle(expense.getTitle())
                .setItems(new String[]{"✏️ تعديل", "🗑️ حذف"},
                        (dialog, which) -> {
                            if (which == 0) {
                                showEditExpenseDialog(expense);
                            } else {
                                showDeleteConfirmDialog(expense);
                            }
                        })
                .show();
    }

    private void showDeleteConfirmDialog(Expense expense) {
        new AlertDialog.Builder(requireContext())
                .setTitle("حذف المصروف")
                .setMessage("هل تريد حذف \"" + expense.getTitle() + "\"؟")
                .setPositiveButton(R.string.action_delete, (dialog, which) ->
                        viewModel.deleteExpense(expense))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showExpenseDialog(@Nullable Expense existingExpense) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_expense, null);

        TextView textTitle = dialogView.findViewById(R.id.text_dialog_title);
        TextInputLayout layoutTitleField =
                dialogView.findViewById(R.id.layout_expense_title);
        TextInputEditText editTitle =
                dialogView.findViewById(R.id.edit_expense_title);
        TextInputLayout layoutAmountField =
                dialogView.findViewById(R.id.layout_expense_amount);
        TextInputEditText editAmount =
                dialogView.findViewById(R.id.edit_expense_amount);
        TextInputEditText editNote =
                dialogView.findViewById(R.id.edit_expense_note);
        LinearLayout layoutCategories =
                dialogView.findViewById(R.id.layout_categories);

        boolean isEditMode = existingExpense != null;
        textTitle.setText(isEditMode ? "تعديل المصروف" : "إضافة مصروف");

        selectedCategory = isEditMode
                ? existingExpense.getCategory() : ExpenseCategory.CATEGORIES[0];

        if (isEditMode) {
            editTitle.setText(existingExpense.getTitle());
            editAmount.setText(formatNumber(existingExpense.getAmount()));
            editNote.setText(existingExpense.getNote());
        }

        TextView[] categoryViews = new TextView[ExpenseCategory.CATEGORIES.length];

        for (int idx = 0; idx < ExpenseCategory.CATEGORIES.length; idx++) {
            final String category = ExpenseCategory.CATEGORIES[idx];
            final String icon = ExpenseCategory.CATEGORY_ICONS[idx];

            TextView chip = new TextView(requireContext());
            chip.setText(icon + " " + category);
            chip.setTextSize(12);
            chip.setPadding(28, 16, 28, 16);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 8, 0);
            chip.setLayoutParams(params);
            chip.setBackgroundResource(R.drawable.bg_icon_circle_light);

            if (category.equals(selectedCategory)) {
                chip.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.violet_accent));
                chip.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.white));
            } else {
                chip.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.violet_deep));
            }

            categoryViews[idx] = chip;

            chip.setOnClickListener(v -> {
                selectedCategory = category;
                for (int i = 0; i < categoryViews.length; i++) {
                    categoryViews[i].setBackgroundResource(
                            R.drawable.bg_icon_circle_light);
                    categoryViews[i].setTextColor(
                            ContextCompat.getColor(requireContext(),
                                    R.color.violet_deep));
                }
                chip.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.violet_accent));
                chip.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.white));
            });

            layoutCategories.addView(chip);
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        Button btnSave = dialogView.findViewById(R.id.btn_save);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String title = editTitle.getText() != null
                    ? editTitle.getText().toString().trim() : "";
            String amountText = editAmount.getText() != null
                    ? editAmount.getText().toString().trim() : "";
            String note = editNote.getText() != null
                    ? editNote.getText().toString().trim() : "";

            if (title.isEmpty()) {
                layoutTitleField.setError("اسم المصروف مطلوب");
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountText);
                if (amount <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                layoutAmountField.setError("أدخل مبلغ صحيح");
                return;
            }

            if (isEditMode) {
                existingExpense.setTitle(title);
                existingExpense.setAmount(amount);
                existingExpense.setCategory(selectedCategory);
                existingExpense.setNote(note.isEmpty() ? null : note);
                viewModel.updateExpense(existingExpense);
            } else {
                viewModel.addExpense(title, amount, selectedCategory,
                        note.isEmpty() ? null : note);
            }

            dialog.dismiss();
        });

        dialog.show();
    }

    private String formatNumber(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private void observeViewModel() {
        viewModel.getExpenses().observe(getViewLifecycleOwner(), expenses -> {
            List<Expense> list = expenses != null ? expenses : new ArrayList<>();

            boolean isEmpty = list.isEmpty();
            layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            cardCategoryBreakdown.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

            renderExpensesList(list);
            updateMonthStats(list);
            renderCategoryBreakdown(list);
        });
    }

    /** يبني بطاقات المصروفات يدوياً داخل الحاوية (بدل RecyclerView) */
    private void renderExpensesList(List<Expense> expenses) {
        layoutExpensesContainer.removeAllViews();

        for (Expense expense : expenses) {
            View card = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_expense, layoutExpensesContainer, false);

            TextView textIcon = card.findViewById(R.id.text_expense_icon);
            TextView textTitle = card.findViewById(R.id.text_expense_title);
            TextView textMeta = card.findViewById(R.id.text_expense_meta);
            TextView textAmount = card.findViewById(R.id.text_expense_amount);
            View iconBg = card.findViewById(R.id.layout_category_icon);

            textIcon.setText(ExpenseCategory.getIconFor(expense.getCategory()));
            textTitle.setText(expense.getTitle());
            textMeta.setText(expense.getCategory() + " — "
                    + DateUtils.formatDateOnly(expense.getDate()));
            textAmount.setText(CurrencyFormatter.format(expense.getAmount()));

            int color = getCategoryColor(expense.getCategory());
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Color.parseColor(applyAlpha(color, 30)));
            iconBg.setBackground(bg);

            card.setOnClickListener(v -> showExpenseOptionsDialog(expense));

            layoutExpensesContainer.addView(card);
        }
    }

    private int getCategoryColor(String category) {
        for (int i = 0; i < ExpenseCategory.CATEGORIES.length; i++) {
            if (ExpenseCategory.CATEGORIES[i].equals(category)) {
                return Color.parseColor(
                        CATEGORY_COLORS[i % CATEGORY_COLORS.length]);
            }
        }
        return Color.parseColor("#999AAA");
    }

    private String applyAlpha(int color, int alphaPercent) {
        int alpha = (int) (255 * (alphaPercent / 100.0));
        return String.format("#%02X%02X%02X%02X", alpha,
                Color.red(color), Color.green(color), Color.blue(color));
    }

    private void updateMonthStats(List<Expense> expenses) {
        Calendar now = Calendar.getInstance();
        int currentMonth = now.get(Calendar.MONTH);
        int currentYear = now.get(Calendar.YEAR);

        Calendar lastMonthCal = Calendar.getInstance();
        lastMonthCal.add(Calendar.MONTH, -1);
        int lastMonth = lastMonthCal.get(Calendar.MONTH);
        int lastMonthYear = lastMonthCal.get(Calendar.YEAR);

        double currentTotal = 0;
        double lastTotal = 0;
        Calendar cal = Calendar.getInstance();

        for (Expense e : expenses) {
            cal.setTimeInMillis(e.getDate());
            if (cal.get(Calendar.MONTH) == currentMonth
                    && cal.get(Calendar.YEAR) == currentYear) {
                currentTotal += e.getAmount();
            } else if (cal.get(Calendar.MONTH) == lastMonth
                    && cal.get(Calendar.YEAR) == lastMonthYear) {
                lastTotal += e.getAmount();
            }
        }

        textMonthTotal.setText(CurrencyFormatter.format(currentTotal));

        if (lastTotal == 0) {
            textMonthComparison.setText(
                    currentTotal > 0 ? "🆕 أول شهر بمصروفات مسجّلة" : "");
            return;
        }

        double diff = ((currentTotal - lastTotal) / lastTotal) * 100;
        if (diff > 0) {
            textMonthComparison.setText(String.format(Locale.getDefault(),
                    "📈 زيادة %.0f%% عن الشهر الماضي", diff));
        } else if (diff < 0) {
            textMonthComparison.setText(String.format(Locale.getDefault(),
                    "📉 انخفاض %.0f%% عن الشهر الماضي", Math.abs(diff)));
        } else {
            textMonthComparison.setText("➡️ نفس الشهر الماضي");
        }
    }

    /** يبني أشرطة توزيع الفئات لهذا الشهر */
    private void renderCategoryBreakdown(List<Expense> expenses) {
        // احتفظ فقط بعنوان "التوزيع حسب الفئة" وامسح الباقي
        while (layoutCategoryBreakdown.getChildCount() > 1) {
            layoutCategoryBreakdown.removeViewAt(1);
        }

        Calendar now = Calendar.getInstance();
        int currentMonth = now.get(Calendar.MONTH);
        int currentYear = now.get(Calendar.YEAR);

        Map<String, Double> totals = new LinkedHashMap<>();
        double grandTotal = 0;
        Calendar cal = Calendar.getInstance();

        for (Expense e : expenses) {
            cal.setTimeInMillis(e.getDate());
            if (cal.get(Calendar.MONTH) == currentMonth
                    && cal.get(Calendar.YEAR) == currentYear) {
                totals.merge(e.getCategory(), e.getAmount(), Double::sum);
                grandTotal += e.getAmount();
            }
        }

        if (grandTotal == 0) return;

        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            int percent = (int) ((entry.getValue() / grandTotal) * 100);
            int color = getCategoryColor(entry.getKey());

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.setMargins(0, 0, 0, 12);
            row.setLayoutParams(rowParams);

            LinearLayout labelRow = new LinearLayout(requireContext());
            labelRow.setOrientation(LinearLayout.HORIZONTAL);

            TextView label = new TextView(requireContext());
            label.setText(ExpenseCategory.getIconFor(entry.getKey())
                    + " " + entry.getKey());
            label.setTextSize(11);
            label.setTextColor(Color.parseColor("#555577"));
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            label.setLayoutParams(labelParams);

            TextView percentText = new TextView(requireContext());
            percentText.setText(percent + "%");
            percentText.setTextSize(11);
            percentText.setTextColor(color);
            percentText.getPaint().setFakeBoldText(true);

            labelRow.addView(label);
            labelRow.addView(percentText);

            View track = new View(requireContext());
            GradientDrawable trackBg = new GradientDrawable();
            trackBg.setShape(GradientDrawable.RECTANGLE);
            trackBg.setCornerRadius(20f);
            trackBg.setColor(Color.parseColor("#F0EDF9"));
            track.setBackground(trackBg);
            LinearLayout.LayoutParams trackParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(6));
            trackParams.topMargin = dpToPx(5);
            track.setLayoutParams(trackParams);

            FrameLayoutBar(track, percent, color);

            row.addView(labelRow);
            row.addView(track);
            layoutCategoryBreakdown.addView(row);
        }
    }

    /** يرسم الشريط الملوّن فوق مسار خلفية باستخدام FrameLayout بسيط */
    private void FrameLayoutBar(View track, int percent, int color) {
        track.post(() -> {
            int trackWidth = track.getWidth();
            if (trackWidth == 0) return;

            View fill = new View(requireContext());
            GradientDrawable fillBg = new GradientDrawable();
            fillBg.setShape(GradientDrawable.RECTANGLE);
            fillBg.setCornerRadius(20f);
            fillBg.setColor(color);
            fill.setBackground(fillBg);

            ViewGroup parent = (ViewGroup) track.getParent();
            int trackIndex = parent.indexOfChild(track);

            android.widget.RelativeLayout wrapper =
                    new android.widget.RelativeLayout(requireContext());
            LinearLayout.LayoutParams wrapperParams =
                    (LinearLayout.LayoutParams) track.getLayoutParams();
            parent.removeView(track);
            wrapper.setLayoutParams(wrapperParams);
            wrapper.addView(track, new android.widget.RelativeLayout.LayoutParams(
                    android.widget.RelativeLayout.LayoutParams.MATCH_PARENT,
                    android.widget.RelativeLayout.LayoutParams.MATCH_PARENT));

            int fillWidth = (int) (trackWidth * (percent / 100.0));
            android.widget.RelativeLayout.LayoutParams fillParams =
                    new android.widget.RelativeLayout.LayoutParams(
                            fillWidth,
                            android.widget.RelativeLayout.LayoutParams.MATCH_PARENT);
            wrapper.addView(fill, fillParams);

            parent.addView(wrapper, trackIndex);
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
