package com.deadline.app.catalog;

import java.util.Collections;
import java.util.List;

/** Fiche de renouvellement (schéma 10.2, rédigée par Arij en US-27). Tous les champs peuvent être vides. */
public final class RenewalGuide {
    public final List<String> requiredDocs;
    public final List<String> steps;
    public final String where, costNote, durationNote, officialUrl;
    public final String verifiedAt;   // AAAA-MM-JJ ; une fiche sans date n'est pas publiée (US-27)

    public RenewalGuide(List<String> requiredDocs, List<String> steps, String where, String costNote,
                        String durationNote, String officialUrl, String verifiedAt) {
        this.requiredDocs = requiredDocs == null ? Collections.<String>emptyList() : Collections.unmodifiableList(requiredDocs);
        this.steps = steps == null ? Collections.<String>emptyList() : Collections.unmodifiableList(steps);
        this.where = where; this.costNote = costNote; this.durationNote = durationNote;
        this.officialUrl = officialUrl; this.verifiedAt = verifiedAt;
    }
}
