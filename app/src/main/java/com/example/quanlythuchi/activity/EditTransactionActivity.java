package com.example.quanlythuchi.activity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchi.R;
import com.example.quanlythuchi.database.DatabaseHelper;
import com.example.quanlythuchi.model.Transaction;
import com.example.quanlythuchi.util.CategoryIcons;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditTransactionActivity extends AppCompatActivity {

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
    private Transaction transaction;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Sửa giao dịch");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        int id = getIntent().getIntExtra("transactionId", -1);
        if (id == -1) { finish(); return; }

        db = new DatabaseHelper(this);
        transaction = db.getTransactionById(id);
        if (transaction == null) { finish(); return; }

        rgType = findViewById(R.id.rgType);
        edtAmount = findViewById(R.id.edtAmount);
        edtNote = findViewById(R.id.edtNote);
        spCategory = findViewById(R.id.spCategory);
        tvDate = findViewById(R.id.tvDate);
        btnSave = findViewById(R.id.btnSave);

        // Fill dữ liệu cũ
        ((RadioButton) findViewById(
                transaction.isIncome() ? R.id.rbIncome : R.id.rbExpense)).setChecked(true);
        edtAmount.setText(String.valueOf((long) transaction.getAmount()));
        edtNote.setText(transaction.getNote());
        selectedDate = transaction.getDate();
        tvDate.setText(selectedDate);

        rgType.setOnCheckedChangeListener((g, i) -> updateCategorySpinner());
        updateCategorySpinner();

        // Set lại danh mục đã chọn
        String cat = transaction.getCategory();
        String[] list = transaction.isIncome() ? incomeCategories : expenseCategories;
        for (int i = 0; i < list.length; i++) {
            if (list[i].equals(cat)) { spCategory.setSelection(i); break; }
        }

        tvDate.setOnClickListener(v -> pickDate());
        btnSave.setOnClickListener(v -> save());
    }

    private void updateCategorySpinner() {
        String[] list = rgType.getCheckedRadioButtonId() == R.id.rbIncome
                ? incomeCategories : expenseCategories;
        String[] withIcons = new String[list.length];
        for (int i = 0; i < list.length; i++) withIcons[i] = CategoryIcons.withIcon(list[i]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, withIcons);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    private void pickDate() {
        Calendar cal = Calendar.getInstance();
        try {
            cal.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .parse(selectedDate));
        } catch (Exception ignored) {}
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar c = Calendar.getInstance();
            c.set(y, m, d);
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(c.getTime());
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
        try { amount = Double.parseDouble(amountStr); }
        catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (amount <= 0) {
            Toast.makeText(this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
            return;
        }

        transaction.setType(rgType.getCheckedRadioButtonId() == R.id.rbIncome
                ? Transaction.TYPE_INCOME : Transaction.TYPE_EXPENSE);
        transaction.setAmount(amount);
        String[] sourceList = transaction.isIncome() ? incomeCategories : expenseCategories;
        int idx = spCategory.getSelectedItemPosition();
        transaction.setCategory((idx >= 0 && idx < sourceList.length) ? sourceList[idx] : "Khác");
        transaction.setNote(edtNote.getText().toString().trim());
        transaction.setDate(selectedDate);

        int rows = db.updateTransaction(transaction);
        if (rows > 0) {
            Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Lỗi cập nhật", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_edit, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            new AlertDialog.Builder(this)
                    .setTitle("Xóa giao dịch")
                    .setMessage("Bạn có chắc muốn xóa?")
                    .setPositiveButton("Xóa", (d, w) -> {
                        db.deleteTransaction(transaction.getId());
                        Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Hủy", null).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
