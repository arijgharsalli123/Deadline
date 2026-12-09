package com.deadline.app.data.auth;

public final class UserIdProviderRegistry {

    private static volatile UserIdProvider provider;

    private UserIdProviderRegistry() {
    }

    public static UserIdProvider get() {
        if (provider == null) {
            synchronized (UserIdProviderRegistry.class) {
                if (provider == null) {
                    provider = new FirebaseUserIdProvider();
                }
            }
        }
        return provider;
    }

    public static void set(UserIdProvider userIdProvider) {
        if (userIdProvider == null) {
            throw new IllegalArgumentException(
                    "UserIdProvider ne peut pas être null"
            );
        }

        synchronized (UserIdProviderRegistry.class) {
            provider = userIdProvider;
        }
    }
}