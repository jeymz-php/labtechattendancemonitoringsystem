package com.activity.labtechattendancemonitoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.activity.labtechattendancemonitoringsystem.databinding.ActivityLoginBinding;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        EdgeToEdgeUtils.apply(this, binding.getRoot(), true);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSignIn.setOnClickListener(v -> attemptSignIn());
        binding.tvRegisterLink.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        binding.btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        int selection = binding.etPassword.getSelectionEnd();

        if (passwordVisible) {
            binding.etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            binding.btnTogglePassword.setImageResource(R.drawable.ic_eye);
        } else {
            binding.etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            binding.btnTogglePassword.setImageResource(R.drawable.ic_eye_off);
        }

        binding.etPassword.setTypeface(binding.etStaffId.getTypeface());
        if (selection >= 0) {
            binding.etPassword.setSelection(selection);
        }
    }

    private void attemptSignIn() {
        String staffId = binding.etStaffId.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(staffId) || TextUtils.isEmpty(password)) {
            binding.tvError.setVisibility(android.view.View.VISIBLE);
            return;
        }

        binding.tvError.setVisibility(android.view.View.GONE);
        binding.btnSignIn.setEnabled(false);
        binding.btnSignIn.setText("Signing in...");

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.login(new LoginRequest(staffId, password)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                binding.btnSignIn.setEnabled(true);
                binding.btnSignIn.setText("Sign in");

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse body = response.body();
                    LoginResponse.StaffData staff = body.getStaff();

                    SessionManager session = new SessionManager(LoginActivity.this);
                    session.saveSession(
                            body.getToken(),
                            staff.getStaffId(),
                            staff.getFullName(),
                            staff.getCampus(),
                            staff.getProgram(),
                            staff.getEmail(),
                            staff.getProfilePictureUrl()
                    );

                    setResult(RESULT_OK);
                    finish();

                } else {
                    String message = "Sign in failed.";
                    try {
                        if (response.errorBody() != null) {
                            ApiErrorResponse error = new Gson().fromJson(response.errorBody().string(), ApiErrorResponse.class);
                            if (error.getMessage() != null) message = error.getMessage();
                        }
                    } catch (Exception ignored) {
                    }
                    binding.tvError.setText(message);
                    binding.tvError.setVisibility(android.view.View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                binding.btnSignIn.setEnabled(true);
                binding.btnSignIn.setText("Sign in");
                Toast.makeText(LoginActivity.this, "Couldn't reach the server. Check your connection.", Toast.LENGTH_LONG).show();
            }
        });
    }
}