package com.example.qldatsanbong.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.qldatsanbong.data.entity.Field;

import java.util.List;

@Dao
public interface FieldDao {

    @Insert
    void insert(Field field);

    @Update
    void update(Field field);

    @Delete
    void delete(Field field);

    @Query("SELECT * FROM fields ORDER BY id DESC")
    List<Field> getAllFields();

    @Query("SELECT * FROM fields WHERE id = :id LIMIT 1")
    Field getFieldById(int id);

}
