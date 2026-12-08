package com.deadline.app.ui.common;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.deadline.app.R;
import com.deadline.app.domain.ItemStatus;

/**
 * Badge de statut : couleur ET libellé (cahier 8.3). Utilise les couleurs et textes déjà définis
 * (status_* et on_status_* dans colors.xml / strings.xml). A brancher dans la ligne de liste (US-08) et le détail (US-09).
 */
public final class StatusBadge {
    private StatusBadge() {}

    public static void bind(TextView badge, ItemStatus status) {
        Context c = badge.getContext();
        int bg;
        int fg = R.color.on_status_dark;
        int label;
        switch (status) {
            case EXPIRED: bg = R.color.status_expired; label = R.string.status_expired; break;
            case TODAY:   bg = R.color.status_today;   label = R.string.status_today; break;
            case SOON:    bg = R.color.status_soon;    label = R.string.status_soon; fg = R.color.on_status_soon; break;
            default:      bg = R.color.status_active;  label = R.string.status_active; break;
        }
        float density = c.getResources().getDisplayMetrics().density;
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(16 * density);
        shape.setColor(ContextCompat.getColor(c, bg));
        badge.setBackground(shape);
        badge.setTextColor(ContextCompat.getColor(c, fg));
        badge.setText(label);
        int h = (int) (10 * density), v = (int) (3 * density);
        badge.setPadding(h, v, h, v);
    }
}
