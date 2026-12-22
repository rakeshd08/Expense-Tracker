package com.example;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Shared formatting, category metadata, preferences, and window-inset helpers.
 */
public final class ExpenseUtils {

    public static final String PREFS_NAME = "expense_tracker_prefs";
    public static final String KEY_SELECTED_MONTH_ID = "selected_month_id";

    public static final String EXTRA_MONTH_ID = "extra_month_id";
    public static final String EXTRA_EXPENSE_ID = "extra_expense_id";
    public static final String EXTRA_FROM_WELCOME = "extra_from_welcome";

    public static final String[] MONTH_NAMES = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    public static final String[] CATEGORIES = {
            "Food", "Travel", "Shopping", "Bills", "Health", "Education", "Others"
    };

    private static final String ISO_PATTERN = "yyyy-MM-dd";
    private static final String DISPLAY_LIST_PATTERN = "dd MMM yyyy";
    private static final String DISPLAY_PICKER_PATTERN = "dd-MM-yyyy";

    private ExpenseUtils() {
    }

    public static String formatMonthYear(int month1Based, int year) {
        int idx = Math.max(0, Math.min(11, month1Based - 1));
        return MONTH_NAMES[idx] + " " + year;
    }

    public static String formatCurrency(double amount) {
        Locale inLocale = new Locale("en", "IN");
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(inLocale);
        DecimalFormat df;
        if (Math.abs(amount - Math.rint(amount)) < 0.005) {
            df = new DecimalFormat("#,##0", symbols);
        } else {
            df = new DecimalFormat("#,##0.00", symbols);
        }
        return "\u20B9 " + df.format(amount);
    }

    public static String formatCurrencyCompact(double amount) {
        Locale inLocale = new Locale("en", "IN");
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(inLocale);
        DecimalFormat df;
        if (Math.abs(amount - Math.rint(amount)) < 0.005) {
            df = new DecimalFormat("#,##0", symbols);
        } else {
            df = new DecimalFormat("#,##0.00", symbols);
        }
        return "\u20B9" + df.format(amount);
    }

    public static String formatAmountInput(double amount) {
        if (Math.abs(amount - Math.rint(amount)) < 0.005) {
            return String.format(Locale.US, "%.0f", amount);
        }
        return String.format(Locale.US, "%.2f", amount);
    }

    public static String toIsoDate(int year, int month0Based, int dayOfMonth) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month0Based + 1, dayOfMonth);
    }

    public static String formatDateForList(String isoDate) {
        return reformatDate(isoDate, DISPLAY_LIST_PATTERN);
    }

    public static String formatDateForPicker(String isoDate) {
        return reformatDate(isoDate, DISPLAY_PICKER_PATTERN);
    }

    private static String reformatDate(String isoDate, String targetPattern) {
        if (isoDate == null || isoDate.isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat inFmt = new SimpleDateFormat(ISO_PATTERN, Locale.US);
            Date parsed = inFmt.parse(isoDate);
            if (parsed != null) {
                SimpleDateFormat outFmt = new SimpleDateFormat(targetPattern, Locale.US);
                return outFmt.format(parsed);
            }
        } catch (ParseException ignored) {
        }
        return isoDate;
    }

    public static Calendar parseIsoDateToCalendar(String isoDate) {
        Calendar cal = Calendar.getInstance();
        if (isoDate != null && !isoDate.isEmpty()) {
            try {
                SimpleDateFormat inFmt = new SimpleDateFormat(ISO_PATTERN, Locale.US);
                Date parsed = inFmt.parse(isoDate);
                if (parsed != null) {
                    cal.setTime(parsed);
                }
            } catch (ParseException ignored) {
            }
        }
        return cal;
    }

    public static String defaultIsoDateForMonth(MonthRecord record) {
        Calendar today = Calendar.getInstance();
        int currentMonth = today.get(Calendar.MONTH) + 1;
        int currentYear = today.get(Calendar.YEAR);
        if (record == null) {
            return toIsoDate(currentYear, currentMonth - 1, today.get(Calendar.DAY_OF_MONTH));
        }
        if (record.getMonth() == currentMonth && record.getYear() == currentYear) {
            return toIsoDate(currentYear, currentMonth - 1, today.get(Calendar.DAY_OF_MONTH));
        }
        int day = Math.min(today.get(Calendar.DAY_OF_MONTH), getMaxDayInMonth(record.getMonth(), record.getYear()));
        return toIsoDate(record.getYear(), record.getMonth() - 1, day);
    }

    private static int getMaxDayInMonth(int month1Based, int year) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month1Based - 1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    public static int getCategoryIndex(String category) {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equalsIgnoreCase(category)) {
                return i;
            }
        }
        return CATEGORIES.length - 1;
    }

    @DrawableRes
    public static int getCategoryIconRes(String category) {
        if (category == null) return R.drawable.ic_cat_others;
        switch (category) {
            case "Food":
                return R.drawable.ic_cat_food;
            case "Travel":
                return R.drawable.ic_cat_travel;
            case "Shopping":
                return R.drawable.ic_cat_shopping;
            case "Bills":
                return R.drawable.ic_cat_bills;
            case "Health":
                return R.drawable.ic_cat_health;
            case "Education":
                return R.drawable.ic_cat_education;
            default:
                return R.drawable.ic_cat_others;
        }
    }

    @ColorRes
    public static int getCategoryBgColorRes(String category) {
        if (category == null) return R.color.cat_others_bg;
        switch (category) {
            case "Food":
                return R.color.cat_food_bg;
            case "Travel":
                return R.color.cat_travel_bg;
            case "Shopping":
                return R.color.cat_shopping_bg;
            case "Bills":
                return R.color.cat_bills_bg;
            case "Health":
                return R.color.cat_health_bg;
            case "Education":
                return R.color.cat_education_bg;
            default:
                return R.color.cat_others_bg;
        }
    }

    @ColorRes
    public static int getCategoryFgColorRes(String category) {
        if (category == null) return R.color.cat_others_fg;
        switch (category) {
            case "Food":
                return R.color.cat_food_fg;
            case "Travel":
                return R.color.cat_travel_fg;
            case "Shopping":
                return R.color.cat_shopping_fg;
            case "Bills":
                return R.color.cat_bills_fg;
            case "Health":
                return R.color.cat_health_fg;
            case "Education":
                return R.color.cat_education_fg;
            default:
                return R.color.cat_others_fg;
        }
    }

    public static void saveSelectedMonthId(Context context, long monthId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putLong(KEY_SELECTED_MONTH_ID, monthId).apply();
    }

    public static long getSavedMonthId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getLong(KEY_SELECTED_MONTH_ID, -1L);
    }

    public static void applyEdgeToEdgePadding(View rootView) {
        final int initialLeft = rootView.getPaddingLeft();
        final int initialTop = rootView.getPaddingTop();
        final int initialRight = rootView.getPaddingRight();
        final int initialBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(
                    initialLeft + systemBars.left,
                    initialTop + systemBars.top,
                    initialRight + systemBars.right,
                    initialBottom + systemBars.bottom
            );
            return insets;
        });
    }

    public static void applyForwardTransition(Activity activity) {
        activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    public static void applyBackTransition(Activity activity) {
        activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
