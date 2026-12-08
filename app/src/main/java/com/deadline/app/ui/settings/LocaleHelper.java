package com.deadline.app.ui.settings;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.deadline.app.domain.Languages;

/**
 * Change la langue de l'application sans réinstaller (F-68). Sur Android 13+ c'est le réglage système par application ;
 * avant, AppCompat le conserve grâce au service AppLocalesMetadataHolderService du manifeste.
 * A appeler sur le thread principal : l'activité est recréée.
 */
public final class LocaleHelper {
    private LocaleHelper() {}

    public static void apply(String code) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(Languages.normalize(code)));
    }

    /** Langue courante de l'application ("fr" si aucune n'a été choisie). */
    public static String current() {
        LocaleListCompat l = AppCompatDelegate.getApplicationLocales();
        return l.isEmpty() ? Languages.FRENCH : Languages.normalize(l.get(0).getLanguage());
    }
}
