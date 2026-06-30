package com.example.habit_tacker.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "habits")
public class Habit {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId; // Link to User
    private String name;
    private String type;
    private String frequency;
    private String reminderTime;
    private boolean isMorning;
    private boolean isNight;
    private String notes;
    private int streak;
    private long lastCompletedDate;
    private float targetValue;
    private float currentValue;
    private long createdAt;

    public Habit(int userId, String name, String type, String frequency, String reminderTime, boolean isMorning, boolean isNight, String notes) {
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.frequency = frequency;
        this.reminderTime = reminderTime;
        this.isMorning = isMorning;
        this.isNight = isNight;
        this.notes = notes;
        this.streak = 0;
        this.lastCompletedDate = 0;
        this.targetValue = 0;
        this.currentValue = 0;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public String getReminderTime() { return reminderTime; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }
    public boolean isMorning() { return isMorning; }
    public void setMorning(boolean morning) { isMorning = morning; }
    public boolean isNight() { return isNight; }
    public void setNight(boolean night) { isNight = night; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }
    public long getLastCompletedDate() { return lastCompletedDate; }
    public void setLastCompletedDate(long lastCompletedDate) { this.lastCompletedDate = lastCompletedDate; }
    public float getTargetValue() { return targetValue; }
    public void setTargetValue(float targetValue) { this.targetValue = targetValue; }
    public float getCurrentValue() { return currentValue; }
    public void setCurrentValue(float currentValue) { this.currentValue = currentValue; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}