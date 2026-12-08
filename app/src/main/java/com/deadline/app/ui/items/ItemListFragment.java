package com.deadline.app.ui.items;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.deadline.app.R;
import com.deadline.app.domain.Categories;
import com.deadline.app.domain.ItemListQuery;
import com.deadline.app.domain.ItemStatus;
import com.deadline.app.ui.common.CategoryLabels;
import com.deadline.app.ui.common.ItemRowAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/**
 * Liste avec filtres et tri (US-20). Version autonome : l'écran de liste d'Arij (US-08) n'est pas encore sur develop.
 * Si US-08 arrive d'abord, garder son fragment et y reprendre uniquement la barre de filtres
 * (layout view_list_filters) et les appels à ItemListViewModel (voir docs/US-20-notes.md).
 */
public class ItemListFragment extends Fragment {

    private ItemListViewModel vm;
    private ChipGroup categoryChips, statusChips;
    private boolean binding;   // évite de réagir aux changements de chips faits par le code

    public ItemListFragment() { super(R.layout.fragment_item_list); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this, new ItemListViewModelFactory(requireContext())).get(ItemListViewModel.class);

        categoryChips = v.findViewById(R.id.filter_categories);
        statusChips = v.findViewById(R.id.filter_statuses);
        MaterialButton sort = v.findViewById(R.id.filter_sort);
        RecyclerView list = v.findViewById(R.id.list_items);
        TextView empty = v.findViewById(R.id.list_empty_text), noMatch = v.findViewById(R.id.list_no_match_text);
        View emptyBlock = v.findViewById(R.id.list_empty_block), noMatchBlock = v.findViewById(R.id.list_no_match_block);

        ItemRowAdapter adapter = new ItemRowAdapter(id -> {
            Bundle args = new Bundle();
            args.putString("itemId", id);
            NavHostFragment.findNavController(this).navigate(R.id.itemDetailFragment, args);
        });
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        for (String c : Categories.ALL) {
            categoryChips.addView(chip(CategoryLabels.label(requireContext(), c), c));
        }
        statusChips.addView(chip(getString(R.string.status_expired), ItemStatus.EXPIRED));
        statusChips.addView(chip(getString(R.string.status_today), ItemStatus.TODAY));
        statusChips.addView(chip(getString(R.string.status_soon), ItemStatus.SOON));
        statusChips.addView(chip(getString(R.string.status_active), ItemStatus.ACTIVE));

        // Un seul choix par groupe ; recliquer sur la puce choisie retire le filtre.
        categoryChips.setOnCheckedStateChangeListener((g, ids) -> {
            if (binding) return;
            vm.setCategory(ids.isEmpty() ? null : (String) g.findViewById(ids.get(0)).getTag());
        });
        statusChips.setOnCheckedStateChangeListener((g, ids) -> {
            if (binding) return;
            vm.setStatus(ids.isEmpty() ? null : (ItemStatus) g.findViewById(ids.get(0)).getTag());
        });
        sort.setOnClickListener(x -> {
            ItemListViewModel.ListState s = vm.getState().getValue();
            boolean asc = s == null || s.query.ascending;
            vm.setAscending(!asc);
        });
        v.findViewById(R.id.list_clear_filters).setOnClickListener(x -> vm.clearFilters());
        v.findViewById(R.id.list_add).setOnClickListener(x ->
                NavHostFragment.findNavController(this).navigate(R.id.itemFormFragment, new Bundle()));
        v.findViewById(R.id.list_empty_add).setOnClickListener(x ->
                NavHostFragment.findNavController(this).navigate(R.id.itemFormFragment, new Bundle()));

        vm.getState().observe(getViewLifecycleOwner(), s -> {
            adapter.submitList(s.rows);
            emptyBlock.setVisibility(s.isEmptyList() ? View.VISIBLE : View.GONE);
            noMatchBlock.setVisibility(s.isNoMatch() ? View.VISIBLE : View.GONE);
            list.setVisibility(s.rows.isEmpty() ? View.GONE : View.VISIBLE);
            sort.setText(s.query.ascending ? R.string.list_sort_asc : R.string.list_sort_desc);
            syncChips(s.query);
        });
    }

    @Override public void onStart() { super.onStart(); vm.refresh(); }

    private Chip chip(String label, Object tag) {
        Chip c = new Chip(requireContext());
        c.setText(label);
        c.setCheckable(true);
        c.setTag(tag);
        c.setId(View.generateViewId());
        return c;
    }

    /** Remet les puces dans l'état du ViewModel (après rotation ou « effacer les filtres »). */
    private void syncChips(ItemListQuery q) {
        binding = true;
        categoryChips.clearCheck();
        statusChips.clearCheck();
        for (int i = 0; i < categoryChips.getChildCount(); i++) {
            View c = categoryChips.getChildAt(i);
            if (c.getTag().equals(q.category)) ((Chip) c).setChecked(true);
        }
        for (int i = 0; i < statusChips.getChildCount(); i++) {
            View c = statusChips.getChildAt(i);
            if (c.getTag() == q.status) ((Chip) c).setChecked(true);
        }
        binding = false;
    }
}
