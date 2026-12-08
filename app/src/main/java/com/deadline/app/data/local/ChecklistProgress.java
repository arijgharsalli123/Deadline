package com.deadline.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(tableName = "checklist_progress",
        primaryKeys = {"item_id", "step_id"},
        foreignKeys = @ForeignKey(entity = ExpirationItem.class,
                parentColumns = "id", childColumns = "item_id",
                onDelete = ForeignKey.CASCADE))
public class ChecklistProgress {
    @NonNull
    @ColumnInfo(name = "item_id")
    public String itemId;

    @NonNull
    @ColumnInfo(name = "step_id")
    public String stepId;

    public boolean done;
}