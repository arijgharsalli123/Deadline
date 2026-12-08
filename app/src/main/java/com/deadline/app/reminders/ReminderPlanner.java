package com.deadline.app.reminders;

import com.deadline.app.data.local.ExpirationItem;

public interface ReminderPlanner {
    void schedule(ExpirationItem item);
    void cancel(String itemId);
    void rescheduleAll(String userId);
    void onRenewalStarted(String itemId);
}