package com.example;

import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Locale;

/**
 * Screen 3 (View Expenses Dashboard), Screen 5 (Switch & Delete Month Dialog),
 * and Screen 7 (Delete Expense Confirmation Dialog).
 */
public class DashboardActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseActionListener {

    private DatabaseHelper dbHelper;
    private ExpenseAdapter expenseAdapter;
    private MonthRecord currentMonth;

    private TextView tvTotalAmount;
    private TextView tvEntriesCount;
    private TextView tvAverageExpense;
    private TextView tvCurrentMonth;
    private LinearLayout layoutSearchBar;
    private EditText etSearch;
    private RecyclerView rvExpenses;
    private LinearLayout layoutEmptyState;
    private TextView tvEmptyTitle;
    private TextView tvEmptySubtitle;

    private String activeSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        View root = findViewById(R.id.rootDashboard);
        ExpenseUtils.applyEdgeToEdgePadding(root);

        dbHelper = DatabaseHelper.getInstance(this);

        bindViews();
        setupRecyclerView();
        setupListeners();
        resolveActiveMonth(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        resolveActiveMonth(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentMonth == null) {
            resolveActiveMonth(getIntent());
        } else {
            MonthRecord refreshed = dbHelper.getMonthById(currentMonth.getId());
            if (refreshed != null) {
                currentMonth = refreshed;
                refreshDashboard();
            } else {
                resolveActiveMonth(null);
            }
        }
    }

