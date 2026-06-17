package com.example.qldatsanbong.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "customers")
public class Customer {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String phone;
    public String teamName;
    public String email;
    public String note;

    public Customer(String name, String phone, String teamName,String email, String note) {
        this.name = name;
        this.phone = phone;
        this.teamName = teamName;
        this.email = email;
        this.note = note;
    }
    @Override
    public String toString() {
        return name + " - " + phone;
    }
}