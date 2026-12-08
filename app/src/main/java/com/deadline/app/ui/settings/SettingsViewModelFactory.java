package com.deadline.app.ui.settings;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.data.auth.UserIdProvider;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.reminders.NoOpReminderPlanner;

/** TEMPORAIRE : identifiant de test et NoOpReminderPlanner jusqu'à US-05 et US-14. */
public class SettingsViewModelFactory implements ViewModelProvider.Factory {
    private static final UserIdProvider TEST_USER = () -> "test-user";
    private final Context context;

    public SettingsViewModelFactory(Context context) { this.context = context.getApplicationContext(); }

    @NonNull @Override @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LanguageViewModel.class)) {
            return (T) new LanguageViewModel(AppDatabase.getInstance(context).settingsDao(),
                    new NoOpReminderPlanner(), TEST_USER.getCurrentUserId(), AppDatabase.writeExecutor);
        }
        throw new IllegalArgumentException("ViewModel inconnu : " + modelClass.getName());
    }
}
