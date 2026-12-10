package com.deadline.app.ui.items;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.deadline.app.catalog.DocumentType;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.domain.ItemEditor;
import com.deadline.app.domain.ItemType;
import com.deadline.app.domain.ItemValidator;
import com.deadline.app.domain.ReminderDateCalculator;
import com.deadline.app.reminders.ReminderPlanner;

import java.time.Instant;
import java.time.LocalDate;

/** US-07 : ajout d'un élément. Valide, enregistre via le Repository, puis appelle ReminderPlanner.schedule. */
public class ItemFormViewModel extends ViewModel {

    private final ItemRepository repository;
    private final ReminderPlanner reminderPlanner;
    private final MutableLiveData<SaveState> state = new MutableLiveData<>(SaveState.idle());

    public ItemFormViewModel(ItemRepository repository, ReminderPlanner reminderPlanner) {
        this.repository = repository;
        this.reminderPlanner = reminderPlanner;
    }

    public LiveData<SaveState> state() { return state; }

    // US-13 : type choisi dans le catalogue (null = « Autre »). Garde l'état après une rotation.
    private String documentTypeId;
    private Integer startLeadDays;

    /** Type choisi dans le catalogue, ou null pour « Autre » (documentTypeId vide, RM-11). */
    public void setCatalogChoice(DocumentType type) {
        documentTypeId = type == null ? null : type.code;
        startLeadDays = type == null ? null : type.startLeadDays;
    }

    /** Délai de démarrage lu dans le champ du formulaire (modifiable, RM-12). Null = aucun. */
    public void setStartLeadDays(Integer days) { startLeadDays = days; }

    /** dateText : AAAA-MM-JJ (le sélecteur de date fournit une date calendaire, RM-05). */
    public void save(ItemType type, String name, String category, String dateText,
                     int reminderDays, String notes) {
        ItemValidator.Result v = ItemValidator.validate(
                type, name, category, dateText, reminderDays, notes, LocalDate.now());
        if (!v.isValid()) {
            state.setValue(SaveState.fieldErrors(v));
            return;
        }
        state.setValue(SaveState.loading());

        ExpirationItem item = new ExpirationItem();   // id : UUID généré par l'entité
        item.type = type.name();
        item.title = name.trim();
        item.category = category;
        item.expirationDate = v.expirationDate();     // LocalDate, sans heure ni fuseau (RM-05)
        item.notes = notes == null || notes.isEmpty() ? null : notes;
        item.reminderDays = reminderDays;
        item.documentTypeId = documentTypeId;        // US-13 : null pour « Autre »
        item.startLeadDays = startLeadDays;
        String now = Instant.now().toString();        // ISO 8601
        item.createdAt = now;
        item.updatedAt = now;
        // userId : rempli par ItemRepositoryImpl.insert (07.6), jamais par l'écran.

        repository.insert(item, result -> {           // appelé sur un thread d'arrière-plan
            if (!result.isSuccess()) {
                state.postValue(SaveState.storageError()); // jamais présenté comme un succès
                return;
            }
            reminderPlanner.schedule(result.getData());     // NoOp jusqu'à US-14
            state.postValue(SaveState.success(v));
        });
    }

    private LiveData<ExpirationItem> editedItem;

    /** US-09 : lecture de l'élément à modifier (filtrée par userId dans le Repository). Null = introuvable. */
    public LiveData<ExpirationItem> observeItem(String itemId) {
        if (editedItem == null) editedItem = repository.observeById(itemId);
        return editedItem;
    }

    /**
     * US-09 : enregistre la modification avec les mêmes validations que l'ajout.
     * Si la date change, renewalStarted repasse à false ; les rappels sont reprogrammés dans tous les cas (F-32).
     */
    public void saveEdit(ExpirationItem original, ItemType type, String name, String category,
                         String dateText, int reminderDays, String notes) {
        ItemValidator.Result v = ItemValidator.validate(
                type, name, category, dateText, reminderDays, notes, LocalDate.now());
        if (!v.isValid()) {
            state.setValue(SaveState.fieldErrors(v));
            return;
        }
        state.setValue(SaveState.loading());
        ExpirationItem edited = ItemEditor.apply(original, type, name, category,
                v.expirationDate(), reminderDays, notes, Instant.now());
        repository.update(edited, result -> {
            if (!result.isSuccess()) {
                state.postValue(SaveState.storageError());   // aucun faux succès
                return;
            }
            reminderPlanner.schedule(
                    result.getData(),
                    ReminderDateCalculator.requiresReminderReprogramming(original, result.getData())
            );
            state.postValue(SaveState.success(v));
        });
    }
}
