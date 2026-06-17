package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.adapter.BookingAdapter;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Booking;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingListActivity extends AppCompatActivity implements BookingAdapter.OnBookingStatusChangedListener {

    private RecyclerView recyclerViewBooking;
    private AppDatabase database;
    private BookingAdapter adapter;
    private final List<Booking> bookingList = new ArrayList<>();
    private ImageView btnBack;
    private TextView txtCurrentDate;
    private TextView filterAll, filterPending, filterConfirmed, filterCancelled;
    private String currentStatus = "Tất cả";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_list);

        database = AppDatabase.getInstance(this);
        initViews();

        // Hiển thị ngày hiện tại
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date());
        if (txtCurrentDate != null) txtCurrentDate.setText(today);

        recyclerViewBooking.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingAdapter(this, bookingList);
        adapter.setOnBookingStatusChangedListener(this);
        recyclerViewBooking.setAdapter(adapter);

        setupClickListeners();
        setupFilters();
        setupBottomNavigation();
    }

    private void initViews() {
        recyclerViewBooking = findViewById(R.id.recyclerBooking);
        txtCurrentDate = findViewById(R.id.txtCurrentDate);
        btnBack = findViewById(R.id.btnBack);
        filterAll = findViewById(R.id.filterAll);
        filterPending = findViewById(R.id.filterPending);
        filterConfirmed = findViewById(R.id.filterConfirmed);
        filterCancelled = findViewById(R.id.filterCancelled);
    }

    private void loadBookings() {
        new Thread(() -> {
            List<Booking> list;
            if ("Tất cả".equals(currentStatus)) {
                list = database.bookingDao().getAllBookings();
            } else {
                list = database.bookingDao().getBookingsByStatus(currentStatus);
            }
            runOnUiThread(() -> {
                bookingList.clear();
                bookingList.addAll(list);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }

    private void updateFilter(String status, TextView activeView) {
        currentStatus = status;
        resetFilterStyles();
        if (activeView != null) {
            activeView.setBackgroundResource(R.drawable.bg_green_button);
            activeView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
        loadBookings();
    }

    private void resetFilterStyles() {
        TextView[] filters = {filterAll, filterPending, filterConfirmed, filterCancelled};
        for (TextView f : filters) {
            if (f != null) {
                f.setBackgroundResource(R.drawable.bg_chip_gray);
                f.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }
        }
    }

    private void setupFilters() {
        if (filterAll != null) filterAll.setOnClickListener(v -> updateFilter("Tất cả", filterAll));
        if (filterPending != null) filterPending.setOnClickListener(v -> updateFilter("Chờ xác nhận", filterPending));
        if (filterConfirmed != null) filterConfirmed.setOnClickListener(v -> updateFilter("Đã xác nhận", filterConfirmed));
        if (filterCancelled != null) filterCancelled.setOnClickListener(v -> updateFilter("Đã hủy", filterCancelled));
    }

    private void setupClickListeners() {
        View btnAdd = findViewById(R.id.btnAddBooking);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddBookingActivity.class)));
        }
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
    }

    private void setupBottomNavigation() {
        BottomNavigationView nav = findViewById(R.id.bottomNavigation);
        if (nav != null) {
            nav.setSelectedItemId(R.id.nav_booking);
            nav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) { startActivity(new Intent(this, HomeActivity.class)); finish(); return true; }
                if (id == R.id.nav_field) { startActivity(new Intent(this, FieldListActivity.class)); finish(); return true; }
                if (id == R.id.nav_customer) { startActivity(new Intent(this, CustomerListActivity.class)); finish(); return true; }
                if (id == R.id.nav_profile) { startActivity(new Intent(this, ProfileActivity.class)); finish(); return true; }
                return id == R.id.nav_booking;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    @Override
    public void onStatusChanged() {
        loadBookings();
    }
}