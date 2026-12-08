package com.deadline.app.domain;

import com.deadline.app.data.local.ExpirationItem;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Applique filtres et tri (US-20, F-23, F-24) en mémoire. Aucune classe Android. */
public final class ItemListFilter {
    private ItemListFilter() {}

    public static List<ExpirationItem> apply(List<ExpirationItem> items, ItemListQuery q, LocalDate today,
                                             ExpirationCalculator calc) {
        String needle = normalize(q.nameContains);
        List<ExpirationItem> out = new ArrayList<>();
        for (ExpirationItem i : items) {
            if (q.category != null && !q.category.equals(i.category)) continue;
            if (q.status != null && calc.statusOf(i.expirationDate, today) != q.status) continue;
            if (!needle.isEmpty() && !normalize(i.title).contains(needle)) continue;
            out.add(i);
        }
        // Tri stable : à date égale, l'ordre d'origine est conservé dans les deux sens.
        Comparator<ExpirationItem> byDate = Comparator.comparing(i -> i.expirationDate);
        out.sort(q.ascending ? byDate : byDate.reversed());
        return out;
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
