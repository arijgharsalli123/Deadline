package com.deadline.app.data.repository;

import androidx.lifecycle.LiveData;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.util.RepositoryCallback;

import java.util.List;

public interface ItemRepository {

    String currentUserId();

    LiveData<String> observeUserId();

    LiveData<List<ExpirationItem>> observeAll();

    LiveData<ExpirationItem> observeById(String id);

    void insert(ExpirationItem item, RepositoryCallback<ExpirationItem> callback);

    void update(ExpirationItem item, RepositoryCallback<ExpirationItem> callback);

    void delete(String id, RepositoryCallback<Void> callback);
}