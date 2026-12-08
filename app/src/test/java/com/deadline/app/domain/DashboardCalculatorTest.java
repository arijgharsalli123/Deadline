package com.deadline.app.domain;

import static org.junit.Assert.*;

import com.deadline.app.data.local.ExpirationItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class DashboardCalculatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);
    private final ExpirationCalculator calc = new DefaultExpirationCalculator();

    private ExpirationItem item(String id, int daysFromToday, Integer lead, boolean started) {
        ExpirationItem i = new ExpirationItem();
        i.id = id;
        i.expirationDate = TODAY.plusDays(daysFromToday);
        i.startLeadDays = lead;
        i.renewalStarted = started;
        return i;
    }

    @Test public void no_items_gives_empty_summary() {
        DashboardSummary s = DashboardCalculator.compute(Collections.emptyList(), TODAY, calc);
        assertEquals(0, s.total);
        assertEquals(0, s.soonCount);
        assertEquals(0, s.expiredCount);
        assertTrue(s.upcoming.isEmpty() && s.expired.isEmpty() && s.startNow.isEmpty());
    }

    @Test public void single_item_is_counted() {
        DashboardSummary s = DashboardCalculator.compute(Collections.singletonList(item("a", 90, null, false)), TODAY, calc);
        assertEquals(1, s.total);
        assertEquals(0, s.soonCount);
        assertEquals(1, s.upcoming.size());
    }

    @Test public void item_expiring_today_is_upcoming_not_expired_and_not_counted_as_soon() {
        DashboardSummary s = DashboardCalculator.compute(Collections.singletonList(item("t", 0, null, false)), TODAY, calc);
        assertEquals(0, s.expiredCount);
        assertEquals(0, s.soonCount);
        assertEquals("t", s.upcoming.get(0).id);
    }

    @Test public void counters_and_ordering() {
        List<ExpirationItem> l = new ArrayList<>();
        l.add(item("exp1", -10, null, false));
        l.add(item("exp2", -2, null, false));
        l.add(item("soon", 12, null, false));
        l.add(item("soon2", 3, null, false));
        l.add(item("act", 100, null, false));
        DashboardSummary s = DashboardCalculator.compute(l, TODAY, calc);
        assertEquals(5, s.total);
        assertEquals(2, s.soonCount);
        assertEquals(2, s.expiredCount);
        assertEquals("exp2", s.expired.get(0).id);       // le plus récemment expiré d'abord
        assertEquals("soon2", s.upcoming.get(0).id);      // le plus proche d'abord
        assertEquals("act", s.upcoming.get(2).id);
    }

    @Test public void lists_are_limited() {
        List<ExpirationItem> l = new ArrayList<>();
        for (int k = 1; k <= 9; k++) l.add(item("u" + k, k, null, false));
        for (int k = 1; k <= 9; k++) l.add(item("e" + k, -k, null, false));
        DashboardSummary s = DashboardCalculator.compute(l, TODAY, calc);
        assertEquals(DashboardCalculator.LIST_LIMIT, s.upcoming.size());
        assertEquals(DashboardCalculator.LIST_LIMIT, s.expired.size());
        assertEquals(9, s.expiredCount);   // le compteur n'est pas limité
    }

    @Test public void start_now_rule() {
        // délai de démarrage 30 j, échéance dans 20 j : à démarrer
        assertTrue(DashboardCalculator.shouldStartNow(item("a", 20, 30, false), TODAY));
        // exactement le jour limite : à démarrer
        assertTrue(DashboardCalculator.shouldStartNow(item("b", 30, 30, false), TODAY));
        // pas encore atteint
        assertFalse(DashboardCalculator.shouldStartNow(item("c", 31, 30, false), TODAY));
        // démarche déjà entamée
        assertFalse(DashboardCalculator.shouldStartNow(item("d", 20, 30, true), TODAY));
        // pas de délai renseigné
        assertFalse(DashboardCalculator.shouldStartNow(item("e", 20, null, false), TODAY));
        // déjà expiré : exclu (décision à confirmer)
        assertFalse(DashboardCalculator.shouldStartNow(item("f", -1, 30, false), TODAY));
        // expire aujourd'hui : inclus
        assertTrue(DashboardCalculator.shouldStartNow(item("g", 0, 30, false), TODAY));
    }

    @Test public void start_now_list_in_summary() {
        List<ExpirationItem> l = new ArrayList<>();
        l.add(item("a", 20, 30, false));
        l.add(item("b", 20, 30, true));
        DashboardSummary s = DashboardCalculator.compute(l, TODAY, calc);
        assertEquals(1, s.startNow.size());
        assertEquals("a", s.startNow.get(0).id);
    }

    @Test public void phone_date_change_is_picked_up_by_passing_a_new_today() {
        List<ExpirationItem> l = Collections.singletonList(item("a", 5, null, false));
        assertEquals(0, DashboardCalculator.compute(l, TODAY, calc).expiredCount);
        assertEquals(1, DashboardCalculator.compute(l, TODAY.plusDays(10), calc).expiredCount);
    }
}
