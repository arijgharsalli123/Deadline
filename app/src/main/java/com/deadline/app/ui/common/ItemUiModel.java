package com.deadline.app.ui.common;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.domain.ExpirationCalculator;
import com.deadline.app.domain.ItemStatus;

import java.time.LocalDate;

/** Modèle d'affichage d'une ligne : le statut est calculé ici, jamais stocké (RM-03, guide 11.5). */
public final class ItemUiModel {
    public final String id;
    public final String title;
    public final String category;
    public final LocalDate expirationDate;
    public final long daysLeft;
    public final ItemStatus status;

    private ItemUiModel(String id, String title, String category, LocalDate date, long days, ItemStatus status) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.expirationDate = date;
        this.daysLeft = days;
        this.status = status;
    }

    public static ItemUiModel from(ExpirationItem i, ExpirationCalculator calc, LocalDate today) {
        return new ItemUiModel(i.id, i.title, i.category, i.expirationDate,
                calc.daysLeft(i.expirationDate, today), calc.statusOf(i.expirationDate, today));
    }

    @Override public boolean equals(Object o) {
        if (!(o instanceof ItemUiModel)) return false;
        ItemUiModel m = (ItemUiModel) o;
        return id.equals(m.id) && title.equals(m.title) && category.equals(m.category)
                && expirationDate.equals(m.expirationDate) && daysLeft == m.daysLeft && status == m.status;
    }

    @Override public int hashCode() { return id.hashCode() * 31 + (int) daysLeft; }
}
