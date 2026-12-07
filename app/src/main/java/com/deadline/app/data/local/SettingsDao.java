package com.deadline.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface SettingsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertIfAbsent(UserSettings settings);

    @Update
    int update(UserSettings settings);

    @Query("SELECT * FROM user_settings WHERE user_id = :uid")
    LiveData<UserSettings> observe(String uid);

    @Query("SELECT * FROM user_settings WHERE user_id = :uid")
    UserSettings getSync(String uid);

    @Query("DELETE FROM user_settings WHERE user_id = :uid")
    int deleteAllForUser(String uid);
}