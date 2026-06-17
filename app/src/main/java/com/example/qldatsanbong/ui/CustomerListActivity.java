package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import com.example.qldatsanbong.R;
import com.example.qldatsanbong.adapter.CustomerAdapter;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Customer;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.List;

public class CustomerListActivity extends AppCompatActivity {

    private RecyclerView recyclerCustomer;
    private View btnAddCustomer;
    private AppDatabase database;
    private CustomerAdapter adapter;
    private List<Customer> customerList;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_list);

        recyclerCustomer = findViewById(R.id.recyclerCustomer);
        btnAddCustomer = findViewById(R.id.btnAddCustomer);
        database = AppDatabase.getInstance(this);

        if (recyclerCustomer != null) {
            recyclerCustomer.setLayoutManager(new LinearLayoutManager(this));
        }

        if (btnAddCustomer != null) {
            btnAddCustomer.setOnClickListener(v -> {
                startActivity(new Intent(this, AddCustomerActivity.class));
            });
        }

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        bottomNavigation = findViewById(R.id.bottomNavigation);
        if (bottomNavigation == null) return;

        bottomNavigation.setSelectedItemId(R.id.nav_customer);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) { 
                startActivity(new Intent(this, HomeActivity.class)); 
                finish(); 
                return true; 
            }
            if (id == R.id.nav_field) { 
                startActivity(new Intent(this, FieldListActivity.class)); 
                finish(); 
                return true; 
            }
            if (id == R.id.nav_booking) { 
                startActivity(new Intent(this, BookingListActivity.class)); 
                finish(); 
                return true; 
            }
            if (id == R.id.nav_customer) return true;
            if (id == R.id.nav_profile) { 
                startActivity(new Intent(this, ProfileActivity.class)); 
                finish(); 
                return true; 
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers();
    }

    private void loadCustomers() {
        customerList = database.customerDao().getAllCustomers();
        adapter = new CustomerAdapter(this, customerList);
        recyclerCustomer.setAdapter(adapter);
    }
}