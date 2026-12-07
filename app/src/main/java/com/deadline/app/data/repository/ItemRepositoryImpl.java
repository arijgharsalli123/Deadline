package com.deadline.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.deadline.app.data.auth.UserIdProvider;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.local.ItemDao;
import com.deadline.app.util.RepositoryCallback;
import com.deadline.app.util.Result;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;

public class ItemRepositoryImpl implements ItemRepository {

    private final ItemDao dao;
    private final UserIdProvider userIdProvider;
    private final Executor io;

    public ItemRepositoryImpl(ItemDao dao, UserIdProvider userIdProvider, Executor io) {
        this.dao = dao;
        this.userIdProvider = userIdProvider;
        this.io = io;
    }

    @Override
    public LiveData<List<ExpirationItem>> observeAll() {
        String uid = userIdProvider.getCurrentUserId();
        if (uid == null) {
            return new MutableLiveData<>(Collections.emptyList());
        }
        return dao.observeAll(uid);
    }

    @Override
    public LiveData<ExpirationItem> observeById(String id) {
        String uid = userIdProvider.getCurrentUserId();
        if (uid == null) {
            return new MutableLiveData<>(null);
        }
        return dao.observeById(uid, id);
    }

    @Override
    public void insert(ExpirationItem item, RepositoryCallback<ExpirationItem> callback) {
        execute(() -> {
            item.userId = requireUserId();
            dao.insert(item);
            return item;
        }, callback);
    }

    @Override
    public void update(ExpirationItem item, RepositoryCallback<ExpirationItem> callback) {
        execute(() -> {
            String uid = requireUserId();
            if (dao.getByIdSync(uid, item.id) == null) {
                throw new NoSuchElementException("Élément introuvable pour cet utilisateur");
            }
            item.userId = uid;
            dao.update(item);
            return item;
        }, callback);
    }

    @Override
    public void delete(String id, RepositoryCallback<Void> callback) {
        execute(() -> {
            if (dao.deleteById(requireUserId(), id) == 0) {
                throw new NoSuchElementException("Élément introuvable pour cet utilisateur");
            }
            return null;
        }, callback);
    }

    private String requireUserId() {
        String uid = userIdProvider.getCurrentUserId();
        if (uid == null) {
            throw new IllegalStateException("Aucun utilisateur connecté");
        }
        return uid;
    }

    private <T> void execute(Callable<T> task, RepositoryCallback<T> callback) {
        io.execute(() -> {
            Result<T> result;
            try {
                result = Result.success(task.call());
            } catch (Exception e) {
                result = Result.failure(e);
            }
            if (callback != null) {
                callback.onComplete(result);
            }
        });
    }
}