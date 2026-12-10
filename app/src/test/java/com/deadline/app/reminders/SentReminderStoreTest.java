package com.deadline.app.reminders;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = Application.class)
public class SentReminderStoreTest {

    private SentReminderStore store;
    private String userA;
    private String userB;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        store = new SentReminderStore(context);
        userA = UUID.randomUUID().toString();
        userB = UUID.randomUUID().toString();
    }

    @Test
    public void reminder_marks_are_isolated_by_user_and_reference_date() {
        LocalDate date = LocalDate.of(2027, 4, 3);

        assertTrue(store.claim(userA, "item-1", ReminderType.MAIN, date));
        assertFalse(store.claim(userA, "item-1", ReminderType.MAIN, date));
        assertTrue(store.wasSent(userA, "item-1", ReminderType.MAIN, date));
        assertFalse(store.wasSent(userB, "item-1", ReminderType.MAIN, date));
        assertTrue(store.claim(userB, "item-1", ReminderType.MAIN, date));
    }

    @Test
    public void changing_reminder_date_clears_only_the_old_date_mark() {
        LocalDate oldDate = LocalDate.of(2027, 4, 3);
        LocalDate newDate = LocalDate.of(2027, 4, 5);
        store.updateReminderDate(userA, "item-1", ReminderType.MAIN, oldDate);
        store.claim(userA, "item-1", ReminderType.MAIN, oldDate);
        store.claim(userA, "item-2", ReminderType.MAIN, oldDate);

        store.updateReminderDate(userA, "item-1", ReminderType.MAIN, newDate);

        assertFalse(store.wasSent(userA, "item-1", ReminderType.MAIN, oldDate));
        assertTrue(store.wasSent(userA, "item-2", ReminderType.MAIN, oldDate));
        assertTrue(store.claim(userA, "item-1", ReminderType.MAIN, newDate));
    }

    @Test
    public void non_planning_update_does_not_reemit_sent_reminder() {
        LocalDate date = LocalDate.of(2027, 4, 3);
        assertTrue(store.claim(userA, "item-title-notes", ReminderType.MAIN, date));

        // A title or notes edit must not call clearItem(); preserving the mark
        // keeps a second claim from succeeding.
        assertFalse(store.claim(userA, "item-title-notes", ReminderType.MAIN, date));
    }

    @Test
    public void deleting_an_item_clears_its_marks_without_clearing_other_items() {
        LocalDate date = LocalDate.of(2027, 4, 3);
        store.claim(userA, "item-1", ReminderType.MAIN, date);
        store.claim(userA, "item-1", ReminderType.DAY_BEFORE, date);
        store.claim(userA, "item-2", ReminderType.MAIN, date);

        store.clearItem(userA, "item-1");

        assertFalse(store.wasSent(userA, "item-1", ReminderType.MAIN, date));
        assertFalse(store.wasSent(userA, "item-1", ReminderType.DAY_BEFORE, date));
        assertTrue(store.wasSent(userA, "item-2", ReminderType.MAIN, date));
    }

    @Test
    public void work_generations_are_separate_per_user() {
        ReminderWorkStateStore state = new ReminderWorkStateStore(
                ApplicationProvider.getApplicationContext()
        );
        long userAGeneration = state.nextGeneration("generation-user-a");

        assertEquals(0L, state.generation("generation-user-b"));
        assertEquals(userAGeneration, state.generation("generation-user-a"));
        assertEquals(userAGeneration + 1L, state.nextGeneration("generation-user-a"));
    }

    @Test
    public void notification_id_is_deterministic_for_item_and_type() {
        int first = NotificationHelper.notificationId("item-1", ReminderType.MAIN);

        assertEquals(first, NotificationHelper.notificationId("item-1", ReminderType.MAIN));
        assertEquals(Objects.hash("item-2", ReminderType.MAIN),
                NotificationHelper.notificationId("item-2", ReminderType.MAIN));
        assertEquals(Objects.hash("item-1", ReminderType.DAY_BEFORE),
                NotificationHelper.notificationId("item-1", ReminderType.DAY_BEFORE));
    }
}
