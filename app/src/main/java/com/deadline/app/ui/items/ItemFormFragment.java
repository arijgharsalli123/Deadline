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
import com.deadline.app.catalog.CatalogRepository;
import com.deadline.app.catalog.DocumentType;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.ui.guide.TypePickerFragment;
import com.deadline.app.data.local.ExpirationItem;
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

/** Formulaire d'ajout (US-07) et de modification (US-09, argument itemId présent). */
public class ItemFormFragment extends Fragment {

    private ItemFormViewModel viewModel;
    private TextInputLayout startLeadLayout;
    private TextInputEditText startLeadEdit;
    private TextInputLayout nameLayout, categoryLayout, dateLayout, reminderLayout, notesLayout;
    private TextInputEditText nameEdit, dateEdit, notesEdit;
    private AutoCompleteTextView categoryDrop, reminderDrop;
    private RadioGroup typeGroup;
    private MaterialButton saveButton;
    private String[] reminderLabels;
    private String itemId;               // null = ajout, sinon modification
    private ExpirationItem original;     // élément lu pour la modification
    private boolean fillFields;          // remplir les champs une seule fois (pas après une rotation)

    public ItemFormFragment() {
        super(R.layout.fragment_item_form);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this, new ItemViewModelFactory(requireContext()))
                .get(ItemFormViewModel.class);

        itemId = getArguments() == null ? null : getArguments().getString("itemId");
        fillFields = savedInstanceState == null;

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
        startLeadLayout = v.findViewById(R.id.start_lead_layout);
        startLeadEdit = v.findViewById(R.id.start_lead_edit);
        View pickButton = v.findViewById(R.id.pick_type_button);
        if (itemId != null) {
            // Modification : le choix du type et le délai de démarrage ne se changent pas ici (voir docs/US-13-notes.md).
            pickButton.setVisibility(View.GONE);
            startLeadLayout.setVisibility(View.GONE);
        } else {
            pickButton.setOnClickListener(x ->
                    NavHostFragment.findNavController(this).navigate(R.id.typePickerFragment));
            getParentFragmentManager().setFragmentResultListener(TypePickerFragment.RESULT_KEY,
                    getViewLifecycleOwner(), (key, b) -> applyChoice(b.getString(TypePickerFragment.RESULT_CODE, "")));
        }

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
                dateEdit.setText(d.toString());
            });
            picker.show(getParentFragmentManager(), "date");
        });

        saveButton.setOnClickListener(x -> {
            int checked = typeGroup.getCheckedRadioButtonId();
            ItemType type = checked == R.id.type_document ? ItemType.DOCUMENT
                    : checked == R.id.type_subscription ? ItemType.SUBSCRIPTION : null;
            int idx = indexOfReminder(reminderDrop.getText().toString());
            int reminder = idx >= 0 ? Categories.REMINDER_DAYS.get(idx) : -1;
            if (itemId == null) {
                startLeadLayout.setError(null);
                String sl = text(startLeadEdit).trim();
                Integer days = null;
                if (!sl.isEmpty()) {
                    try { days = Integer.parseInt(sl); } catch (NumberFormatException e) { days = -1; }
                    if (days < 0 || days > 365) {
                        startLeadLayout.setError(getString(R.string.item_form_error_start_lead));
                        return;
                    }
                }
                viewModel.setStartLeadDays(days);
                viewModel.save(type, text(nameEdit), categoryDrop.getText().toString(), text(dateEdit),
                        reminder, text(notesEdit));
            } else if (original == null) {
                Toast.makeText(requireContext(), R.string.item_detail_error_read, Toast.LENGTH_LONG).show();
            } else {
                viewModel.saveEdit(original, type, text(nameEdit), categoryDrop.getText().toString(),
                        text(dateEdit), reminder, text(notesEdit));
            }
        });

        viewModel.state().observe(getViewLifecycleOwner(), this::render);

        if (itemId != null) {
            viewModel.observeItem(itemId).observe(getViewLifecycleOwner(), item -> {
                if (item == null) {
                    // Introuvable (ou autre compte) : message et retour, aucun faux succès.
                    Toast.makeText(requireContext(), R.string.item_detail_error_read, Toast.LENGTH_LONG).show();
                    NavHostFragment.findNavController(this).popBackStack();
                    return;
                }
                original = item;
                if (fillFields) {
                    fillFields = false;
                    fill(item);
                }
            });
        }
    }

    /** US-13 : pré-remplit depuis le catalogue ; tout reste modifiable (RM-12). code vide = « Autre ». */
    private void applyChoice(String code) {
        if (code == null || code.isEmpty()) {
            viewModel.setCatalogChoice(null);   // « Autre » : documentTypeId vide, champs laissés tels quels
            return;
        }
        CatalogRepository.get(requireContext()).load(AppDatabase.writeExecutor, (types, ok) -> {
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded()) return;
                DocumentType t = CatalogRepository.get(requireContext()).findByCode(code);
                if (t == null) { viewModel.setCatalogChoice(null); return; }
                viewModel.setCatalogChoice(t);
                String lang = getResources().getConfiguration().getLocales().get(0).getLanguage();
                typeGroup.check(R.id.type_document);
                nameEdit.setText(t.nameFor(lang));
                categoryDrop.setText(t.category, false);
                int i = Categories.REMINDER_DAYS.indexOf(t.defaultReminderDays);
                if (i >= 0) reminderDrop.setText(reminderLabels[i], false);
                startLeadEdit.setText(t.startLeadDays == null ? "" : String.valueOf(t.startLeadDays));
            });
        });
    }

    private void fill(ExpirationItem item) {
        typeGroup.check("SUBSCRIPTION".equals(item.type) ? R.id.type_subscription : R.id.type_document);
        nameEdit.setText(item.title);
        categoryDrop.setText(item.category, false);
        dateEdit.setText(item.expirationDate.toString());
        int i = Categories.REMINDER_DAYS.indexOf(item.reminderDays);
        if (i >= 0) reminderDrop.setText(reminderLabels[i], false);
        notesEdit.setText(item.notes);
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
                Toast.makeText(requireContext(), itemId == null ? R.string.item_form_saved
                        : R.string.item_form_updated, Toast.LENGTH_SHORT).show();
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
