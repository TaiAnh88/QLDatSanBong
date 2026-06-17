package com.example.qldatsanbong.ui;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.User;
import com.example.qldatsanbong.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {

    private View btnLogout, btnChangePassword;
    private ImageView btnBack;
    private TextView txtProfileName, txtProfileUsername;
    private BottomNavigationView bottomNavigation;
    private SessionManager sessionManager;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);
        database = AppDatabase.getInstance(this);

        initViews();
        loadUserProfile();
        setupClickListeners();
        setupBottomNavigation();
    }

    private void initViews() {
        btnLogout = findViewById(R.id.btnLogout);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnBack = findViewById(R.id.btnBack);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtProfileUsername = findViewById(R.id.txtProfileUsername);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void loadUserProfile() {
        String username = sessionManager.getUsername();
        new Thread(() -> {
            User user = database.userDao().findByUsername(username);
            if (user != null) {
                runOnUiThread(() -> {
                    txtProfileName.setText(user.getFullName());
                    txtProfileUsername.setText("@" + user.getUsername());
                });
            }
        }).start();
    }

    private void setupClickListeners() {
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        if (btnChangePassword != null) {
            btnChangePassword.setOnClickListener(v -> {
                Toast.makeText(this, "Chức năng đổi mật khẩu đang được cập nhật", Toast.LENGTH_SHORT).show();
            });
        }

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_profile);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                return true;
            } else if (id == R.id.nav_field) {
                startActivity(new Intent(this, FieldListActivity.class));
                return true;
            } else if (id == R.id.nav_booking) {
                startActivity(new Intent(this, BookingListActivity.class));
                return true;
            } else if (id == R.id.nav_customer) {
                startActivity(new Intent(this, CustomerListActivity.class));
                return true;
            }
            return id == R.id.nav_profile;
        });
    }
}
