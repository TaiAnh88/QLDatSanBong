package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Transaction;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class RevenueActivity extends AppCompatActivity {

    private LineChart lineChartRevenue;
    private BottomNavigationView bottomNavigation;
    private ImageView btnBack;
    private TextView txtTotalIncome, txtTotalExpense, txtNetProfit;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_revenue);

        database = AppDatabase.getInstance(this);

        initViews();
        loadStatistics();
        setupBottomNavigation();
    }

    private void initViews() {
        lineChartRevenue = findViewById(R.id.lineChartRevenue);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        btnBack = findViewById(R.id.btnBack);

        txtTotalIncome = findViewById(R.id.txtTotalIncome);
        txtTotalExpense = findViewById(R.id.txtTotalExpense);
        txtNetProfit = findViewById(R.id.txtNetProfit);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void loadStatistics() {
        new Thread(() -> {
            // 1. Lấy dữ liệu từ Database
            double income = database.transactionDao().getTotalIncome();
            double expense = database.transactionDao().getTotalExpense();
            double profit = income - expense;

            List<Transaction> transactions = database.transactionDao().getAllTransactions();

            // Nhóm dữ liệu theo ngày để vẽ biểu đồ
            Map<String, Double> dailyRevenue = new TreeMap<>();
            for (Transaction t : transactions) {
                if ("Thu".equals(t.type)) {
                    double current = dailyRevenue.getOrDefault(t.date, 0.0);
                    dailyRevenue.put(t.date, current + t.amount);
                }
            }

            runOnUiThread(() -> {
                // Hiển thị text định dạng tiền tệ chuyên nghiệp
                if (txtTotalIncome != null) txtTotalIncome.setText(formatCurrency(income));
                if (txtTotalExpense != null) txtTotalExpense.setText(formatCurrency(expense));
                if (txtNetProfit != null) txtNetProfit.setText(formatCurrency(profit));

                setupChart(dailyRevenue);
            });
        }).start();
    }

    private String formatCurrency(double amount) {
        return String.format("%,.0fđ", amount);
    }

    private void setupChart(Map<String, Double> dailyRevenue) {
        if (lineChartRevenue == null) return;

        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<String> dateLabels = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, Double> entry : dailyRevenue.entrySet()) {
            entries.add(new Entry(index++, entry.getValue().floatValue()));
            dateLabels.add(entry.getKey());
        }

        if (entries.isEmpty()) {
            entries.add(new Entry(0, 0f));
            dateLabels.add("");
        }

        LineDataSet dataSet = new LineDataSet(entries, "Doanh thu");
        
        // --- Chỉnh sửa Style cho chuyên nghiệp ---
        dataSet.setColor(Color.parseColor("#1FAF5A")); // Màu xanh thương hiệu
        dataSet.setCircleColor(Color.parseColor("#1FAF5A"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(5f);
        dataSet.setDrawCircleHole(true);
        dataSet.setCircleHoleRadius(2.5f);
        dataSet.setCircleHoleColor(Color.WHITE);
        
        // Hiệu ứng đường cong mượt mà
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        
        // Hiệu ứng đổ màu (Gradient) dưới đường biểu đồ
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#E9F8EF"));
        dataSet.setFillAlpha(100);
        
        // Ẩn các giá trị trên từng điểm để biểu đồ thoáng hơn
        dataSet.setDrawValues(false);

        LineData data = new LineData(dataSet);
        lineChartRevenue.setData(data);

        // --- Cấu hình các trục (Axis) ---
        XAxis xAxis = lineChartRevenue.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.parseColor("#6C757D"));
        xAxis.setDrawAxisLine(false);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int idx = (int) value;
                return (idx >= 0 && idx < dateLabels.size()) ? dateLabels.get(idx) : "";
            }
        });

        YAxis leftAxis = lineChartRevenue.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#F1F3F5"));
        leftAxis.setDrawAxisLine(false);
        leftAxis.setTextColor(Color.parseColor("#6C757D"));
        leftAxis.setLabelCount(5, true);
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value >= 1000000) return String.format("%.1fM", value / 1000000);
                if (value >= 1000) return String.format("%.0fk", value / 1000);
                return String.format("%.0f", value);
            }
        });

        lineChartRevenue.getAxisRight().setEnabled(false);
        lineChartRevenue.getDescription().setEnabled(false);
        lineChartRevenue.getLegend().setEnabled(false); // Ẩn chú giải cho tối giản
        
        // Hiệu ứng xuất hiện
        lineChartRevenue.animateY(1000);
        lineChartRevenue.invalidate();
    }

    private void setupBottomNavigation() {
        if (bottomNavigation == null) return;
        bottomNavigation.setSelectedItemId(R.id.nav_profile); // Giả sử Profile chứa Revenue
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
