package com.deadline.app.reminders;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

public final class SentReminderStore {

    private static final String PREFERENCES_PREFIX = "deadline_sent_reminders_";
    private static final Object LOCK = new Object();

    private final Context appContext;

    public SentReminderStore(Context context) {
        this.appContext = Objects.requireNonNull(context, "context").getApplicationContext();
    }

    public boolean wasSent(
            String userId,
            String itemId,
            ReminderType type,
            LocalDate reminderDate
    ) {
        return preferences(userId).contains(sentKey(itemId, type, reminderDate.toString()));
    }

    public boolean claim(
            String userId,
            String itemId,
            ReminderType type,
            LocalDate reminderDate
    ) {
        SharedPreferences preferences = preferences(userId);
        String key = sentKey(itemId, type, reminderDate.toString());
        synchronized (LOCK) {
            if (preferences.contains(key)) {
                return false;
            }
            if (!preferences.edit().putBoolean(key, true).commit()) {
                throw new IllegalStateException("Impossible d'enregistrer l'anti-doublon du rappel");
            }
            return true;
        }
    }

    public void release(
            String userId,
            String itemId,
            ReminderType type,
            LocalDate reminderDate
    ) {
        edit(preferences(userId).edit().remove(sentKey(itemId, type, reminderDate.toString())));
    }

    public void markIgnored(
            String userId,
            String itemId,
            ReminderType type,
            LocalDate reminderDate
    ) {
        edit(preferences(userId).edit().putBoolean(
                ignoredKey(itemId, type, reminderDate.toString()), true));
    }

    public boolean wasIgnored(
            String userId,
            String itemId,
            ReminderType type,
            LocalDate reminderDate
    ) {
        return preferences(userId).contains(
                ignoredKey(itemId, type, reminderDate.toString()));
    }

    public void updateReminderDate(
            String userId,
            String itemId,
            ReminderType type,
            LocalDate reminderDate
    ) {
        SharedPreferences preferences = preferences(userId);
        String referenceKey = referenceKey(itemId, type);
        String newDate = reminderDate.toString();
        synchronized (LOCK) {
            String oldDate = preferences.getString(referenceKey, null);
            SharedPreferences.Editor editor = preferences.edit();
            if (oldDate != null && !oldDate.equals(newDate)) {
                editor.remove(sentKey(itemId, type, oldDate));
            }
            editor.putString(referenceKey, newDate);
            edit(editor);
        }
    }

    public void clearReminder(
            String userId,
            String itemId,
            ReminderType type,
            LocalDate reminderDate
    ) {
        SharedPreferences preferences = preferences(userId);
        SharedPreferences.Editor editor = preferences.edit()
                .remove(sentKey(itemId, type, reminderDate.toString()));
        String referenceKey = referenceKey(itemId, type);
        if (reminderDate.toString().equals(preferences.getString(referenceKey, null))) {
            editor.remove(referenceKey);
        }
        edit(editor);
    }

    public void clearItem(String userId, String itemId) {
        SharedPreferences preferences = preferences(userId);
        String itemPrefix = "|" + encode(itemId) + "|";
        SharedPreferences.Editor editor = preferences.edit();
        for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
            String key = entry.getKey();
            if ((key.startsWith("sent|") && key.contains(itemPrefix))
                    || (key.startsWith("ignored|") && key.contains(itemPrefix))
                    || (key.startsWith("reference|")
                    && key.endsWith("|" + encode(itemId)))) {
                editor.remove(key);
            }
        }
        edit(editor);
    }

    private SharedPreferences preferences(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("userId est obligatoire pour isoler les rappels");
        }
        return appContext.getSharedPreferences(
                PREFERENCES_PREFIX + encode(userId),
                Context.MODE_PRIVATE
        );
    }

    private static String sentKey(String itemId, ReminderType type, String referenceDate) {
        return "sent|" + type.name() + "|" + encode(itemId) + "|" + referenceDate;
    }

    private static String referenceKey(String itemId, ReminderType type) {
        return "reference|" + type.name() + "|" + encode(itemId);
    }

    private static String ignoredKey(String itemId, ReminderType type, String reminderDate) {
        return "ignored|" + type.name() + "|" + encode(itemId) + "|" + reminderDate;
    }

    private static String encode(String value) {
        Objects.requireNonNull(value, "value");
        return Base64.encodeToString(
                value.getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING
        );
    }

    private static void edit(SharedPreferences.Editor editor) {
        if (!editor.commit()) {
            throw new IllegalStateException("Impossible d'enregistrer l'état des rappels");
        }
    }
}
