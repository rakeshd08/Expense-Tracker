package com.example;

import java.io.Serializable;

/**
 * Model representing a single expense entry stored in SQLite.
 */
public class Expense implements Serializable {
    private long id;
    private long monthId;
    private String itemName;
    private String category;
    private double amount;
    private String date; // Stored in ISO format: yyyy-MM-dd
    private long createdAt;

    public Expense() {
    }

    public Expense(long id, long monthId, String itemName, String category, double amount, String date, long createdAt) {
        this.id = id;
        this.monthId = monthId;
        this.itemName = itemName;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getMonthId() {
        return monthId;
    }

    public void setMonthId(long monthId) {
        this.monthId = monthId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
