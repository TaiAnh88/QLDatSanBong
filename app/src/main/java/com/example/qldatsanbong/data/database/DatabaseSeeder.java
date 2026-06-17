package com.example.qldatsanbong.data.database;

import android.content.Context;
import com.example.qldatsanbong.data.entity.User;

public class DatabaseSeeder {

    public static void seed(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);

        // Kiểm tra nếu đã có người dùng thì không làm gì cả
        if (db.userDao().findByUsername("admin") != null) {
            return;
        }

        db.userDao().insert(new User("admin", "123456", "Quản trị viên", "owner"));

    }
}
