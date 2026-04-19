package com.example.quanlythuchi.model;

/**
 * Wrapper cho mỗi dòng trong RecyclerView.
 * Hoặc là header nhóm theo ngày, hoặc là 1 giao dịch.
 */
public class ListItem {
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ITEM = 1;

    private final int type;

    // Cho header
    private final String headerTitle;
    private final double headerIncome;
    private final double headerExpense;

    // Cho item
    private final Transaction transaction;

    private ListItem(int type, String title, double income, double expense, Transaction t) {
        this.type = type;
        this.headerTitle = title;
        this.headerIncome = income;
        this.headerExpense = expense;
        this.transaction = t;
    }

    public static ListItem header(String title, double income, double expense) {
        return new ListItem(TYPE_HEADER, title, income, expense, null);
    }

    public static ListItem item(Transaction t) {
        return new ListItem(TYPE_ITEM, null, 0, 0, t);
    }

    public int getType() { return type; }
    public String getHeaderTitle() { return headerTitle; }
    public double getHeaderIncome() { return headerIncome; }
    public double getHeaderExpense() { return headerExpense; }
    public Transaction getTransaction() { return transaction; }
}
