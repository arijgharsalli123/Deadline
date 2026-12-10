package com.deadline.app.reminders;

import com.deadline.app.data.local.ExpirationItem;

/** Contrat convenu au Planning (guide 2.4). Implémentation réelle : Arij (US-14). */
public interface ReminderPlanner {
    void schedule(ExpirationItem item);   // ajout ou modification
    default void schedule(ExpirationItem item, boolean resetReminderProgramming) {
        schedule(item);
    }
    void cancel(String itemId);           // suppression
    default void cancel(String itemId, String userId) { cancel(itemId); }
    void rescheduleAll(String userId);    // redémarrage, changement d'heure
    void onRenewalStarted(String itemId); // « démarche entamée » (RM-14), appelé par US-17
}
