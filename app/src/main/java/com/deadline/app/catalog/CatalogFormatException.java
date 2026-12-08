package com.deadline.app.catalog;

/** Le fichier du catalogue est illisible (JSON invalide ou structure inattendue). */
public class CatalogFormatException extends Exception {
    public CatalogFormatException(String message) { super(message); }
}
