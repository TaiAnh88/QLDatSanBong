package com.example.qldatsanbong.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "fields")
public class Field {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String type;
    public double pricePerHour;
    public String status;
    public String imageName;

    public Field(String name, String type, double pricePerHour, String status, String imageName) {
        this.name = name;
        this.type = type;
        this.pricePerHour = pricePerHour;
        this.status = status;
        this.imageName = imageName;
    }

    @Override
    public String toString() {
        return name + " - " + type;
    }
}
