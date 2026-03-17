package com.example.f1app.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface DriverDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<DriverEntity> drivers);

    @Query("SELECT * FROM drivers")
    List<DriverEntity> getAllDrivers();

    @Query("DELETE FROM drivers")
    void deleteAll();
}