    private void bindViews() {
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvEntriesCount = findViewById(R.id.tvEntriesCount);
        tvAverageExpense = findViewById(R.id.tvAverageExpense);
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth);
        layoutSearchBar = findViewById(R.id.layoutSearchBar);
        etSearch = findViewById(R.id.etSearch);
        rvExpenses = findViewById(R.id.rvExpenses);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        tvEmptySubtitle = findViewById(R.id.tvEmptySubtitle);
    }

    private void setupRecyclerView() {
        expenseAdapter = new ExpenseAdapter(this);
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(expenseAdapter);
    }

    private void setupListeners() {
        ImageButton btnHomeDashboard = findViewById(R.id.btnHomeDashboard);
        ImageButton btnSearchToggle = findViewById(R.id.btnSearchToggle);
        ImageButton btnSearchClose = findViewById(R.id.btnSearchClose);
        ImageButton btnChartBreakdown = findViewById(R.id.btnChartBreakdown);
        LinearLayout btnSwitchMonth = findViewById(R.id.btnSwitchMonth);
        FrameLayout btnNewMonthShortcut = findViewById(R.id.btnNewMonthShortcut);
        FrameLayout btnDeleteCurrentMonth = findViewById(R.id.btnDeleteCurrentMonth);
        FloatingActionButton fabAddExpense = findViewById(R.id.fabAddExpense);

        btnHomeDashboard.setOnClickListener(v -> navigateToHome());
        btnSearchToggle.setOnClickListener(v -> toggleSearchBar());
        btnSearchClose.setOnClickListener(v -> closeSearchBar());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                activeSearchQuery = s != null ? s.toString().trim() : "";
                loadExpenseList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnChartBreakdown.setOnClickListener(v -> showMonthlyOverviewDialog());
        btnSwitchMonth.setOnClickListener(v -> showSwitchMonthDialog());
        btnNewMonthShortcut.setOnClickListener(v -> openCreateMonthScreen());
        btnDeleteCurrentMonth.setOnClickListener(v -> {
            if (currentMonth != null) {
                showDeleteMonthDialog(currentMonth, null);
            }
        });

        fabAddExpense.setOnClickListener(v -> {
            if (currentMonth == null) {
                openCreateMonthScreen();
                return;
            }
            Intent intent = new Intent(DashboardActivity.this, AddExpenseActivity.class);
            intent.putExtra(ExpenseUtils.EXTRA_MONTH_ID, currentMonth.getId());
            startActivity(intent);
            ExpenseUtils.applyForwardTransition(this);
        });
    }

    private void navigateToHome() {
        Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        ExpenseUtils.applyBackTransition(this);
    }

    private void resolveActiveMonth(Intent intent) {
        long targetMonthId = -1L;
        if (intent != null) {
            targetMonthId = intent.getLongExtra(ExpenseUtils.EXTRA_MONTH_ID, -1L);
        }
        if (targetMonthId <= 0) {
            targetMonthId = ExpenseUtils.getSavedMonthId(this);
        }

        MonthRecord record = targetMonthId > 0 ? dbHelper.getMonthById(targetMonthId) : null;
        if (record == null) {
            List<MonthRecord> allMonths = dbHelper.getAllMonthsDesc();
            if (allMonths.isEmpty()) {
                ExpenseUtils.saveSelectedMonthId(this, -1L);
                openCreateMonthScreenAndFinish();
                return;
            }
            record = allMonths.get(0);
        }

        currentMonth = record;
        ExpenseUtils.saveSelectedMonthId(this, currentMonth.getId());
        refreshDashboard();
    }

    private void refreshDashboard() {
        if (currentMonth == null) return;

        tvCurrentMonth.setText(currentMonth.getLabel());

        double total = dbHelper.getTotalForMonth(currentMonth.getId());
        int count = dbHelper.getCountForMonth(currentMonth.getId());
        double average = count > 0 ? total / count : 0.0;

        tvTotalAmount.setText(ExpenseUtils.formatCurrency(total));
        tvEntriesCount.setText(String.valueOf(count));
        tvAverageExpense.setText(ExpenseUtils.formatCurrency(average));

        loadExpenseList();
    }

    private void loadExpenseList() {
        if (currentMonth == null) return;

        List<Expense> expenses = activeSearchQuery.isEmpty()
                ? dbHelper.getExpensesForMonth(currentMonth.getId())
                : dbHelper.searchExpensesForMonth(currentMonth.getId(), activeSearchQuery);

        expenseAdapter.setExpenses(expenses);

        if (expenses.isEmpty()) {
            rvExpenses.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            if (activeSearchQuery.isEmpty()) {
                tvEmptyTitle.setText(R.string.empty_expenses_title);
                tvEmptySubtitle.setText(R.string.empty_expenses_subtitle);
            } else {
                tvEmptyTitle.setText(R.string.empty_search_title);
                tvEmptySubtitle.setText(R.string.empty_search_subtitle);
            }
        } else {
            rvExpenses.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void toggleSearchBar() {
        if (layoutSearchBar.getVisibility() == View.VISIBLE) {
            closeSearchBar();
        } else {
            layoutSearchBar.setVisibility(View.VISIBLE);
            etSearch.requestFocus();
        }
    }

    private void closeSearchBar() {
        etSearch.setText("");
        activeSearchQuery = "";
        layoutSearchBar.setVisibility(View.GONE);
        loadExpenseList();
    }

    private void openCreateMonthScreen() {
        Intent intent = new Intent(DashboardActivity.this, CreateMonthActivity.class);
        intent.putExtra(ExpenseUtils.EXTRA_FROM_WELCOME, false);
        startActivity(intent);
        ExpenseUtils.applyForwardTransition(this);
    }

    private void openCreateMonthScreenAndFinish() {
        Intent intent = new Intent(DashboardActivity.this, CreateMonthActivity.class);
        intent.putExtra(ExpenseUtils.EXTRA_FROM_WELCOME, true);
        startActivity(intent);
        finish();
        ExpenseUtils.applyBackTransition(this);
    }

    /**
     * Screen 5: Switch Month dialog showing created months in descending chronological order
     * with delete button next to each month.
     */
    private void showSwitchMonthDialog() {
        List<MonthRecord> allMonths = dbHelper.getAllMonthsDesc();
        if (allMonths.isEmpty()) {
            openCreateMonthScreenAndFinish();
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_switch_month);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.90),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        ImageButton btnClose = dialog.findViewById(R.id.btnCloseSwitchMonth);
        RecyclerView rvMonths = dialog.findViewById(R.id.rvMonths);
        Button btnCreateNew = dialog.findViewById(R.id.btnCreateMonthFromDialog);

        if (allMonths.size() > 6) {
            ViewGroup.LayoutParams lp = rvMonths.getLayoutParams();
            lp.height = (int) (320 * getResources().getDisplayMetrics().density);
            rvMonths.setLayoutParams(lp);
        }

        rvMonths.setLayoutManager(new LinearLayoutManager(this));
        long selectedId = currentMonth != null ? currentMonth.getId() : -1L;
        MonthOptionAdapter adapter = new MonthOptionAdapter(allMonths, selectedId, new MonthOptionAdapter.OnMonthActionListener() {
            @Override
            public void onMonthSelected(MonthRecord record) {
                currentMonth = record;
                ExpenseUtils.saveSelectedMonthId(DashboardActivity.this, record.getId());
                if (!activeSearchQuery.isEmpty()) {
                    closeSearchBar();
                }
                refreshDashboard();
                dialog.dismiss();
            }

            @Override
            public void onMonthDeleteClicked(MonthRecord record) {
                showDeleteMonthDialog(record, dialog);
            }
        });
        rvMonths.setAdapter(adapter);

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnCreateNew.setOnClickListener(v -> {
            dialog.dismiss();
            openCreateMonthScreen();
        });

        dialog.show();
    }

    /**
     * Confirmation dialog to delete a month and all of its expenses.
     */
    private void showDeleteMonthDialog(MonthRecord targetMonth, Dialog parentSwitchDialog) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_delete_expense);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.88),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        TextView tvTitle = dialog.findViewById(R.id.tvDeleteDialogTitle);
        TextView tvSummary = dialog.findViewById(R.id.tvDeleteExpenseSummary);
        tvTitle.setText(R.string.delete_month_title);
        tvSummary.setText(getString(R.string.delete_month_message, targetMonth.getLabel()));

        Button btnConfirmDelete = dialog.findViewById(R.id.btnConfirmDelete);
        Button btnCancelDelete = dialog.findViewById(R.id.btnCancelDelete);

        btnConfirmDelete.setOnClickListener(v -> {
            boolean deleted = dbHelper.deleteMonth(targetMonth.getId());
            dialog.dismiss();
            if (parentSwitchDialog != null && parentSwitchDialog.isShowing()) {
                parentSwitchDialog.dismiss();
            }
            if (deleted) {
                Toast.makeText(
                        this,
                        getString(R.string.month_deleted_msg, targetMonth.getLabel()),
                        Toast.LENGTH_SHORT
                ).show();

                List<MonthRecord> remaining = dbHelper.getAllMonthsDesc();
                if (remaining.isEmpty()) {
                    currentMonth = null;
                    ExpenseUtils.saveSelectedMonthId(this, -1L);
                    openCreateMonthScreenAndFinish();
                } else {
                    if (currentMonth != null && currentMonth.getId() == targetMonth.getId()) {
                        currentMonth = remaining.get(0);
                        ExpenseUtils.saveSelectedMonthId(this, currentMonth.getId());
                    }
                    refreshDashboard();
                }
            }
        });

        btnCancelDelete.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    /**
     * Monthly Overview dialog comparing spending across created months.
     */
    private void showMonthlyOverviewDialog() {
        List<MonthRecord> allMonths = dbHelper.getAllMonthsDesc();
        if (allMonths.isEmpty()) return;

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_category_breakdown);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.90),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        TextView tvTitle = dialog.findViewById(R.id.tvBreakdownTitle);
        tvTitle.setText(R.string.category_breakdown_title);

        LinearLayout container = dialog.findViewById(R.id.containerBreakdownRows);
        TextView tvEmpty = dialog.findViewById(R.id.tvBreakdownEmpty);
        ImageButton btnClose = dialog.findViewById(R.id.btnCloseBreakdown);
        Button btnDone = dialog.findViewById(R.id.btnDoneBreakdown);

        double grandTotal = 0.0;
        for (MonthRecord m : allMonths) {
            grandTotal += dbHelper.getTotalForMonth(m.getId());
        }

        if (grandTotal <= 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            container.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            container.setVisibility(View.VISIBLE);
            LayoutInflater inflater = LayoutInflater.from(this);

            int lavenderBg = ContextCompat.getColor(this, R.color.lavender_soft);
            int purpleFg = ContextCompat.getColor(this, R.color.purple_primary);
            int greenFg = ContextCompat.getColor(this, R.color.green_accent);

            for (MonthRecord m : allMonths) {
                double monthTotal = dbHelper.getTotalForMonth(m.getId());
                int percent = (int) Math.round((monthTotal / grandTotal) * 100.0);

                View row = inflater.inflate(R.layout.item_category_breakdown, container, false);
                FrameLayout badge = row.findViewById(R.id.flBreakBadge);
                ImageView icon = row.findViewById(R.id.ivBreakIcon);
                TextView tvName = row.findViewById(R.id.tvBreakCategory);
                TextView tvAmt = row.findViewById(R.id.tvBreakAmount);
                TextView tvPct = row.findViewById(R.id.tvBreakPercent);
                ProgressBar pb = row.findViewById(R.id.pbBreakShare);

                ViewCompat.setBackgroundTintList(badge, ColorStateList.valueOf(lavenderBg));
                icon.setImageResource(R.drawable.ic_calendar);
                tvName.setText(m.getLabel());
                tvAmt.setText(ExpenseUtils.formatCurrencyCompact(monthTotal));
                tvPct.setText(String.format(Locale.US, "%d%%", percent));
                pb.setProgress(percent);
                boolean isActive = currentMonth != null && currentMonth.getId() == m.getId();
                pb.setProgressTintList(ColorStateList.valueOf(isActive ? greenFg : purpleFg));

                container.addView(row);
            }
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnDone.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    /**
     * Screen 6 launcher: Edit Expense.
     */
    @Override
    public void onEditClicked(Expense expense) {
        Intent intent = new Intent(DashboardActivity.this, EditExpenseActivity.class);
        intent.putExtra(ExpenseUtils.EXTRA_EXPENSE_ID, expense.getId());
        startActivity(intent);
        ExpenseUtils.applyForwardTransition(this);
    }

    /**
     * Screen 7: Delete Expense confirmation dialog.
     */
    @Override
    public void onDeleteClicked(Expense expense) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_delete_expense);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.88),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        TextView tvTitle = dialog.findViewById(R.id.tvDeleteDialogTitle);
        tvTitle.setText(R.string.delete_dialog_title);

        TextView tvSummary = dialog.findViewById(R.id.tvDeleteExpenseSummary);
        String summary = getString(R.string.delete_dialog_message)
                + "\n(" + expense.getItemName() + " \u2022 " + ExpenseUtils.formatCurrencyCompact(expense.getAmount()) + ")";
        tvSummary.setText(summary);

        Button btnConfirmDelete = dialog.findViewById(R.id.btnConfirmDelete);
        Button btnCancelDelete = dialog.findViewById(R.id.btnCancelDelete);

        btnConfirmDelete.setOnClickListener(v -> {
            boolean deleted = dbHelper.deleteExpense(expense.getId());
            if (deleted) {
                Toast.makeText(this, R.string.expense_deleted_msg, Toast.LENGTH_SHORT).show();
                refreshDashboard();
            }
            dialog.dismiss();
        });

        btnCancelDelete.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
