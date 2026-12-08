package com.deadline.app.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calcul des jours restants et du statut (US-11, F-20, F-21, RM-03 à RM-05).
 * Dates calendaires uniquement (LocalDate), la date du jour est passée en paramètre.
 */
public class DefaultExpirationCalculator implements ExpirationCalculator {

    /** Seuil « Bientôt » : 30 jours (valeur proposée par le cahier RM-04, « à valider »). */
    public static final int SOON_THRESHOLD_DAYS = 30;

    @Override
    public long daysLeft(LocalDate expiration, LocalDate today) {
        return ChronoUnit.DAYS.between(today, expiration);
    }

    @Override
    public ItemStatus statusOf(LocalDate expiration, LocalDate today) {
        long d = daysLeft(expiration, today);
        if (d < 0) return ItemStatus.EXPIRED;
        if (d == 0) return ItemStatus.TODAY;
        if (d <= SOON_THRESHOLD_DAYS) return ItemStatus.SOON;
        return ItemStatus.ACTIVE;
    }
}
