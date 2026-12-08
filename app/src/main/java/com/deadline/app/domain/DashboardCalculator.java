package com.deadline.app.domain;

import com.deadline.app.data.local.ExpirationItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Calcule le tableau de bord (US-12, F-22) à partir des éléments déjà filtrés par userId.
 * Aucune classe Android. Le statut est calculé ici, jamais lu dans la base (RM-03).
 */
public final class DashboardCalculator {
    private DashboardCalculator() {}

    /** « Listes courtes » (guide 12.1) : 5 éléments au maximum par liste. Choix de l'équipe à confirmer. */
    public static final int LIST_LIMIT = 5;

    public static DashboardSummary compute(List<ExpirationItem> items, LocalDate today,
                                           ExpirationCalculator calc) {
        int soon = 0;
        List<ExpirationItem> upcoming = new ArrayList<>();
        List<ExpirationItem> expired = new ArrayList<>();
        List<ExpirationItem> startNow = new ArrayList<>();

        for (ExpirationItem i : items) {
            ItemStatus s = calc.statusOf(i.expirationDate, today);
            if (s == ItemStatus.EXPIRED) {
                expired.add(i);
            } else {
                upcoming.add(i);
                if (s == ItemStatus.SOON) soon++;
                if (shouldStartNow(i, today)) startNow.add(i);
            }
        }
        Comparator<ExpirationItem> byDate = Comparator.comparing(i -> i.expirationDate);
        upcoming.sort(byDate);
        expired.sort(byDate.reversed());
        startNow.sort(byDate);
        return new DashboardSummary(items.size(), soon, expired.size(),
                limit(upcoming), limit(expired), startNow);
    }

    /**
     * « A démarrer maintenant » (guide 12.3) : délai de démarrage renseigné, date d'expiration moins ce délai
     * atteinte, démarche non entamée. Les éléments déjà expirés sont exclus : DECISION A CONFIRMER avec Arij.
     */
    public static boolean shouldStartNow(ExpirationItem i, LocalDate today) {
        if (i.startLeadDays == null || i.renewalStarted) return false;
        if (i.expirationDate.isBefore(today)) return false;
        return !today.isBefore(i.expirationDate.minusDays(i.startLeadDays));
    }

    private static List<ExpirationItem> limit(List<ExpirationItem> l) {
        return new ArrayList<>(l.subList(0, Math.min(LIST_LIMIT, l.size())));
    }
}
