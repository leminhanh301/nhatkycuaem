package com.app.nhatkycuaem;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface GoalStepsDao {
    
    @Insert
    void insert(GoalSteps step);
    
    @Update
    void update(GoalSteps step);
    
    @Query("SELECT * FROM goal_steps WHERE goalId = :goalId ORDER BY createdAt ASC")
    LiveData<List<GoalSteps>> getStepsForGoal(int goalId);
    
    @Query("SELECT * FROM goal_steps WHERE goalId = :goalId ORDER BY createdAt ASC")
    List<GoalSteps> getStepsForGoalSync(int goalId);
    
    @Query("SELECT COUNT(*) FROM goal_steps WHERE goalId = :goalId AND isCompleted = 1")
    int getCompletedStepsCount(int goalId);
    
    @Query("SELECT COUNT(*) FROM goal_steps WHERE goalId = :goalId")
    int getTotalStepsCount(int goalId);
    
    @Query("UPDATE goal_steps SET isCompleted = 1, completedAt = :completedTime WHERE id = :stepId")
    void markStepCompleted(int stepId, long completedTime);
    
    @Query("UPDATE goal_steps SET isCompleted = 0, completedAt = 0 WHERE id = :stepId")
    void markStepIncomplete(int stepId);
    
    @Query("DELETE FROM goal_steps WHERE id = :stepId")
    void deleteStep(int stepId);
    
    @Query("DELETE FROM goal_steps WHERE goalId = :goalId")
    void deleteAllStepsForGoal(int goalId);
}
