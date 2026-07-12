package com.activity.labtechattendancemonitoringsystem;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 101;

    private EditText etFullName, etStudentNumber, etEmail;
    private Spinner spCampus, spProgram;
    private Button btnProceed;
    private ImageView ivProfilePreview;

    private Uri selectedPhotoUri;

    private final ActivityResultLauncher<ScanOptions> qrScannerLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    etStudentNumber.setText(result.getContents());
                }
            });

    private final ActivityResultLauncher<String> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedPhotoUri = uri;
                    Glide.with(this)
                            .load(uri)
                            .circleCrop()
                            .into(ivProfilePreview);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EdgeToEdgeUtils.apply(this, findViewById(R.id.rootRegister), true);

        TextView btnBack = findViewById(R.id.btnBack);
        etFullName = findViewById(R.id.etFullName);
        etStudentNumber = findViewById(R.id.etStudentNumber);
        etEmail = findViewById(R.id.etEmail);
        spCampus = findViewById(R.id.spCampus);
        spProgram = findViewById(R.id.spProgram);
        ImageButton btnScanQr = findViewById(R.id.btnScanQr);
        btnProceed = findViewById(R.id.btnProceed);
        ivProfilePreview = findViewById(R.id.ivProfilePreview);
        TextView tvUploadPhoto = findViewById(R.id.tvUploadPhoto);

        btnBack.setOnClickListener(v -> finish());

        ArrayAdapter<CharSequence> campusAdapter = ArrayAdapter.createFromResource(
                this, R.array.campus_array, R.layout.spinner_item);
        campusAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spCampus.setAdapter(campusAdapter);

        ArrayAdapter<CharSequence> programAdapter = ArrayAdapter.createFromResource(
                this, R.array.program_array, R.layout.spinner_item);
        programAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spProgram.setAdapter(programAdapter);

        btnScanQr.setOnClickListener(v -> requestCameraAndScan());

        View.OnClickListener pickPhoto = v -> photoPickerLauncher.launch("image/*");
        ivProfilePreview.setOnClickListener(pickPhoto);
        tvUploadPhoto.setOnClickListener(pickPhoto);

        btnProceed.setOnClickListener(v -> validateAndShowTerms());
    }

    private void requestCameraAndScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            launchScanner();
        }
    }

    private void launchScanner() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setPrompt("Scan the QR code on your University ID");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        qrScannerLauncher.launch(options);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            launchScanner();
        } else {
            Toast.makeText(this, "Camera permission is needed to scan your ID.", Toast.LENGTH_SHORT).show();
        }
    }

    private void validateAndShowTerms() {
        String fullName = etFullName.getText().toString().trim();
        String studentNumber = etStudentNumber.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(studentNumber) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please fill out all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        showTermsDialog(fullName, studentNumber, email);
    }

    private void showTermsDialog(String fullName, String studentNumber, String email) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_terms_privacy, null);
        CheckBox cbAgree = dialogView.findViewById(R.id.cbAgree);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnAgreeRegister = dialogView.findViewById(R.id.btnAgreeRegister);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        btnAgreeRegister.setEnabled(false);
        cbAgree.setOnCheckedChangeListener((buttonView, isChecked) -> btnAgreeRegister.setEnabled(isChecked));

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnAgreeRegister.setOnClickListener(v -> {
            dialog.dismiss();
            submitRegistration(fullName, studentNumber, email);
        });

        dialog.show();
    }

    private void submitRegistration(String fullName, String studentNumber, String email) {
        String campus = spCampus.getSelectedItem().toString();
        String program = spProgram.getSelectedItem().toString();

        btnProceed.setEnabled(false);
        btnProceed.setText("Registering...");

        MultipartBody.Part photoPart = null;
        if (selectedPhotoUri != null) {
            try {
                photoPart = FileUtils.createImagePart(this, selectedPhotoUri, "profile_picture");
            } catch (Exception e) {
                photoPart = null;
            }
        }

        RequestBody fullNameBody = FileUtils.createTextPart(fullName);
        RequestBody studentNumberBody = FileUtils.createTextPart(studentNumber);
        RequestBody campusBody = FileUtils.createTextPart(campus);
        RequestBody programBody = FileUtils.createTextPart(program);
        RequestBody emailBody = FileUtils.createTextPart(email);

        ApiService api = ApiClient.getClient().create(ApiService.class);

        api.register(fullNameBody, studentNumberBody, campusBody, programBody, emailBody, photoPart)
                .enqueue(new Callback<RegisterResponse>() {
                    @Override
                    public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                        btnProceed.setEnabled(true);
                        btnProceed.setText("Proceed");

                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(RegisterActivity.this,
                                    "Registered as " + response.body().getStaffId() + ". Wait for LabTech Office approval.",
                                    Toast.LENGTH_LONG).show();

                            Intent result = new Intent();
                            result.putExtra("staffId", response.body().getStaffId());
                            setResult(RESULT_OK, result);
                            finish();

                        } else {
                            showApiError(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<RegisterResponse> call, Throwable t) {
                        btnProceed.setEnabled(true);
                        btnProceed.setText("Proceed");
                        Toast.makeText(RegisterActivity.this,
                                "Couldn't reach the server. Check your connection and try again.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showApiError(Response<RegisterResponse> response) {
        try {
            String errorBody = response.errorBody() != null ? response.errorBody().string() : null;
            if (errorBody == null) {
                Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiErrorResponse error = new Gson().fromJson(errorBody, ApiErrorResponse.class);

            if (error.getErrors() != null && !error.getErrors().isEmpty()) {
                for (Map.Entry<String, List<String>> entry : error.getErrors().entrySet()) {
                    Toast.makeText(this, entry.getValue().get(0), Toast.LENGTH_LONG).show();
                    return;
                }
            }

            Toast.makeText(this, error.getMessage() != null ? error.getMessage() : "Registration failed.", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}