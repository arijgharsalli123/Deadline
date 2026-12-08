package com.deadline.app.ui.guide;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.deadline.app.R;
import com.deadline.app.catalog.CatalogRepository;
import com.deadline.app.catalog.DocumentType;
import com.deadline.app.catalog.GuideFreshness;
import com.deadline.app.catalog.RenewalGuide;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.local.ExpirationItem;

import java.time.LocalDate;
import java.util.List;

/**
 * Fiche de renouvellement (US-16, F-63, F-67, RM-15). Trois cas, jamais d'écran vide :
 * fiche présente, type sans fiche, « Autre » (documentTypeId vide).
 * Emplacement slot_checklist réservé pour la checklist (US-17).
 */
public class GuideFragment extends Fragment {

    private GuideViewModel vm;
    private ExpirationItem item;
    private List<DocumentType> types;
    private View root;

    public GuideFragment() { super(R.layout.fragment_guide); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        root = v;
        String itemId = getArguments() == null ? null : getArguments().getString("itemId");
        vm = new ViewModelProvider(this, new GuideViewModelFactory(requireContext())).get(GuideViewModel.class);
        if (itemId == null) { showMessage(R.string.guide_none_other); return; }

        vm.observeItem(itemId).observe(getViewLifecycleOwner(), i -> { item = i; render(); });
        CatalogRepository.get(requireContext()).load(AppDatabase.writeExecutor, (list, ok) -> {
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> { if (isAdded()) { types = list; render(); } });
        });
    }

    private void render() {
        if (item == null || types == null) return;   // attendre l'élément et le catalogue
        DocumentType type = null;
        if (item.documentTypeId != null) {
            for (DocumentType t : types) if (t.code.equals(item.documentTypeId)) type = t;
        }
        if (type == null) { showMessage(item.documentTypeId == null ? R.string.guide_none_other : R.string.guide_none_type); return; }
        RenewalGuide g = type.guide;
        String lang = getResources().getConfiguration().getLocales().get(0).getLanguage();
        ((TextView) root.findViewById(R.id.guide_title)).setText(type.nameFor(lang));
        if (g == null) { showMessage(R.string.guide_none_type); return; }

        root.findViewById(R.id.guide_message).setVisibility(View.GONE);
        root.findViewById(R.id.guide_content).setVisibility(View.VISIBLE);

        TextView warn = root.findViewById(R.id.guide_warning);
        GuideFreshness.State st = GuideFreshness.of(g.verifiedAt, LocalDate.now());
        warn.setVisibility(st == GuideFreshness.State.VERIFIED_RECENT ? View.GONE : View.VISIBLE);
        warn.setText(st == GuideFreshness.State.NOT_VERIFIED ? R.string.guide_warn_not_verified : R.string.guide_warn_old);
        ((TextView) root.findViewById(R.id.guide_indicative)).setText(R.string.guide_indicative);
        ((TextView) root.findViewById(R.id.guide_verified)).setText(g.verifiedAt == null
                ? getString(R.string.guide_verified_none) : getString(R.string.guide_verified, g.verifiedAt));

        section(R.id.guide_docs_block, R.id.guide_docs, bullets(g.requiredDocs));
        section(R.id.guide_steps_block, R.id.guide_steps, numbered(g.steps));
        section(R.id.guide_where_block, R.id.guide_where, g.where);
        section(R.id.guide_cost_block, R.id.guide_cost, g.costNote);
        section(R.id.guide_duration_block, R.id.guide_duration, g.durationNote);

        View link = root.findViewById(R.id.guide_link);
        if (g.officialUrl == null) {
            link.setVisibility(View.GONE);
        } else {
            link.setVisibility(View.VISIBLE);
            link.setOnClickListener(x -> {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(g.officialUrl))); }
                catch (ActivityNotFoundException e) {
                    Toast.makeText(requireContext(), R.string.guide_no_browser, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void showMessage(int res) {
        root.findViewById(R.id.guide_content).setVisibility(View.GONE);
        TextView m = root.findViewById(R.id.guide_message);
        m.setVisibility(View.VISIBLE);
        m.setText(res);
    }

    private void section(int blockId, int textId, String text) {
        View block = root.findViewById(blockId);
        boolean has = text != null && !text.isEmpty();
        block.setVisibility(has ? View.VISIBLE : View.GONE);
        if (has) ((TextView) root.findViewById(textId)).setText(text);
    }

    private static String bullets(List<String> l) {
        StringBuilder b = new StringBuilder();
        for (String s : l) b.append(b.length() == 0 ? "" : "\n").append("• ").append(s);
        return b.toString();
    }

    private static String numbered(List<String> l) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < l.size(); i++) b.append(i == 0 ? "" : "\n").append(i + 1).append(". ").append(l.get(i));
        return b.toString();
    }
}
