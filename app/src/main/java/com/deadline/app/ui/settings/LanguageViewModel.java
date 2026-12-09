package com.deadline.app.ui.settings;

import androidx.lifecycle.ViewModel;

import com.deadline.app.data.auth.UserIdProvider;
import com.deadline.app.data.local.SettingsDao;
import com.deadline.app.data.local.UserSettings;
import com.deadline.app.domain.Languages;
import com.deadline.app.reminders.ReminderPlanner;

import java.util.concurrent.Executor;

public class LanguageViewModel extends ViewModel {

    public interface Done {
        void run(boolean ok);
    }

    private final SettingsDao dao;
    private final ReminderPlanner planner;
    private final UserIdProvider userIdProvider;
    private final Executor io;

    public LanguageViewModel(
            SettingsDao dao,
            ReminderPlanner planner,
            UserIdProvider userIdProvider,
            Executor io
    ) {
        this.dao = dao;
        this.planner = planner;
        this.userIdProvider = userIdProvider;
        this.io = io;
    }

    /**
     * Constructeur conservÃ© pour les tests historiques.
     */
    public LanguageViewModel(
            SettingsDao dao,
            ReminderPlanner planner,
            String uid,
            Executor io
    ) {
        this(dao, planner, () -> uid, io);
    }

    public void select(String code, Done done) {
        String lang = Languages.normalize(code);

        io.execute(() -> {
            String uid = userIdProvider.getCurrentUserId();

            if (uid == null || uid.trim().isEmpty()) {
                done.run(false);
                return;
            }

            try {
                dao.insertIfAbsent(new UserSettings(uid));

                if (!uid.equals(userIdProvider.getCurrentUserId())) {
                    done.run(false);
                    return;
                }

                UserSettings settings = dao.getSync(uid);

                if (settings == null
                        || !uid.equals(userIdProvider.getCurrentUserId())) {
                    done.run(false);
                    return;
                }

                settings.language = lang;
                dao.update(settings);

                if (!uid.equals(userIdProvider.getCurrentUserId())) {
                    done.run(false);
                    return;
                }

                planner.rescheduleAll(uid);

                if (!uid.equals(userIdProvider.getCurrentUserId())) {
                    done.run(false);
                    return;
                }

            } catch (RuntimeException e) {
                done.run(false);
                return;
            }

            done.run(true);
        });
    }
}