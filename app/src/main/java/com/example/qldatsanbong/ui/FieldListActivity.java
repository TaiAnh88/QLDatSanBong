package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.adapter.FieldRecyclerAdapter;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Field;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class FieldListActivity extends AppCompatActivity {

    private RecyclerView recyclerField;
    private View btnAddField;

    private AppDatabase database;
    private FieldRecyclerAdapter adapter;
    private List<Field> fieldList;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_field_list);

        // Ánh xạ View
        recyclerField = findViewById(R.id.recyclerField);
        btnAddField = findViewById(R.id.btnAddField);
        View btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (recyclerField != null) {
            recyclerField.setLayoutManager(new LinearLayoutManager(this));
            recyclerField.setHasFixedSize(true);
        }

        database = AppDatabase.getInstance(this);

        if (btnAddField != null) {
            btnAddField.setOnClickListener(v -> {
                Intent intent = new Intent(FieldListActivity.this, AddFieldActivity.class);
                startActivity(intent);
            });
        }

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        bottomNavigation = findViewById(R.id.bottomNavigation);
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_field);
            bottomNavigation.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_field) {
                    return true;
                } else if (id == R.id.nav_booking) {
                    startActivity(new Intent(this, BookingListActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_customer) {
                    startActivity(new Intent(this, CustomerListActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFields();
    }

    private void loadFields() {
        if (database != null) {
            fieldList = database.fieldDao().getAllFields();
            adapter = new FieldRecyclerAdapter(this, fieldList);
            recyclerField.setAdapter(adapter);
        }
    }
}