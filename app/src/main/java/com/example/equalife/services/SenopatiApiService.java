package com.example.equalife.services;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.equalife.models.AiSchedule;
import com.example.equalife.models.UserPreferences;
import com.google.api.services.calendar.model.Event;
import com.google.gson.Gson;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SenopatiApiService {

    private static final String TAG = "SenopatiApi";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Gson gson = new Gson();

    public interface ScheduleCallback {
        void onSuccess(AiSchedule schedule);
        void onError(Exception e);
    }

    public void getAiSchedule(List<Event> busyEvents, UserPreferences preferences, ScheduleCallback callback) {

        executor.execute(() -> {
            try {
                String busyTimesJson = gson.toJson(busyEvents);
                String prefsJson = gson.toJson(preferences);
                Log.d(TAG, "==== MEMANGGIL API SENOPATI (PALSU) ====");
                Log.d(TAG, "Prefs: " + prefsJson);
                Log.d(TAG, "Events: " + busyTimesJson.substring(0, Math.min(busyTimesJson.length(), 200)) + "...");

                Thread.sleep(1500);

                String breakfastTime;
                if ("skip_breakfast".equals(preferences.getDietPreference())) {
                    breakfastTime = null; // AI tahu pengguna tidak sarapan
                } else {
                    breakfastTime = "07:30"; // AI menyarankan jam 07:30
                }

                // 4. Buat objek respons palsu
                AiSchedule fakeResponse = new AiSchedule(
                        breakfastTime,
                        "12:15", // Fitur Jadwal Makan Cerdas
                        "19:00", // Fitur Jadwal Makan Cerdas
                        60,      // Fitur Pengingat Hidrasi Teratur (setiap 60 menit)
                        "22:30"  // Fitur Waktu Tidur Optimal
                );
                Log.d(TAG, "==== API SENOPATI (PALSU) SELESAI ====");
                handler.post(() -> callback.onSuccess(fakeResponse));

            } catch (Exception e) {
                Log.e(TAG, "Error di API palsu", e);
                handler.post(() -> callback.onError(e));
            }
        });
    }
}