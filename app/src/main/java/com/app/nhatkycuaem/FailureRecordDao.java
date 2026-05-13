package com.app.nhatkycuaem;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface FailureRecordDao {
    @Insert
    void insert(FailureRecord record);

    @Query("SELECT * FROM failure_records WHERE username = :username ORDER BY date DESC")
    LiveData<List<FailureRecord>> getRecords(String username);
}
