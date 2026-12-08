package com.deadline.app.ui.auth;

import androidx.annotation.StringRes;

public class AuthState {
    public enum Status { IDLE, LOADING, SUCCESS, ERROR }

    public final Status status;
    @StringRes public final int emailError;
    @StringRes public final int passwordError;
    @StringRes public final int confirmError;
    @StringRes public final int generalError;

    private AuthState(Status s, int email, int password, int confirm, int general) {
        this.status = s;
        this.emailError = email;
        this.passwordError = password;
        this.confirmError = confirm;
        this.generalError = general;
    }

    public static AuthState idle() {
        return new AuthState(Status.IDLE, 0, 0, 0, 0);
    }

    public static AuthState loading() {
        return new AuthState(Status.LOADING, 0, 0, 0, 0);
    }

    public static AuthState success() {
        return new AuthState(Status.SUCCESS, 0, 0, 0, 0);
    }

    public static AuthState fieldErrors(int email, int password, int confirm) {
        return new AuthState(Status.ERROR, email, password, confirm, 0);
    }

    public static AuthState error(@StringRes int general) {
        return new AuthState(Status.ERROR, 0, 0, 0, general);
    }
}
