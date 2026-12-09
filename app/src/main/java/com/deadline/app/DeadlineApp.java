package com.deadline.app;

import android.app.Application;

import com.deadline.app.reminders.NotificationHelper;
import com.deadline.app.reminders.WorkManagerReminderPlanner;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class DeadlineApp extends Application {

    private WorkManagerReminderPlanner reminderPlanner;
    private String observedUserId;

    private final FirebaseAuth.AuthStateListener authStateListener =
            firebaseAuth -> {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                onAuthenticationChanged(user == null ? null : user.getUid());
            };

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createChannel(this);
        reminderPlanner = new WorkManagerReminderPlanner(this);
        FirebaseAuth.getInstance().addAuthStateListener(authStateListener);
    }

    private void onAuthenticationChanged(String currentUserId) {
        if (currentUserId == null ? observedUserId == null : currentUserId.equals(observedUserId)) {
            return;
        }

        String previousUserId = observedUserId;
        observedUserId = currentUserId;
        if (previousUserId != null) {
            reminderPlanner.cancelUser(previousUserId);
        }
        if (currentUserId != null) {
            reminderPlanner.rescheduleAll(currentUserId);
        }
    }
}
