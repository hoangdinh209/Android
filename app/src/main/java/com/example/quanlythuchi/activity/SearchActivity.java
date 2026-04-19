package com.example.quanlythuchi.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuchi.R;
import com.example.quanlythuchi.adapter.TransactionAdapter;
import com.example.quanlythuchi.database.DatabaseHelper;
import com.example.quanlythuchi.model.Transaction;
import com.example.quanlythuchi.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EditText edtKeyword;
    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private TransactionAdapter adapter;
    private DatabaseHelper db;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tìm kiếm giao dịch");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        userId = new SessionManager(this).getUserId();

        edtKeyword = findViewById(R.id.edtKeyword);
        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(this, new ArrayList<>(),
                new TransactionAdapter.OnItemClickListener() {
            @Override public void onClick(Transaction t) {
                Intent i = new Intent(SearchActivity.this, EditTransactionActivity.class);
                i.putExtra("transactionId", t.getId());
                startActivity(i);
            }
            @Override public void onLongClick(Transaction t) {}
        });
        recyclerView.setAdapter(adapter);

        edtKeyword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                doSearch(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Hiển thị tất cả khi mở
        doSearch("");
    }

    private void doSearch(String keyword) {
        List<Transaction> list = keyword.isEmpty()
                ? db.getAllTransactions(userId)
                : db.searchTransactions(userId, keyword);
        adapter.updateData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        doSearch(edtKeyword.getText().toString().trim());
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
