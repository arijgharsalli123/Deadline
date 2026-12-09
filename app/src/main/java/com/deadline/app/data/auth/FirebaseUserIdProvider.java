package com.deadline.app.data.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class FirebaseUserIdProvider implements ObservableUserIdProvider {

    private final FirebaseAuth auth;
    private final MutableLiveData<String> currentUserId = new MutableLiveData<>();
    private boolean listening;

    private final FirebaseAuth.AuthStateListener authStateListener =
            firebaseAuth -> publishCurrentUser();

    public FirebaseUserIdProvider() {
        this.auth = FirebaseAuth.getInstance();
    }

    @Override
    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    @Override
    public LiveData<String> observeUserId() {
        return currentUserId;
    }

    public void startListening() {
        if (listening) return;
        listening = true;
        auth.addAuthStateListener(authStateListener);
        publishCurrentUser();
    }

    public void stopListening() {
        if (!listening) return;
        auth.removeAuthStateListener(authStateListener);
        listening = false;
    }

    private void publishCurrentUser() {
        currentUserId.postValue(getCurrentUserId());
    }
}