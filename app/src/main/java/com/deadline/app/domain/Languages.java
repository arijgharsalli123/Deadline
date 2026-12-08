package com.deadline.app.domain;

/** Langues prises en charge (F-68) : français (défaut) et arabe. Aucune classe Android. */
public final class Languages {
    private Languages() {}

    public static final String FRENCH = "fr";
    public static final String ARABIC = "ar";

    /** Toute valeur inconnue ou vide retombe sur le français. */
    public static String normalize(String code) {
        if (code == null) return FRENCH;
        String c = code.trim().toLowerCase(java.util.Locale.ROOT);
        if (c.startsWith(ARABIC)) return ARABIC;
        return FRENCH;
    }

    public static boolean isRtl(String code) { return ARABIC.equals(normalize(code)); }
}
