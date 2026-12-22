package com.example;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Persistent SQLite database helper managing monthly ledgers and expense entries.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "expense_tracker.db";
    public static final int DATABASE_VERSION = 1;

    // Months table
    public static final String TABLE_MONTHS = "months";
    public static final String COL_MONTH_ID = "id";
    public static final String COL_MONTH_NUM = "month";
    public static final String COL_MONTH_YEAR = "year";

    // Expenses table
    public static final String TABLE_EXPENSES = "expenses";
    public static final String COL_EXP_ID = "id";
    public static final String COL_EXP_MONTH_ID = "month_id";
    public static final String COL_EXP_ITEM = "item_name";
    public static final String COL_EXP_CATEGORY = "category";
    public static final String COL_EXP_AMOUNT = "amount";
    public static final String COL_EXP_DATE = "expense_date";
    public static final String COL_EXP_CREATED_AT = "created_at";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createMonthsTable = "CREATE TABLE " + TABLE_MONTHS + " ("
                + COL_MONTH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH_NUM + " INTEGER NOT NULL, "
                + COL_MONTH_YEAR + " INTEGER NOT NULL, "
                + "UNIQUE(" + COL_MONTH_NUM + ", " + COL_MONTH_YEAR + ")"
                + ")";

        String createExpensesTable = "CREATE TABLE " + TABLE_EXPENSES + " ("
                + COL_EXP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_EXP_MONTH_ID + " INTEGER NOT NULL, "
                + COL_EXP_ITEM + " TEXT NOT NULL, "
                + COL_EXP_CATEGORY + " TEXT NOT NULL, "
                + COL_EXP_AMOUNT + " REAL NOT NULL, "
                + COL_EXP_DATE + " TEXT NOT NULL, "
                + COL_EXP_CREATED_AT + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + COL_EXP_MONTH_ID + ") REFERENCES "
                + TABLE_MONTHS + "(" + COL_MONTH_ID + ") ON DELETE CASCADE"
                + ")";

        db.execSQL(createMonthsTable);
        db.execSQL(createExpensesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MONTHS);
        onCreate(db);
    }

    // region Month CRUD

    public boolean monthExists(int month, int year) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MONTHS,
                new String[]{COL_MONTH_ID},
                COL_MONTH_NUM + " = ? AND " + COL_MONTH_YEAR + " = ?",
                new String[]{String.valueOf(month), String.valueOf(year)},
                null, null, null
        );
        boolean exists = false;
        if (cursor != null) {
            exists = cursor.moveToFirst();
            cursor.close();
        }
        return exists;
    }

    /**
     * Inserts a new month if it doesn't already exist.
     *
     * @return new row ID, or -1 if the month already exists or insertion failed.
     */
    public long createMonth(int month, int year) {
        if (monthExists(month, year)) {
            return -1;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH_NUM, month);
        values.put(COL_MONTH_YEAR, year);
        return db.insert(TABLE_MONTHS, null, values);
    }

    public List<MonthRecord> getAllMonthsDesc() {
        List<MonthRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MONTHS,
                new String[]{COL_MONTH_ID, COL_MONTH_NUM, COL_MONTH_YEAR},
                null, null, null, null,
                COL_MONTH_YEAR + " DESC, " + COL_MONTH_NUM + " DESC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_MONTH_ID));
                int month = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MONTH_NUM));
                int year = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MONTH_YEAR));
                list.add(new MonthRecord(id, month, year));
            }
            cursor.close();
        }
        return list;
    }

    public MonthRecord getMonthById(long monthId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MONTHS,
                new String[]{COL_MONTH_ID, COL_MONTH_NUM, COL_MONTH_YEAR},
                COL_MONTH_ID + " = ?",
                new String[]{String.valueOf(monthId)},
                null, null, null
        );
        MonthRecord record = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_MONTH_ID));
                int month = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MONTH_NUM));
                int year = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MONTH_YEAR));
                record = new MonthRecord(id, month, year);
            }
            cursor.close();
        }
        return record;
    }

    public int getMonthCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MONTHS, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    public boolean deleteMonth(long monthId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_EXPENSES, COL_EXP_MONTH_ID + " = ?", new String[]{String.valueOf(monthId)});
            int rows = db.delete(TABLE_MONTHS, COL_MONTH_ID + " = ?", new String[]{String.valueOf(monthId)});
            db.setTransactionSuccessful();
            return rows > 0;
        } finally {
            db.endTransaction();
        }
    }

    // endregion

    // region Expense CRUD

    public long addExpense(long monthId, String itemName, String category, double amount, String isoDate) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EXP_MONTH_ID, monthId);
        values.put(COL_EXP_ITEM, itemName.trim());
        values.put(COL_EXP_CATEGORY, category);
        values.put(COL_EXP_AMOUNT, amount);
        values.put(COL_EXP_DATE, isoDate);
        values.put(COL_EXP_CREATED_AT, System.currentTimeMillis());
        return db.insert(TABLE_EXPENSES, null, values);
    }

    public Expense getExpenseById(long expenseId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EXPENSES,
                null,
                COL_EXP_ID + " = ?",
                new String[]{String.valueOf(expenseId)},
                null, null, null
        );
        Expense expense = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                expense = cursorToExpense(cursor);
            }
            cursor.close();
        }
        return expense;
    }

    public List<Expense> getExpensesForMonth(long monthId) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EXPENSES,
                null,
                COL_EXP_MONTH_ID + " = ?",
                new String[]{String.valueOf(monthId)},
                null, null,
                COL_EXP_DATE + " DESC, " + COL_EXP_ID + " DESC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToExpense(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public List<Expense> searchExpensesForMonth(long monthId, String query) {
        if (query == null || query.trim().isEmpty()) {
            return getExpensesForMonth(monthId);
        }
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String likePattern = "%" + query.trim() + "%";
        Cursor cursor = db.query(
                TABLE_EXPENSES,
                null,
                COL_EXP_MONTH_ID + " = ? AND " + COL_EXP_ITEM + " LIKE ?",
                new String[]{String.valueOf(monthId), likePattern},
                null, null,
                COL_EXP_DATE + " DESC, " + COL_EXP_ID + " DESC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToExpense(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public boolean updateExpense(long id, long monthId, String itemName, String category, double amount, String isoDate) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EXP_MONTH_ID, monthId);
        values.put(COL_EXP_ITEM, itemName.trim());
        values.put(COL_EXP_CATEGORY, category);
        values.put(COL_EXP_AMOUNT, amount);
        values.put(COL_EXP_DATE, isoDate);
        int rows = db.update(TABLE_EXPENSES, values, COL_EXP_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteExpense(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_EXPENSES, COL_EXP_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public double getTotalForMonth(long monthId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + COL_EXP_AMOUNT + "), 0) FROM " + TABLE_EXPENSES
                        + " WHERE " + COL_EXP_MONTH_ID + " = ?",
                new String[]{String.valueOf(monthId)}
        );
        double total = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
            cursor.close();
        }
        return total;
    }

    public int getCountForMonth(long monthId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_EXPENSES
                        + " WHERE " + COL_EXP_MONTH_ID + " = ?",
                new String[]{String.valueOf(monthId)}
        );
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    public Map<String, Double> getCategoryTotals(long monthId) {
        Map<String, Double> totals = new LinkedHashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_EXP_CATEGORY + ", SUM(" + COL_EXP_AMOUNT + ") AS total "
                        + "FROM " + TABLE_EXPENSES
                        + " WHERE " + COL_EXP_MONTH_ID + " = ? "
                        + "GROUP BY " + COL_EXP_CATEGORY
                        + " ORDER BY total DESC",
                new String[]{String.valueOf(monthId)}
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                totals.put(cursor.getString(0), cursor.getDouble(1));
            }
            cursor.close();
        }
        return totals;
    }

    private Expense cursorToExpense(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_EXP_ID));
        long monthId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_EXP_MONTH_ID));
        String item = cursor.getString(cursor.getColumnIndexOrThrow(COL_EXP_ITEM));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(COL_EXP_CATEGORY));
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_EXP_AMOUNT));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_EXP_DATE));
        long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COL_EXP_CREATED_AT));
        return new Expense(id, monthId, item, category, amount, date, createdAt);
    }

    // endregion
}
