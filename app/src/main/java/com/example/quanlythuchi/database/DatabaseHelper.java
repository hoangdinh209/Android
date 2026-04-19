package com.example.quanlythuchi.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.quanlythuchi.model.Transaction;
import com.example.quanlythuchi.model.User;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QuanLyThuChi.db";
    private static final int DATABASE_VERSION = 2;

    // Bảng users
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";
    private static final String COL_FULLNAME = "fullname";

    // Bảng transactions
    private static final String TABLE_TRANSACTIONS = "transactions";
    private static final String COL_TRANS_ID = "id";
    private static final String COL_TRANS_USER_ID = "user_id";
    private static final String COL_TRANS_TYPE = "type";
    private static final String COL_TRANS_AMOUNT = "amount";
    private static final String COL_TRANS_CATEGORY = "category";
    private static final String COL_TRANS_NOTE = "note";
    private static final String COL_TRANS_DATE = "date";

    // Bảng budgets (ngân sách tháng)
    private static final String TABLE_BUDGETS = "budgets";
    private static final String COL_BUDGET_ID = "id";
    private static final String COL_BUDGET_USER_ID = "user_id";
    private static final String COL_BUDGET_MONTH = "month";   // yyyy-MM
    private static final String COL_BUDGET_AMOUNT = "amount";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_PASSWORD + " TEXT NOT NULL, "
                + COL_FULLNAME + " TEXT)";
        db.execSQL(createUserTable);

        String createTransTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " ("
                + COL_TRANS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TRANS_USER_ID + " INTEGER NOT NULL, "
                + COL_TRANS_TYPE + " INTEGER NOT NULL, "
                + COL_TRANS_AMOUNT + " REAL NOT NULL, "
                + COL_TRANS_CATEGORY + " TEXT, "
                + COL_TRANS_NOTE + " TEXT, "
                + COL_TRANS_DATE + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COL_TRANS_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COL_USER_ID + "))";
        db.execSQL(createTransTable);

        String createBudgetTable = "CREATE TABLE " + TABLE_BUDGETS + " ("
                + COL_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_BUDGET_USER_ID + " INTEGER NOT NULL, "
                + COL_BUDGET_MONTH + " TEXT NOT NULL, "
                + COL_BUDGET_AMOUNT + " REAL NOT NULL, "
                + "UNIQUE(" + COL_BUDGET_USER_ID + ", " + COL_BUDGET_MONTH + "))";
        db.execSQL(createBudgetTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Nâng từ v1 -> v2: thêm bảng budgets (không xóa dữ liệu cũ)
        if (oldVersion < 2) {
            String createBudgetTable = "CREATE TABLE IF NOT EXISTS " + TABLE_BUDGETS + " ("
                    + COL_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_BUDGET_USER_ID + " INTEGER NOT NULL, "
                    + COL_BUDGET_MONTH + " TEXT NOT NULL, "
                    + COL_BUDGET_AMOUNT + " REAL NOT NULL, "
                    + "UNIQUE(" + COL_BUDGET_USER_ID + ", " + COL_BUDGET_MONTH + "))";
            db.execSQL(createBudgetTable);
        }
    }

    /** Dùng khi restore DB từ backup: reload lại tất cả */
    public void reopen() {
        close();
        getWritableDatabase();
    }

    // =================== USER ===================

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }

    public long registerUser(String username, String password, String fullName) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Kiểm tra tên đăng nhập đã tồn tại chưa
        Cursor c = db.rawQuery("SELECT " + COL_USER_ID + " FROM " + TABLE_USERS
                + " WHERE " + COL_USERNAME + "=?", new String[]{username});
        if (c.moveToFirst()) {
            c.close();
            return -1; // đã tồn tại
        }
        c.close();

        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, hashPassword(password));
        values.put(COL_FULLNAME, fullName);
        long id = db.insert(TABLE_USERS, null, values);
        return id;
    }

    public User loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashed = hashPassword(password);
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_USERS
                + " WHERE " + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?",
                new String[]{username, hashed});
        User user = null;
        if (c.moveToFirst()) {
            user = new User(
                c.getInt(c.getColumnIndexOrThrow(COL_USER_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_USERNAME)),
                c.getString(c.getColumnIndexOrThrow(COL_PASSWORD)),
                c.getString(c.getColumnIndexOrThrow(COL_FULLNAME))
            );
        }
        c.close();
        return user;
    }

    // =================== TRANSACTION ===================

    public long addTransaction(Transaction t) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TRANS_USER_ID, t.getUserId());
        values.put(COL_TRANS_TYPE, t.getType());
        values.put(COL_TRANS_AMOUNT, t.getAmount());
        values.put(COL_TRANS_CATEGORY, t.getCategory());
        values.put(COL_TRANS_NOTE, t.getNote());
        values.put(COL_TRANS_DATE, t.getDate());
        return db.insert(TABLE_TRANSACTIONS, null, values);
    }

    public int updateTransaction(Transaction t) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TRANS_TYPE, t.getType());
        values.put(COL_TRANS_AMOUNT, t.getAmount());
        values.put(COL_TRANS_CATEGORY, t.getCategory());
        values.put(COL_TRANS_NOTE, t.getNote());
        values.put(COL_TRANS_DATE, t.getDate());
        return db.update(TABLE_TRANSACTIONS, values,
                COL_TRANS_ID + "=?", new String[]{String.valueOf(t.getId())});
    }

    public int deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_TRANSACTIONS, COL_TRANS_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public List<Transaction> getAllTransactions(int userId) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_USER_ID + "=? ORDER BY " + COL_TRANS_DATE + " DESC, "
                + COL_TRANS_ID + " DESC",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            list.add(cursorToTransaction(c));
        }
        c.close();
        return list;
    }

    public Transaction getTransactionById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_ID + "=?", new String[]{String.valueOf(id)});
        Transaction t = null;
        if (c.moveToFirst()) t = cursorToTransaction(c);
        c.close();
        return t;
    }

    /** Tìm kiếm theo nội dung ghi chú hoặc danh mục */
    public List<Transaction> searchTransactions(int userId, String keyword) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String kw = "%" + keyword + "%";
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_USER_ID + "=? AND ("
                + COL_TRANS_NOTE + " LIKE ? OR " + COL_TRANS_CATEGORY + " LIKE ?)"
                + " ORDER BY " + COL_TRANS_DATE + " DESC",
                new String[]{String.valueOf(userId), kw, kw});
        while (c.moveToNext()) list.add(cursorToTransaction(c));
        c.close();
        return list;
    }

    /** Lọc theo khoảng ngày (yyyy-MM-dd) */
    public List<Transaction> filterByDateRange(int userId, String fromDate, String toDate) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_USER_ID + "=? AND "
                + COL_TRANS_DATE + " BETWEEN ? AND ?"
                + " ORDER BY " + COL_TRANS_DATE + " DESC",
                new String[]{String.valueOf(userId), fromDate, toDate});
        while (c.moveToNext()) list.add(cursorToTransaction(c));
        c.close();
        return list;
    }

    /** Lọc theo danh mục */
    public List<Transaction> filterByCategory(int userId, String category) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_USER_ID + "=? AND " + COL_TRANS_CATEGORY + "=?"
                + " ORDER BY " + COL_TRANS_DATE + " DESC",
                new String[]{String.valueOf(userId), category});
        while (c.moveToNext()) list.add(cursorToTransaction(c));
        c.close();
        return list;
    }

    /** Tính tổng thu và tổng chi của user */
    public double[] getSummary(int userId) {
        double totalIncome = 0, totalExpense = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_TRANS_TYPE + ", SUM(" + COL_TRANS_AMOUNT + ") as total"
                + " FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_USER_ID + "=?"
                + " GROUP BY " + COL_TRANS_TYPE,
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            int type = c.getInt(0);
            double total = c.getDouble(1);
            if (type == Transaction.TYPE_INCOME) totalIncome = total;
            else totalExpense = total;
        }
        c.close();
        return new double[]{totalIncome, totalExpense, totalIncome - totalExpense};
    }

    /** Thống kê chi tiêu theo danh mục (chỉ type=chi) */
    public Map<String, Double> getExpenseByCategory(int userId) {
        Map<String, Double> map = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_TRANS_CATEGORY + ", SUM(" + COL_TRANS_AMOUNT + ")"
                + " FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_USER_ID + "=? AND " + COL_TRANS_TYPE + "=0"
                + " GROUP BY " + COL_TRANS_CATEGORY,
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            String cat = c.getString(0);
            if (cat == null || cat.isEmpty()) cat = "Khác";
            map.put(cat, c.getDouble(1));
        }
        c.close();
        return map;
    }

    /** Thống kê thu/chi theo tháng trong năm (12 tháng) */
    public double[][] getMonthlyStats(int userId, int year) {
        double[][] result = new double[2][12]; // [0]=thu, [1]=chi
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_TRANS_TYPE + ", "
                + "CAST(substr(" + COL_TRANS_DATE + ",6,2) AS INTEGER) as month, "
                + "SUM(" + COL_TRANS_AMOUNT + ") FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_USER_ID + "=? AND substr(" + COL_TRANS_DATE + ",1,4)=?"
                + " GROUP BY " + COL_TRANS_TYPE + ", month",
                new String[]{String.valueOf(userId), String.valueOf(year)});
        while (c.moveToNext()) {
            int type = c.getInt(0);
            int month = c.getInt(1);
            double sum = c.getDouble(2);
            if (month >= 1 && month <= 12) {
                result[type == Transaction.TYPE_INCOME ? 0 : 1][month - 1] = sum;
            }
        }
        c.close();
        return result;
    }

    // =================== BUDGET ===================

    /** Đặt ngân sách cho 1 tháng của user (insert or replace) */
    public void setBudget(int userId, String month, double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BUDGET_USER_ID, userId);
        values.put(COL_BUDGET_MONTH, month);
        values.put(COL_BUDGET_AMOUNT, amount);
        db.insertWithOnConflict(TABLE_BUDGETS, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    /** Lấy ngân sách cho 1 tháng. Trả về 0 nếu chưa đặt. */
    public double getBudget(int userId, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_BUDGET_AMOUNT + " FROM " + TABLE_BUDGETS
                + " WHERE " + COL_BUDGET_USER_ID + "=? AND " + COL_BUDGET_MONTH + "=?",
                new String[]{String.valueOf(userId), month});
        double amount = 0;
        if (c.moveToFirst()) amount = c.getDouble(0);
        c.close();
        return amount;
    }

    /** Tổng chi của user trong 1 tháng (yyyy-MM) */
    public double getMonthlyExpense(int userId, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_TRANS_AMOUNT + ") FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_TRANS_USER_ID + "=? AND " + COL_TRANS_TYPE + "=0 AND "
                + "substr(" + COL_TRANS_DATE + ",1,7)=?",
                new String[]{String.valueOf(userId), month});
        double total = 0;
        if (c.moveToFirst() && !c.isNull(0)) total = c.getDouble(0);
        c.close();
        return total;
    }

    private Transaction cursorToTransaction(Cursor c) {
        return new Transaction(
                c.getInt(c.getColumnIndexOrThrow(COL_TRANS_ID)),
                c.getInt(c.getColumnIndexOrThrow(COL_TRANS_USER_ID)),
                c.getInt(c.getColumnIndexOrThrow(COL_TRANS_TYPE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_TRANS_AMOUNT)),
                c.getString(c.getColumnIndexOrThrow(COL_TRANS_CATEGORY)),
                c.getString(c.getColumnIndexOrThrow(COL_TRANS_NOTE)),
                c.getString(c.getColumnIndexOrThrow(COL_TRANS_DATE))
        );
    }
}
