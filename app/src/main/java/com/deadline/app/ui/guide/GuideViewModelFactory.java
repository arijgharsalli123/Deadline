package com.deadline.app.ui.guide;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.data.auth.UserIdProviderRegistry;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.repository.ItemRepositoryImpl;
import com.deadline.app.reminders.WorkManagerReminderPlanner;

public class GuideViewModelFactory implements ViewModelProvider.Factory {

    private final Context context;

    public GuideViewModelFactory(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        AppDatabase db = AppDatabase.getInstance(context);

        if (modelClass.isAssignableFrom(GuideViewModel.class)) {
            return (T) new GuideViewModel(
                    new ItemRepositoryImpl(
                            db.itemDao(),
                            UserIdProviderRegistry.get(),
                            AppDatabase.writeExecutor
                    )
            );
        }

        if (modelClass.isAssignableFrom(ChecklistViewModel.class)) {
            return (T) new ChecklistViewModel(
                    db.checklistDao(),
                    new ItemRepositoryImpl(
                            db.itemDao(),
                            UserIdProviderRegistry.get(),
                            AppDatabase.writeExecutor
                    ),
                    new WorkManagerReminderPlanner(context),
                    AppDatabase.writeExecutor
            );
        }

        throw new IllegalArgumentException(
                "ViewModel inconnu : " + modelClass.getName()
        );
    }
}