package com.deadline.app.ui.items;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.deadline.app.R;
import com.deadline.app.domain.Categories;
import com.deadline.app.domain.ItemType;
import com.deadline.app.domain.ItemValidator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

/** Formulaire d'ajout (US-07). Le mode modification (argument itemId) arrive avec US-09. */
public class ItemFormFragment extends Fragment {

    private ItemFormViewModel viewModel;
    private TextInputLayout nameLayout, categoryLayout, dateLayout, reminderLayout, notesLayout;
    private TextInputEditText nameEdit, dateEdit, notesEdit;
    private AutoCompleteTextView categoryDrop, reminderDrop;
    private RadioGroup typeGroup;
    private MaterialButton saveButton;
    private String selectedDate = ""; // AAAA-MM-JJ
    private String[] reminderLabels;

    public ItemFormFragment() {
        super(R.layout.fragment_item_form);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this, new ItemViewModelFactory(requireContext()))
                .get(ItemFormViewModel.class);

        typeGroup = v.findViewById(R.id.type_group);
        nameLayout = v.findViewById(R.id.name_layout);
        categoryLayout = v.findViewById(R.id.category_layout);
        dateLayout = v.findViewById(R.id.date_layout);
        reminderLayout = v.findViewById(R.id.reminder_layout);
        notesLayout = v.findViewById(R.id.notes_layout);
        nameEdit = v.findViewById(R.id.name_edit);
        dateEdit = v.findViewById(R.id.date_edit);
        notesEdit = v.findViewById(R.id.notes_edit);
        categoryDrop = v.findViewById(R.id.category_drop);
        reminderDrop = v.findViewById(R.id.reminder_drop);
        saveButton = v.findViewById(R.id.save_button);

        categoryDrop.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, Categories.ALL));

        reminderLabels = new String[Categories.REMINDER_DAYS.size()];
        for (int i = 0; i < reminderLabels.length; i++) {
            int d = Categories.REMINDER_DAYS.get(i);
            reminderLabels[i] = getResources().getQuantityString(R.plurals.item_form_reminder_days, d, d);
        }
        reminderDrop.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, reminderLabels));
        if (savedInstanceState == null) {
            reminderDrop.setText(reminderLabels[Categories.REMINDER_DAYS.indexOf(
                    Categories.DEFAULT_REMINDER_DAYS)], false);
        }

        dateEdit.setOnClickListener(x -> {
            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker().build();
            picker.addOnPositiveButtonClickListener(ms -> {
                // Le sélecteur renvoie minuit UTC : lire en UTC pour ne jamais décaler la date (RM-05).
                LocalDate d = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate();
                selectedDate = d.toString();
                dateEdit.setText(d.toString());
            });
            picker.show(getParentFragmentManager(), "date");
        });

        saveButton.setOnClickListener(x -> {
            int checked = typeGroup.getCheckedRadioButtonId();
            ItemType type = checked == R.id.type_document ? ItemType.DOCUMENT
                    : checked == R.id.type_subscription ? ItemType.SUBSCRIPTION : null;
            int idx = indexOfReminder(reminderDrop.getText().toString());
            viewModel.save(type, text(nameEdit), categoryDrop.getText().toString(), selectedDate,
                    idx >= 0 ? Categories.REMINDER_DAYS.get(idx) : -1, text(notesEdit));
        });

        viewModel.state().observe(getViewLifecycleOwner(), this::render);
    }

    private static String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString();
    }

    private int indexOfReminder(String shown) {
        for (int i = 0; i < reminderLabels.length; i++) if (reminderLabels[i].equals(shown)) return i;
        return -1;
    }

    private void render(SaveState s) {
        clearErrors();
        saveButton.setEnabled(s.kind != SaveState.Kind.LOADING);
        switch (s.kind) {
            case FIELD_ERRORS:
                for (Map.Entry<ItemValidator.Field, ItemValidator.Error> e : s.validation.errors().entrySet()) {
                    show(e.getKey(), e.getValue());
                }
                break;
            case STORAGE_ERROR:
                Toast.makeText(requireContext(), R.string.item_form_error_save, Toast.LENGTH_LONG).show();
                break;
            case SUCCESS:
                if (s.validation.hasWarning(ItemValidator.Warning.EXPIRES_TODAY)) {
                    Toast.makeText(requireContext(), R.string.item_form_warning_today, Toast.LENGTH_LONG).show();
                }
                Toast.makeText(requireContext(), R.string.item_form_saved, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).popBackStack();
                break;
            default:
                break;
        }
    }

    private void clearErrors() {
        nameLayout.setError(null);
        categoryLayout.setError(null);
        dateLayout.setError(null);
        reminderLayout.setError(null);
        notesLayout.setError(null);
    }

    private void show(ItemValidator.Field f, ItemValidator.Error e) {
        switch (f) {
            case NAME:
                nameLayout.setError(getString(e == ItemValidator.Error.TOO_LONG
                        ? R.string.item_form_error_name_long : R.string.item_form_error_name_required));
                break;
            case CATEGORY:
                categoryLayout.setError(getString(R.string.item_form_error_category));
                break;
            case DATE:
                dateLayout.setError(getString(e == ItemValidator.Error.REQUIRED
                        ? R.string.item_form_error_date_required : R.string.item_form_error_date_invalid));
                break;
            case REMINDER:
                reminderLayout.setError(getString(R.string.item_form_error_reminder));
                break;
            case NOTES:
                notesLayout.setError(getString(R.string.item_form_error_notes_long));
                break;
            case TYPE:
                Toast.makeText(requireContext(), R.string.item_form_error_type, Toast.LENGTH_SHORT).show();
                break;
        }
    }
}
