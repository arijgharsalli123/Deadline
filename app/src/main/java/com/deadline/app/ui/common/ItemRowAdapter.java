package com.deadline.app.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.deadline.app.R;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/** Ligne d'élément partagée par le tableau de bord et la liste : titre, catégorie, date, jours restants, badge. */
public class ItemRowAdapter extends ListAdapter<ItemUiModel, ItemRowAdapter.Holder> {

    public interface OnItemClick { void onClick(String itemId); }

    private final OnItemClick listener;

    public ItemRowAdapter(OnItemClick listener) {
        super(new DiffUtil.ItemCallback<ItemUiModel>() {
            @Override public boolean areItemsTheSame(@NonNull ItemUiModel a, @NonNull ItemUiModel b) { return a.id.equals(b.id); }
            @Override public boolean areContentsTheSame(@NonNull ItemUiModel a, @NonNull ItemUiModel b) { return a.equals(b); }
        });
        this.listener = listener;
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        ItemUiModel m = getItem(position);
        h.title.setText(m.title);
        // Date selon la langue de l'appareil (arabe compris) ; dates calendaires sans fuseau (RM-05).
        h.subtitle.setText(h.itemView.getContext().getString(R.string.row_subtitle, CategoryLabels.label(h.itemView.getContext(), m.category),
                m.expirationDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))));
        if (m.daysLeft > 0) {
            h.days.setText(h.itemView.getResources().getQuantityString(R.plurals.row_days_left,
                    (int) m.daysLeft, (int) m.daysLeft));
        } else if (m.daysLeft == 0) {
            h.days.setText(R.string.row_due_today);
        } else {
            h.days.setText(h.itemView.getContext().getString(R.string.row_overdue, (int) -m.daysLeft));
        }
        StatusBadge.bind(h.badge, m.status);
        h.itemView.setOnClickListener(v -> listener.onClick(m.id));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title, subtitle, days, badge;
        Holder(View v) {
            super(v);
            title = v.findViewById(R.id.row_title);
            subtitle = v.findViewById(R.id.row_subtitle);
            days = v.findViewById(R.id.row_days);
            badge = v.findViewById(R.id.row_badge);
        }
    }
}
