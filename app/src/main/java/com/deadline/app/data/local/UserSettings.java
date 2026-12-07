package com.deadline.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_settings")
public class UserSettings {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "user_id")
    public String userId;

    @ColumnInfo(name = "notifications_enabled")
    public boolean notificationsEnabled = true;

    @ColumnInfo(name = "default_reminder_days")
    public int defaultReminderDays = 7;

    @NonNull
    @ColumnInfo(name = "reminder_time")
    public String reminderTime = "09:00";

    @NonNull
    public String language = "fr";

    public UserSettings(@NonNull String userId) {
        this.userId = userId;
    }
}