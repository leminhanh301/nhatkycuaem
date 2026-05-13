package com.app.nhatkycuaem;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface DiaryDao {
    @Insert
    void insert(DiaryEntry entry);

    @Query("SELECT * FROM diary_entries WHERE username = :username ORDER BY date DESC")
    LiveData<List<DiaryEntry>> getAllEntries(String username);
    
    @Query("SELECT * FROM diary_entries WHERE username = :username ORDER BY date DESC")
    List<DiaryEntry> getAllEntriesSync(String username);

    @Query("SELECT AVG(moodRating) FROM diary_entries WHERE username = :username AND date >= :startDate AND date <= :endDate")
    float getAverageMood(String username, long startDate, long endDate);
}
