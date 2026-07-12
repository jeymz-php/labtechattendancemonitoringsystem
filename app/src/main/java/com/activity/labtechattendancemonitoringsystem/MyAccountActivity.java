package com.activity.labtechattendancemonitoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class MyAccountActivity extends AppCompatActivity {

    private SessionManager session;
    private ImageView ivProfileAvatar;
    private TextView tvProfileName, tvProfileSub, tvProfileBadge, tvCampusValue, tvProgramValue, tvEmailValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);

        EdgeToEdgeUtils.apply(this, findViewById(R.id.rootMyAccount), false);

        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            finish();
            return;
        }

        TextView btnBack = findViewById(R.id.btnBack);
        ivProfileAvatar = findViewById(R.id.ivProfileAvatar);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileSub = findViewById(R.id.tvProfileSub);
        tvProfileBadge = findViewById(R.id.tvProfileBadge);
        tvCampusValue = findViewById(R.id.tvCampusValue);
        tvProgramValue = findViewById(R.id.tvProgramValue);
        tvEmailValue = findViewById(R.id.tvEmailValue);
        Button btnLogoutAccount = findViewById(R.id.btnLogoutAccount);
        LinearLayout rowMySchedule = findViewById(R.id.rowMySchedule);
        LinearLayout rowAttendanceLogs = findViewById(R.id.rowAttendanceLogs);
        LinearLayout rowEditProfile = findViewById(R.id.rowEditProfile);
        LinearLayout rowChangePassword = findViewById(R.id.rowChangePassword);

        btnBack.setOnClickListener(v -> finish());

        rowMySchedule.setOnClickListener(v ->
                startActivity(new Intent(MyAccountActivity.this, MyScheduleActivity.class)));

        rowAttendanceLogs.setOnClickListener(v ->
                startActivity(new Intent(MyAccountActivity.this, AttendanceLogsActivity.class)));

        rowEditProfile.setOnClickListener(v ->
                startActivity(new Intent(MyAccountActivity.this, EditProfileActivity.class)));

        rowChangePassword.setOnClickListener(v ->
                startActivity(new Intent(MyAccountActivity.this, ChangePasswordActivity.class)));

        btnLogoutAccount.setOnClickListener(v -> {
            session.clearSession();
            Intent intent = new Intent(MyAccountActivity.this, CheckInOutActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        bindProfile();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindProfile();
    }

    private void bindProfile() {
        tvProfileName.setText(session.getFullName());
        tvProfileSub.setText(session.getProgram() + " · LabTech Staff");
        tvProfileBadge.setText("Staff ID " + session.getStaffId());
        tvCampusValue.setText(session.getCampus());
        tvProgramValue.setText(session.getProgram());
        tvEmailValue.setText(session.getEmail());

        if (session.getProfilePictureUrl() != null) {
            Glide.with(this)
                    .load(session.getProfilePictureUrl())
                    .circleCrop()
                    .placeholder(R.drawable.ic_camera)
                    .into(ivProfileAvatar);
        } else {
            ivProfileAvatar.setImageResource(R.drawable.ic_camera);
        }
    }
}