package com.example.qldatsanbong.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bookings")
public class Booking {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int fieldId;
    public int customerId;
    public String date;
    public String startTime;
    public String endTime;
    public double totalPrice;
    public String status;

    public Booking(int fieldId, int customerId, String date, String startTime,
                   String endTime, double totalPrice, String status) {
        this.fieldId = fieldId;
        this.customerId = customerId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalPrice = totalPrice;
        this.status = status;
    }
}