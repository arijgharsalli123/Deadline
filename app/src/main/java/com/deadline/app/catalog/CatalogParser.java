package com.deadline.app.catalog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lit documents_tn.json (schéma 10.2). Règles :
 * - JSON invalide ou racine sans liste "types" : CatalogFormatException.
 * - Un type sans code, nameFr ou category est ignoré (compté dans skipped), les autres restent utilisables.
 * - defaultReminderDays absent ou invalide : 7. startLeadDays, validityYears, guide : null si absents ou null.
 * Aucune classe Android.
 */
public final class CatalogParser {
    private CatalogParser() {}

    public static final int FALLBACK_REMINDER_DAYS = 7;

    public static final class Parsed {
        public final List<DocumentType> types;
        public final int skipped;
        Parsed(List<DocumentType> types, int skipped) { this.types = Collections.unmodifiableList(types); this.skipped = skipped; }
    }

    @SuppressWarnings("unchecked")
    public static Parsed parse(String json) throws CatalogFormatException {
        Object root = MiniJson.parse(json);
        Object list = root instanceof Map ? ((Map<String, Object>) root).get("types") : root;
        if (!(list instanceof List)) throw new CatalogFormatException("liste \"types\" absente");
        List<DocumentType> out = new ArrayList<>();
        Set<String> codes = new HashSet<>();
        int skipped = 0;
        for (Object o : (List<Object>) list) {
            DocumentType t = o instanceof Map ? type((Map<String, Object>) o) : null;
            if (t == null || !codes.add(t.code)) { skipped++; continue; }
            out.add(t);
        }
        return new Parsed(out, skipped);
    }

    @SuppressWarnings("unchecked")
    private static DocumentType type(Map<String, Object> m) {
        String code = str(m.get("code")), fr = str(m.get("nameFr")), cat = str(m.get("category"));
        if (code == null || fr == null || cat == null) return null;
        Integer remind = integer(m.get("defaultReminderDays"));
        Object g = m.get("guide");
        return new DocumentType(code, fr, str(m.get("nameAr")), cat,
                remind != null && remind > 0 ? remind : FALLBACK_REMINDER_DAYS,
                integer(m.get("startLeadDays")), integer(m.get("validityYears")),
                g instanceof Map ? guide((Map<String, Object>) g) : null);
    }

    private static RenewalGuide guide(Map<String, Object> g) {
        return new RenewalGuide(strings(g.get("requiredDocs")), strings(g.get("steps")), str(g.get("where")),
                str(g.get("costNote")), str(g.get("durationNote")), str(g.get("officialUrl")), str(g.get("verifiedAt")));
    }

    private static String str(Object o) {
        if (!(o instanceof String)) return null;
        String s = ((String) o).trim();
        return s.isEmpty() ? null : s;
    }

    private static Integer integer(Object o) {
        if (!(o instanceof Double)) return null;
        double d = (Double) o;
        return d == Math.rint(d) ? Integer.valueOf((int) d) : null;
    }

    @SuppressWarnings("unchecked")
    private static List<String> strings(Object o) {
        List<String> r = new ArrayList<>();
        if (o instanceof List) for (Object x : (List<Object>) o) { String s = str(x); if (s != null) r.add(s); }
        return r;
    }
}
