package com.deadline.app.ui.settings;

import androidx.lifecycle.ViewModel;

import com.deadline.app.data.local.SettingsDao;
import com.deadline.app.data.local.UserSettings;
import com.deadline.app.domain.Languages;
import com.deadline.app.reminders.ReminderPlanner;

import java.util.concurrent.Executor;

/** US-18 : enregistre la langue dans UserSettings, puis recrée les rappels (ils portent le texte de la langue). */
public class LanguageViewModel extends ViewModel {
    public interface Done { void run(boolean ok); }

    private final SettingsDao dao;
    private final ReminderPlanner planner;
    private final String uid;
    private final Executor io;

    public LanguageViewModel(SettingsDao dao, ReminderPlanner planner, String uid, Executor io) {
        this.dao = dao; this.planner = planner; this.uid = uid; this.io = io;
    }

    /** done est appelé hors du thread principal : l'appelant repasse sur l'interface avant d'appliquer la langue. */
    public void select(String code, Done done) {
        String lang = Languages.normalize(code);
        io.execute(() -> {
            try {
                dao.insertIfAbsent(new UserSettings(uid));
                UserSettings s = dao.getSync(uid);
                s.language = lang;
                dao.update(s);
                planner.rescheduleAll(uid);
            } catch (RuntimeException e) {
                done.run(false);
                return;
            }
            done.run(true);
        });
    }
}
