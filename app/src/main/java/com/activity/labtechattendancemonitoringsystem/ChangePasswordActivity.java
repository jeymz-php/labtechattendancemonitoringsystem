package com.activity.labtechattendancemonitoringsystem;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChangePasswordActivity extends AppCompatActivity {

    private SessionManager session;

    private EditText etCurrentPassword, etNewPassword, etConfirmPassword;
    private ImageButton btnToggleCurrent, btnToggleNew, btnToggleConfirm;
    private View bar1, bar2, bar3, bar4;
    private TextView tvStrengthLabel;
    private Button btnUpdatePassword;

    private boolean currentVisible = false, newVisible = false, confirmVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        EdgeToEdgeUtils.apply(this, findViewById(R.id.rootChangePassword), true);

        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            finish();
            return;
        }

        TextView btnBack = findViewById(R.id.btnBack);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnToggleCurrent = findViewById(R.id.btnToggleCurrent);
        btnToggleNew = findViewById(R.id.btnToggleNew);
        btnToggleConfirm = findViewById(R.id.btnToggleConfirm);
        bar1 = findViewById(R.id.bar1);
        bar2 = findViewById(R.id.bar2);
        bar3 = findViewById(R.id.bar3);
        bar4 = findViewById(R.id.bar4);
        tvStrengthLabel = findViewById(R.id.tvStrengthLabel);
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);

        btnBack.setOnClickListener(v -> finish());

        btnToggleCurrent.setOnClickListener(v -> {
            currentVisible = !currentVisible;
            toggleVisibility(etCurrentPassword, btnToggleCurrent, currentVisible);
        });

        btnToggleNew.setOnClickListener(v -> {
            newVisible = !newVisible;
            toggleVisibility(etNewPassword, btnToggleNew, newVisible);
        });

        btnToggleConfirm.setOnClickListener(v -> {
            confirmVisible = !confirmVisible;
            toggleVisibility(etConfirmPassword, btnToggleConfirm, confirmVisible);
        });

        etNewPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { updateStrengthMeter(s.toString()); }
        });

        btnUpdatePassword.setOnClickListener(v -> submitChangePassword());
    }

    private void toggleVisibility(EditText field, ImageButton toggleButton, boolean visible) {
        int selection = field.getSelectionEnd();
        if (visible) {
            field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            toggleButton.setImageResource(R.drawable.ic_eye);
        } else {
            field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            toggleButton.setImageResource(R.drawable.ic_eye_off);
        }
        field.setTypeface(etCurrentPassword.getTypeface());
        if (selection >= 0) field.setSelection(selection);
    }

    private void updateStrengthMeter(String password) {
        int score = calculateStrength(password);

        View[] bars = {bar1, bar2, bar3, bar4};
        int activeColor;
        String label;

        if (password.isEmpty()) {
            for (View bar : bars) bar.setBackgroundColor(getColor(R.color.border));
            tvStrengthLabel.setText("Enter a new password");
            tvStrengthLabel.setTextColor(getColor(R.color.muted));
            return;
        }

        if (score <= 1) {
            activeColor = getColor(R.color.danger);
            label = "Weak password";
        } else if (score == 2) {
            activeColor = getColor(R.color.warn);
            label = "Fair password";
        } else if (score == 3) {
            activeColor = getColor(R.color.primary);
            label = "Good password";
        } else {
            activeColor = getColor(R.color.primary_dark);
            label = "Strong password";
        }

        for (int i = 0; i < bars.length; i++) {
            bars[i].setBackgroundColor(i < score ? activeColor : getColor(R.color.border));
        }

        tvStrengthLabel.setText(label);
        tvStrengthLabel.setTextColor(activeColor);
    }

    private int calculateStrength(String password) {
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[a-z].*") && password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[^a-zA-Z0-9].*") && password.length() >= 10) score++;
        return Math.min(score, 4);
    }

    private void submitChangePassword() {
        String current = etCurrentPassword.getText().toString().trim();
        String newPass = etNewPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(current) || TextUtils.isEmpty(newPass) || TextUtils.isEmpty(confirm)) {
            Toast.makeText(this, "Please fill out all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPass.length() < 8) {
            Toast.makeText(this, "New password must be at least 8 characters.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirm)) {
            Toast.makeText(this, "New password and confirmation don't match.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnUpdatePassword.setEnabled(false);
        btnUpdatePassword.setText("Updating...");

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.changePassword(session.getBearerToken(), new ChangePasswordRequest(current, newPass, confirm))
                .enqueue(new Callback<SimpleMessageResponse>() {
                    @Override
                    public void onResponse(Call<SimpleMessageResponse> call, Response<SimpleMessageResponse> response) {
                        btnUpdatePassword.setEnabled(true);
                        btnUpdatePassword.setText("Update password");

                        if (response.isSuccessful()) {
                            Toast.makeText(ChangePasswordActivity.this, "Password changed successfully.", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            showError(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                        btnUpdatePassword.setEnabled(true);
                        btnUpdatePassword.setText("Update password");
                        Toast.makeText(ChangePasswordActivity.this, "Couldn't reach the server.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showError(Response<SimpleMessageResponse> response) {
        try {
            String errorBody = response.errorBody() != null ? response.errorBody().string() : null;
            if (errorBody != null) {
                SimpleMessageResponse parsed = new Gson().fromJson(errorBody, SimpleMessageResponse.class);
                if (parsed != null && parsed.getMessage() != null) {
                    Toast.makeText(this, parsed.getMessage(), Toast.LENGTH_LONG).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        Toast.makeText(this, "Something went wrong.", Toast.LENGTH_SHORT).show();
    }
}