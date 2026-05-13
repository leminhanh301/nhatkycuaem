package com.app.nhatkycuaem;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MemoryStarDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MemoryStar memoryStar);
    
    @Update
    void update(MemoryStar memoryStar);
    
    @Query("SELECT * FROM memory_stars WHERE username = :username AND starIndex = :starIndex")
    MemoryStar getMemoryStar(String username, int starIndex);
    
    @Query("SELECT * FROM memory_stars WHERE username = :username ORDER BY starIndex")
    LiveData<List<MemoryStar>> getAllMemoryStars(String username);
    
    @Query("DELETE FROM memory_stars WHERE username = :username AND starIndex = :starIndex")
    void deleteMemoryStar(String username, int starIndex);
    
    @Query("DELETE FROM memory_stars WHERE username = :username")
    void deleteAllMemoryStars(String username);
}
