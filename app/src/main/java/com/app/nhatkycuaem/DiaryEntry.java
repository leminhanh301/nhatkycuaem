package com.app.nhatkycuaem;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "diary_entries")
public class DiaryEntry {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String username; // Added to associate with user
    private long date; // Timestamp
    private String content;
    private String imagePath;
    private int moodRating; // 1-5
    private int stepCount;
    private float waterIntake; // liters or cups
    private boolean hadSnacks;
    private int healthCareRating; // 1-5

    public DiaryEntry(String username, long date, String content, String imagePath, int moodRating, int stepCount, float waterIntake, boolean hadSnacks, int healthCareRating) {
        this.username = username;
        this.date = date;
        this.content = content;
        this.imagePath = imagePath;
        this.moodRating = moodRating;
        this.stepCount = stepCount;
        this.waterIntake = waterIntake;
        this.hadSnacks = hadSnacks;
        this.healthCareRating = healthCareRating;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public int getMoodRating() { return moodRating; }
    public void setMoodRating(int moodRating) { this.moodRating = moodRating; }
    public int getStepCount() { return stepCount; }
    public void setStepCount(int stepCount) { this.stepCount = stepCount; }
    public float getWaterIntake() { return waterIntake; }
    public void setWaterIntake(float waterIntake) { this.waterIntake = waterIntake; }
    public boolean isHadSnacks() { return hadSnacks; }
    public void setHadSnacks(boolean hadSnacks) { this.hadSnacks = hadSnacks; }
    public int getHealthCareRating() { return healthCareRating; }
    public void setHealthCareRating(int healthCareRating) { this.healthCareRating = healthCareRating; }
}
