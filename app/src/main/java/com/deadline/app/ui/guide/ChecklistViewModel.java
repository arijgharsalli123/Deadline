package com.deadline.app.ui.guide;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.deadline.app.data.local.ChecklistDao;
import com.deadline.app.data.local.ChecklistProgress;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.reminders.ReminderPlanner;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

public class ChecklistViewModel extends ViewModel {

    private final ChecklistDao dao;
    private final ItemRepository repository;
    private final ReminderPlanner planner;
    private final Executor io;
    private final String legacyUid;

    public ChecklistViewModel(
            ChecklistDao dao,
            ItemRepository repository,
            ReminderPlanner planner,
            Executor io
    ) {
        this.dao = dao;
        this.repository = repository;
        this.planner = planner;
        this.io = io;
        this.legacyUid = null;
    }

    /**
     * Constructeur conservÃ© pour les tests historiques.
     */
    public ChecklistViewModel(
            ChecklistDao dao,
            ItemRepository repository,
            ReminderPlanner planner,
            String uid,
            Executor io
    ) {
        this.dao = dao;
        this.repository = repository;
        this.planner = planner;
        this.io = io;
        this.legacyUid = uid;
    }

    public LiveData<List<ChecklistProgress>> progress(String itemId) {
        if (legacyUid != null) {
            return dao.observeForItem(legacyUid, itemId);
        }

        return Transformations.switchMap(repository.observeUserId(), uid -> {
            if (uid == null || uid.trim().isEmpty()) {
                return new MutableLiveData<>(Collections.emptyList());
            }
            return dao.observeForItem(uid, itemId);
        });
    }

    public void setDone(String itemId, String stepId, boolean done) {
        String uid = currentUserId();
        if (uid == null || uid.trim().isEmpty()) {
            return;
        }

        ChecklistProgress progress = new ChecklistProgress();
        progress.itemId = itemId;
        progress.stepId = stepId;
        progress.done = done;

        io.execute(() -> {
            if (uid.equals(currentUserId())) {
                dao.upsertForUser(progress, uid);
            }
        });
    }

    private String currentUserId() {
        return legacyUid != null ? legacyUid : repository.currentUserId();
    }

    public void markRenewalStarted(
            ExpirationItem item,
            Runnable onSuccess,
            Runnable onError
    ) {
        item.renewalStarted = true;
        item.updatedAt = Instant.now().toString();

        repository.update(item, result -> {
            if (!result.isSuccess()) {
                item.renewalStarted = false;
                onError.run();
                return;
            }

            planner.onRenewalStarted(item.id);
            onSuccess.run();
        });
    }
}