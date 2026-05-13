package com.app.nhatkycuaem;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "memory_stars")
public class MemoryStar {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String username;
    private int starIndex;
    private String imagePath;
    private String description;
    private long createdAt;
    
    public MemoryStar(String username, int starIndex, String imagePath, String description) {
        this.username = username;
        this.starIndex = starIndex;
        this.imagePath = imagePath;
        this.description = description;
        this.createdAt = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public int getStarIndex() {
        return starIndex;
    }
    
    public void setStarIndex(int starIndex) {
        this.starIndex = starIndex;
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
