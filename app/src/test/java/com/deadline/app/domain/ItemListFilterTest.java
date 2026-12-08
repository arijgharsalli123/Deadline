package com.deadline.app.domain;

import static org.junit.Assert.*;

import com.deadline.app.data.local.ExpirationItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class ItemListFilterTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);
    private final ExpirationCalculator calc = new DefaultExpirationCalculator();

    private ExpirationItem item(String id, String title, String cat, int days) {
        ExpirationItem i = new ExpirationItem();
        i.id = id; i.title = title; i.category = cat; i.expirationDate = TODAY.plusDays(days);
        return i;
    }

    private List<ExpirationItem> data() {
        List<ExpirationItem> l = new ArrayList<>();
        l.add(item("a", "Passeport", "Identité", 200));     // ACTIVE
        l.add(item("b", "Assurance auto", "Assurance", 10)); // SOON
        l.add(item("c", "Vignette", "Véhicule", -5));       // EXPIRED
        l.add(item("d", "CIN", "Identité", 0));              // TODAY
        l.add(item("e", "Visite technique", "Véhicule", 15)); // SOON
        return l;
    }

    private String ids(List<ExpirationItem> l) { StringBuilder b = new StringBuilder(); for (ExpirationItem i : l) b.append(i.id); return b.toString(); }

    @Test public void default_is_all_sorted_closest_first() {
        assertEquals("cdbea", ids(ItemListFilter.apply(data(), ItemListQuery.defaults(), TODAY, calc)));
    }
    @Test public void reversed_sort() {
        assertEquals("aebdc", ids(ItemListFilter.apply(data(), ItemListQuery.defaults().withAscending(false), TODAY, calc)));
    }
    @Test public void one_category() {
        assertEquals("da", ids(ItemListFilter.apply(data(), ItemListQuery.defaults().withCategory("Identité"), TODAY, calc)));
    }
    @Test public void one_status() {
        assertEquals("be", ids(ItemListFilter.apply(data(), ItemListQuery.defaults().withStatus(ItemStatus.SOON), TODAY, calc)));
    }
    @Test public void category_and_status_combine() {
        ItemListQuery q = ItemListQuery.defaults().withCategory("Véhicule").withStatus(ItemStatus.SOON);
        assertEquals("e", ids(ItemListFilter.apply(data(), q, TODAY, calc)));
    }
    @Test public void combined_with_reverse() {
        ItemListQuery q = ItemListQuery.defaults().withCategory("Véhicule").withAscending(false);
        assertEquals("ec", ids(ItemListFilter.apply(data(), q, TODAY, calc)));
    }
    @Test public void no_match_gives_empty_list() {
        ItemListQuery q = ItemListQuery.defaults().withCategory("Santé");
        assertTrue(ItemListFilter.apply(data(), q, TODAY, calc).isEmpty());
        assertTrue(q.hasFilter());
    }
    @Test public void expired_and_today_statuses() {
        assertEquals("c", ids(ItemListFilter.apply(data(), ItemListQuery.defaults().withStatus(ItemStatus.EXPIRED), TODAY, calc)));
        assertEquals("d", ids(ItemListFilter.apply(data(), ItemListQuery.defaults().withStatus(ItemStatus.TODAY), TODAY, calc)));
    }
    @Test public void name_hook_for_search_ignores_case_and_accents() {
        assertEquals("d", ids(ItemListFilter.apply(data(), ItemListQuery.defaults().withNameContains("cin"), TODAY, calc)));
        assertEquals("a", ids(ItemListFilter.apply(data(), ItemListQuery.defaults().withNameContains("PASSEPORT"), TODAY, calc)));
    }
    @Test public void sort_is_stable_for_equal_dates() {
        List<ExpirationItem> l = new ArrayList<>();
        l.add(item("x", "A", "Autre", 5)); l.add(item("y", "B", "Autre", 5));
        assertEquals("xy", ids(ItemListFilter.apply(l, ItemListQuery.defaults(), TODAY, calc)));
        assertEquals("xy", ids(ItemListFilter.apply(l, ItemListQuery.defaults().withAscending(false), TODAY, calc)));
    }
    @Test public void sort_alone_is_not_a_filter() {
        assertFalse(ItemListQuery.defaults().withAscending(false).hasFilter());
    }
    @Test public void empty_input() {
        assertTrue(ItemListFilter.apply(new ArrayList<>(), ItemListQuery.defaults(), TODAY, calc).isEmpty());
    }
}
