package com.app.nhatkycuaem;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface EmotionTreeDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(EmotionTree emotionTree);
    
    @Update
    void update(EmotionTree emotionTree);
    
    @Query("SELECT * FROM emotion_trees WHERE username = :username")
    LiveData<EmotionTree> getEmotionTree(String username);
    
    @Query("SELECT * FROM emotion_trees WHERE username = :username")
    EmotionTree getEmotionTreeSync(String username);
    
    @Query("DELETE FROM emotion_trees WHERE username = :username")
    void deleteEmotionTree(String username);
}
