package com.example.equalife.services;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.Events;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CalendarService {

    private static final String TAG = "CalendarService";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    public interface EventsCallback {
        void onSuccess(List<Event> events);
        void onError(Exception e);
    }

    public void getTodayEvents(Context context, EventsCallback callback) {
        executor.execute(() -> {
            try {
                GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(context);
                if (account == null) {
                    throw new Exception("User not signed in or token expired");
                }

                GoogleAccountCredential credential = GoogleAccountCredential.usingOAuth2(
                        context,
                        Collections.singleton("https://www.googleapis.com/auth/calendar.events.readonly")
                );
                credential.setSelectedAccount(account.getAccount());

                Calendar service = new Calendar.Builder(
                        new NetHttpTransport(),
                        new GsonFactory(),
                        credential)
                        .setApplicationName("EquaLife")
                        .build();

                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.set(java.util.Calendar.HOUR_OF_DAY, 0); // Jam 00:00:00
                cal.set(java.util.Calendar.MINUTE, 0);
                cal.set(java.util.Calendar.SECOND, 0);
                DateTime timeMin = new DateTime(cal.getTimeInMillis());

                cal.set(java.util.Calendar.HOUR_OF_DAY, 23); // Jam 23:59:59
                cal.set(java.util.Calendar.MINUTE, 59);
                cal.set(java.util.Calendar.SECOND, 59);
                DateTime timeMax = new DateTime(cal.getTimeInMillis());

                Log.d(TAG, "Mengambil event kalender dari: " + timeMin + " sampai " + timeMax);

                Events events = service.events().list("primary")
                        .setTimeMin(timeMin)
                        .setTimeMax(timeMax)
                        .setOrderBy("startTime")
                        .setSingleEvents(true)
                        .execute();

                List<Event> items = events.getItems();
                if (items == null || items.isEmpty()) {
                    Log.d(TAG, "Tidak ada event ditemukan hari ini.");
                    handler.post(() -> callback.onSuccess(Collections.emptyList()));
                } else {
                    Log.d(TAG, "Ditemukan " + items.size() + " event.");
                    handler.post(() -> callback.onSuccess(items));
                }

            } catch (Exception e) {
                Log.e(TAG, "Error mengambil event", e);
                handler.post(() -> callback.onError(e));
            }
        });
    }
}