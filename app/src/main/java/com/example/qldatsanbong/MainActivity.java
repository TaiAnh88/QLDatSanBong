package com.example.qldatsanbong;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qldatsanbong.ui.HomeActivity;
import com.example.qldatsanbong.ui.LoginActivity;
import com.example.qldatsanbong.utils.SessionManager;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            // Nếu đã đăng nhập thì vào trang chủ
            startActivity(new Intent(this, HomeActivity.class));
        } else {
            // Nếu chưa thì vào trang đăng nhập
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }
}