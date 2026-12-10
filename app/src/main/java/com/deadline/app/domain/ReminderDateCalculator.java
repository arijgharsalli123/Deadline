package com.deadline.app.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.reminders.ReminderType;

public final class ReminderDateCalculator {

    public static final String DEFAULT_REMINDER_TIME = "09:00";

    private ReminderDateCalculator() {
    }

    public static LocalDateTime reminderDateTime(
            LocalDate expirationDate,
            int reminderDays,
            String reminderTime
    ) {
        Objects.requireNonNull(expirationDate, "expirationDate");
        if (reminderDays < 0) {
            throw new IllegalArgumentException("reminderDays ne peut pas être négatif");
        }

        String time = reminderTime == null || reminderTime.trim().isEmpty()
                ? DEFAULT_REMINDER_TIME
                : reminderTime.trim();

        return expirationDate.minusDays(reminderDays).atTime(LocalTime.parse(time));
    }

    public static Instant reminderInstant(
            LocalDate expirationDate,
            int reminderDays,
            String reminderTime,
            ZoneId zoneId
    ) {
        Objects.requireNonNull(zoneId, "zoneId");
        return reminderDateTime(expirationDate, reminderDays, reminderTime)
                .atZone(zoneId)
                .toInstant();
    }

    public static boolean isDue(Instant reminderAt, Instant now) {
        return !reminderAt.isAfter(now);
    }

    public static boolean isExpired(LocalDate expirationDate, LocalDate today) {
        return expirationDate.isBefore(today);
    }

    public static boolean requiresReminderReprogramming(
            ExpirationItem original,
            ExpirationItem updated
    ) {
        if (original == null || updated == null) {
            return true;
        }
        if (!Objects.equals(original.expirationDate, updated.expirationDate)
                || original.reminderDays != updated.reminderDays
                || !Objects.equals(original.startLeadDays, updated.startLeadDays)
                || original.renewalStarted != updated.renewalStarted) {
            return true;
        }
        return false;
    }

    public static LocalDate reminderDate(
            ExpirationItem item,
            ReminderType type
    ) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(item.expirationDate, "expirationDate");
        Objects.requireNonNull(type, "type");
        switch (type) {
            case START:
                return item.startLeadDays == null
                        ? null
                        : item.expirationDate.minusDays(item.startLeadDays);
            case MAIN:
                if (item.reminderDays < 0) {
                    throw new IllegalArgumentException("reminderDays ne peut pas être négatif");
                }
                return item.expirationDate.minusDays(item.reminderDays);
            case DAY_BEFORE:
                return item.expirationDate.minusDays(1);
            case DAY_OF:
                return item.expirationDate;
            default:
                throw new IllegalArgumentException("Type de rappel inconnu");
        }
    }

    /**
     * Calendrier US-15 pur. Les dates déjà passées sont exclues et le résultat
     * conserve une seule entrée par date selon la priorité DAY_OF, DAY_BEFORE,
     * MAIN, START.
     */
    public static Map<ReminderType, LocalDate> plannedReminderDates(
            ExpirationItem item,
            LocalDate today
    ) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(today, "today");
        LinkedHashMap<ReminderType, LocalDate> result = new LinkedHashMap<>();
        ReminderType[] priority = {
                ReminderType.DAY_OF,
                ReminderType.DAY_BEFORE,
                ReminderType.MAIN,
                ReminderType.START
        };
        for (ReminderType type : priority) {
            LocalDate date;
            try {
                date = reminderDate(item, type);
            } catch (IllegalArgumentException e) {
                continue;
            }
            if (date == null || date.isBefore(today)) {
                continue;
            }
            if (item.renewalStarted
                    && (type == ReminderType.START || type == ReminderType.MAIN)) {
                continue;
            }
            if (!containsDate(result, date)) {
                result.put(type, date);
            }
        }
        return result;
    }

    private static boolean containsDate(Map<ReminderType, LocalDate> dates, LocalDate date) {
        for (LocalDate existing : dates.values()) {
            if (existing.equals(date)) {
                return true;
            }
        }
        return false;
    }
}
