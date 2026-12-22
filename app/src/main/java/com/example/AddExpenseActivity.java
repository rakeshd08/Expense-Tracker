package com.example;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

/**
 * Screen 4: Add Expense entry form saving new entries to SQLite.
 */
public class AddExpenseActivity extends AppCompatActivity {

    private static final String DEFAULT_CATEGORY = "General";

    private DatabaseHelper dbHelper;
    private long monthId;
    private String selectedIsoDate;

    private TextView tvMonthBadge;
    private TextView tvDate;
    private EditText etItem;
    private EditText etAmount;
    private TextView tvError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(
                this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        );
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        View content = findViewById(R.id.llAddExpenseContent);
        ExpenseUtils.applyEdgeToEdgePadding(content);

        dbHelper = DatabaseHelper.getInstance(this);
        monthId = getIntent().getLongExtra(ExpenseUtils.EXTRA_MONTH_ID, ExpenseUtils.getSavedMonthId(this));

        MonthRecord monthRecord = monthId > 0 ? dbHelper.getMonthById(monthId) : null;
        if (monthRecord == null) {
            Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        monthId = monthRecord.getId();

        bindViews();
        tvMonthBadge.setText(monthRecord.getLabel());

        selectedIsoDate = ExpenseUtils.defaultIsoDateForMonth(monthRecord);
        tvDate.setText(ExpenseUtils.formatDateForPicker(selectedIsoDate));

        setupListeners();
    }

    private void bindViews() {
        tvMonthBadge = findViewById(R.id.tvAddMonthBadge);
        tvDate = findViewById(R.id.tvAddDate);
        etItem = findViewById(R.id.etAddItem);
        etAmount = findViewById(R.id.etAddAmount);
        tvError = findViewById(R.id.tvAddError);
    }

    private void setupListeners() {
        ImageButton btnBack = findViewById(R.id.btnBackAdd);
        LinearLayout layoutDatePicker = findViewById(R.id.layoutDatePicker);
        Button btnSave = findViewById(R.id.btnSaveExpense);

        btnBack.setOnClickListener(v -> {
            finish();
            ExpenseUtils.applyBackTransition(this);
        });

        layoutDatePicker.setOnClickListener(v -> openDatePicker());
        btnSave.setOnClickListener(v -> attemptSaveExpense());
    }

    private void openDatePicker() {
        Calendar cal = ExpenseUtils.parseIsoDateToCalendar(selectedIsoDate);
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedIsoDate = ExpenseUtils.toIsoDate(year, month, dayOfMonth);
                    tvDate.setText(ExpenseUtils.formatDateForPicker(selectedIsoDate));
                    tvError.setVisibility(View.GONE);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void attemptSaveExpense() {
        String itemName = etItem.getText().toString().trim();
        String amountText = etAmount.getText().toString().trim();

        if (selectedIsoDate == null || selectedIsoDate.isEmpty()) {
            showError(getString(R.string.error_empty_date));
            return;
        }
        if (itemName.isEmpty()) {
            showError(getString(R.string.error_empty_item));
            etItem.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            showError(getString(R.string.error_invalid_amount));
            etAmount.requestFocus();
            return;
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            showError(getString(R.string.error_invalid_amount));
            etAmount.requestFocus();
            return;
        }

        long rowId = dbHelper.addExpense(monthId, itemName, DEFAULT_CATEGORY, amount, selectedIsoDate);
        if (rowId > 0) {
            Toast.makeText(this, R.string.expense_saved_msg, Toast.LENGTH_SHORT).show();
            finish();
            ExpenseUtils.applyBackTransition(this);
        } else {
            showError(getString(R.string.error_save_failed));
        }
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        ExpenseUtils.applyBackTransition(this);
    }
}
