package com.deadline.app.data.auth;

import androidx.lifecycle.LiveData;

public interface ObservableUserIdProvider extends UserIdProvider {
    LiveData<String> observeUserId();
}