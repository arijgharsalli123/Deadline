package com.deadline.app.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Validation d'un élément (US-07, RM-01, RM-02, RM-05, RM-08, RM-09).
 * Logique pure : aucune classe Android, aucune heure, aucun fuseau (RM-05).
 */
public final class ItemValidator {

    public static final int NAME_MAX = 100;
    public static final int NOTES_MAX = 500;

    public enum Field { TYPE, NAME, CATEGORY, DATE, REMINDER, NOTES }

    public enum Error { REQUIRED, TOO_LONG, INVALID_DATE, UNKNOWN_VALUE }

    public enum Warning { EXPIRES_TODAY }

    /** Résultat : erreurs par champ et avertissements. La date parsée est fournie si elle est valide. */
    public static final class Result {
        private final Map<Field, Error> errors = new EnumMap<>(Field.class);
        private final Set<Warning> warnings = EnumSet.noneOf(Warning.class);
        private LocalDate expirationDate;

        public boolean isValid() { return errors.isEmpty(); }
        public Map<Field, Error> errors() { return errors; }
        public Error errorOf(Field f) { return errors.get(f); }
        public Set<Warning> warnings() { return warnings; }
        public boolean hasWarning(Warning w) { return warnings.contains(w); }
        public LocalDate expirationDate() { return expirationDate; }
    }

    // uuuu + STRICT : 2026-02-29 est refusée au lieu d'être corrigée en silence (RM-02).
    private static final DateTimeFormatter ISO_STRICT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    /** Lit une date AAAA-MM-JJ. Retourne null si elle est mal formée ou inexistante. */
    public static LocalDate parseDate(String text) {
        if (text == null) return null;
        try {
            return LocalDate.parse(text.trim(), ISO_STRICT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * @param type         DOCUMENT ou SUBSCRIPTION (null = non choisi)
     * @param name         nom saisi
     * @param category     catégorie choisie
     * @param dateText     date d'expiration au format AAAA-MM-JJ
     * @param reminderDays délai de rappel en jours
     * @param notes        notes facultatives (null accepté)
     * @param today        date du jour (injectée pour pouvoir tester)
     */
    public static Result validate(ItemType type, String name, String category, String dateText,
                                  int reminderDays, String notes, LocalDate today) {
        Result r = new Result();

        if (type == null) r.errors.put(Field.TYPE, Error.REQUIRED);

        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) r.errors.put(Field.NAME, Error.REQUIRED);          // RM-08
        else if (n.length() > NAME_MAX) r.errors.put(Field.NAME, Error.TOO_LONG);

        if (category == null || category.trim().isEmpty()) r.errors.put(Field.CATEGORY, Error.REQUIRED);
        else if (!Categories.ALL.contains(category)) r.errors.put(Field.CATEGORY, Error.UNKNOWN_VALUE); // RM-09

        if (dateText == null || dateText.trim().isEmpty()) {
            r.errors.put(Field.DATE, Error.REQUIRED);                       // RM-01
        } else {
            LocalDate d = parseDate(dateText);
            if (d == null) r.errors.put(Field.DATE, Error.INVALID_DATE);    // RM-02 : inexistante ou mal formée
            else {
                r.expirationDate = d;                                       // une date passée est acceptée (RM-02)
                if (d.equals(today)) r.warnings.add(Warning.EXPIRES_TODAY); // avertissement, pas une erreur
            }
        }

        if (!Categories.REMINDER_DAYS.contains(reminderDays)) r.errors.put(Field.REMINDER, Error.UNKNOWN_VALUE);

        if (notes != null && notes.length() > NOTES_MAX) r.errors.put(Field.NOTES, Error.TOO_LONG); // RM-08

        return r;
    }

    private ItemValidator() {}
}
