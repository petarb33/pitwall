package com.example.f1app.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface RaceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<RaceEntity> races);

    @Query("SELECT * FROM races ORDER BY round ASC")
    List<RaceEntity> getAllRaces();

    @Query("DELETE FROM races")
    void deleteAll();
}