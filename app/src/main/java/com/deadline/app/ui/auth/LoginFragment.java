package com.deadline.app.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.deadline.app.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginFragment extends Fragment {

    private AuthViewModel viewModel;

    public LoginFragment() {
        super(R.layout.fragment_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        TextInputLayout layoutEmail = view.findViewById(R.id.layout_email);
        TextInputLayout layoutPassword = view.findViewById(R.id.layout_password);
        TextInputEditText inputEmail = view.findViewById(R.id.input_email);
        TextInputEditText inputPassword = view.findViewById(R.id.input_password);
        MaterialButton buttonLogin = view.findViewById(R.id.button_login);
        MaterialButton buttonToRegister = view.findViewById(R.id.button_to_register);
        View progress = view.findViewById(R.id.progress);
        TextView generalError = view.findViewById(R.id.text_general_error);

        buttonLogin.setOnClickListener(v -> viewModel.login(
                String.valueOf(inputEmail.getText()),
                String.valueOf(inputPassword.getText())
        ));

        buttonToRegister.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_login_to_register)
        );

        viewModel.getState().observe(getViewLifecycleOwner(), state -> {
            boolean loading = state.status == AuthState.Status.LOADING;

            buttonLogin.setEnabled(!loading);
            buttonToRegister.setEnabled(!loading);
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);

            layoutEmail.setError(
                    state.emailError == 0 ? null : getString(state.emailError)
            );
            layoutPassword.setError(
                    state.passwordError == 0 ? null : getString(state.passwordError)
            );

            if (state.generalError != 0) {
                generalError.setText(state.generalError);
                generalError.setVisibility(View.VISIBLE);
            } else {
                generalError.setVisibility(View.GONE);
            }

            if (state.status == AuthState.Status.SUCCESS) {
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_login_to_dashboard);
            }
        });
    }
}
