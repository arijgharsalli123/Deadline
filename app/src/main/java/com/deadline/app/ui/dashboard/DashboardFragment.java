package com.deadline.app.ui.dashboard;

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
import com.deadline.app.ui.common.ItemRowAdapter;

public class DashboardFragment extends Fragment {

    private DashboardViewModel vm;

    public DashboardFragment() { super(R.layout.fragment_dashboard); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this, new DashboardViewModelFactory(requireContext()))
                .get(DashboardViewModel.class);

        ItemRowAdapter startAdapter = adapter(v, R.id.dash_start_list);
        ItemRowAdapter upcomingAdapter = adapter(v, R.id.dash_upcoming_list);
        ItemRowAdapter expiredAdapter = adapter(v, R.id.dash_expired_list);

        TextView total = v.findViewById(R.id.dash_total), soon = v.findViewById(R.id.dash_soon),
                expired = v.findViewById(R.id.dash_expired);
        View empty = v.findViewById(R.id.dash_empty), content = v.findViewById(R.id.dash_content),
                startBlock = v.findViewById(R.id.dash_start_block),
                upcomingBlock = v.findViewById(R.id.dash_upcoming_block),
                expiredBlock = v.findViewById(R.id.dash_expired_block);

        v.findViewById(R.id.dash_add).setOnClickListener(b -> openForm());
        v.findViewById(R.id.dash_empty_add).setOnClickListener(b -> openForm());

        vm.getState().observe(getViewLifecycleOwner(), s -> {
            boolean none = s.total == 0;
            empty.setVisibility(none ? View.VISIBLE : View.GONE);
            content.setVisibility(none ? View.GONE : View.VISIBLE);
            total.setText(String.valueOf(s.total));
            soon.setText(String.valueOf(s.soonCount));
            expired.setText(String.valueOf(s.expiredCount));
            startAdapter.submitList(s.startNow);
            upcomingAdapter.submitList(s.upcoming);
            expiredAdapter.submitList(s.expired);
            startBlock.setVisibility(s.startNow.isEmpty() ? View.GONE : View.VISIBLE);
            upcomingBlock.setVisibility(s.upcoming.isEmpty() ? View.GONE : View.VISIBLE);
            expiredBlock.setVisibility(s.expired.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }

    @Override public void onStart() { super.onStart(); vm.refresh(); }

    private ItemRowAdapter adapter(View root, int listId) {
        ItemRowAdapter a = new ItemRowAdapter(id -> {
            Bundle args = new Bundle();
            args.putString("itemId", id);
            NavHostFragment.findNavController(this).navigate(R.id.itemDetailFragment, args);
        });
        RecyclerView rv = root.findViewById(listId);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(a);
        rv.setNestedScrollingEnabled(false);
        return a;
    }

    private void openForm() {
        NavHostFragment.findNavController(this).navigate(R.id.itemFormFragment, new Bundle());
    }
}
