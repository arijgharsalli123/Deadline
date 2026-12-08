package com.deadline.app.ui.auth;

import android.app.Application;
import android.util.Patterns;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.deadline.app.R;
import com.deadline.app.data.auth.AuthRepository;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.local.UserSettings;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public class AuthViewModel extends AndroidViewModel {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final AuthRepository authRepository = new AuthRepository();
    private final AppDatabase db;
    private final MutableLiveData<AuthState> state =
            new MutableLiveData<>(AuthState.idle());

    public AuthViewModel(@NonNull Application app) {
        super(app);
        db = AppDatabase.getInstance(app);
    }

    public LiveData<AuthState> getState() {
        return state;
    }

    public void register(String email, String password, String confirm) {
        if (isLoading()) return;

        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;

        int emailErr = validateEmail(email);
        int passErr = validatePassword(password);
        int confirmErr = password.equals(confirm)
                ? 0 : R.string.auth_error_password_mismatch;

        if (emailErr != 0 || passErr != 0 || confirmErr != 0) {
            state.setValue(AuthState.fieldErrors(emailErr, passErr, confirmErr));
            return;
        }

        state.setValue(AuthState.loading());

        authRepository.register(email, password, result -> {
            if (result.isSuccess()) {
                createDefaultSettings(result.getData());
            } else {
                state.postValue(AuthState.error(errorFor(result.getError())));
            }
        });
    }

    public void login(String email, String password) {
        if (isLoading()) return;

        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;

        int emailErr = validateEmail(email);
        int passErr = password.isEmpty()
                ? R.string.auth_error_password_required : 0;

        if (emailErr != 0 || passErr != 0) {
            state.setValue(AuthState.fieldErrors(emailErr, passErr, 0));
            return;
        }

        state.setValue(AuthState.loading());

        authRepository.login(email, password, result -> {
            if (result.isSuccess()) {
                createDefaultSettings(result.getData());
            } else {
                state.postValue(AuthState.error(errorFor(result.getError())));
            }
        });
    }

    /** Cr├®e les param├¿tres par d├®faut sans ├®craser ceux qui existent. */
    private void createDefaultSettings(String uid) {
        AppDatabase.writeExecutor.execute(() -> {
            try {
                db.settingsDao().insertIfAbsent(new UserSettings(uid));
                state.postValue(AuthState.success());
            } catch (Exception e) {
                state.postValue(AuthState.error(R.string.error_storage));
            }
        });
    }

    private boolean isLoading() {
        AuthState s = state.getValue();
        return s != null && s.status == AuthState.Status.LOADING;
    }

    private int validateEmail(String email) {
        if (email.isEmpty()) return R.string.auth_error_email_required;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return R.string.auth_error_email_invalid;
        }
        return 0;
    }

    private int validatePassword(String password) {
        if (password.isEmpty()) return R.string.auth_error_password_required;
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return R.string.auth_error_password_weak;
        }
        return 0;
    }

    private int errorFor(Exception e) {
        if (e instanceof FirebaseAuthUserCollisionException) {
            return R.string.auth_error_email_taken;
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return R.string.auth_error_password_weak;
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) {
            return R.string.auth_error_credentials;
        }
        if (e instanceof FirebaseNetworkException) {
            return R.string.auth_error_network;
        }
        return R.string.auth_error_generic;
    }
}
