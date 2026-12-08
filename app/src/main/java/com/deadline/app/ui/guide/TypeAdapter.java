package com.deadline.app.ui.guide;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.deadline.app.R;
import com.deadline.app.catalog.DocumentType;

/** Ligne du sélecteur de type : nom selon la langue (arabe si la langue est "ar") et catégorie. */
class TypeAdapter extends ListAdapter<DocumentType, TypeAdapter.Holder> {

    interface OnPick { void onPick(String code); }

    private final String language;
    private final OnPick listener;

    TypeAdapter(String language, OnPick listener) {
        super(new DiffUtil.ItemCallback<DocumentType>() {
            @Override public boolean areItemsTheSame(@NonNull DocumentType a, @NonNull DocumentType b) { return a.code.equals(b.code); }
            @Override public boolean areContentsTheSame(@NonNull DocumentType a, @NonNull DocumentType b) { return a.code.equals(b.code); }
        });
        this.language = language;
        this.listener = listener;
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup p, int viewType) {
        return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_type_row, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int i) {
        DocumentType t = getItem(i);
        h.name.setText(t.nameFor(language));
        h.category.setText(t.category);
        h.itemView.setOnClickListener(v -> listener.onPick(t.code));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name, category;
        Holder(View v) { super(v); name = v.findViewById(R.id.type_name); category = v.findViewById(R.id.type_category); }
    }
}
