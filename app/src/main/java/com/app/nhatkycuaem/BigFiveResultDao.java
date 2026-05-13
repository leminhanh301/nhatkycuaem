package com.app.nhatkycuaem;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface BigFiveResultDao {
    @Insert
    void insert(BigFiveResult result);

    @Query("SELECT * FROM big_five_results WHERE username = :username ORDER BY date DESC")
    LiveData<List<BigFiveResult>> getResults(String username);
}
