package com.example.quanlythuchi.model;

public class Budget {
    private int id;
    private int userId;
    private String month;   // yyyy-MM
    private double amount;

    public Budget() {}

    public Budget(int id, int userId, String month, double amount) {
        this.id = id;
        this.userId = userId;
        this.month = month;
        this.amount = amount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
