package com.example.equalife.models;

import androidx.annotation.Nullable;

public class AiSchedule {
    String breakfastTime;
    String lunchTime;
    String dinnerTime;
    int hydrationInterval; // dalam menit
    String sleepTime;

    public AiSchedule(String breakfastTime, String lunchTime, String dinnerTime, int hydrationInterval, String sleepTime) {
        this.breakfastTime = breakfastTime;
        this.lunchTime = lunchTime;
        this.dinnerTime = dinnerTime;
        this.hydrationInterval = hydrationInterval;
        this.sleepTime = sleepTime;
    }

    // Getter
    @Nullable // Menandakan bahwa sarapan bisa jadi null (jika pengguna skip)
    public String getBreakfastTime() { return breakfastTime; }
    public String getLunchTime() { return lunchTime; }
    public String getDinnerTime() { return dinnerTime; }
    public int getHydrationInterval() { return hydrationInterval; }
    public String getSleepTime() { return sleepTime; }
}