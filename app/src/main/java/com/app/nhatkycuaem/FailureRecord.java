package com.app.nhatkycuaem;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "failure_records")
public class FailureRecord {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String username;
    private String title;
    private String description;
    private String lesson; // "Dữ liệu rút ra"
    private long date;

    public FailureRecord(String username, String title, String description, String lesson, long date) {
        this.username = username;
        this.title = title;
        this.description = description;
        this.lesson = lesson;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLesson() { return lesson; }
    public void setLesson(String lesson) { this.lesson = lesson; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
}
