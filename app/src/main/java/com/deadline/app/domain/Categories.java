package com.deadline.app.domain;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Catégories prédéfinies (RM-09) et délais de rappel proposés (US-07). Aucune classe Android. */
public final class Categories {
    private Categories() {}

    public static final List<String> ALL = Collections.unmodifiableList(Arrays.asList(
            "Identité", "Véhicule", "Assurance", "Santé",
            "Études", "Travail et contrats", "Abonnement", "Autre"));

    /** Délais proposés par le guide (US-07) : 1, 3, 7, 14, 30 jours. */
    public static final List<Integer> REMINDER_DAYS = Collections.unmodifiableList(
            Arrays.asList(1, 3, 7, 14, 30));

    public static final int DEFAULT_REMINDER_DAYS = 7;
}
