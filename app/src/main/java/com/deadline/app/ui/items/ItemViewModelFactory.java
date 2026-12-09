package com.deadline.app.ui.items;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.data.auth.UserIdProviderRegistry;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.data.repository.ItemRepositoryImpl;
import com.deadline.app.reminders.ReminderPlanner;
import com.deadline.app.reminders.WorkManagerReminderPlanner;

/** Fabrique des ViewModel des écrans d'éléments (US-07, US-09). */
public class ItemViewModelFactory implements ViewModelProvider.Factory {

    private final ItemRepository repository;
    private final ReminderPlanner reminderPlanner;

    public ItemViewModelFactory(Context context) {
        this.repository = new ItemRepositoryImpl(
                AppDatabase.getInstance(context).itemDao(),
                UserIdProviderRegistry.get(),
                AppDatabase.writeExecutor);
        this.reminderPlanner = new WorkManagerReminderPlanner(context);
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(ItemFormViewModel.class)) {
            return (T) new ItemFormViewModel(repository, reminderPlanner);
        }
        if (modelClass.isAssignableFrom(ItemDetailViewModel.class)) {
            return (T) new ItemDetailViewModel(repository, reminderPlanner);
        }
        throw new IllegalArgumentException("ViewModel inconnu : " + modelClass.getName());
    }
}