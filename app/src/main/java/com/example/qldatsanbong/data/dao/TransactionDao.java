package com.example.qldatsanbong.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.qldatsanbong.data.entity.Transaction;

import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    void insert(Transaction transaction);

    @Query("SELECT * FROM transactions ORDER BY id DESC")
    List<Transaction> getAllTransactions();

    @Query("SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE type = 'Thu'")
    double getTotalIncome();

    @Query("SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE type = 'Chi'")
    double getTotalExpense();
}