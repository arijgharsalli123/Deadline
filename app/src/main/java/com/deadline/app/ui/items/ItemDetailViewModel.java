package com.deadline.app.ui.items;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.reminders.ReminderPlanner;

/** US-09 : lecture et suppression d'un élément. */
public class ItemDetailViewModel extends ViewModel {

    public enum DeleteState { IDLE, DELETING, DELETED, ERROR }

    private final ItemRepository repository;
    private final ReminderPlanner reminderPlanner;
    private final MutableLiveData<DeleteState> deleteState = new MutableLiveData<>(DeleteState.IDLE);
    private LiveData<ExpirationItem> item;

    public ItemDetailViewModel(ItemRepository repository, ReminderPlanner reminderPlanner) {
        this.repository = repository;
        this.reminderPlanner = reminderPlanner;
    }

    /** Lecture filtrée par userId dans le Repository. Valeur null = élément introuvable. */
    public LiveData<ExpirationItem> observeItem(String itemId) {
        if (item == null) item = repository.observeById(itemId);
        return item;
    }

    public LiveData<DeleteState> deleteState() { return deleteState; }

    /** A appeler seulement après la confirmation dans la boîte de dialogue. */
    public void delete(String itemId) {
        String userId = repository.currentUserId();
        deleteState.setValue(DeleteState.DELETING);
        repository.delete(itemId, result -> {
            if (!result.isSuccess()) {
                deleteState.postValue(DeleteState.ERROR);   // l'élément existe toujours : pas de faux succès
                return;
            }
            reminderPlanner.cancel(itemId, userId);           // rappels annulés
            deleteState.postValue(DeleteState.DELETED);
        });
    }
}
