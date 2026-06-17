package com.example.qldatsanbong.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.qldatsanbong.data.entity.Booking;

import java.util.List;

@Dao
public interface BookingDao {

    @Insert
    void insert(Booking booking);

    @Update
    void update(Booking booking);

    @Delete
    void delete(Booking booking);

    @Query("SELECT * FROM bookings ORDER BY id DESC")
    List<Booking> getAllBookings();

    @Query("SELECT * FROM bookings WHERE status = :status ORDER BY id DESC")
    List<Booking> getBookingsByStatus(String status);

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    Booking getBookingById(int id);

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    void updateStatus(int id, String status);
    @Query("SELECT * FROM bookings WHERE fieldId = :fieldId AND date = :date AND " +
            "((startTime < :endTime AND endTime > :startTime))")
    List<Booking> checkOverlap(int fieldId, String date, String startTime, String endTime);
}