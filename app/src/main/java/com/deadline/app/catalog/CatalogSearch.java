package com.deadline.app.catalog;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Recherche dans la liste des types : sans casse, sans accents, nom français ou arabe (US-13). */
public final class CatalogSearch {
    private CatalogSearch() {}

    public static List<DocumentType> filter(List<DocumentType> all, String query) {
        String q = normalize(query);
        if (q.isEmpty()) return new ArrayList<>(all);
        List<DocumentType> r = new ArrayList<>();
        for (DocumentType t : all) {
            if (normalize(t.nameFr).contains(q) || normalize(t.nameAr).contains(q)) r.add(t);
        }
        return r;
    }

    static String normalize(String s) {
        if (s == null) return "";
        String d = Normalizer.normalize(s.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return d.toLowerCase(Locale.ROOT);
    }
}
