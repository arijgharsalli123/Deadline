package com.deadline.app.ui.guide;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.repository.ItemRepository;

/** US-16 : lit l'élément (filtré par userId dans le Repository). La fiche vient de CatalogRepository. */
public class GuideViewModel extends ViewModel {
    private final ItemRepository repository;
    private LiveData<ExpirationItem> item;

    public GuideViewModel(ItemRepository repository) { this.repository = repository; }

    public LiveData<ExpirationItem> observeItem(String itemId) {
        if (item == null) item = repository.observeById(itemId);
        return item;
    }
}
