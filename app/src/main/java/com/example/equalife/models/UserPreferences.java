package com.example.equalife.models;

// POJO = Plain Old Java Object
// Hanya berisi data dan getter/setter.
public class UserPreferences {
    int age;
    int height;
    int weight;
    String dietPreference; // "skip_breakfast", "normal", "eat_once"
    String wakeUpTime;     // "06:00"

    // Konstruktor untuk membuat objeknya
    public UserPreferences(int age, int height, int weight, String dietPreference, String wakeUpTime) {
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.dietPreference = dietPreference;
        this.wakeUpTime = wakeUpTime;
    }

    // Getter (Fungsi untuk mengambil data)
    public int getAge() { return age; }
    public int getHeight() { return height; }
    public int getWeight() { return weight; }
    public String getDietPreference() { return dietPreference; }
    public String getWakeUpTime() { return wakeUpTime; }
}