package com.deadline.app.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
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
}
