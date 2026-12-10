package com.deadline.app.reminders;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.service.notification.StatusBarNotification;
import android.util.Base64;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.deadline.app.MainActivity;
import com.deadline.app.R;
import com.deadline.app.data.local.ExpirationItem;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class NotificationHelper {

    public static final String CHANNEL_ID = "deadline_reminders";
    public static final String EXTRA_ITEM_ID = "com.deadline.app.extra.REMINDER_ITEM_ID";
    public static final String EXTRA_USER_ID = "com.deadline.app.extra.REMINDER_USER_ID";
    public static final String EXTRA_REMINDER_TYPE = "com.deadline.app.extra.REMINDER_TYPE";

    private static final String TAG_PREFIX = "deadline-reminder:";

    private final Context appContext;

    public NotificationHelper(Context context) {
        this.appContext = Objects.requireNonNull(context, "context").getApplicationContext();
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            throw new IllegalStateException("NotificationManager indisponible");
        }

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_reminders_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription(context.getString(R.string.channel_reminders_description));
        manager.createNotificationChannel(channel);
    }

    public boolean showReminder(ExpirationItem item, int daysLeft) {
        return showReminder(item, daysLeft, ReminderType.MAIN);
    }

    public boolean showReminder(ExpirationItem item, int daysLeft, ReminderType type) {
        if (!canPost(appContext)) {
            return false;
        }
        if (item.userId == null || item.userId.trim().isEmpty()) {
            throw new IllegalArgumentException("Un rappel doit appartenir à un utilisateur");
        }

        int notificationId = notificationId(item.id, type);
        String notificationTag = notificationTag(item.userId, item.id);
        Intent intent = new Intent(appContext, MainActivity.class)
                .putExtra(EXTRA_ITEM_ID, item.id)
                .putExtra(EXTRA_USER_ID, item.userId)
                .putExtra(EXTRA_REMINDER_TYPE, type.name())
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                appContext,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String message;
        switch (type) {
            case START:
                message = appContext.getString(R.string.reminder_start, item.title);
                break;
            case DAY_BEFORE:
                message = appContext.getString(R.string.reminder_day_before, item.title);
                break;
            case DAY_OF:
                message = appContext.getString(R.string.reminder_day_of, item.title);
                break;
            case MAIN:
            default:
                message = daysLeft == 0
                        ? appContext.getString(R.string.reminder_due_today)
                        : appContext.getResources().getQuantityString(
                                R.plurals.reminder_days_left,
                                daysLeft,
                                daysLeft
                        );
                break;
        }
        Notification notification = new NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(item.title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();

        NotificationManagerCompat.from(appContext).notify(
                notificationTag,
                notificationId,
                notification
        );
        return true;
    }

    public boolean showDebugTestNotification() {
        if (!canPost(appContext)) {
            return false;
        }
        Intent intent = new Intent(appContext, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                appContext,
                notificationId("debug-reminder", ReminderType.MAIN),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Notification notification = new NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(appContext.getString(R.string.reminder_debug_title))
                .setContentText(appContext.getString(R.string.reminder_debug_message))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();
        NotificationManagerCompat.from(appContext).notify(
                TAG_PREFIX + "debug",
                notificationId("debug-reminder", ReminderType.MAIN),
                notification
        );
        return true;
    }

    public void cancelReminder(String userId, String itemId, ReminderType type) {
        NotificationManagerCompat.from(appContext).cancel(
                notificationTag(userId, itemId),
                notificationId(itemId, type)
        );
    }

    public void cancelAllForUser(String userId) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return;
        }
        NotificationManager manager = appContext.getSystemService(NotificationManager.class);
        if (manager == null) {
            throw new IllegalStateException("NotificationManager indisponible");
        }
        String prefix = TAG_PREFIX + encode(userId) + ":";
        for (StatusBarNotification notification : manager.getActiveNotifications()) {
            String tag = notification.getTag();
            if (tag != null && tag.startsWith(prefix)) {
                manager.cancel(tag, notification.getId());
            }
        }
    }

    public static boolean canPost(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    public static int notificationId(String itemId, ReminderType type) {
        return Objects.hash(itemId, type);
    }

    private static String notificationTag(String userId, String itemId) {
        return TAG_PREFIX + encode(userId) + ":" + encode(itemId);
    }

    private static String encode(String value) {
        return Base64.encodeToString(
                value.getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING
        );
    }
}
