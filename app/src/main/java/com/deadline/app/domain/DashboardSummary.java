package com.deadline.app.domain;

import com.deadline.app.data.local.ExpirationItem;

import java.util.Collections;
import java.util.List;

/** Données du tableau de bord (US-12) : compteurs et listes courtes. */
public final class DashboardSummary {
    public final int total;
    public final int soonCount;
    public final int expiredCount;
    public final List<ExpirationItem> upcoming;   // prochaines échéances (non expirées), les plus proches d'abord
    public final List<ExpirationItem> expired;    // éléments expirés, le plus récemment expiré d'abord
    public final List<ExpirationItem> startNow;   // « À démarrer maintenant »

    DashboardSummary(int total, int soonCount, int expiredCount, List<ExpirationItem> upcoming,
                     List<ExpirationItem> expired, List<ExpirationItem> startNow) {
        this.total = total;
        this.soonCount = soonCount;
        this.expiredCount = expiredCount;
        this.upcoming = Collections.unmodifiableList(upcoming);
        this.expired = Collections.unmodifiableList(expired);
        this.startNow = Collections.unmodifiableList(startNow);
    }
}
