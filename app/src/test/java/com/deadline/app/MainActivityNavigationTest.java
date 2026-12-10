package com.deadline.app;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MainActivityNavigationTest {

    @Test
    public void start_opens_guide_when_same_detail_is_already_displayed() {
        assertEquals(
                MainActivity.ReminderNavigationAction.GUIDE,
                MainActivity.reminderNavigationAction(
                        "START",
                        true,
                        true,
                        false,
                        false
                )
        );
    }

    @Test
    public void start_opens_detail_then_guide_from_another_screen() {
        assertEquals(
                MainActivity.ReminderNavigationAction.DETAIL_THEN_GUIDE,
                MainActivity.reminderNavigationAction(
                        "START",
                        false,
                        false,
                        false,
                        false
                )
        );
    }

    @Test
    public void start_does_not_duplicate_guide_for_same_item() {
        assertEquals(
                MainActivity.ReminderNavigationAction.NONE,
                MainActivity.reminderNavigationAction(
                        "START",
                        false,
                        false,
                        true,
                        true
                )
        );
    }

    @Test
    public void other_notification_preserves_detail_navigation() {
        assertEquals(
                MainActivity.ReminderNavigationAction.DETAIL,
                MainActivity.reminderNavigationAction(
                        "MAIN",
                        false,
                        false,
                        false,
                        false
                )
        );
    }
}
