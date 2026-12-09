package com.deadline.app.reminders;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class ReminderWorkStateStore {

    private static final String PREFERENCES_NAME = "deadline_reminder_work_state";
    private static final Object LOCK = new Object();

    private final SharedPreferences preferences;

    public ReminderWorkStateStore(Context context) {
        Context appContext = Objects.requireNonNull(context, "context").getApplicationContext();
        this.preferences = appContext.getSharedPreferences(
                PREFERENCES_NAME,
                Context.MODE_PRIVATE
        );
    }

    public long nextGeneration(String userId) {
        String key = key(userId);
        synchronized (LOCK) {
            long next = preferences.getLong(key, 0L) + 1L;
            if (!preferences.edit().putLong(key, next).commit()) {
                throw new IllegalStateException("Impossible d'enregistrer la génération de rappels");
            }
            return next;
        }
    }

    public long generation(String userId) {
        return preferences.getLong(key(userId), 0L);
    }

    private static String key(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("userId est obligatoire");
        }
        return Base64.encodeToString(
                userId.getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING
        );
    }
}
