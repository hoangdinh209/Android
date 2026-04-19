package com.example.quanlythuchi.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchi.R;
import com.example.quanlythuchi.database.DatabaseHelper;
import com.example.quanlythuchi.model.Transaction;
import com.example.quanlythuchi.util.CategoryIcons;
import com.example.quanlythuchi.util.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    private RadioGroup rgType;
    private EditText edtAmount, edtNote;
    private Spinner spCategory;
    private TextView tvDate;
    private Button btnSave;

    private final String[] expenseCategories = {
            "Ăn uống", "Đi lại", "Mua sắm", "Hóa đơn", "Sức khỏe",
            "Giải trí", "Học tập", "Nhà ở", "Khác"};
    private final String[] incomeCategories = {
            "Lương", "Thưởng", "Đầu tư", "Quà tặng", "Khác"};

    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Thêm giao dịch");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rgType = findViewById(R.id.rgType);
        edtAmount = findViewById(R.id.edtAmount);
        edtNote = findViewById(R.id.edtNote);
        spCategory = findViewById(R.id.spCategory);
        tvDate = findViewById(R.id.tvDate);
        btnSave = findViewById(R.id.btnSave);

        // Ngày mặc định = hôm nay
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(Calendar.getInstance().getTime());
        tvDate.setText(selectedDate);

        tvDate.setOnClickListener(v -> pickDate());
        rgType.setOnCheckedChangeListener((g, id) -> updateCategorySpinner());
        updateCategorySpinner();

        btnSave.setOnClickListener(v -> save());
    }

    private void updateCategorySpinner() {
        String[] list = rgType.getCheckedRadioButtonId() == R.id.rbIncome
                ? incomeCategories : expenseCategories;
        // Hiển thị kèm emoji (ví dụ "🍔 Ăn uống")
        String[] withIcons = new String[list.length];
        for (int i = 0; i < list.length; i++) withIcons[i] = CategoryIcons.withIcon(list[i]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, withIcons);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    private void pickDate() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar c = Calendar.getInstance();
            c.set(y, m, d);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            selectedDate = sdf.format(c.getTime());
            tvDate.setText(selectedDate);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void save() {
        String amountStr = edtAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (amount <= 0) {
            Toast.makeText(this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
            return;
        }

        int type = rgType.getCheckedRadioButtonId() == R.id.rbIncome
                ? Transaction.TYPE_INCOME : Transaction.TYPE_EXPENSE;
        // Lấy tên danh mục gốc từ vị trí spinner (tránh lưu cả emoji vào DB)
        String[] sourceList = type == Transaction.TYPE_INCOME
                ? incomeCategories : expenseCategories;
        int idx = spCategory.getSelectedItemPosition();
        String category = (idx >= 0 && idx < sourceList.length) ? sourceList[idx] : "Khác";
        String note = edtNote.getText().toString().trim();

        SessionManager sm = new SessionManager(this);
        Transaction t = new Transaction(0, sm.getUserId(), type, amount,
                category, note, selectedDate);

        DatabaseHelper db = new DatabaseHelper(this);
        long id = db.addTransaction(t);
        if (id > 0) {
            Toast.makeText(this, "Đã lưu giao dịch", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Lỗi khi lưu", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
