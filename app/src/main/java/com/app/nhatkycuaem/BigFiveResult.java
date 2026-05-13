package com.app.nhatkycuaem;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "big_five_results")
public class BigFiveResult {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String username;
    private long date;
    private int openness;
    private int conscientiousness;
    private int extraversion;
    private int agreeableness;
    private int neuroticism;

    public BigFiveResult(String username, long date, int openness, int conscientiousness, int extraversion, int agreeableness, int neuroticism) {
        this.username = username;
        this.date = date;
        this.openness = openness;
        this.conscientiousness = conscientiousness;
        this.extraversion = extraversion;
        this.agreeableness = agreeableness;
        this.neuroticism = neuroticism;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    public int getOpenness() { return openness; }
    public void setOpenness(int openness) { this.openness = openness; }
    public int getConscientiousness() { return conscientiousness; }
    public void setConscientiousness(int conscientiousness) { this.conscientiousness = conscientiousness; }
    public int getExtraversion() { return extraversion; }
    public void setExtraversion(int extraversion) { this.extraversion = extraversion; }
    public int getAgreeableness() { return agreeableness; }
    public void setAgreeableness(int agreeableness) { this.agreeableness = agreeableness; }
    public int getNeuroticism() { return neuroticism; }
    public void setNeuroticism(int neuroticism) { this.neuroticism = neuroticism; }
}
