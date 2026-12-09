package com.deadline.app;

import android.app.Application;

import com.deadline.app.data.auth.UserIdProviderRegistry;

/** Application Robolectric avec un utilisateur isolé des comptes Firebase réels. */
public class TestApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        UserIdProviderRegistry.set(() -> "test-user");
    }
}