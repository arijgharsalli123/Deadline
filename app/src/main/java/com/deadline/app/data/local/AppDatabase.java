package com.deadline.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {ExpirationItem.class, UserSettings.class, ChecklistProgress.class},
        version = 1, exportSchema = true)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ItemDao itemDao();
    public abstract SettingsDao settingsDao();
    public abstract ChecklistDao checklistDao();

    private static volatile AppDatabase instance;

    /** Executor des écritures : jamais d'écriture sur le thread principal. */
    public static final ExecutorService writeExecutor = Executors.newFixedThreadPool(4);

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "deadline.db").build();
                }
            }
        }
        return instance;
    }
}