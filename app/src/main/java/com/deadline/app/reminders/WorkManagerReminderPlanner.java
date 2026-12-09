package com.deadline.app.reminders;

import android.content.Context;
import android.util.Log;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.Operation;
import androidx.work.WorkManager;

import com.deadline.app.data.auth.UserIdProviderRegistry;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.local.UserSettings;
import com.deadline.app.domain.ReminderDateCalculator;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

public class WorkManagerReminderPlanner implements ReminderPlanner {

    private static final String TAG = "ReminderPlanner";
    private static final String USER_TAG_PREFIX = "deadline-reminders-user-";
    private static final String WORK_NAME_PREFIX = "deadline-reminders-";

    private final Context appContext;
    private final AppDatabase database;
    private final SentReminderStore sentReminderStore;
    private final ReminderWorkStateStore workStateStore;

    public WorkManagerReminderPlanner(Context context) {
        this.appContext = Objects.requireNonNull(context, "context").getApplicationContext();
        this.database = AppDatabase.getInstance(appContext);
        this.sentReminderStore = new SentReminderStore(appContext);
        this.workStateStore = new ReminderWorkStateStore(appContext);
    }

    @Override
    public void schedule(ExpirationItem item) {
        if (item == null || item.id == null || item.userId == null
                || item.userId.trim().isEmpty() || item.expirationDate == null) {
            Log.e(TAG, "Un rappel ne peut pas être planifié sans élément, date et utilisateur");
            return;
        }
        if (!item.userId.equals(currentUserId())) {
            Log.i(TAG, "Planification ignorée car l'utilisateur actif a changé");
            return;
        }

        try {
            LocalDate reminderDate = ReminderDateCalculator.reminderDateTime(
                    item.expirationDate,
                    item.reminderDays,
                    ReminderDateCalculator.DEFAULT_REMINDER_TIME
            ).toLocalDate();
            sentReminderStore.updateReminderDate(
                    item.userId,
                    item.id,
                    ReminderType.MAIN,
                    reminderDate
            );
        } catch (DateTimeException | IllegalArgumentException e) {
            Log.e(TAG, "Date de rappel invalide pour l'élément " + item.id, e);
            return;
        }
        rescheduleAll(item.userId);
    }

    @Override
    public void cancel(String itemId) {
        cancel(itemId, currentUserId());
    }

    @Override
    public void cancel(String itemId, String userId) {
        if (itemId == null || userId == null || userId.trim().isEmpty()) {
            Log.w(TAG, "Annulation ignorée car l'élément ou l'utilisateur est absent");
            return;
        }
        sentReminderStore.clearItem(userId, itemId);
        new NotificationHelper(appContext)
                .cancelReminder(userId, itemId, ReminderType.MAIN);
        rescheduleAll(userId);
    }

    @Override
    public void rescheduleAll(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            Log.w(TAG, "Replanification ignorée car aucun utilisateur n'est connecté");
            return;
        }
        if (!userId.equals(currentUserId())) {
            Log.i(TAG, "Replanification ignorée car l'utilisateur actif a changé");
            return;
        }

        NotificationHelper.createChannel(appContext);
        workStateStore.nextGeneration(userId);
        WorkManager workManager = workManager();
        Operation cancellation = workManager.cancelAllWorkByTag(userTag(userId));
        cancellation.getResult().addListener(() -> {
            try {
                cancellation.getResult().get();
                scheduleNextNow(userId, workStateStore.generation(userId), true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Log.e(TAG, "Interruption pendant l'annulation des anciens rappels", e);
            } catch (ExecutionException e) {
                Log.e(TAG, "Impossible d'annuler les anciennes planifications", e);
            } catch (RuntimeException e) {
                Log.e(TAG, "Impossible de planifier les prochains rappels", e);
            }
        }, AppDatabase.writeExecutor);
    }

    @Override
    public void onRenewalStarted(String itemId) {
        // US-15 owns the reminder behavior for a started renewal.
    }

