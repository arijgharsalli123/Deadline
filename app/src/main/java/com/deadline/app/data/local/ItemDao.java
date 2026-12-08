package com.deadline.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ItemDao {
    @Insert
    long insert(ExpirationItem item);

    @Update
    int update(ExpirationItem item);

    @Query("SELECT * FROM expiration_item WHERE user_id = :uid ORDER BY expiration_date ASC")
    LiveData<List<ExpirationItem>> observeAll(String uid);

    @Query("SELECT * FROM expiration_item WHERE user_id = :uid ORDER BY expiration_date ASC")
    List<ExpirationItem> getAllSync(String uid);

    @Query("SELECT * FROM expiration_item WHERE id = :id AND user_id = :uid LIMIT 1")
    LiveData<ExpirationItem> observeById(String uid, String id);

    @Query("SELECT * FROM expiration_item WHERE id = :id AND user_id = :uid LIMIT 1")
    ExpirationItem getByIdSync(String uid, String id);

    @Query("DELETE FROM expiration_item WHERE id = :id AND user_id = :uid")
    int deleteById(String uid, String id);

    @Query("DELETE FROM expiration_item WHERE user_id = :uid")
    int deleteAllForUser(String uid);
}