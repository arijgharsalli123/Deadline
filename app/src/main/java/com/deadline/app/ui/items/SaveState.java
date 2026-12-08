package com.deadline.app.ui.items;

import com.deadline.app.domain.ItemValidator;

/** Etat de l'enregistrement (US-07.5) : chargement, succès, erreur de champ, erreur de stockage. */
public final class SaveState {
    public enum Kind { IDLE, LOADING, SUCCESS, FIELD_ERRORS, STORAGE_ERROR }

    public final Kind kind;
    public final ItemValidator.Result validation; // pour FIELD_ERRORS, et l'avertissement de SUCCESS
    private SaveState(Kind k, ItemValidator.Result v) { kind = k; validation = v; }

    public static SaveState idle() { return new SaveState(Kind.IDLE, null); }
    public static SaveState loading() { return new SaveState(Kind.LOADING, null); }
    public static SaveState success(ItemValidator.Result v) { return new SaveState(Kind.SUCCESS, v); }
    public static SaveState fieldErrors(ItemValidator.Result v) { return new SaveState(Kind.FIELD_ERRORS, v); }
    public static SaveState storageError() { return new SaveState(Kind.STORAGE_ERROR, null); }
}
