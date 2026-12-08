package com.deadline.app.ui.guide;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.deadline.app.data.local.ChecklistDao;
import com.deadline.app.data.local.ChecklistProgress;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.reminders.ReminderPlanner;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.Executor;

/** US-17 : étapes cochables enregistrées tout de suite hors du thread principal, et « démarche entamée » (RM-14). */
public class ChecklistViewModel extends ViewModel {
    private final ChecklistDao dao;
    private final ItemRepository repository;
    private final ReminderPlanner planner;
    private final String uid;
    private final Executor io;

    public ChecklistViewModel(ChecklistDao dao, ItemRepository repository, ReminderPlanner planner,
                              String uid, Executor io) {
        this.dao = dao; this.repository = repository; this.planner = planner; this.uid = uid; this.io = io;
    }

    public LiveData<List<ChecklistProgress>> progress(String itemId) { return dao.observeForItem(uid, itemId); }

    public void setDone(String itemId, String stepId, boolean done) {
        ChecklistProgress p = new ChecklistProgress();
        p.itemId = itemId; p.stepId = stepId; p.done = done;
        io.execute(() -> dao.upsert(p));
    }

    /** renewalStarted = true, puis ReminderPlanner.onRenewalStarted (garde J-1 et jour J). Pas de faux succès si l'écriture échoue. */
    public void markRenewalStarted(ExpirationItem item, Runnable onSuccess, Runnable onError) {
        item.renewalStarted = true;
        item.updatedAt = Instant.now().toString();
        repository.update(item, result -> {
            if (!result.isSuccess()) { item.renewalStarted = false; onError.run(); return; }
            planner.onRenewalStarted(item.id);
            onSuccess.run();
        });
    }
}
