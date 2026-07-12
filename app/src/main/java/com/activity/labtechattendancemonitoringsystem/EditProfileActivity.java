package com.activity.labtechattendancemonitoringsystem;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private SessionManager session;
    private ImageView ivEditAvatar;
    private EditText etFullName, etNewEmail, etOtp;
    private TextView tvCurrentEmail, tvOtpSentTo;
    private LinearLayout emailStepOne, emailStepTwo;
    private Button btnSaveProfile, btnSendCode, btnConfirmOtp;

    private Uri selectedPhotoUri;
    private boolean removePhotoRequested = false;

    private final ActivityResultLauncher<String> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedPhotoUri = uri;
                    removePhotoRequested = false;
                    Glide.with(this).load(uri).circleCrop().into(ivEditAvatar);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        EdgeToEdgeUtils.apply(this, findViewById(R.id.rootEditProfile), true);

        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            finish();
            return;
        }

        TextView btnBack = findViewById(R.id.btnBack);
        ivEditAvatar = findViewById(R.id.ivEditAvatar);
        TextView tvChangePhoto = findViewById(R.id.tvChangePhoto);
        TextView tvRemovePhoto = findViewById(R.id.tvRemovePhoto);
        etFullName = findViewById(R.id.etFullName);
        TextView tvStudentNumberLocked = findViewById(R.id.tvStudentNumberLocked);
        TextView tvCampusLocked = findViewById(R.id.tvCampusLocked);
        TextView tvProgramLocked = findViewById(R.id.tvProgramLocked);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        tvCurrentEmail = findViewById(R.id.tvCurrentEmail);
        emailStepOne = findViewById(R.id.emailStepOne);
        emailStepTwo = findViewById(R.id.emailStepTwo);
        etNewEmail = findViewById(R.id.etNewEmail);
        etOtp = findViewById(R.id.etOtp);
        tvOtpSentTo = findViewById(R.id.tvOtpSentTo);
        btnSendCode = findViewById(R.id.btnSendCode);
        btnConfirmOtp = findViewById(R.id.btnConfirmOtp);

        btnBack.setOnClickListener(v -> finish());

        etFullName.setText(session.getFullName());
        tvStudentNumberLocked.setText(session.getStaffId() != null ? session.getStaffId().replace("LT-", "") : "—");
        tvCampusLocked.setText(session.getCampus());
        tvProgramLocked.setText(session.getProgram());
        tvCurrentEmail.setText("Current: " + session.getEmail());

        if (session.getProfilePictureUrl() != null) {
            Glide.with(this).load(session.getProfilePictureUrl()).circleCrop().placeholder(R.drawable.ic_camera).into(ivEditAvatar);
        }

        View.OnClickListener pickPhoto = v -> photoPickerLauncher.launch("image/*");
        ivEditAvatar.setOnClickListener(pickPhoto);
        tvChangePhoto.setOnClickListener(pickPhoto);

        tvRemovePhoto.setOnClickListener(v -> {
            removePhotoRequested = true;
            selectedPhotoUri = null;
            ivEditAvatar.setImageResource(R.drawable.ic_camera);
        });

        btnSaveProfile.setOnClickListener(v -> saveProfile());
        btnSendCode.setOnClickListener(v -> sendEmailCode());
        btnConfirmOtp.setOnClickListener(v -> confirmEmailCode());
    }

    private void saveProfile() {
        String fullName = etFullName.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            Toast.makeText(this, "Full name cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Saving...");

        RequestBody fullNameBody = FileUtils.createTextPart(fullName);
        RequestBody removePictureBody = FileUtils.createTextPart(removePhotoRequested ? "1" : "0");

        MultipartBody.Part photoPart = null;
        if (selectedPhotoUri != null) {
            try {
                photoPart = FileUtils.createImagePart(this, selectedPhotoUri, "profile_picture");
            } catch (Exception e) {
                photoPart = null;
            }
        }

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.updateProfile(session.getBearerToken(), fullNameBody, removePictureBody, photoPart)
                .enqueue(new Callback<UpdateProfileResponse>() {
                    @Override
                    public void onResponse(Call<UpdateProfileResponse> call, Response<UpdateProfileResponse> response) {
                        btnSaveProfile.setEnabled(true);
                        btnSaveProfile.setText("Save changes");

                        if (response.isSuccessful() && response.body() != null && response.body().getStaff() != null) {
                            LoginResponse.StaffData staff = response.body().getStaff();
                            session.updateProfile(staff.getFullName(), staff.getEmail(), staff.getProfilePictureUrl());
                            Toast.makeText(EditProfileActivity.this, "Profile updated.", Toast.LENGTH_SHORT).show();
                            selectedPhotoUri = null;
                            removePhotoRequested = false;
                        } else {
                            Toast.makeText(EditProfileActivity.this, "Couldn't update your profile.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<UpdateProfileResponse> call, Throwable t) {
                        btnSaveProfile.setEnabled(true);
                        btnSaveProfile.setText("Save changes");
                        Toast.makeText(EditProfileActivity.this, "Couldn't reach the server.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendEmailCode() {
        String newEmail = etNewEmail.getText().toString().trim();

        if (TextUtils.isEmpty(newEmail)) {
            Toast.makeText(this, "Enter a new email address.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSendCode.setEnabled(false);
        btnSendCode.setText("Sending...");

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.requestEmailChange(session.getBearerToken(), new RequestEmailChangeRequest(newEmail))
                .enqueue(new Callback<SimpleMessageResponse>() {
                    @Override
                    public void onResponse(Call<SimpleMessageResponse> call, Response<SimpleMessageResponse> response) {
                        btnSendCode.setEnabled(true);
                        btnSendCode.setText("Send verification code");

                        if (response.isSuccessful()) {
                            tvOtpSentTo.setText("Code sent to " + newEmail + ". Enter it below.");
                            emailStepOne.setVisibility(View.GONE);
                            emailStepTwo.setVisibility(View.VISIBLE);
                        } else {
                            showError(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                        btnSendCode.setEnabled(true);
                        btnSendCode.setText("Send verification code");
                        Toast.makeText(EditProfileActivity.this, "Couldn't reach the server.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void confirmEmailCode() {
        String otp = etOtp.getText().toString().trim();

        if (TextUtils.isEmpty(otp)) {
            Toast.makeText(this, "Enter the verification code.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnConfirmOtp.setEnabled(false);
        btnConfirmOtp.setText("Confirming...");

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.confirmEmailChange(session.getBearerToken(), new ConfirmEmailChangeRequest(otp))
                .enqueue(new Callback<SimpleMessageResponse>() {
                    @Override
                    public void onResponse(Call<SimpleMessageResponse> call, Response<SimpleMessageResponse> response) {
                        btnConfirmOtp.setEnabled(true);
                        btnConfirmOtp.setText("Confirm email change");

                        if (response.isSuccessful()) {
                            String newEmail = etNewEmail.getText().toString().trim();
                            session.updateProfile(session.getFullName(), newEmail, session.getProfilePictureUrl());
                            tvCurrentEmail.setText("Current: " + newEmail);
                            emailStepTwo.setVisibility(View.GONE);
                            emailStepOne.setVisibility(View.VISIBLE);
                            etNewEmail.setText("");
                            etOtp.setText("");
                            Toast.makeText(EditProfileActivity.this, "Email address updated.", Toast.LENGTH_SHORT).show();
                        } else {
                            showError(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                        btnConfirmOtp.setEnabled(true);
                        btnConfirmOtp.setText("Confirm email change");
                        Toast.makeText(EditProfileActivity.this, "Couldn't reach the server.", Toast.LENGTH_SHORT).show();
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