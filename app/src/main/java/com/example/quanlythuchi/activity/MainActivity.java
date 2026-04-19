package com.example.quanlythuchi.activity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuchi.R;
import com.example.quanlythuchi.adapter.TransactionAdapter;
import com.example.quanlythuchi.database.DatabaseHelper;
import com.example.quanlythuchi.model.Transaction;
import com.example.quanlythuchi.util.BackupManager;
import com.example.quanlythuchi.util.CsvExporter;
import com.example.quanlythuchi.util.CurrencyUtil;
import com.example.quanlythuchi.util.ReminderReceiver;
import com.example.quanlythuchi.util.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvTotalIncome, tvTotalExpense, tvBalance, tvHello, tvEmpty, tvFilterInfo;
    private TextView tvBudgetStatus, tvBudgetDetail;
    private ProgressBar budgetProgress;
    private CardView cardBudget;
    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private DatabaseHelper db;
    private SessionManager session;
    private int userId;

    private String filterFrom = null, filterTo = null;

    // Launchers cho backup/restore
    private ActivityResultLauncher<String> backupLauncher;
    private ActivityResultLauncher<String[]> restoreLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        userId = session.getUserId();
        db = new DatabaseHelper(this);

        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvBalance = findViewById(R.id.tvBalance);
        tvHello = findViewById(R.id.tvHello);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvFilterInfo = findViewById(R.id.tvFilterInfo);
        tvBudgetStatus = findViewById(R.id.tvBudgetStatus);
        tvBudgetDetail = findViewById(R.id.tvBudgetDetail);
        budgetProgress = findViewById(R.id.budgetProgress);
        cardBudget = findViewById(R.id.cardBudget);
        recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fab = findViewById(R.id.fabAdd);

        String name = session.getFullName();
        if (name == null || name.isEmpty()) name = session.getUsername();
        tvHello.setText("Xin chào, " + name);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(this, null,
                new TransactionAdapter.OnItemClickListener() {
            @Override public void onClick(Transaction t) {
                Intent i = new Intent(MainActivity.this, EditTransactionActivity.class);
                i.putExtra("transactionId", t.getId());
                startActivity(i);
            }
            @Override public void onLongClick(Transaction t) { confirmDelete(t); }
        });
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddTransactionActivity.class)));

        // Bấm card ngân sách -> mở màn hình đặt/xem ngân sách
        cardBudget.setOnClickListener(v ->
                startActivity(new Intent(this, BudgetActivity.class)));

        setupBackupRestoreLaunchers();

        // Quyền thông báo Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }
    }

    private void setupBackupRestoreLaunchers() {
        backupLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("application/octet-stream"),
                uri -> {
                    if (uri != null) doBackup(uri);
                });
        restoreLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) confirmRestore(uri);
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Transaction> list;
        if (filterFrom != null && filterTo != null) {
            list = db.filterByDateRange(userId, filterFrom, filterTo);
            tvFilterInfo.setVisibility(View.VISIBLE);
            tvFilterInfo.setText("Đang lọc: " + filterFrom + " → " + filterTo
                    + "  (bấm để bỏ lọc)");
            tvFilterInfo.setOnClickListener(v -> {
                filterFrom = null; filterTo = null;
                refresh();
            });
        } else {
            list = db.getAllTransactions(userId);
            tvFilterInfo.setVisibility(View.GONE);
        }
        adapter.updateDataGrouped(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);

        double[] sum = db.getSummary(userId);
        tvTotalIncome.setText(CurrencyUtil.format(sum[0]));
        tvTotalExpense.setText(CurrencyUtil.format(sum[1]));
        tvBalance.setText(CurrencyUtil.format(sum[2]));

        refreshBudgetCard();
    }

    /** Cập nhật card Ngân sách tháng hiện tại */
    private void refreshBudgetCard() {
        String month = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(Calendar.getInstance().getTime());
        double budget = db.getBudget(userId, month);
        double spent = db.getMonthlyExpense(userId, month);

        if (budget <= 0) {
            tvBudgetStatus.setText("Chưa đặt");
            tvBudgetStatus.setTextColor(0xFF757575);
            budgetProgress.setProgress(0);
            tvBudgetDetail.setText("Bấm để đặt ngân sách tháng này");
            return;
        }

        int percent = (int) Math.min(100, Math.round(spent * 100 / budget));
        budgetProgress.setProgress(percent);

        double remaining = budget - spent;
        if (percent >= 100) {
            tvBudgetStatus.setText("⚠️ Vượt ngân sách");
            tvBudgetStatus.setTextColor(0xFFC62828);
            tvBudgetDetail.setText("Đã chi " + CurrencyUtil.format(spent)
                    + " / " + CurrencyUtil.format(budget) + "  (vượt "
                    + CurrencyUtil.format(-remaining) + ")");
        } else if (percent >= 80) {
            tvBudgetStatus.setText("⚠️ " + percent + "%");
            tvBudgetStatus.setTextColor(0xFFF57C00);
            tvBudgetDetail.setText("Đã chi " + CurrencyUtil.format(spent)
                    + " / " + CurrencyUtil.format(budget)
                    + "  (còn " + CurrencyUtil.format(remaining) + ")");
        } else {
            tvBudgetStatus.setText(percent + "%");
            tvBudgetStatus.setTextColor(0xFF2E7D32);
            tvBudgetDetail.setText("Đã chi " + CurrencyUtil.format(spent)
                    + " / " + CurrencyUtil.format(budget)
                    + "  (còn " + CurrencyUtil.format(remaining) + ")");
        }
    }

    private void confirmDelete(Transaction t) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa giao dịch")
                .setMessage("Bạn có chắc muốn xóa giao dịch này?")
                .setPositiveButton("Xóa", (d, w) -> {
                    db.deleteTransaction(t.getId());
                    Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // ================= MENU =================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_search) {
            startActivity(new Intent(this, SearchActivity.class));
            return true;
        } else if (id == R.id.action_stats) {
            startActivity(new Intent(this, StatisticsActivity.class));
            return true;
        } else if (id == R.id.action_filter) {
            showFilterDialog();
            return true;
        } else if (id == R.id.action_budget) {
            startActivity(new Intent(this, BudgetActivity.class));
            return true;
        } else if (id == R.id.action_export) {
            exportCsv();
            return true;
        } else if (id == R.id.action_backup) {
            startBackup();
            return true;
        } else if (id == R.id.action_restore) {
            startRestore();
            return true;
        } else if (id == R.id.action_reminder) {
            showReminderDialog();
            return true;
        } else if (id == R.id.action_logout) {
            new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có muốn đăng xuất?")
                .setPositiveButton("Có", (d, w) -> {
                    session.logout();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Không", null)
                .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ================= FILTER DIALOG =================

    private void showFilterDialog() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        DatePickerDialog from = new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar c1 = Calendar.getInstance();
            c1.set(y, m, d);
            final String startDate = sdf.format(c1.getTime());
            Calendar c2 = Calendar.getInstance();
            new DatePickerDialog(this, (v2, y2, m2, d2) -> {
                Calendar c3 = Calendar.getInstance();
                c3.set(y2, m2, d2);
                filterFrom = startDate;
                filterTo = sdf.format(c3.getTime());
                refresh();
            }, c2.get(Calendar.YEAR), c2.get(Calendar.MONTH), c2.get(Calendar.DAY_OF_MONTH)).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), 1);
        from.setTitle("Chọn NGÀY BẮT ĐẦU");
        from.show();
    }

    // ================= CSV EXPORT =================

    private void exportCsv() {
        List<Transaction> list = (filterFrom != null && filterTo != null)
                ? db.filterByDateRange(userId, filterFrom, filterTo)
                : db.getAllTransactions(userId);
        if (list.isEmpty()) {
            Toast.makeText(this, "Không có giao dịch để xuất", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File f = CsvExporter.exportToCsv(this, list);
            Toast.makeText(this, "Đã tạo báo cáo: " + f.getName(),
                    Toast.LENGTH_SHORT).show();
            CsvExporter.shareCsv(this, f);
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi xuất CSV: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    // ================= BACKUP / RESTORE =================

    private void startBackup() {
        new AlertDialog.Builder(this)
                .setTitle("Sao lưu dữ liệu")
                .setMessage("Chọn nơi lưu file backup (.db). File này có thể dùng để khôi phục dữ liệu sau này.")
                .setPositiveButton("Chọn nơi lưu", (d, w) ->
                        backupLauncher.launch(BackupManager.SUGGESTED_FILENAME))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void doBackup(Uri uri) {
        try {
            BackupManager.backupTo(this, uri);
            Toast.makeText(this, "✅ Đã sao lưu dữ liệu thành công",
                    Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi sao lưu: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void startRestore() {
        new AlertDialog.Builder(this)
                .setTitle("Khôi phục dữ liệu")
                .setMessage("⚠️ Thao tác này sẽ GHI ĐÈ toàn bộ dữ liệu hiện tại. Tiếp tục?")
                .setPositiveButton("Chọn file backup", (d, w) ->
                        restoreLauncher.launch(new String[]{"*/*"}))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void confirmRestore(Uri uri) {
        try {
            // Đóng DB hiện tại trước khi ghi đè
            db.close();
            BackupManager.restoreFrom(this, uri);
            // Mở lại DB mới
            db = new DatabaseHelper(this);
            Toast.makeText(this, "✅ Đã khôi phục dữ liệu. Vui lòng đăng nhập lại.",
                    Toast.LENGTH_LONG).show();
            // Đăng xuất để user đăng nhập lại với dữ liệu mới
            session.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khôi phục: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            // Mở lại DB (nếu bị đóng)
            db = new DatabaseHelper(this);
        }
    }

    // ================= REMINDER =================

    private void showReminderDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_reminder, null);
        CheckBox chk = dialogView.findViewById(R.id.chkEnable);
        TextView tvTime = dialogView.findViewById(R.id.tvTime);

        final int[] hour = {session.getReminderHour()};
        final int[] minute = {session.getReminderMin()};
        chk.setChecked(session.isReminderEnabled());
        tvTime.setText(String.format(Locale.getDefault(),
                "Giờ nhắc: %02d:%02d", hour[0], minute[0]));

        tvTime.setOnClickListener(v -> new TimePickerDialog(this, (tp, h, m) -> {
            hour[0] = h; minute[0] = m;
            tvTime.setText(String.format(Locale.getDefault(),
                    "Giờ nhắc: %02d:%02d", h, m));
        }, hour[0], minute[0], true).show());

        new AlertDialog.Builder(this)
                .setTitle("Nhắc nhở hằng ngày")
                .setView(dialogView)
                .setPositiveButton("Lưu", (d, w) -> {
                    session.setReminder(chk.isChecked(), hour[0], minute[0]);
                    if (chk.isChecked()) {
                        ReminderReceiver.setDailyReminder(this, hour[0], minute[0]);
                        Toast.makeText(this, "Đã bật nhắc nhở lúc "
                                + String.format(Locale.getDefault(), "%02d:%02d", hour[0], minute[0]),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        ReminderReceiver.cancelReminder(this);
                        Toast.makeText(this, "Đã tắt nhắc nhở", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
