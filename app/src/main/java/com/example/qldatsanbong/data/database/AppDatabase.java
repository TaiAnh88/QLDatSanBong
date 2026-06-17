package com.example.qldatsanbong.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.qldatsanbong.data.dao.BookingDao;
import com.example.qldatsanbong.data.dao.CustomerDao;
import com.example.qldatsanbong.data.dao.FieldDao;
import com.example.qldatsanbong.data.dao.TransactionDao;
import com.example.qldatsanbong.data.dao.UserDao;
import com.example.qldatsanbong.data.entity.Booking;
import com.example.qldatsanbong.data.entity.Customer;
import com.example.qldatsanbong.data.entity.Field;
import com.example.qldatsanbong.data.entity.Transaction;
import com.example.qldatsanbong.data.entity.User;

@Database(
        entities = {
                User.class,
                Field.class,
                Customer.class,
                Booking.class,
                Transaction.class
        },
        version = 2
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract FieldDao fieldDao();
    public abstract CustomerDao customerDao();
    public abstract BookingDao bookingDao();
    public abstract TransactionDao transactionDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "qldatsanbong.db"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();

        }

        return instance;
    }
}