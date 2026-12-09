package com.deadline.app.ui.settings;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.deadline.app.R;
import com.deadline.app.BuildConfig;
import com.deadline.app.data.auth.AuthRepository;
import com.deadline.app.data.preferences.ThemePreferences;
import com.deadline.app.domain.Languages;
import com.deadline.app.reminders.NotificationHelper;
import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsFragment extends Fragment {

    private boolean binding;

    public SettingsFragment() {
        super(R.layout.fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        LanguageViewModel vm = new ViewModelProvider(
                this,
                new SettingsViewModelFactory(requireContext())
        ).get(LanguageViewModel.class);

        RadioGroup group = v.findViewById(R.id.settings_language_group);

        binding = true;
        group.check(
                Languages.ARABIC.equals(LocaleHelper.current())
                        ? R.id.settings_language_ar
                        : R.id.settings_language_fr
        );
        binding = false;

        group.setOnCheckedChangeListener((g, id) -> {
            if (binding) return;

            String code = id == R.id.settings_language_ar
                    ? Languages.ARABIC
                    : Languages.FRENCH;

            if (code.equals(LocaleHelper.current())) return;

            vm.select(code, ok -> {
                if (!isAdded()) return;

                requireActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;

                    if (ok) {
                        LocaleHelper.apply(code);
                    } else {
                        Toast.makeText(
                                requireContext(),
                                R.string.settings_language_error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
            });
        });

        MaterialSwitch themeSwitch = v.findViewById(R.id.settings_theme_switch);
        themeSwitch.setChecked(ThemePreferences.isDarkMode(requireContext()));

        themeSwitch.setOnCheckedChangeListener((button, enabled) ->
                ThemePreferences.setDarkMode(requireContext(), enabled)
        );

        View reminderTestButton = v.findViewById(R.id.button_test_reminder);
        reminderTestButton.setVisibility(BuildConfig.DEBUG ? View.VISIBLE : View.GONE);
        reminderTestButton.setOnClickListener(view -> {
            boolean shown = new NotificationHelper(requireContext())
                    .showDebugTestNotification();
            if (!shown) {
                Toast.makeText(
                        requireContext(),
                        R.string.reminder_debug_unavailable,
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        View logoutButton = v.findViewById(R.id.button_logout);
        logoutButton.setOnClickListener(view -> {
            new AuthRepository().logout();
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_global_to_login);
        });
    }
}