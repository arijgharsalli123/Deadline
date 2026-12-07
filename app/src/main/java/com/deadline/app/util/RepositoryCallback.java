package com.deadline.app.util;

/** Appelé sur un thread d'arrière-plan : le ViewModel utilise postValue(). */
public interface RepositoryCallback<T> {
    void onComplete(Result<T> result);
}