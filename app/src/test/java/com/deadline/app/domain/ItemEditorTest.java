package com.deadline.app.domain;

import static org.junit.Assert.*;

import com.deadline.app.data.local.ExpirationItem;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.Test;

public class ItemEditorTest {
    private static final Instant NOW = Instant.parse("2026-12-08T12:00:00Z");

    private ExpirationItem base() {
        ExpirationItem i = new ExpirationItem();
        i.id = "id-1";
        i.userId = "user-A";
        i.type = "DOCUMENT";
        i.title = "Passeport";
        i.category = "Identité";
        i.expirationDate = LocalDate.of(2027, 5, 1);
        i.reminderDays = 7;
        i.renewalStarted = true;
        i.documentTypeId = "passeport";
        i.startLeadDays = 30;
        i.createdAt = "2026-12-01T10:00:00Z";
        i.updatedAt = "2026-12-01T10:00:00Z";
        return i;
    }

    @Test public void name_change_keeps_renewal_started_and_updates_timestamp() {
        ExpirationItem e = ItemEditor.apply(base(), ItemType.DOCUMENT, " Passeport Malek ", "Identité",
                LocalDate.of(2027, 5, 1), 7, null, NOW);
        assertTrue(e.renewalStarted);
        assertEquals("Passeport Malek", e.title);
        assertEquals("2026-12-08T12:00:00Z", e.updatedAt);
        assertEquals("2026-12-01T10:00:00Z", e.createdAt);
    }

    @Test public void date_change_resets_renewal_started() {
        ExpirationItem e = ItemEditor.apply(base(), ItemType.DOCUMENT, "Passeport", "Identité",
                LocalDate.of(2028, 5, 1), 7, null, NOW);
        assertFalse(e.renewalStarted);
        assertEquals(LocalDate.of(2028, 5, 1), e.expirationDate);
    }

    @Test public void id_owner_and_untouched_fields_are_kept() {
        ExpirationItem e = ItemEditor.apply(base(), ItemType.SUBSCRIPTION, "X", "Abonnement",
                LocalDate.of(2027, 5, 1), 3, "n", NOW);
        assertEquals("id-1", e.id);
        assertEquals("user-A", e.userId);
        assertEquals("passeport", e.documentTypeId);
        assertEquals(Integer.valueOf(30), e.startLeadDays);
        assertEquals("SUBSCRIPTION", e.type);
        assertEquals("n", e.notes);
        assertEquals(3, e.reminderDays);
    }

    @Test public void original_is_not_modified() {
        ExpirationItem o = base();
        ItemEditor.apply(o, ItemType.DOCUMENT, "Autre nom", "Autre", LocalDate.of(2030, 1, 1), 1, "x", NOW);
        assertEquals("Passeport", o.title);
        assertTrue(o.renewalStarted);
        assertEquals(LocalDate.of(2027, 5, 1), o.expirationDate);
    }

    @Test public void empty_notes_become_null() {
        assertNull(ItemEditor.apply(base(), ItemType.DOCUMENT, "A", "Autre",
                LocalDate.of(2027, 5, 1), 7, "", NOW).notes);
    }
}
