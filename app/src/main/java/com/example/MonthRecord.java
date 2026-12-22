package com.example;

import java.io.Serializable;

/**
 * Model representing a monthly expense ledger.
 */
public class MonthRecord implements Serializable {
    private long id;
    private int month; // 1 to 12
    private int year;

    public MonthRecord(long id, int month, int year) {
        this.id = id;
        this.month = month;
        this.year = year;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getLabel() {
        return ExpenseUtils.formatMonthYear(month, year);
    }
}
