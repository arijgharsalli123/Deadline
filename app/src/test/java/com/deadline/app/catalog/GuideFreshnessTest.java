package com.deadline.app.catalog;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import org.junit.Test;

public class GuideFreshnessTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    @Test public void recent() { assertEquals(GuideFreshness.State.VERIFIED_RECENT, GuideFreshness.of("2026-12-01", TODAY)); }
    @Test public void exactly_twelve_months_is_still_recent() { assertEquals(GuideFreshness.State.VERIFIED_RECENT, GuideFreshness.of("2025-12-08", TODAY)); }
    @Test public void one_day_over_twelve_months_is_old() { assertEquals(GuideFreshness.State.VERIFIED_OLD, GuideFreshness.of("2025-12-07", TODAY)); }
    @Test public void missing_date() {
        assertEquals(GuideFreshness.State.NOT_VERIFIED, GuideFreshness.of(null, TODAY));
        assertEquals(GuideFreshness.State.NOT_VERIFIED, GuideFreshness.of("  ", TODAY));
    }
    @Test public void unreadable_or_future_date() {
        assertEquals(GuideFreshness.State.NOT_VERIFIED, GuideFreshness.of("08/12/2026", TODAY));
        assertEquals(GuideFreshness.State.NOT_VERIFIED, GuideFreshness.of("2027-01-01", TODAY));
    }
}
