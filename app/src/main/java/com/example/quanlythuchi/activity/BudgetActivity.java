package com.example.quanlythuchi.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchi.R;
import com.example.quanlythuchi.database.DatabaseHelper;
import com.example.quanlythuchi.util.CurrencyUtil;
import com.example.quanlythuchi.util.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Đặt ngân sách chi tiêu cho tháng hiện tại.
 * Hiển thị tiến độ đã chi / ngân sách.
 */
public class BudgetActivity extends AppCompatActivity {

    private EditText edtAmount;
    private Button btnSave;
    private TextView tvCurrentMonth, tvSpent, tvBudget, tvRemaining, tvStatus;
    private ProgressBar progressBar;

    private DatabaseHelper db;
    private int userId;
    private String currentMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Ngân sách tháng");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        userId = new SessionManager(this).getUserId();
        currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(Calendar.getInstance().getTime());

        edtAmount = findViewById(R.id.edtAmount);
        btnSave = findViewById(R.id.btnSave);
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth);
        tvSpent = findViewById(R.id.tvSpent);
        tvBudget = findViewById(R.id.tvBudget);
        tvRemaining = findViewById(R.id.tvRemaining);
        tvStatus = findViewById(R.id.tvStatus);
        progressBar = findViewById(R.id.progressBar);

        tvCurrentMonth.setText("Tháng " + currentMonth.substring(5) + "/" + currentMonth.substring(0, 4));

        // Load ngân sách hiện tại
        double current = db.getBudget(userId, currentMonth);
        if (current > 0) {
            edtAmount.setText(String.valueOf((long) current));
        }

        btnSave.setOnClickListener(v -> saveBudget());
        updateProgress();
    }

    private void saveBudget() {
        String s = edtAmount.getText().toString().trim();
        if (TextUtils.isEmpty(s)) {
            Toast.makeText(this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(s);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (amount < 0) {
            Toast.makeText(this, "Số tiền phải >= 0", Toast.LENGTH_SHORT).show();
            return;
        }
        db.setBudget(userId, currentMonth, amount);
        Toast.makeText(this, "Đã lưu ngân sách", Toast.LENGTH_SHORT).show();
        updateProgress();
    }

    private void updateProgress() {
        double budget = db.getBudget(userId, currentMonth);
        double spent = db.getMonthlyExpense(userId, currentMonth);
        double remaining = budget - spent;

        tvSpent.setText("Đã chi: " + CurrencyUtil.format(spent));
        tvBudget.setText("Ngân sách: " + (budget > 0 ? CurrencyUtil.format(budget) : "(chưa đặt)"));

        if (budget <= 0) {
            progressBar.setProgress(0);
            tvRemaining.setText("Hãy đặt ngân sách để theo dõi chi tiêu");
            tvStatus.setText("");
            return;
        }

        int percent = (int) Math.min(100, Math.round(spent * 100 / budget));
        progressBar.setProgress(percent);

        tvRemaining.setText(remaining >= 0
                ? "Còn lại: " + CurrencyUtil.format(remaining)
                : "Vượt ngân sách: " + CurrencyUtil.format(-remaining));

        if (percent >= 100) {
            tvStatus.setText("⚠️ Bạn đã vượt ngân sách!");
            tvStatus.setTextColor(0xFFC62828);
        } else if (percent >= 80) {
            tvStatus.setText("⚠️ Sắp hết ngân sách (" + percent + "%)");
            tvStatus.setTextColor(0xFFF57C00);
        } else {
            tvStatus.setText("✅ Chi tiêu trong tầm kiểm soát (" + percent + "%)");
            tvStatus.setTextColor(0xFF2E7D32);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
