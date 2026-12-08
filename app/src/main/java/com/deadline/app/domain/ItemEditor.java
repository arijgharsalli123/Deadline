package com.deadline.app.domain;

import com.deadline.app.data.local.ExpirationItem;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Règles de modification d'un élément (US-09), sans classe Android :
 * updatedAt mis à jour ; id, userId, createdAt et les champs non édités sont conservés ;
 * si la date d'expiration change, renewalStarted est remis à false (RM-14).
 * Les validations (ItemValidator) sont faites par l'appelant avant.
 */
public final class ItemEditor {
    private ItemEditor() {}

    public static ExpirationItem apply(ExpirationItem original, ItemType type, String name,
                                       String category, LocalDate newDate, int reminderDays,
                                       String notes, Instant now) {
        ExpirationItem e = copy(original);
        e.type = type.name();
        e.title = name.trim();
        e.category = category;
        e.expirationDate = newDate;
        e.notes = notes == null || notes.isEmpty() ? null : notes;
        e.reminderDays = reminderDays;
        e.updatedAt = now.toString();
        if (!newDate.equals(original.expirationDate)) {
            e.renewalStarted = false;
        }
        return e;
    }

    /** Copie de tous les champs de l'entité : l'objet reçu de Room n'est jamais modifié sur place. */
    static ExpirationItem copy(ExpirationItem o) {
        ExpirationItem c = new ExpirationItem();
        c.id = o.id;
        c.userId = o.userId;
        c.type = o.type;
        c.documentTypeId = o.documentTypeId;
        c.title = o.title;
        c.category = o.category;
        c.expirationDate = o.expirationDate;
        c.issueDate = o.issueDate;
        c.notes = o.notes;
        c.reminderDays = o.reminderDays;
        c.startLeadDays = o.startLeadDays;
        c.renewalStarted = o.renewalStarted;
        c.price = o.price;
        c.billingCycle = o.billingCycle;
        c.createdAt = o.createdAt;
        c.updatedAt = o.updatedAt;
        return c;
    }
}
