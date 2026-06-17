package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Booking;

public class EditBookingActivity extends AppCompatActivity {

    EditText edtBookingFieldId, edtBookingCustomerId, edtBookingDate;
    EditText edtStartTime, edtEndTime, edtTotalPrice, edtBookingStatus;
    Button btnUpdateBooking;

    AppDatabase database;
    Booking booking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_booking);

        database = AppDatabase.getInstance(this);

        edtBookingFieldId = findViewById(R.id.edtBookingFieldId);
        edtBookingCustomerId = findViewById(R.id.edtBookingCustomerId);
        edtBookingDate = findViewById(R.id.edtBookingDate);
        edtStartTime = findViewById(R.id.edtStartTime);
        edtEndTime = findViewById(R.id.edtEndTime);
        edtTotalPrice = findViewById(R.id.edtTotalPrice);
        edtBookingStatus = findViewById(R.id.edtBookingStatus);
        btnUpdateBooking = findViewById(R.id.btnUpdateBooking);

        int bookingId = getIntent().getIntExtra("bookingId", -1);
        booking = database.bookingDao().getBookingById(bookingId);

        if (booking == null) {
            Toast.makeText(this, "Không tìm thấy lịch đặt", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        showBooking();

        btnUpdateBooking.setOnClickListener(v -> updateBooking());
    }

    private void showBooking() {
        edtBookingFieldId.setText(String.valueOf(booking.fieldId));
        edtBookingCustomerId.setText(String.valueOf(booking.customerId));
        edtBookingDate.setText(booking.date);
        edtStartTime.setText(booking.startTime);
        edtEndTime.setText(booking.endTime);
        edtTotalPrice.setText(String.valueOf(booking.totalPrice));
        edtBookingStatus.setText(booking.status);
    }

    private void updateBooking() {
        String fieldIdText = edtBookingFieldId.getText().toString().trim();
        String customerIdText = edtBookingCustomerId.getText().toString().trim();
        String date = edtBookingDate.getText().toString().trim();
        String startTime = edtStartTime.getText().toString().trim();
        String endTime = edtEndTime.getText().toString().trim();
        String totalPriceText = edtTotalPrice.getText().toString().trim();
        String status = edtBookingStatus.getText().toString().trim();

        if (fieldIdText.isEmpty() || customerIdText.isEmpty() || date.isEmpty()
                || startTime.isEmpty() || endTime.isEmpty()
                || totalPriceText.isEmpty() || status.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        booking.fieldId = Integer.parseInt(fieldIdText);
        booking.customerId = Integer.parseInt(customerIdText);
        booking.date = date;
        booking.startTime = startTime;
        booking.endTime = endTime;
        booking.totalPrice = Double.parseDouble(totalPriceText);
        booking.status = status;

        database.bookingDao().update(booking);

        Toast.makeText(this, "Đã cập nhật lịch đặt", Toast.LENGTH_SHORT).show();
        finish();
    }
}