    public void cancelUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return;
        }
        workStateStore.nextGeneration(userId);
        workManager().cancelAllWorkByTag(userTag(userId));
        new NotificationHelper(appContext).cancelAllForUser(userId);
    }

    void scheduleNext(String userId, long generation) {
        if (generation != workStateStore.generation(userId)
                || !userId.equals(currentUserId())) {
            return;
        }
        scheduleNextNow(userId, generation, false);
    }

    private void scheduleNextNow(String userId, long generation, boolean catchUpMissed) {
        if (generation != workStateStore.generation(userId)
                || !userId.equals(currentUserId())) {
            return;
        }

        List<ExpirationItem> items = database.itemDao().getAllSync(userId);
        UserSettings settings = database.settingsDao().getSync(userId);
        if (settings != null && !settings.notificationsEnabled) {
            return;
        }
        String reminderTime = settings == null
                ? ReminderDateCalculator.DEFAULT_REMINDER_TIME
                : settings.reminderTime;
        ZoneId zoneId = ZoneId.systemDefault();
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(zoneId);
        ExpirationItem nextItem = null;
        Instant nextRun = null;
        Instant nextReminderAt = null;

        for (ExpirationItem item : items) {
            if (item.id == null || item.expirationDate == null
                    || !userId.equals(item.userId)
                    || item.expirationDate.isBefore(today)) {
                continue;
            }

            Instant reminderAt;
            try {
                reminderAt = ReminderDateCalculator.reminderInstant(
                        item.expirationDate,
                        item.reminderDays,
                        reminderTime,
                        zoneId
                );
            } catch (DateTimeException | IllegalArgumentException e) {
                Log.e(TAG, "Date de rappel invalide pour l'élément " + item.id, e);
                continue;
            }

            LocalDate reminderDate = reminderAt.atZone(zoneId).toLocalDate();
            sentReminderStore.updateReminderDate(
                    userId,
                    item.id,
                    ReminderType.MAIN,
                    reminderDate
            );
            if (sentReminderStore.wasSent(
                    userId,
                    item.id,
                    ReminderType.MAIN,
                    reminderDate
            )) {
                continue;
            }

            Instant runAt = reminderAt;
            if (!reminderAt.isAfter(now)) {
                if (!catchUpMissed) {
                    continue;
                }
                runAt = now;
            }
            if (nextRun == null || runAt.isBefore(nextRun)) {
                nextItem = item;
                nextRun = runAt;
                nextReminderAt = reminderAt;
            }
        }

        if (nextItem == null || nextRun == null || nextReminderAt == null
                || generation != workStateStore.generation(userId)
                || !userId.equals(currentUserId())) {
            return;
        }

        long delayMillis = Math.max(0L, nextRun.toEpochMilli() - now.toEpochMilli());
        Data input = new Data.Builder()
                .putString(ReminderWorker.KEY_USER_ID, userId)
                .putLong(ReminderWorker.KEY_GENERATION, generation)
                .build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInputData(input)
                .setInitialDelay(delayMillis, java.util.concurrent.TimeUnit.MILLISECONDS)
                .addTag(userTag(userId))
                .build();

        String workName = WORK_NAME_PREFIX + encode(userId)
                + "-" + generation + "-" + nextReminderAt.toEpochMilli();
        workManager().enqueueUniqueWork(workName, ExistingWorkPolicy.KEEP, request);
    }

    private String currentUserId() {
        return UserIdProviderRegistry.get().getCurrentUserId();
    }

    private WorkManager workManager() {
        return WorkManager.getInstance(appContext);
    }

    private static String userTag(String userId) {
        return USER_TAG_PREFIX + encode(userId);
    }

    private static String encode(String value) {
        return android.util.Base64.encodeToString(
                value.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                android.util.Base64.URL_SAFE
                        | android.util.Base64.NO_WRAP
                        | android.util.Base64.NO_PADDING
        );
    }
}
