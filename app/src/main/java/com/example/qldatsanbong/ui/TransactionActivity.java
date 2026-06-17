package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.adapter.TransactionAdapter;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Transaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class TransactionActivity extends AppCompatActivity {

    private RecyclerView recyclerTransaction;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList = new ArrayList<>();
    private AppDatabase database;
    private ImageView btnBack;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);

        database = AppDatabase.getInstance(this);
        initViews();
        setupRecyclerView();
        setupClickListeners();
        setupBottomNavigation();
        loadTransactions();
    }

    private void initViews() {
        recyclerTransaction = findViewById(R.id.recyclerTransaction);
        btnBack = findViewById(R.id.btnBack);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupRecyclerView() {
        recyclerTransaction.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(this, transactionList);
        recyclerTransaction.setAdapter(adapter);
    }

    private void loadTransactions() {
        new Thread(() -> {
            // Lấy dữ liệu thực tế từ database
            List<Transaction> list = database.transactionDao().getAllTransactions();
            runOnUiThread(() -> {
                transactionList.clear();
                transactionList.addAll(list);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }

    private void setupClickListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Nút thêm giao dịch (nếu có)
        findViewById(R.id.btnAddTransaction).setOnClickListener(v -> {
            // Logic mở màn hình thêm giao dịch
        });
    }

    private void setupBottomNavigation() {
        // Đồng bộ BottomNav với màn hình hiện tại (Giả sử mục Profile hoặc mục khác quản lý thu chi)
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_field) {
                startActivity(new Intent(this, FieldListActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_booking) {
                startActivity(new Intent(this, BookingListActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_customer) {
                startActivity(new Intent(this, CustomerListActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}