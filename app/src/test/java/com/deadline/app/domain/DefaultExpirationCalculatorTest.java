package com.deadline.app.domain;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import org.junit.Test;

public class DefaultExpirationCalculatorTest {
    private final ExpirationCalculator calc = new DefaultExpirationCalculator();
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    @Test public void past_date_is_expired() {
        assertEquals(-1, calc.daysLeft(TODAY.minusDays(1), TODAY));
        assertEquals(ItemStatus.EXPIRED, calc.statusOf(TODAY.minusDays(1), TODAY));
        assertEquals(ItemStatus.EXPIRED, calc.statusOf(TODAY.minusYears(3), TODAY));
    }
    @Test public void today_is_today() {
        assertEquals(0, calc.daysLeft(TODAY, TODAY));
        assertEquals(ItemStatus.TODAY, calc.statusOf(TODAY, TODAY));
    }
    @Test public void tomorrow_is_soon() {
        assertEquals(1, calc.daysLeft(TODAY.plusDays(1), TODAY));
        assertEquals(ItemStatus.SOON, calc.statusOf(TODAY.plusDays(1), TODAY));
    }
    @Test public void seven_days_is_soon() {
        assertEquals(7, calc.daysLeft(TODAY.plusDays(7), TODAY));
        assertEquals(ItemStatus.SOON, calc.statusOf(TODAY.plusDays(7), TODAY));
    }
    @Test public void thirty_is_soon_thirty_one_is_active() {
        assertEquals(ItemStatus.SOON, calc.statusOf(TODAY.plusDays(30), TODAY));
        assertEquals(ItemStatus.ACTIVE, calc.statusOf(TODAY.plusDays(31), TODAY));
    }
    @Test public void leap_year() {
        // 2028 est bissextile : du 28 février au 1er mars il y a 2 jours.
        assertEquals(2, calc.daysLeft(LocalDate.of(2028, 3, 1), LocalDate.of(2028, 2, 28)));
        // 2027 ne l'est pas : 1 jour.
        assertEquals(1, calc.daysLeft(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 2, 28)));
        assertEquals(366, calc.daysLeft(LocalDate.of(2029, 1, 1), LocalDate.of(2028, 1, 1)));
    }
    @Test public void end_of_month() {
        assertEquals(1, calc.daysLeft(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 30)));
        assertEquals(1, calc.daysLeft(LocalDate.of(2027, 1, 1), LocalDate.of(2026, 12, 31)));
        assertEquals(3, calc.daysLeft(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 4, 28)));
    }
    @Test public void year_change() {
        assertEquals(ItemStatus.SOON, calc.statusOf(LocalDate.of(2027, 1, 7), LocalDate.of(2026, 12, 20)));
    }
}
