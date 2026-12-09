package com.deadline.app.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;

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
}
