package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Booking;
import com.example.qldatsanbong.data.entity.Customer;
import com.example.qldatsanbong.data.entity.Field;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddBookingActivity extends AppCompatActivity {

    private Spinner spnField, spnCustomer;
    private EditText edtBookingDate, edtStartTime, edtEndTime, edtTotalPrice;
    private Button btnSaveBooking;
    private ImageView btnBack;
    private AppDatabase database;

    private List<Field> fieldList = new ArrayList<>();
    private List<Customer> customerList = new ArrayList<>();
    private ArrayAdapter<Field> fieldAdapter;
    private ArrayAdapter<Customer> customerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_booking);

        database = AppDatabase.getInstance(this);

        initViews();
        setupDateTimePickers();
        loadSpinnerData();
        setupAutoCalculatePrice();

        btnSaveBooking.setOnClickListener(v -> saveBooking());
        
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void initViews() {
        spnField = findViewById(R.id.spnField);
        spnCustomer = findViewById(R.id.spnCustomer);
        edtBookingDate = findViewById(R.id.edtBookingDate);
        edtStartTime = findViewById(R.id.edtStartTime);
        edtEndTime = findViewById(R.id.edtEndTime);
        edtTotalPrice = findViewById(R.id.edtTotalPrice);
        btnSaveBooking = findViewById(R.id.btnSaveBooking);
        btnBack = findViewById(R.id.btnBack);

        edtBookingDate.setFocusable(false);
        edtStartTime.setFocusable(false);
        edtEndTime.setFocusable(false);
    }

    private void loadSpinnerData() {
        new Thread(() -> {
            fieldList = database.fieldDao().getAllFields();
            customerList = database.customerDao().getAllCustomers();

            runOnUiThread(() -> {
                fieldAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, fieldList);
                fieldAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spnField.setAdapter(fieldAdapter);

                customerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, customerList);
                customerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spnCustomer.setAdapter(customerAdapter);
            });
        }).start();
    }

    private void setupDateTimePickers() {
        edtBookingDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                // SỬA: Dùng Locale.US để ngày tháng luôn là "dd/MM/yyyy" chuẩn ASCII
                String date = String.format(Locale.US, "%02d/%02d/%d", dayOfMonth, month + 1, year);
                edtBookingDate.setText(date);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        edtStartTime.setOnClickListener(v -> showTimePicker(edtStartTime));
        edtEndTime.setOnClickListener(v -> showTimePicker(edtEndTime));
    }

    private void showTimePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String time = String.format(Locale.US, "%02d:%02d", hourOfDay, minute);
            editText.setText(time);
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
    }

    private void setupAutoCalculatePrice() {
        TextWatcher timeWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                calculateTotalPrice();
            }
        };

        edtStartTime.addTextChangedListener(timeWatcher);
        edtEndTime.addTextChangedListener(timeWatcher);

        spnField.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                calculateTotalPrice();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void calculateTotalPrice() {
        Field field = (Field) spnField.getSelectedItem();
        String start = edtStartTime.getText().toString();
        String end = edtEndTime.getText().toString();

        if (field != null && !start.isEmpty() && !end.isEmpty()) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.US);
                Date dateStart = format.parse(start);
                Date dateEnd = format.parse(end);

                if (dateEnd != null && dateStart != null) {
                    long diff = dateEnd.getTime() - dateStart.getTime();
                    if (diff > 0) {
                        double hours = diff / (1000.0 * 60 * 60);
                        double total = hours * field.pricePerHour;
                        edtTotalPrice.setText(String.format(Locale.US, "%.0f", total));
                    } else {
                        edtTotalPrice.setText("0");
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    private void saveBooking() {
        Field selectedField = (Field) spnField.getSelectedItem();
        Customer selectedCustomer = (Customer) spnCustomer.getSelectedItem();
        String date = edtBookingDate.getText().toString().trim();
        String startTime = edtStartTime.getText().toString().trim();
        String endTime = edtEndTime.getText().toString().trim();
        String totalPriceText = edtTotalPrice.getText().toString().trim();

        if (selectedField == null || selectedCustomer == null || date.isEmpty()
                || startTime.isEmpty() || endTime.isEmpty() || totalPriceText.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double totalPrice = Double.parseDouble(totalPriceText);
            if (startTime.compareTo(endTime) >= 0) {
                Toast.makeText(this, "Giờ kết thúc phải sau giờ bắt đầu", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                List<Booking> overlappingBookings = database.bookingDao().checkOverlap(selectedField.id, date, startTime, endTime);

                runOnUiThread(() -> {
                    if (!overlappingBookings.isEmpty()) {
                        Toast.makeText(this, "Sân này đã có người đặt trong khung giờ này!", Toast.LENGTH_LONG).show();
                    } else {
                        Booking booking = new Booking(selectedField.id, selectedCustomer.id, date, startTime, endTime, totalPrice, "Chờ xác nhận");
                        new Thread(() -> {
                            database.bookingDao().insert(booking);
                            runOnUiThread(() -> {
                                Toast.makeText(this, "Đặt sân thành công!", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                        }).start();
                    }
                });
            }).start();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá tiền không hợp lệ", Toast.LENGTH_SHORT).show();
        }
    }
}