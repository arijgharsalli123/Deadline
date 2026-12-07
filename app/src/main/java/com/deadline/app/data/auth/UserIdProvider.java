package com.deadline.app.data.auth;

public interface UserIdProvider {
    /** Retourne l'identifiant de l'utilisateur connecté, ou null s'il n'y en a pas. */
    String getCurrentUserId();
}