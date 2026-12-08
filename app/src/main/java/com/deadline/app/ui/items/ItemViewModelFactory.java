package com.deadline.app.ui.items;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.data.auth.UserIdProvider;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.data.repository.ItemRepositoryImpl;
import com.deadline.app.reminders.NoOpReminderPlanner;
import com.deadline.app.reminders.ReminderPlanner;

/**
 * Fabrique des ViewModel des écrans d'éléments (US-07, US-09).
 * TEMPORAIRE : l'identifiant utilisateur est un identifiant de test, comme le prévoit le guide (US-07)
 * jusqu'à la fin de US-05. Remplacer TEST_USER par l'implémentation Firebase de UserIdProvider
 * et NoOpReminderPlanner par celle d'Arij (US-14).
 */
public class ItemViewModelFactory implements ViewModelProvider.Factory {

    private static final UserIdProvider TEST_USER = () -> "test-user";

    private final ItemRepository repository;
    private final ReminderPlanner reminderPlanner;

    public ItemViewModelFactory(Context context) {
        this.repository = new ItemRepositoryImpl(
                AppDatabase.getInstance(context).itemDao(), TEST_USER, AppDatabase.writeExecutor);
        this.reminderPlanner = new NoOpReminderPlanner();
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
