package com.deadline.app.ui.settings;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.R;
import com.deadline.app.domain.Languages;

/** Paramètres. Seul le sélecteur de langue (US-18) est ajouté ici ; les autres réglages sont ceux d'Arij (US-19). */
public class SettingsFragment extends Fragment {

    private boolean binding;

    public SettingsFragment() { super(R.layout.fragment_settings); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        LanguageViewModel vm = new ViewModelProvider(this, new SettingsViewModelFactory(requireContext()))
                .get(LanguageViewModel.class);
        RadioGroup group = v.findViewById(R.id.settings_language_group);
        binding = true;
        group.check(Languages.ARABIC.equals(LocaleHelper.current()) ? R.id.settings_language_ar : R.id.settings_language_fr);
        binding = false;
        group.setOnCheckedChangeListener((g, id) -> {
            if (binding) return;
            String code = id == R.id.settings_language_ar ? Languages.ARABIC : Languages.FRENCH;
            if (code.equals(LocaleHelper.current())) return;
            vm.select(code, ok -> {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    if (ok) LocaleHelper.apply(code);   // recrée l'activité dans la nouvelle langue
                    else Toast.makeText(requireContext(), R.string.settings_language_error, Toast.LENGTH_LONG).show();
                });
            });
        });
    }
}
