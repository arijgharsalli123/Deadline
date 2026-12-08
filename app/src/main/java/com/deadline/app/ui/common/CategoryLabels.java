package com.deadline.app.ui.common;

import android.content.Context;

import com.deadline.app.R;

/**
 * Libellé affiché d'une catégorie (RM-09). La base garde le nom français comme identifiant ;
 * l'écran affiche le texte de la langue courante. Une catégorie inconnue est affichée telle quelle.
 */
public final class CategoryLabels {
    private CategoryLabels() {}

    public static String label(Context c, String stored) {
        if (stored == null) return "";
        switch (stored) {
            case "Identité": return c.getString(R.string.category_identite);
            case "Véhicule": return c.getString(R.string.category_vehicule);
            case "Assurance": return c.getString(R.string.category_assurance);
            case "Santé": return c.getString(R.string.category_sante);
            case "Études": return c.getString(R.string.category_etudes);
            case "Travail et contrats": return c.getString(R.string.category_travail);
            case "Abonnement": return c.getString(R.string.category_abonnement);
            case "Autre": return c.getString(R.string.category_autre);
            default: return stored;
        }
    }
}
