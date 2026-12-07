package com.deadline.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.LocalDate;
import java.util.UUID;

@Entity(tableName = "expiration_item",
        indices = {@Index(value = {"user_id", "expiration_date"}, name = "idx_item_user_date")})
public class ExpirationItem {
    @PrimaryKey
    @NonNull
    public String id = UUID.randomUUID().toString();

    @NonNull
    @ColumnInfo(name = "user_id")
    public String userId;

    @NonNull
    public String type;

    @ColumnInfo(name = "document_type_id")
    public String documentTypeId;

    @NonNull
    public String title;

    @NonNull
    public String category;

    @NonNull
    @ColumnInfo(name = "expiration_date")
    public LocalDate expirationDate;

    @ColumnInfo(name = "issue_date")
    public LocalDate issueDate;

    public String notes;

    @ColumnInfo(name = "reminder_days")
    public int reminderDays = 7;

    @ColumnInfo(name = "start_lead_days")
    public Integer startLeadDays;

    @ColumnInfo(name = "renewal_started")
    public boolean renewalStarted = false;

    public Double price;

    @ColumnInfo(name = "billing_cycle")
    public String billingCycle;

    @NonNull
    @ColumnInfo(name = "created_at")
    public String createdAt;

    @NonNull
    @ColumnInfo(name = "updated_at")
    public String updatedAt;
}