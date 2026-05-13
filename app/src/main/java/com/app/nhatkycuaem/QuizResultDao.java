package com.app.nhatkycuaem;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface QuizResultDao {
    @Insert
    void insert(QuizResult result);

    @Query("SELECT * FROM quiz_results WHERE username = :username AND quizType = :quizType ORDER BY date DESC")
    LiveData<List<QuizResult>> getResultsByType(String username, String quizType);

    @Query("SELECT * FROM quiz_results WHERE username = :username ORDER BY date DESC")
    LiveData<List<QuizResult>> getAllResults(String username);
}
