package com.deadline.app.ui.guide;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.data.auth.UserIdProvider;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.repository.ItemRepositoryImpl;
import com.deadline.app.reminders.NoOpReminderPlanner;

/** TEMPORAIRE : identifiant de test comme ItemViewModelFactory (US-07) jusqu'à la fin de US-05. */
public class GuideViewModelFactory implements ViewModelProvider.Factory {
    private static final UserIdProvider TEST_USER = () -> "test-user";
    private final Context context;

    public GuideViewModelFactory(Context context) { this.context = context.getApplicationContext(); }

    @NonNull @Override @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(GuideViewModel.class)) {
            return (T) new GuideViewModel(new ItemRepositoryImpl(
                    AppDatabase.getInstance(context).itemDao(), TEST_USER, AppDatabase.writeExecutor));
        }
        if (modelClass.isAssignableFrom(ChecklistViewModel.class)) {
            AppDatabase db = AppDatabase.getInstance(context);
            return (T) new ChecklistViewModel(db.checklistDao(),
                    new ItemRepositoryImpl(db.itemDao(), TEST_USER, AppDatabase.writeExecutor),
                    new NoOpReminderPlanner(), TEST_USER.getCurrentUserId(), AppDatabase.writeExecutor);
        }
        throw new IllegalArgumentException("ViewModel inconnu : " + modelClass.getName());
    }
}
