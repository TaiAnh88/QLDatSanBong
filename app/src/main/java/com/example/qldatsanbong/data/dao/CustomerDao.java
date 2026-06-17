package com.example.qldatsanbong.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.qldatsanbong.data.entity.Customer;

import java.util.List;

@Dao
public interface CustomerDao {

    @Insert
    void insert(Customer customer);

    @Update
    void update(Customer customer);

    @Delete
    void delete(Customer customer);

    @Query("SELECT * FROM customers ORDER BY id DESC")
    List<Customer> getAllCustomers();

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    Customer getCustomerById(int id);
}