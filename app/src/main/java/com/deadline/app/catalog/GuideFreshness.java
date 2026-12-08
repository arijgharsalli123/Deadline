package com.deadline.app.catalog;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Fraîcheur d'une fiche (RM-15) : avertissement renforcé si non vérifiée ou vérifiée il y a plus de 12 mois. */
public final class GuideFreshness {
    private GuideFreshness() {}

    public enum State { VERIFIED_RECENT, VERIFIED_OLD, NOT_VERIFIED }

    public static final int MAX_MONTHS = 12;

    /** verifiedAt : AAAA-MM-JJ. Absent, vide, illisible ou dans le futur : NOT_VERIFIED. */
    public static State of(String verifiedAt, LocalDate today) {
        if (verifiedAt == null || verifiedAt.trim().isEmpty()) return State.NOT_VERIFIED;
        LocalDate d;
        try { d = LocalDate.parse(verifiedAt.trim()); } catch (DateTimeParseException e) { return State.NOT_VERIFIED; }
        if (d.isAfter(today)) return State.NOT_VERIFIED;
        return d.plusMonths(MAX_MONTHS).isBefore(today) ? State.VERIFIED_OLD : State.VERIFIED_RECENT;
    }
}
