package com.deadline.app.ui.items;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.deadline.app.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Détail d'un élément (US-09). Argument de navigation : itemId.
 * Zones réservées : jours restants et statut (US-11), lien vers la fiche de renouvellement (US-16).
 */
public class ItemDetailFragment extends Fragment {

    private ItemDetailViewModel viewModel;
    private String itemId;

    public ItemDetailFragment() {
        super(R.layout.fragment_item_detail);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this, new ItemViewModelFactory(requireContext()))
                .get(ItemDetailViewModel.class);
        itemId = requireArguments().getString("itemId");

        if (requireArguments().getBoolean("openGuide", false)) {
            Bundle ga = new Bundle();
            ga.putString("itemId", itemId);
            v.post(() -> NavHostFragment.findNavController(this).navigate(R.id.guideFragment, ga));
        }

        v.findViewById(R.id.guide_button).setOnClickListener(x -> {
            Bundle ga = new Bundle();
            ga.putString("itemId", itemId);
            NavHostFragment.findNavController(this).navigate(R.id.guideFragment, ga);
        });
        v.findViewById(R.id.edit_button).setOnClickListener(x -> {
            Bundle args = new Bundle();
            args.putString("itemId", itemId);
            NavHostFragment.findNavController(this).navigate(R.id.itemFormFragment, args);
        });
        v.findViewById(R.id.delete_button).setOnClickListener(x ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.item_detail_delete_title)
                        .setMessage(R.string.item_detail_delete_message)
                        .setNegativeButton(R.string.action_cancel, null)
                        .setPositiveButton(R.string.action_delete, (d, w) -> viewModel.delete(itemId))
                        .show());

        viewModel.observeItem(itemId).observe(getViewLifecycleOwner(), item -> {
            if (item == null) {
                // Après une suppression réussie la valeur devient null : on ne montre pas d'erreur.
                if (viewModel.deleteState().getValue() == ItemDetailViewModel.DeleteState.IDLE) {
                    Toast.makeText(requireContext(), R.string.item_detail_error_read, Toast.LENGTH_LONG).show();
                    NavHostFragment.findNavController(this).popBackStack();
                }
                return;
            }
            ((TextView) v.findViewById(R.id.detail_title)).setText(item.title);
            ((TextView) v.findViewById(R.id.detail_type)).setText("SUBSCRIPTION".equals(item.type)
                    ? R.string.item_form_type_subscription : R.string.item_form_type_document);
            ((TextView) v.findViewById(R.id.detail_category)).setText(com.deadline.app.ui.common.CategoryLabels.label(requireContext(), item.category));
            java.time.LocalDate today = java.time.LocalDate.now();
            com.deadline.app.domain.ExpirationCalculator calc = new com.deadline.app.domain.DefaultExpirationCalculator();
            long left = calc.daysLeft(item.expirationDate, today);
            TextView daysView = v.findViewById(R.id.detail_days_left);
            if (left > 0) {
                daysView.setText(getResources().getQuantityString(R.plurals.row_days_left, (int) left, (int) left));
            } else if (left == 0) {
                daysView.setText(R.string.row_due_today);
            } else {
                daysView.setText(getString(R.string.row_overdue, (int) -left));
            }
            com.deadline.app.ui.common.StatusBadge.bind(v.findViewById(R.id.detail_status_badge),
                    calc.statusOf(item.expirationDate, today));
            ((TextView) v.findViewById(R.id.detail_date)).setText(item.expirationDate.toString());
            ((TextView) v.findViewById(R.id.detail_reminder)).setText(getResources()
                    .getQuantityString(R.plurals.item_form_reminder_days, item.reminderDays, item.reminderDays));
            ((TextView) v.findViewById(R.id.detail_notes)).setText(
                    item.notes == null ? getString(R.string.item_detail_no_notes) : item.notes);
        });

        viewModel.deleteState().observe(getViewLifecycleOwner(), s -> {
            v.findViewById(R.id.delete_button).setEnabled(s != ItemDetailViewModel.DeleteState.DELETING);
            if (s == ItemDetailViewModel.DeleteState.DELETED) {
                Toast.makeText(requireContext(), R.string.item_detail_deleted, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).popBackStack();   // retour à la liste
            } else if (s == ItemDetailViewModel.DeleteState.ERROR) {
                Toast.makeText(requireContext(), R.string.item_detail_error_delete, Toast.LENGTH_LONG).show();
            }
        });
    }
}
