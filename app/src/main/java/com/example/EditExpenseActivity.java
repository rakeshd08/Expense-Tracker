package com.example;

import android.app.DatePickerDialog;
import android.content.Intent;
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
 * Screen 6: Edit Expense form pre-populated from SQLite with Update & Cancel actions.
 */
public class EditExpenseActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Expense existingExpense;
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
        setContentView(R.layout.activity_edit_expense);

        View content = findViewById(R.id.llEditExpenseContent);
        ExpenseUtils.applyEdgeToEdgePadding(content);

        dbHelper = DatabaseHelper.getInstance(this);

        long expenseId = getIntent().getLongExtra(ExpenseUtils.EXTRA_EXPENSE_ID, -1L);
        existingExpense = expenseId > 0 ? dbHelper.getExpenseById(expenseId) : null;
        if (existingExpense == null) {
            Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        MonthRecord monthRecord = dbHelper.getMonthById(existingExpense.getMonthId());
        if (monthRecord != null) {
            tvMonthBadge.setText(monthRecord.getLabel());
            tvMonthBadge.setVisibility(View.VISIBLE);
        } else {
            tvMonthBadge.setVisibility(View.GONE);
        }
        populateExistingDetails();
        setupListeners();
    }

    private void bindViews() {
        tvMonthBadge = findViewById(R.id.tvEditMonthBadge);
        tvDate = findViewById(R.id.tvEditDate);
        etItem = findViewById(R.id.etEditItem);
        etAmount = findViewById(R.id.etEditAmount);
        tvError = findViewById(R.id.tvEditError);
    }

    private void populateExistingDetails() {
        selectedIsoDate = existingExpense.getDate();
        tvDate.setText(ExpenseUtils.formatDateForPicker(selectedIsoDate));
        etItem.setText(existingExpense.getItemName());
        etItem.setSelection(existingExpense.getItemName().length());
        etAmount.setText(ExpenseUtils.formatAmountInput(existingExpense.getAmount()));
    }

    private void setupListeners() {
        ImageButton btnBack = findViewById(R.id.btnBackEdit);
        ImageButton btnHome = findViewById(R.id.btnHomeEdit);
        LinearLayout layoutDatePicker = findViewById(R.id.layoutEditDatePicker);
        Button btnUpdate = findViewById(R.id.btnUpdateExpense);
        Button btnCancel = findViewById(R.id.btnCancelEdit);

        btnBack.setOnClickListener(v -> {
            finish();
            ExpenseUtils.applyBackTransition(this);
        });

        btnHome.setOnClickListener(v -> navigateHome());
        btnCancel.setOnClickListener(v -> {
            finish();
            ExpenseUtils.applyBackTransition(this);
        });

        layoutDatePicker.setOnClickListener(v -> openDatePicker());
        btnUpdate.setOnClickListener(v -> attemptUpdateExpense());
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

    private void attemptUpdateExpense() {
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

        String preservedCategory = existingExpense.getCategory() != null && !existingExpense.getCategory().isEmpty()
                ? existingExpense.getCategory()
                : "General";

        boolean updated = dbHelper.updateExpense(
                existingExpense.getId(),
                existingExpense.getMonthId(),
                itemName,
                preservedCategory,
                amount,
                selectedIsoDate
        );

        if (updated) {
            Toast.makeText(this, R.string.expense_updated_msg, Toast.LENGTH_SHORT).show();
            finish();
            ExpenseUtils.applyBackTransition(this);
        } else {
            showError(getString(R.string.error_save_failed));
        }
    }

    private void navigateHome() {
        Intent intent = new Intent(EditExpenseActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
        ExpenseUtils.applyBackTransition(this);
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
