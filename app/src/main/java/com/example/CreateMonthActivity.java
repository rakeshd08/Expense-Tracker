package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Screen 2: Create New Month screen with month/year dropdowns and duplicate validation.
 */
public class CreateMonthActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Spinner spinnerMonth;
    private Spinner spinnerYear;
    private TextView tvPreview;
    private TextView tvError;
    private List<Integer> yearList;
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
        spinnerYear = findViewById(R.id.spinnerYear);
        tvPreview = findViewById(R.id.tvSelectedMonthPreview);
        tvError = findViewById(R.id.tvCreateMonthError);
        ImageButton btnClose = findViewById(R.id.btnCloseCreateMonth);
        Button btnCreate = findViewById(R.id.btnCreateMonth);

        setupMonthYearSpinners();

        btnClose.setOnClickListener(v -> {
            finish();
            ExpenseUtils.applyBackTransition(this);
        });

        btnCreate.setOnClickListener(v -> attemptCreateMonth());
    }

    private void setupMonthYearSpinners() {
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

        yearList = new ArrayList<>();
        int startYear = 2020;
        int endYear = Math.max(2035, currentYear + 5);
        int defaultYearPos = 0;
        for (int y = startYear; y <= endYear; y++) {
            yearList.add(y);
            if (y == currentYear) {
                defaultYearPos = yearList.size() - 1;
            }
        }

        List<String> yearLabels = new ArrayList<>();
        for (Integer y : yearList) {
            yearLabels.add(String.valueOf(y));
        }

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_spinner_selected,
                yearLabels
        );
        yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerYear.setAdapter(yearAdapter);

        spinnerMonth.setSelection(currentMonthIdx);
        spinnerYear.setSelection(defaultYearPos);

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tvError.setVisibility(View.GONE);
                updatePreview();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };

        spinnerMonth.setOnItemSelectedListener(listener);
        spinnerYear.setOnItemSelectedListener(listener);
        updatePreview();
    }

    private void updatePreview() {
        int month1Based = spinnerMonth.getSelectedItemPosition() + 1;
        int year = yearList.get(spinnerYear.getSelectedItemPosition());
        tvPreview.setText(ExpenseUtils.formatMonthYear(month1Based, year));
    }

    private void attemptCreateMonth() {
        int month1Based = spinnerMonth.getSelectedItemPosition() + 1;
        int year = yearList.get(spinnerYear.getSelectedItemPosition());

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
