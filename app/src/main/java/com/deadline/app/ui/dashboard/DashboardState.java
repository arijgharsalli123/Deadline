package com.deadline.app.ui.dashboard;

import com.deadline.app.ui.common.ItemUiModel;

import java.util.List;

/** Etat affiché par le tableau de bord (US-12). */
public final class DashboardState {
    public final int total, soonCount, expiredCount;
    public final List<ItemUiModel> upcoming, expired, startNow;

    public DashboardState(int total, int soonCount, int expiredCount, List<ItemUiModel> upcoming,
                          List<ItemUiModel> expired, List<ItemUiModel> startNow) {
        this.total = total; this.soonCount = soonCount; this.expiredCount = expiredCount;
        this.upcoming = upcoming; this.expired = expired; this.startNow = startNow;
    }
}
