package com.example.equalife;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.equalife.models.AiSchedule;
import com.example.equalife.models.UserPreferences;
import com.example.equalife.services.CalendarService;
import com.example.equalife.services.NotificationService;
import com.example.equalife.services.SenopatiApiService;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private CalendarService mCalendarService;
    private SenopatiApiService mApiService;
    private NotificationService mNotificationService;
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;

    private ProgressBar mProgressBar;
    private LinearLayout mScheduleContainer;
    private TextView mTvBreakfast, mTvLunch, mTvDinner, mTvSleep, mTvHydration;

    private final ActivityResultLauncher<String> mRequestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Log.d(TAG, "Izin notifikasi DIBERIKAN.");
                    loadData();
                } else {
                    Log.w(TAG, "Izin notifikasi DITOLAK.");
                    Toast.makeText(this, "Aplikasi tidak dapat mengirim pengingat tanpa izin.", Toast.LENGTH_LONG).show();
                    loadData();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mCalendarService = new CalendarService();
        mApiService = new SenopatiApiService();
        mNotificationService = new NotificationService(this);
        mAuth = FirebaseAuth.getInstance();
        mGoogleSignInClient = GoogleSignIn.getClient(this, GoogleSignInOptions.DEFAULT_SIGN_IN);
        mNotificationService.createNotificationChannels();

        setupToolbar();
        mProgressBar = findViewById(R.id.progressBar);
        mScheduleContainer = findViewById(R.id.scheduleContainer);
        mTvBreakfast = findViewById(R.id.tvBreakfast);
        mTvLunch = findViewById(R.id.tvLunch);
        mTvDinner = findViewById(R.id.tvDinner);
        mTvSleep = findViewById(R.id.tvSleep);
        mTvHydration = findViewById(R.id.tvHydration);
        checkNotificationPermissionAndLoadData();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    private void checkNotificationPermissionAndLoadData() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Izin notifikasi sudah ada.");
                loadData();
            } else {
                Log.d(TAG, "Meminta izin notifikasi...");
                mRequestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            Log.d(TAG, "Di bawah Android 13, tidak perlu izin notifikasi.");
            loadData();
        }
    }

    private void loadData() {
        showLoading(true);

        // TODO: Ganti ini dengan data asli dari Halaman Onboarding
        UserPreferences prefs = new UserPreferences(
                20, // Usia
                170, // Tinggi
                60,  // Berat
                "skip_breakfast", // Preferensi diet
                "06:00" // Jam bangun (untuk rekomendasi tidur)
        );

        Log.d(TAG, "Memulai panggilan ke CalendarService...");
        mCalendarService.getTodayEvents(this, new CalendarService.EventsCallback() {
            @Override
            public void onSuccess(java.util.List<com.google.api.services.calendar.model.Event> events) {
                Log.d(TAG, "Sukses: Dapat " + events.size() + " event dari kalender.");

                Log.d(TAG, "Memulai panggilan ke SenopatiApiService...");
                mApiService.getAiSchedule(events, prefs, new SenopatiApiService.ScheduleCallback() {
                    @Override
                    public void onSuccess(AiSchedule schedule) {
                        Log.d(TAG, "Sukses: Dapat jadwal AI.");
                        showLoading(false);

                        updateUi(schedule);
                        Log.d(TAG, "Menjadwalkan notifikasi...");
                        mNotificationService.scheduleHydrationReminders(schedule.getHydrationInterval());
                        mNotificationService.scheduleSleepReminder(schedule.getSleepTime());
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(TAG, "Error dari SenopatiApiService", e);
                        showLoading(false);
                        Toast.makeText(MainActivity.this, "Gagal memuat jadwal AI", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error dari CalendarService", e);
                showLoading(false);
                Toast.makeText(MainActivity.this, "Gagal mengambil event kalender", Toast.LENGTH_SHORT).show();
                if (e.getMessage() != null && e.getMessage().contains("User not signed in")) {
                    logout();
                }
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            mProgressBar.setVisibility(View.VISIBLE);
            mScheduleContainer.setVisibility(View.GONE);
        } else {
            mProgressBar.setVisibility(View.GONE);
            mScheduleContainer.setVisibility(View.VISIBLE);
        }
    }

    private void updateUi(AiSchedule schedule) {
        if (schedule == null) return;

        if (schedule.getBreakfastTime() != null) {
            mTvBreakfast.setText("Sarapan: " + schedule.getBreakfastTime());
        } else {
            mTvBreakfast.setText("Sarapan: (Anda memilih skip)");
        }

        mTvLunch.setText("Makan Siang: " + schedule.getLunchTime());
        mTvDinner.setText("Makan Malam: " + schedule.getDinnerTime());

        mTvHydration.setText("Minum: Setiap " + schedule.getHydrationInterval() + " menit");

        mTvSleep.setText("Tidur: " + schedule.getSleepTime());
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_refresh) {
            Toast.makeText(this, "Memuat ulang jadwal...", Toast.LENGTH_SHORT).show();
            loadData();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        Log.d(TAG, "Logout dimulai...");
        mAuth.signOut();
        mGoogleSignInClient.signOut().addOnCompleteListener(this, task -> {
            Toast.makeText(this, "Logout berhasil.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}