package com.example.qldatsanbong.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transactions")
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public double amount;
    public String type;
    public String category;
    public String date;
    public String note;

    public Transaction(String title, double amount, String type, String category, String date, String note) {
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.note = note;
    }
}