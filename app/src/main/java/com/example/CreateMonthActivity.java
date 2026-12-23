package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

/**
 * Screen 2: Create New Month screen with month dropdown, unlimited year input/steppers,
 * and duplicate validation.
 */
public class CreateMonthActivity extends AppCompatActivity {

    private static final int MIN_YEAR = 1;
    private static final int MAX_YEAR = 999999999;

    private DatabaseHelper dbHelper;
    private Spinner spinnerMonth;
    private EditText etYear;
    private TextView tvPreview;
    private TextView tvError;
    private boolean fromWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_month);

        View root = findViewById(R.id.rootCreateMonth);
        ExpenseUtils.applyEdgeToEdgePadding(root);

        dbHelper = DatabaseHelper.getInstance(this);
        fromWelcome = getIntent().getBooleanExtra(ExpenseUtils.EXTRA_FROM_WELCOME, false);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etYear = findViewById(R.id.etYear);
        tvPreview = findViewById(R.id.tvSelectedMonthPreview);
        tvError = findViewById(R.id.tvCreateMonthError);
        ImageButton btnClose = findViewById(R.id.btnCloseCreateMonth);
        Button btnCreate = findViewById(R.id.btnCreateMonth);
        Button btnYearDecrease = findViewById(R.id.btnYearDecrease);
        Button btnYearIncrease = findViewById(R.id.btnYearIncrease);

        setupMonthAndYearControls();

        btnClose.setOnClickListener(v -> {
            finish();
            ExpenseUtils.applyBackTransition(this);
        });

        btnYearDecrease.setOnClickListener(v -> stepYear(-1));
        btnYearIncrease.setOnClickListener(v -> stepYear(1));
        btnCreate.setOnClickListener(v -> attemptCreateMonth());
    }

    private void setupMonthAndYearControls() {
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_spinner_selected,
                ExpenseUtils.MONTH_NAMES
        );
        monthAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerMonth.setAdapter(monthAdapter);

        Calendar now = Calendar.getInstance();
        int currentMonthIdx = now.get(Calendar.MONTH);
        int currentYear = now.get(Calendar.YEAR);

        spinnerMonth.setSelection(currentMonthIdx);
        etYear.setText(String.valueOf(currentYear));
        etYear.setSelection(etYear.getText().length());

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tvError.setVisibility(View.GONE);
                updatePreview();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        etYear.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvError.setVisibility(View.GONE);
                updatePreview();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        updatePreview();
    }

    private void stepYear(int delta) {
        Integer current = parseYearInput();
        int nextYear;
        if (current == null) {
            nextYear = Calendar.getInstance().get(Calendar.YEAR);
        } else {
            long candidate = (long) current + delta;
            if (candidate < MIN_YEAR) {
                nextYear = MIN_YEAR;
            } else if (candidate > MAX_YEAR) {
                nextYear = MAX_YEAR;
            } else {
                nextYear = (int) candidate;
            }
        }
        etYear.setText(String.valueOf(nextYear));
        etYear.setSelection(etYear.getText().length());
    }

    private Integer parseYearInput() {
        String raw = etYear.getText().toString().trim();
        if (raw.isEmpty()) {
            return null;
        }
        try {
            long value = Long.parseLong(raw);
            if (value < MIN_YEAR || value > MAX_YEAR) {
                return null;
            }
            return (int) value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void updatePreview() {
        int month1Based = spinnerMonth.getSelectedItemPosition() + 1;
        Integer year = parseYearInput();
        if (year != null) {
            tvPreview.setText(ExpenseUtils.formatMonthYear(month1Based, year));
        } else {
            tvPreview.setText(ExpenseUtils.MONTH_NAMES[Math.max(0, Math.min(11, month1Based - 1))]);
        }
    }

    private void attemptCreateMonth() {
        int month1Based = spinnerMonth.getSelectedItemPosition() + 1;
        Integer year = parseYearInput();

        if (year == null) {
            tvError.setText(R.string.error_invalid_year);
            tvError.setVisibility(View.VISIBLE);
            etYear.requestFocus();
            return;
        }

        if (dbHelper.monthExists(month1Based, year)) {
            tvError.setText(R.string.error_month_exists);
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        long newMonthId = dbHelper.createMonth(month1Based, year);
        if (newMonthId <= 0) {
            tvError.setText(R.string.error_month_exists);
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        ExpenseUtils.saveSelectedMonthId(this, newMonthId);
        String label = ExpenseUtils.formatMonthYear(month1Based, year);
        Toast.makeText(this, getString(R.string.month_created_msg, label), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(CreateMonthActivity.this, DashboardActivity.class);
        intent.putExtra(ExpenseUtils.EXTRA_MONTH_ID, newMonthId);
        if (!fromWelcome) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        startActivity(intent);
        finish();
        ExpenseUtils.applyForwardTransition(this);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        ExpenseUtils.applyBackTransition(this);
    }
}
