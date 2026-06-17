package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.adapter.BookingHomeAdapter;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Booking;
import com.example.qldatsanbong.data.entity.User;
import com.example.qldatsanbong.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private MaterialCardView cardField, cardCustomer, cardRevenue, cardBooking;
    private RecyclerView rvBookings;
    private AppDatabase database;
    private BookingHomeAdapter bookingHomeAdapter;
    private TextView txtGreeting, txtFieldCount, txtCustomerCount, txtBookingCount, txtRevenue;
    private SessionManager sessionManager;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        displayGreeting();
        setupClickListeners();
        setupBottomNavigation();
    }

    private void initViews() {
        cardField = findViewById(R.id.cardField);
        cardCustomer = findViewById(R.id.cardCustomer);
        cardRevenue = findViewById(R.id.cardRevenue);
        cardBooking = findViewById(R.id.cardBooking);
        rvBookings = findViewById(R.id.rvBookings);
        txtGreeting = findViewById(R.id.txtGreeting);

        txtFieldCount = findViewById(R.id.txtFieldCount);
        txtCustomerCount = findViewById(R.id.txtCustomerCount);
        txtBookingCount = findViewById(R.id.txtBookingCount);
        txtRevenue = findViewById(R.id.txtRevenue);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        
        // Khởi tạo Adapter trống ngay lập tức để tránh lỗi "No adapter attached"
        rvBookings.setLayoutManager(new LinearLayoutManager(this));
        rvBookings.setNestedScrollingEnabled(false);
        bookingHomeAdapter = new BookingHomeAdapter(this, new ArrayList<>());
        rvBookings.setAdapter(bookingHomeAdapter);
    }

    private void displayGreeting() {
        String username = sessionManager.getUsername();
        if (username != null) {
            new Thread(() -> {
                User user = database.userDao().findByUsername(username);
                if (user != null) {
                    runOnUiThread(() -> txtGreeting.setText("Xin chào, " + user.getFullName() + " 👋"));
                }
            }).start();
        }
    }

    private void updateStatistics() {
        new Thread(() -> {
            try {
                int fieldCount = database.fieldDao().getAllFields().size();
                int customerCount = database.customerDao().getAllCustomers().size();

                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
                String todayStr = sdf.format(new Date());
                
                List<Booking> allBookings = database.bookingDao().getAllBookings();
                
                int todayCount = 0;
                for (Booking b : allBookings) {
                    if (b.date != null && normalizeDate(b.date).equals(todayStr)) {
                        todayCount++;
                    }
                }

                double totalRevenue = database.transactionDao().getTotalIncome();

                int finalTodayCount = todayCount;
                runOnUiThread(() -> {
                    if (txtFieldCount != null) txtFieldCount.setText(String.valueOf(fieldCount));
                    if (txtCustomerCount != null) txtCustomerCount.setText(String.valueOf(customerCount));
                    if (txtBookingCount != null) txtBookingCount.setText(String.valueOf(finalTodayCount));
                    if (txtRevenue != null) {
                        txtRevenue.setText(String.format("%,.0fđ", totalRevenue));
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void setupRecyclerView() {
        new Thread(() -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
                Date today = sdf.parse(sdf.format(new Date()));

                List<Booking> allBookings = database.bookingDao().getAllBookings();
                List<Booking> upcoming = new ArrayList<>();
                
                for (Booking b : allBookings) {
                    if (b.date != null) {
                        try {
                            Date bDate = sdf.parse(normalizeDate(b.date));
                            if (bDate != null && !bDate.before(today)) {
                                upcoming.add(b);
                            }
                        } catch (Exception ignored) {}
                    }
                }

                runOnUiThread(() -> {
                    // Cập nhật dữ liệu cho adapter hiện có thay vì tạo mới
                    bookingHomeAdapter.updateData(upcoming);
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private String normalizeDate(String inputDate) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("d/M/yyyy", Locale.US);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            Date date = inputFormat.parse(inputDate);
            return outputFormat.format(date);
        } catch (ParseException e) {
            return inputDate;
        }
    }

    private void setupClickListeners() {
        cardField.setOnClickListener(v -> startActivity(new Intent(this, FieldListActivity.class)));
        cardCustomer.setOnClickListener(v -> startActivity(new Intent(this, CustomerListActivity.class)));
        cardRevenue.setOnClickListener(v -> startActivity(new Intent(this, RevenueActivity.class)));
        cardBooking.setOnClickListener(v -> startActivity(new Intent(this, BookingListActivity.class)));
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            if (id == R.id.nav_field) {
                startActivity(new Intent(this, FieldListActivity.class));
                return true;
            } else if (id == R.id.nav_booking) {
                startActivity(new Intent(this, BookingListActivity.class));
                return true;
            } else if (id == R.id.nav_customer) {
                startActivity(new Intent(this, CustomerListActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatistics();
        setupRecyclerView();
    }
}
