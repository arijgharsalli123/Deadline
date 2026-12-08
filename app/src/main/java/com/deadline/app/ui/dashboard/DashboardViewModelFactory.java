package com.deadline.app.ui.dashboard;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.data.auth.UserIdProvider;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.repository.ItemRepositoryImpl;
import com.deadline.app.domain.DefaultExpirationCalculator;

/** TEMPORAIRE : même identifiant de test que ItemViewModelFactory (US-07) jusqu'à la fin de US-05. */
public class DashboardViewModelFactory implements ViewModelProvider.Factory {
    private static final UserIdProvider TEST_USER = () -> "test-user";
    private final Context context;

    public DashboardViewModelFactory(Context context) { this.context = context.getApplicationContext(); }

    @NonNull @Override @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(DashboardViewModel.class)) {
            return (T) new DashboardViewModel(new ItemRepositoryImpl(
                    AppDatabase.getInstance(context).itemDao(), TEST_USER, AppDatabase.writeExecutor),
                    new DefaultExpirationCalculator());
        }
        throw new IllegalArgumentException("ViewModel inconnu : " + modelClass.getName());
    }
}
