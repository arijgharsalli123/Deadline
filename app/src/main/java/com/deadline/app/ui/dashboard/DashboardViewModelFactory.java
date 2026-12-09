package com.deadline.app.ui.dashboard;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.data.auth.UserIdProviderRegistry;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.repository.ItemRepositoryImpl;
import com.deadline.app.domain.DefaultExpirationCalculator;

/** Fabrique du ViewModel du tableau de bord. */
public class DashboardViewModelFactory implements ViewModelProvider.Factory {

    private final Context context;

    public DashboardViewModelFactory(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(DashboardViewModel.class)) {
            return (T) new DashboardViewModel(
                    new ItemRepositoryImpl(
                            AppDatabase.getInstance(context).itemDao(),
                            UserIdProviderRegistry.get(),
                            AppDatabase.writeExecutor),
                    new DefaultExpirationCalculator());
        }
        throw new IllegalArgumentException("ViewModel inconnu : " + modelClass.getName());
    }
}