package com.app.nhatkycuaem;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "emotion_trees")
public class EmotionTree {
    
    @PrimaryKey
    @NonNull
    private String username;
    
    private int healthLevel; // 0-100, 100 là khỏe nhất
    private int treeStage; // 1: mầm, 2: cây non, 3: cây lớn, 4: cây cổ thụ
    private long lastUpdated;
    private int consecutivePositiveDays;
    private int consecutiveNegativeDays;
    
    public EmotionTree(String username) {
        this.username = username;
        this.healthLevel = 50; // Bắt đầu ở mức trung bình
        this.treeStage = 2; // Bắt đầu là cây non
        this.lastUpdated = System.currentTimeMillis();
        this.consecutivePositiveDays = 0;
        this.consecutiveNegativeDays = 0;
    }
    
    // Getters and Setters
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public int getHealthLevel() {
        return healthLevel;
    }
    
    public void setHealthLevel(int healthLevel) {
        this.healthLevel = Math.max(0, Math.min(100, healthLevel));
        updateTreeStage();
    }
    
    public int getTreeStage() {
        return treeStage;
    }
    
    public void setTreeStage(int treeStage) {
        this.treeStage = Math.max(1, Math.min(4, treeStage));
    }
    
    public long getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    public int getConsecutivePositiveDays() {
        return consecutivePositiveDays;
    }
    
    public void setConsecutivePositiveDays(int consecutivePositiveDays) {
        this.consecutivePositiveDays = consecutivePositiveDays;
    }
    
    public int getConsecutiveNegativeDays() {
        return consecutiveNegativeDays;
    }
    
    public void setConsecutiveNegativeDays(int consecutiveNegativeDays) {
        this.consecutiveNegativeDays = consecutiveNegativeDays;
    }
    
    private void updateTreeStage() {
        if (healthLevel >= 80) {
            treeStage = 4; // Cây cổ thụ
        } else if (healthLevel >= 60) {
            treeStage = 3; // Cây lớn
        } else if (healthLevel >= 40) {
            treeStage = 2; // Cây non
        } else {
            treeStage = 1; // Mầm
        }
    }
    
    public void updateFromMood(float mood) {
        lastUpdated = System.currentTimeMillis();
        
        if (mood >= 4.0) { // Tích cực
            healthLevel += 10;
            consecutivePositiveDays++;
            consecutiveNegativeDays = 0;
        } else if (mood >= 3.0) { // Trung bình
            healthLevel += 2;
            consecutivePositiveDays = 0;
            consecutiveNegativeDays = 0;
        } else { // Tiêu cực
            healthLevel -= 15;
            consecutiveNegativeDays++;
            consecutivePositiveDays = 0;
        }
        
        healthLevel = Math.max(0, Math.min(100, healthLevel));
        updateTreeStage();
    }
    
    public void updateFromStars(int stars) {
        lastUpdated = System.currentTimeMillis();
        
        if (stars == 5) { // 5 sao - rất vui
            healthLevel += 15;
            consecutivePositiveDays++;
            consecutiveNegativeDays = 0;
        } else if (stars == 4) { // 4 sao - vui
            healthLevel += 10;
            consecutivePositiveDays++;
            consecutiveNegativeDays = 0;
        } else if (stars == 3) { // 3 sao - bình thường
            healthLevel += 3;
            consecutivePositiveDays = 0;
            consecutiveNegativeDays = 0;
        } else if (stars == 2) { // 2 sao - hơi buồn
            healthLevel -= 5;
            consecutiveNegativeDays++;
            consecutivePositiveDays = 0;
        } else if (stars == 1) { // 1 sao - rất buồn
            healthLevel -= 20;
            consecutiveNegativeDays++;
            consecutivePositiveDays = 0;
        }
        
        healthLevel = Math.max(0, Math.min(100, healthLevel));
        updateTreeStage();
    }
    
    public String getTreeEmoji() {
        switch (treeStage) {
            case 1: return "🌱"; // Mầm
            case 2: return "🌿"; // Cây non  
            case 3: return "🌳"; // Cây lớn
            case 4: return "🌲"; // Cây cổ thụ
            default: return "🌱";
        }
    }
    
    public String getTreeDescription() {
        switch (treeStage) {
            case 1: return "Mầm cây đang cần sự chăm sóc";
            case 2: return "Cây non đang phát triển";
            case 3: return "Cây lớn khỏe mạnh";
            case 4: return "Cây cổ thụ vững chãi";
            default: return "Mầm cây";
        }
    }
}
