package com.deadline.app.catalog;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class CatalogSearchTest {
    private final List<DocumentType> all = Arrays.asList(
            new DocumentType("permis", "Permis de conduire", "رخصة السياقة", "Véhicule", 14, 14, null, null),
            new DocumentType("visa", "Visa", null, "Identité", 30, 30, null, null),
            new DocumentType("sejour", "Carte de séjour", "بطاقة الإقامة", "Identité", 30, 45, null, null));

    @Test public void empty_query_returns_all() { assertEquals(3, CatalogSearch.filter(all, "  ").size()); }
    @Test public void ignores_case_and_accents() {
        assertEquals("sejour", CatalogSearch.filter(all, "SEJOUR").get(0).code);
        assertEquals("sejour", CatalogSearch.filter(all, "séjour").get(0).code);
    }
    @Test public void finds_arabic() { assertEquals("permis", CatalogSearch.filter(all, "رخصة").get(0).code); }
    @Test public void no_match_returns_empty() { assertTrue(CatalogSearch.filter(all, "zzz").isEmpty()); }
    @Test public void null_query_returns_all() { assertEquals(3, CatalogSearch.filter(all, null).size()); }
}
