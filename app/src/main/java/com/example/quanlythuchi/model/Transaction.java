package com.example.quanlythuchi.model;

public class Transaction {
    public static final int TYPE_INCOME = 1;   // Thu
    public static final int TYPE_EXPENSE = 0;  // Chi

    private int id;
    private int userId;
    private int type;            // 1 = thu, 0 = chi
    private double amount;
    private String category;
    private String note;
    private String date;         // yyyy-MM-dd

    public Transaction() {}

    public Transaction(int id, int userId, int type, double amount, String category, String note, String date) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public boolean isIncome() { return type == TYPE_INCOME; }
}
