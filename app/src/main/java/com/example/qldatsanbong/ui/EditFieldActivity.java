package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Field;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EditFieldActivity extends AppCompatActivity {

    private TextInputEditText edtFieldName, edtFieldPrice;
    private AutoCompleteTextView autoCompleteFieldType, autoCompleteStatus;
    private MaterialButton btnUpdateField;
    private ImageView btnBack, btnDeleteField, imgFieldDetail;
    private AppDatabase database;
    private Field field;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_field);

        initViews();
        setupData();
        setupDropdowns();
        setupClickListeners();
    }

    private void initViews() {
        database = AppDatabase.getInstance(this);

        btnBack = findViewById(R.id.btnBack);
        btnDeleteField = findViewById(R.id.btnDeleteField);
        imgFieldDetail = findViewById(R.id.imgFieldDetail);
        
        edtFieldName = findViewById(R.id.edtFieldName);
        autoCompleteFieldType = findViewById(R.id.autoCompleteFieldType);
        edtFieldPrice = findViewById(R.id.edtFieldPrice);
        autoCompleteStatus = findViewById(R.id.autoCompleteStatus);
        btnUpdateField = findViewById(R.id.btnUpdateField);
    }

    private void setupData() {
        int fieldId = getIntent().getIntExtra("fieldId", -1);
        field = database.fieldDao().getFieldById(fieldId);

        if (field != null) {
            edtFieldName.setText(field.name);
            autoCompleteFieldType.setText(field.type, false);
            edtFieldPrice.setText(String.valueOf((int) field.pricePerHour));
            autoCompleteStatus.setText(field.status, false);
        } else {
            Toast.makeText(this, "Không tìm thấy thông tin sân!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupDropdowns() {
        String[] fieldTypes = {"Sân 5 người", "Sân 7 người", "Sân 11 người", "Sân cỏ nhân tạo", "Sân tự nhiên"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, fieldTypes);
        autoCompleteFieldType.setAdapter(typeAdapter);

        String[] statuses = {"Hoạt động", "Bảo trì", "Ngừng hoạt động"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, statuses);
        autoCompleteStatus.setAdapter(statusAdapter);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnDeleteField.setOnClickListener(v -> deleteField());

        btnUpdateField.setOnClickListener(v -> updateField());
    }

    private void updateField() {
        if (field == null) return;

        String name = edtFieldName.getText().toString().trim();
        String type = autoCompleteFieldType.getText().toString().trim();
        String priceStr = edtFieldPrice.getText().toString().trim();
        String status = autoCompleteStatus.getText().toString().trim();

        if (name.isEmpty() || type.isEmpty() || priceStr.isEmpty() || status.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        field.name = name;
        field.type = type;
        field.pricePerHour = Double.parseDouble(priceStr);
        field.status = status;

        database.fieldDao().update(field);

        Toast.makeText(this, "Đã cập nhật sân bóng thành công", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void deleteField() {
        if (field != null) {
            // Thêm xác nhận xóa nếu cần, ở đây tôi thực hiện xóa luôn cho nhanh
            database.fieldDao().delete(field);
            Toast.makeText(this, "Đã xóa sân bóng", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}