package com.deadline.app.domain;

import java.util.Objects;

/**
 * Filtres et tri de la liste (US-20). Immuable. Un filtre null = « tous ».
 * nameContains est le point d'accroche de la recherche par nom d'Arij (US-22) : vide par défaut.
 */
public final class ItemListQuery {
    public final String category;        // une catégorie de RM-09, ou null
    public final ItemStatus status;      // un des quatre statuts, ou null
    public final boolean ascending;      // true = échéance la plus proche d'abord (défaut, F-24)
    public final String nameContains;    // "" = pas de recherche

    public ItemListQuery(String category, ItemStatus status, boolean ascending, String nameContains) {
        this.category = category;
        this.status = status;
        this.ascending = ascending;
        this.nameContains = nameContains == null ? "" : nameContains;
    }

    public static ItemListQuery defaults() { return new ItemListQuery(null, null, true, ""); }

    public ItemListQuery withCategory(String c) { return new ItemListQuery(c, status, ascending, nameContains); }
    public ItemListQuery withStatus(ItemStatus s) { return new ItemListQuery(category, s, ascending, nameContains); }
    public ItemListQuery withAscending(boolean a) { return new ItemListQuery(category, status, a, nameContains); }
    public ItemListQuery withNameContains(String n) { return new ItemListQuery(category, status, ascending, n); }

    /** Vrai si au moins un filtre est actif (le tri seul n'est pas un filtre). */
    public boolean hasFilter() { return category != null || status != null || !nameContains.trim().isEmpty(); }

    @Override public boolean equals(Object o) {
        if (!(o instanceof ItemListQuery)) return false;
        ItemListQuery q = (ItemListQuery) o;
        return Objects.equals(category, q.category) && status == q.status && ascending == q.ascending
                && nameContains.equals(q.nameContains);
    }

    @Override public int hashCode() { return Objects.hash(category, status, ascending, nameContains); }
}
