package com.app.nhatkycuaem;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_results")
public class QuizResult {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String username;
    private String quizType; // "OVERTHINKING", "BURNOUT", etc.
    private int score;
    private String resultText;
    private long date;

    public QuizResult(String username, String quizType, int score, String resultText, long date) {
        this.username = username;
        this.quizType = quizType;
        this.score = score;
        this.resultText = resultText;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getQuizType() { return quizType; }
    public void setQuizType(String quizType) { this.quizType = quizType; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getResultText() { return resultText; }
    public void setResultText(String resultText) { this.resultText = resultText; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
}
