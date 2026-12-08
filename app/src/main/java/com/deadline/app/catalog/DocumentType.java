package com.deadline.app.catalog;

/** Un type du catalogue (schéma 10.2). Lecture seule (RM-11). */
public final class DocumentType {
    public final String code;
    public final String nameFr;
    public final String nameAr;               // peut être vide : on retombe sur le français
    public final String category;
    public final int defaultReminderDays;
    public final Integer startLeadDays;       // null = pas de délai de démarrage conseillé
    public final Integer validityYears;       // null = non vérifié
    public final RenewalGuide guide;          // null = pas de fiche

    public DocumentType(String code, String nameFr, String nameAr, String category, int defaultReminderDays,
                        Integer startLeadDays, Integer validityYears, RenewalGuide guide) {
        this.code = code; this.nameFr = nameFr; this.nameAr = nameAr; this.category = category;
        this.defaultReminderDays = defaultReminderDays; this.startLeadDays = startLeadDays;
        this.validityYears = validityYears; this.guide = guide;
    }

    /** Nom selon la langue de l'interface ("ar" ou autre). */
    public String nameFor(String language) {
        if ("ar".equals(language) && nameAr != null && !nameAr.isEmpty()) return nameAr;
        return nameFr;
    }
}
