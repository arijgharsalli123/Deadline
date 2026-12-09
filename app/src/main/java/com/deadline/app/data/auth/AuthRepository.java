package com.deadline.app.data.auth;

import com.deadline.app.util.RepositoryCallback;
import com.deadline.app.util.Result;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/** Enveloppe de FirebaseAuth. Les callbacks sont appel├®s sur le thread principal. */
public class AuthRepository implements UserIdProvider {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    @Override
    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public void register(String email, String password, RepositoryCallback<String> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(r -> callback.onComplete(Result.success(r.getUser().getUid())))
                .addOnFailureListener(e -> callback.onComplete(Result.failure(e)));
    }

    public void login(String email, String password, RepositoryCallback<String> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(r -> callback.onComplete(Result.success(r.getUser().getUid())))
                .addOnFailureListener(e -> callback.onComplete(Result.failure(e)));
    }

    public void logout() {
        auth.signOut();
    }
}
