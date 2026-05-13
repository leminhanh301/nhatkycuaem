package com.app.nhatkycuaem;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "goal_steps")
public class GoalSteps {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private int goalId; // Liên kết với mục tiêu chính
    private String username;
    private String stepDescription; // Mô tả bước con
    private boolean isCompleted; // Trạng thái hoàn thành
    private long createdAt;
    private long completedAt; // Thời gian hoàn thành (nếu có)
    
    public GoalSteps(int goalId, String username, String stepDescription) {
        this.goalId = goalId;
        this.username = username;
        this.stepDescription = stepDescription;
        this.isCompleted = false;
        this.createdAt = System.currentTimeMillis();
        this.completedAt = 0;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getGoalId() {
        return goalId;
    }
    
    public void setGoalId(int goalId) {
        this.goalId = goalId;
    }
    
    @NonNull
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getStepDescription() {
        return stepDescription;
    }
    
    public void setStepDescription(String stepDescription) {
        this.stepDescription = stepDescription;
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    public void setCompleted(boolean completed) {
        isCompleted = completed;
        if (completed && completedAt == 0) {
            completedAt = System.currentTimeMillis();
        } else if (!completed) {
            completedAt = 0;
        }
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(long completedAt) {
        this.completedAt = completedAt;
    }
}
