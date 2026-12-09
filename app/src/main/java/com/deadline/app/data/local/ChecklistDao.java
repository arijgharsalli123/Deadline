package com.deadline.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface ChecklistDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ChecklistProgress progress);

    @Query("SELECT EXISTS(SELECT 1 FROM expiration_item WHERE id = :itemId AND user_id = :uid)")
    boolean itemBelongsToUser(String itemId, String uid);

    @Transaction
    default void upsertForUser(ChecklistProgress progress, String uid) {
        if (uid != null && itemBelongsToUser(progress.itemId, uid)) {
            upsert(progress);
        }
    }

    @Query("SELECT c.* FROM checklist_progress c " +
           "INNER JOIN expiration_item i ON c.item_id = i.id " +
           "WHERE c.item_id = :itemId AND i.user_id = :uid")
    LiveData<List<ChecklistProgress>> observeForItem(String uid, String itemId);

    @Query("SELECT c.* FROM checklist_progress c " +
           "INNER JOIN expiration_item i ON c.item_id = i.id " +
           "WHERE c.item_id = :itemId AND i.user_id = :uid")
    List<ChecklistProgress> getForItemSync(String uid, String itemId);
}