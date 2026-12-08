package com.deadline.app.reminders;

import com.deadline.app.data.local.ExpirationItem;

/** Implémentation vide jusqu'à US-14. */
public class NoOpReminderPlanner implements ReminderPlanner {

    @Override
    public void schedule(ExpirationItem item) { }

    @Override
    public void cancel(String itemId) { }

    @Override
    public void rescheduleAll(String userId) { }

    @Override
    public void onRenewalStarted(String itemId) { }
}