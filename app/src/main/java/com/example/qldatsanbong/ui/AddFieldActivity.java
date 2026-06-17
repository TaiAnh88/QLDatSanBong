package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;
import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Field;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddFieldActivity extends AppCompatActivity {

    private TextInputEditText edtFieldName, edtFieldPrice;
    private AutoCompleteTextView autoCompleteFieldType, autoCompleteCapacity, autoCompleteStatus;
    private MaterialButton btnSaveField;
    private ImageView btnBack;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_field);

        database = AppDatabase.getInstance(this);
        initViews();
        setupDropdowns();
        setupClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        edtFieldName = findViewById(R.id.edtFieldName);
        autoCompleteFieldType = findViewById(R.id.autoCompleteFieldType);
        autoCompleteCapacity = findViewById(R.id.autoCompleteCapacity);
        edtFieldPrice = findViewById(R.id.edtFieldPrice);
        autoCompleteStatus = findViewById(R.id.autoCompleteStatus);
        btnSaveField = findViewById(R.id.btnSaveField);
    }

    private void setupDropdowns() {
        String[] types = {"Sân cỏ nhân tạo", "Sân tự nhiên", "Sân trong nhà"};
        autoCompleteFieldType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, types));

        String[] capacities = {"5 người", "7 người", "11 người"};
        autoCompleteCapacity.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, capacities));

        String[] statuses = {"Hoạt động", "Bảo trì", "Ngừng hoạt động"};
        autoCompleteStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, statuses));
    }

    private void setupClickListeners() {
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        btnSaveField.setOnClickListener(v -> saveField());
    }

    private void saveField() {
        String name = edtFieldName.getText().toString().trim();
        String type = autoCompleteFieldType.getText().toString().trim();
        String capacity = autoCompleteCapacity.getText().toString().trim();
        String priceText = edtFieldPrice.getText().toString().trim();
        String status = autoCompleteStatus.getText().toString().trim();

        if (name.isEmpty() || type.isEmpty() || capacity.isEmpty() || priceText.isEmpty() || status.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        Field field = new Field(name, type + " (" + capacity + ")", Double.parseDouble(priceText), status, "san_bong");
        database.fieldDao().insert(field);
        Toast.makeText(this, "Đã thêm sân thành công", Toast.LENGTH_SHORT).show();
        finish();
    }
}