package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Booking;

import java.util.Locale;

public class BookingDetailActivity extends AppCompatActivity {

    TextView txtDetailStatus, txtDetailField, txtDetailCustomer, txtDetailTime, txtDetailPrice;
    Button btnEditBooking, btnCancelBooking;

    AppDatabase database;
    Booking booking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_detail);

        database = AppDatabase.getInstance(this);

        txtDetailStatus = findViewById(R.id.txtDetailStatus);
        txtDetailField = findViewById(R.id.txtDetailField);
        txtDetailCustomer = findViewById(R.id.txtDetailCustomer);
        txtDetailTime = findViewById(R.id.txtDetailTime);
        txtDetailPrice = findViewById(R.id.txtDetailPrice);
        btnEditBooking = findViewById(R.id.btnEditBooking);
        btnCancelBooking = findViewById(R.id.btnCancelBooking);

        int bookingId = getIntent().getIntExtra("bookingId", -1);
        booking = database.bookingDao().getBookingById(bookingId);

        showBooking();

        btnEditBooking.setOnClickListener(v -> {
            if (booking == null) return;

            Intent intent = new Intent(this, EditBookingActivity.class);
            intent.putExtra("bookingId", booking.id);
            startActivity(intent);
        });

        btnCancelBooking.setOnClickListener(v -> cancelBooking());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (booking != null) {
            booking = database.bookingDao().getBookingById(booking.id);
            showBooking();
        }
    }

    private void showBooking() {
        if (booking == null) {
            Toast.makeText(this, "Không tìm thấy lịch đặt", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtDetailStatus.setText(booking.status);
        txtDetailField.setText("Sân bóng                                      Sân #" + booking.fieldId);
        txtDetailCustomer.setText("Khách hàng                                      Khách #" + booking.customerId);
        txtDetailTime.setText("Thời gian                                      " + booking.date + " " + booking.startTime + " - " + booking.endTime);
        txtDetailPrice.setText("Tổng tiền                                      " + String.format(Locale.US, "%,.0fđ", booking.totalPrice));
    }

    private void cancelBooking() {
        if (booking == null) return;

        booking.status = "Đã hủy";
        database.bookingDao().update(booking);

        Toast.makeText(this, "Đã hủy lịch", Toast.LENGTH_SHORT).show();
        showBooking();
    }
}