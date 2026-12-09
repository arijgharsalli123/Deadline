package com.deadline.app.ui.settings;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.data.auth.UserIdProviderRegistry;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.reminders.WorkManagerReminderPlanner;

public class SettingsViewModelFactory implements ViewModelProvider.Factory {

    private final Context context;

    public SettingsViewModelFactory(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LanguageViewModel.class)) {
            return (T) new LanguageViewModel(
                    AppDatabase.getInstance(context).settingsDao(),
                    new WorkManagerReminderPlanner(context),
                    UserIdProviderRegistry.get(),
                    AppDatabase.writeExecutor
            );
        }

        throw new IllegalArgumentException(
                "ViewModel inconnu : " + modelClass.getName()
        );
    }
}