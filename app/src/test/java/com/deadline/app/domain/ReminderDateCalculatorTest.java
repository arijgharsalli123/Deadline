package com.deadline.app.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.reminders.NotificationHelper;
import com.deadline.app.reminders.ReminderType;
import org.junit.Test;

public class ReminderDateCalculatorTest {

    @Test
    public void reminder_is_expiration_minus_configured_days_at_user_time() {
        assertEquals(
                LocalDateTime.of(2027, 4, 3, 10, 15),
                ReminderDateCalculator.reminderDateTime(
                        LocalDate.of(2027, 4, 10),
                        7,
                        "10:15"
                )
        );
    }

    @Test
    public void zero_days_uses_expiration_day_and_missing_time_defaults_to_nine() {
        assertEquals(
                LocalDateTime.of(2027, 4, 10, 9, 0),
                ReminderDateCalculator.reminderDateTime(
                        LocalDate.of(2027, 4, 10),
                        0,
                        null
                )
        );
    }

    @Test
    public void reminder_time_is_interpreted_in_the_supplied_zone_across_dst() {
        Instant reminder = ReminderDateCalculator.reminderInstant(
                LocalDate.of(2027, 3, 14),
                0,
                "02:30",
                ZoneId.of("America/New_York")
        );

        assertEquals(Instant.parse("2027-03-14T07:30:00Z"), reminder);
    }

    @Test
    public void missed_reminder_is_due_until_the_expiration_date_passes() {
        Instant scheduled = Instant.parse("2027-04-03T09:00:00Z");
        Instant now = Instant.parse("2027-04-04T12:00:00Z");
        LocalDate expiration = LocalDate.of(2027, 4, 10);

        assertTrue(ReminderDateCalculator.isDue(scheduled, now));
        assertFalse(ReminderDateCalculator.isExpired(expiration, LocalDate.of(2027, 4, 4)));
        assertTrue(ReminderDateCalculator.isExpired(expiration, LocalDate.of(2027, 4, 11)));
        assertFalse(ReminderDateCalculator.isDue(now.plusSeconds(1), now));
    }

    @Test
    public void invalid_time_and_negative_delay_are_rejected() {
        assertThrows(
                RuntimeException.class,
                () -> ReminderDateCalculator.reminderDateTime(
                        LocalDate.of(2027, 4, 10),
                        1,
                        "not-a-time"
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> ReminderDateCalculator.reminderDateTime(
                        LocalDate.of(2027, 4, 10),
                        -1,
                        "09:00"
                )
        );
    }

    @Test
    public void calculates_all_us15_reminder_dates() {
        ExpirationItem item = reminderItem(LocalDate.of(2027, 5, 10), 7, 30);

        assertEquals(LocalDate.of(2027, 4, 10),
                ReminderDateCalculator.reminderDate(item, ReminderType.START));
        assertEquals(LocalDate.of(2027, 5, 3),
                ReminderDateCalculator.reminderDate(item, ReminderType.MAIN));
        assertEquals(LocalDate.of(2027, 5, 9),
                ReminderDateCalculator.reminderDate(item, ReminderType.DAY_BEFORE));
        assertEquals(LocalDate.of(2027, 5, 10),
                ReminderDateCalculator.reminderDate(item, ReminderType.DAY_OF));
    }

    @Test
    public void passed_reminder_dates_are_not_planned() {
        ExpirationItem item = reminderItem(LocalDate.of(2027, 5, 10), 7, 30);
        Map<ReminderType, LocalDate> planned =
                ReminderDateCalculator.plannedReminderDates(
                        item,
                        LocalDate.of(2027, 5, 5)
                );

        assertFalse(planned.containsKey(ReminderType.START));
        assertEquals(LocalDate.of(2027, 5, 9),
                planned.get(ReminderType.DAY_BEFORE));
    }

    @Test
    public void same_day_reminders_keep_highest_priority_only() {
        ExpirationItem item = reminderItem(LocalDate.of(2027, 5, 10), 1, 1);
        Map<ReminderType, LocalDate> planned =
                ReminderDateCalculator.plannedReminderDates(
                        item,
                        LocalDate.of(2027, 5, 1)
                );

        assertTrue(planned.containsKey(ReminderType.DAY_OF));
        assertEquals(ReminderType.DAY_BEFORE,
                findTypeForDate(planned, LocalDate.of(2027, 5, 9)));
        assertFalse(planned.containsKey(ReminderType.MAIN));
    }

    @Test
    public void renewal_started_keeps_only_day_before_and_day_of() {
        ExpirationItem item = reminderItem(LocalDate.of(2027, 5, 10), 7, 30);
        item.renewalStarted = true;

        Map<ReminderType, LocalDate> planned =
                ReminderDateCalculator.plannedReminderDates(
                        item,
                        LocalDate.of(2027, 5, 1)
                );

        assertFalse(planned.containsKey(ReminderType.START));
        assertFalse(planned.containsKey(ReminderType.MAIN));
        assertTrue(planned.containsKey(ReminderType.DAY_BEFORE));
        assertTrue(planned.containsKey(ReminderType.DAY_OF));
    }

    @Test
    public void stable_notification_id_matches_objects_hash() {
        assertEquals(
                java.util.Objects.hash("item-us15", ReminderType.START),
                NotificationHelper.notificationId("item-us15", ReminderType.START)
        );
    }

    @Test
    public void title_change_does_not_require_reminder_reprogramming() {
        ExpirationItem original = reminderItem(LocalDate.of(2027, 5, 10), 7, 30);
        ExpirationItem updated = reminderItem(LocalDate.of(2027, 5, 10), 7, 30);
        updated.title = "Nouveau titre";

        assertFalse(ReminderDateCalculator.requiresReminderReprogramming(original, updated));
    }

    @Test
    public void notes_change_does_not_require_reminder_reprogramming() {
        ExpirationItem original = reminderItem(LocalDate.of(2027, 5, 10), 7, 30);
        ExpirationItem updated = reminderItem(LocalDate.of(2027, 5, 10), 7, 30);
        updated.notes = "Nouvelles notes";

        assertFalse(ReminderDateCalculator.requiresReminderReprogramming(original, updated));
    }

    @Test
    public void date_change_requires_reminder_reprogramming() {
        ExpirationItem original = reminderItem(LocalDate.of(2027, 5, 10), 7, 30);
        ExpirationItem updated = reminderItem(LocalDate.of(2027, 6, 10), 7, 30);

        assertTrue(ReminderDateCalculator.requiresReminderReprogramming(original, updated));
    }

    private static ExpirationItem reminderItem(LocalDate expiration, int reminderDays,
                                               Integer startLeadDays) {
        ExpirationItem item = new ExpirationItem();
        item.id = "item-us15";
        item.userId = "user-us15";
        item.expirationDate = expiration;
        item.reminderDays = reminderDays;
        item.startLeadDays = startLeadDays;
        item.type = "DOCUMENT";
        item.title = "Passeport";
        item.category = "Identité";
        item.createdAt = "2027-01-01T00:00:00Z";
        item.updatedAt = item.createdAt;
        return item;
    }

    private static ReminderType findTypeForDate(Map<ReminderType, LocalDate> planned,
                                                LocalDate date) {
        for (Map.Entry<ReminderType, LocalDate> entry : planned.entrySet()) {
            if (date.equals(entry.getValue())) {
                return entry.getKey();
            }
        }
        return null;
    }
}
