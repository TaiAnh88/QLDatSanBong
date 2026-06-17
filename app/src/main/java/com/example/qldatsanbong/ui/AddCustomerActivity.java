package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Customer;

public class AddCustomerActivity extends AppCompatActivity {

    EditText edtCustomerName, edtCustomerPhone, edtCustomerEmail, edtCustomerAddress;
    Button btnSaveCustomer;
    AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_customer);

        database = AppDatabase.getInstance(this);

        edtCustomerName = findViewById(R.id.edtCustomerName);
        edtCustomerPhone = findViewById(R.id.edtCustomerPhone);
        edtCustomerEmail = findViewById(R.id.edtCustomerEmail);
        edtCustomerAddress = findViewById(R.id.edtCustomerAddress);
        btnSaveCustomer = findViewById(R.id.btnSaveCustomer);

        btnSaveCustomer.setOnClickListener(v -> saveCustomer());
    }

    private void saveCustomer() {
        String name = edtCustomerName.getText().toString().trim();
        String phone = edtCustomerPhone.getText().toString().trim();
        String email = edtCustomerEmail.getText().toString().trim();
        String address = edtCustomerAddress.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên và số điện thoại", Toast.LENGTH_SHORT).show();
            return;
        }

        Customer customer = new Customer(name, phone, address, email, "");
        database.customerDao().insert(customer);

        Toast.makeText(this, "Đã thêm khách hàng", Toast.LENGTH_SHORT).show();
        finish();
    }
}