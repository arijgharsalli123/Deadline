package com.deadline.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ChecklistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ChecklistProgress progress);

    @Query("SELECT c.* FROM checklist_progress c " +
           "INNER JOIN expiration_item i ON c.item_id = i.id " +
           "WHERE c.item_id = :itemId AND i.user_id = :uid")
    LiveData<List<ChecklistProgress>> observeForItem(String uid, String itemId);
}