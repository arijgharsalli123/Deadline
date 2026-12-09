package com.deadline.app.data.auth;

/**
 * Fournit la source de l'identifiant utilisateur.
 * Par défaut, l'application utilise Firebase.
 */
public final class UserIdProviderRegistry {

    private static volatile UserIdProvider provider =
            () -> new AuthRepository().getCurrentUserId();

    private UserIdProviderRegistry() {}

    public static UserIdProvider get() {
        return provider;
    }

    public static void set(UserIdProvider userIdProvider) {
        if (userIdProvider == null) {
            throw new IllegalArgumentException("UserIdProvider obligatoire");
        }
        provider = userIdProvider;
    }
}