package com.deadline.app.reminders;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.deadline.app.data.auth.AuthRepository;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.local.UserSettings;
import com.deadline.app.domain.DefaultExpirationCalculator;
import com.deadline.app.domain.ReminderDateCalculator;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class ReminderWorker extends Worker {

    public static final String KEY_USER_ID = "reminder_user_id";
    public static final String KEY_GENERATION = "reminder_generation";

    private static final String TAG = "ReminderWorker";

    public ReminderWorker(
            @NonNull Context appContext,
            @NonNull WorkerParameters workerParams
    ) {
        super(appContext, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        String userId = getInputData().getString(KEY_USER_ID);
        long generation = getInputData().getLong(KEY_GENERATION, -1L);
        if (userId == null || userId.trim().isEmpty() || generation < 0L) {
            Log.e(TAG, "Travail de rappel invalide : identifiant ou génération absent");
            return Result.failure();
        }

        try {
            return process(userId, generation);
        } catch (RuntimeException e) {
            Log.e(TAG, "Échec du traitement des rappels de l'utilisateur", e);
            return Result.retry();
        }
    }

    private Result process(String userId, long generation) {
        Context context = getApplicationContext();
        ReminderWorkStateStore workState = new ReminderWorkStateStore(context);
        if (generation != workState.generation(userId)) {
            return Result.success();
        }

        AuthRepository authRepository = new AuthRepository();
        String currentUserId = authRepository.getCurrentUserId();
        if (currentUserId == null || !userId.equals(currentUserId)) {
            Log.i(TAG, "Rappel ignoré car l'utilisateur connecté a changé");
            return Result.success();
        }

        AppDatabase database = AppDatabase.getInstance(context);
        List<ExpirationItem> items = database.itemDao().getAllSync(userId);
        UserSettings settings = database.settingsDao().getSync(userId);
        if (settings != null && !settings.notificationsEnabled) {
            new WorkManagerReminderPlanner(context).scheduleNext(userId, generation);
            return Result.success();
        }

        String reminderTime = settings == null
                ? ReminderDateCalculator.DEFAULT_REMINDER_TIME
                : settings.reminderTime;
        SentReminderStore sentReminderStore = new SentReminderStore(context);
        NotificationHelper notificationHelper = new NotificationHelper(context);
        ZoneId zoneId = ZoneId.systemDefault();
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(zoneId);
        DefaultExpirationCalculator expirationCalculator = new DefaultExpirationCalculator();

        for (ExpirationItem item : items) {
            if (generation != workState.generation(userId)
                    || !userId.equals(authRepository.getCurrentUserId())) {
                Log.i(TAG, "Traitement interrompu après un changement de compte ou de planification");
                return Result.success();
            }
            if (item.id == null || item.expirationDate == null
                    || !userId.equals(item.userId)
                    || ReminderDateCalculator.isExpired(item.expirationDate, today)) {
                continue;
            }

            ExpirationItem currentItem = database.itemDao().getByIdSync(userId, item.id);
            if (currentItem == null
                    || currentItem.expirationDate == null
                    || !userId.equals(currentItem.userId)
                    || ReminderDateCalculator.isExpired(currentItem.expirationDate, today)) {
                continue;
            }

            java.util.Map<ReminderType, LocalDate> planned =
                    ReminderDateCalculator.plannedReminderDates(currentItem, today);
            ReminderType selectedType = null;
            LocalDate selectedDate = null;
            for (java.util.Map.Entry<ReminderType, LocalDate> entry : planned.entrySet()) {
                ReminderType type = entry.getKey();
                LocalDate date = entry.getValue();
                try {
                    Instant reminderAt = ReminderDateCalculator.reminderInstant(
                            date,
                            0,
                            reminderTime,
                            zoneId
                    );
                    if (!ReminderDateCalculator.isDue(reminderAt, now)
                            || sentReminderStore.wasSent(userId, currentItem.id, type, date)
                            || sentReminderStore.wasIgnored(userId, currentItem.id, type, date)) {
                        continue;
                    }
                    if (selectedDate == null
                            || date.isAfter(selectedDate)
                            || (date.equals(selectedDate)
                            && reminderPriority(type) > reminderPriority(selectedType))) {
                        selectedType = type;
                        selectedDate = date;
                    }
                } catch (DateTimeException | IllegalArgumentException e) {
                    Log.e(TAG, "Date de rappel invalide pour l'élément " + currentItem.id, e);
                }
            }
            if (selectedType == null || selectedDate == null) {
                continue;
            }
            boolean notificationsAllowed = NotificationHelper.canPost(context);
            if (!notificationsAllowed) {
                Log.w(TAG, "Notification ignorée : les notifications ne sont pas autorisées");
                continue;
            }
            if (!userId.equals(authRepository.getCurrentUserId())
                    || generation != workState.generation(userId)) {
                return Result.success();
            }
            long daysLeft = expirationCalculator.daysLeft(currentItem.expirationDate, today);
            if (daysLeft > Integer.MAX_VALUE) {
                Log.e(TAG, "Nombre de jours restant hors limites pour l'élément " + currentItem.id);
                continue;
            }
            if (!sentReminderStore.claim(
                    userId,
                    currentItem.id,
                    selectedType,
                    selectedDate
            )) {
                continue;
            }
            try {
                if (!notificationHelper.showReminder(currentItem, (int) daysLeft, selectedType)) {
                    sentReminderStore.release(
                            userId,
                            currentItem.id,
                            selectedType,
                            selectedDate
                    );
                    Log.w(TAG, "Notification ignorée : les notifications ne sont pas autorisées");
                    continue;
                }
            } catch (SecurityException e) {
                sentReminderStore.release(
                        userId,
                        currentItem.id,
                        selectedType,
                        selectedDate
                );
                Log.e(TAG, "Android a refusé la publication de la notification", e);
                continue;
            } catch (RuntimeException e) {
                sentReminderStore.release(
                        userId,
                        currentItem.id,
                        selectedType,
                        selectedDate
                );
                throw e;
            }

            ExpirationItem itemAfterNotification =
                    database.itemDao().getByIdSync(userId, currentItem.id);
            if (itemAfterNotification == null
                    || !userId.equals(itemAfterNotification.userId)
                    || !currentItem.expirationDate.equals(itemAfterNotification.expirationDate)
                    || currentItem.reminderDays != itemAfterNotification.reminderDays
                    || !currentItem.title.equals(itemAfterNotification.title)
                    || currentItem.renewalStarted != itemAfterNotification.renewalStarted
                    || !userId.equals(authRepository.getCurrentUserId())
                    || generation != workState.generation(userId)) {
                notificationHelper.cancelReminder(userId, currentItem.id, selectedType);
                sentReminderStore.release(
                        userId,
                        currentItem.id,
                        selectedType,
                        selectedDate
                );
                if (!userId.equals(authRepository.getCurrentUserId())
                        || generation != workState.generation(userId)) {
                    return Result.success();
                }
            }
        }

        new WorkManagerReminderPlanner(context).scheduleNext(userId, generation);
        return Result.success();
    }

    private static int reminderPriority(ReminderType type) {
        if (type == null) {
            return -1;
        }
        switch (type) {
            case DAY_OF:
                return 4;
            case DAY_BEFORE:
                return 3;
            case MAIN:
                return 2;
            case START:
                return 1;
            default:
                return 0;
        }
    }
}
