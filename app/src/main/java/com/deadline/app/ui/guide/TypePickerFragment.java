package com.deadline.app.ui.guide;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.deadline.app.R;
import com.deadline.app.catalog.CatalogRepository;
import com.deadline.app.catalog.CatalogSearch;
import com.deadline.app.catalog.DocumentType;
import com.deadline.app.data.local.AppDatabase;

import java.util.ArrayList;
import java.util.List;

/**
 * US-13 : choix d'un type du catalogue (liste, recherche, option « Autre »).
 * Renvoie le code choisi au formulaire par FragmentResult ("" pour « Autre »).
 */
public class TypePickerFragment extends Fragment {

    public static final String RESULT_KEY = "type_picker";
    public static final String RESULT_CODE = "code";

    private final List<DocumentType> all = new ArrayList<>();
    private TypeAdapter adapter;
    private TextView message;
    private String language = "fr";

    public TypePickerFragment() { super(R.layout.fragment_type_picker); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        language = getResources().getConfiguration().getLocales().get(0).getLanguage();
        message = v.findViewById(R.id.picker_message);
        RecyclerView list = v.findViewById(R.id.picker_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TypeAdapter(language, this::choose);
        list.setAdapter(adapter);

        v.findViewById(R.id.picker_other).setOnClickListener(x -> choose(""));

        android.widget.EditText search = v.findViewById(R.id.picker_search);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { show(s.toString()); }
        });

        CatalogRepository.get(requireContext()).load(AppDatabase.writeExecutor, (types, ok) -> {
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded()) return;
                all.clear();
                all.addAll(types);
                if (!ok) message.setText(R.string.picker_error_catalog);
                show(search.getText().toString());
            });
        });
    }

    private void show(String query) {
        List<DocumentType> r = CatalogSearch.filter(all, query);
        adapter.submitList(r);
        if (all.isEmpty()) return;   // message d'erreur éventuel déjà affiché
        message.setText(r.isEmpty() ? getString(R.string.picker_no_result) : "");
    }

    private void choose(String code) {
        Bundle b = new Bundle();
        b.putString(RESULT_CODE, code);
        getParentFragmentManager().setFragmentResult(RESULT_KEY, b);
        NavHostFragment.findNavController(this).popBackStack();
    }
}
