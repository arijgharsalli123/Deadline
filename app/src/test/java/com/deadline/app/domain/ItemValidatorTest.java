package com.deadline.app.domain;

import static org.junit.Assert.*;

import java.time.LocalDate;
import org.junit.Test;

public class ItemValidatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    private static String rep(char c, int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append(c);
        return b.toString();
    }

    private ItemValidator.Result v(String name, String date, String notes) {
        return ItemValidator.validate(ItemType.DOCUMENT, name, "Identité", date, 7, notes, TODAY);
    }

    @Test public void valid_item_has_no_errors() {
        ItemValidator.Result r = v("Passeport", "2027-05-01", null);
        assertTrue(r.isValid());
        assertEquals(LocalDate.of(2027, 5, 1), r.expirationDate());
        assertTrue(r.warnings().isEmpty());
    }
    @Test public void empty_name_is_refused() {
        assertEquals(ItemValidator.Error.REQUIRED, v("", "2027-05-01", null).errorOf(ItemValidator.Field.NAME));
        assertEquals(ItemValidator.Error.REQUIRED, v("   ", "2027-05-01", null).errorOf(ItemValidator.Field.NAME));
        assertEquals(ItemValidator.Error.REQUIRED, v(null, "2027-05-01", null).errorOf(ItemValidator.Field.NAME));
    }
    @Test public void name_100_ok_101_refused() {
        assertTrue(v(rep('a', 100), "2027-05-01", null).isValid());
        assertEquals(ItemValidator.Error.TOO_LONG, v(rep('a', 101), "2027-05-01", null).errorOf(ItemValidator.Field.NAME));
    }
    @Test public void notes_500_ok_501_refused() {
        assertTrue(v("A", "2027-05-01", rep('n', 500)).isValid());
        assertEquals(ItemValidator.Error.TOO_LONG, v("A", "2027-05-01", rep('n', 501)).errorOf(ItemValidator.Field.NOTES));
    }
    @Test public void past_date_is_accepted_RM02() {
        ItemValidator.Result r = v("Vignette", "2020-01-31", null);
        assertTrue(r.isValid());
        assertTrue(r.warnings().isEmpty());
    }
    @Test public void today_gives_warning_but_is_valid() {
        ItemValidator.Result r = v("Passeport", "2026-12-08", null);
        assertTrue(r.isValid());
        assertTrue(r.hasWarning(ItemValidator.Warning.EXPIRES_TODAY));
    }
    @Test public void feb_29_valid_only_in_leap_year() {
        assertTrue(v("A", "2028-02-29", null).isValid());
        assertEquals(ItemValidator.Error.INVALID_DATE, v("A", "2027-02-29", null).errorOf(ItemValidator.Field.DATE));
    }
    @Test public void nonexistent_or_malformed_dates_are_refused() {
        for (String bad : new String[]{"2026-13-01", "2026-04-31", "31/12/2026", "abc", "2026-1-1", "2026-02-30"}) {
            assertEquals(bad, ItemValidator.Error.INVALID_DATE, v("A", bad, null).errorOf(ItemValidator.Field.DATE));
        }
    }
    @Test public void missing_date_is_required_RM01() {
        assertEquals(ItemValidator.Error.REQUIRED, v("A", "", null).errorOf(ItemValidator.Field.DATE));
        assertEquals(ItemValidator.Error.REQUIRED, v("A", null, null).errorOf(ItemValidator.Field.DATE));
    }
    @Test public void category_must_be_one_of_RM09() {
        assertEquals(ItemValidator.Error.UNKNOWN_VALUE,
                ItemValidator.validate(ItemType.DOCUMENT, "A", "Cuisine", "2027-01-01", 7, null, TODAY).errorOf(ItemValidator.Field.CATEGORY));
        assertEquals(ItemValidator.Error.REQUIRED,
                ItemValidator.validate(ItemType.DOCUMENT, "A", null, "2027-01-01", 7, null, TODAY).errorOf(ItemValidator.Field.CATEGORY));
    }
    @Test public void reminder_must_be_1_3_7_14_30() {
        for (int d : new int[]{1, 3, 7, 14, 30})
            assertTrue(ItemValidator.validate(ItemType.SUBSCRIPTION, "A", "Abonnement", "2027-01-01", d, null, TODAY).isValid());
        assertEquals(ItemValidator.Error.UNKNOWN_VALUE,
                ItemValidator.validate(ItemType.SUBSCRIPTION, "A", "Abonnement", "2027-01-01", 5, null, TODAY).errorOf(ItemValidator.Field.REMINDER));
    }
    @Test public void type_is_required() {
        assertEquals(ItemValidator.Error.REQUIRED,
                ItemValidator.validate(null, "A", "Autre", "2027-01-01", 7, null, TODAY).errorOf(ItemValidator.Field.TYPE));
    }
}
