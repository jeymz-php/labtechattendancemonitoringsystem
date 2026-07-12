package com.activity.labtechattendancemonitoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class MyAccountActivity extends AppCompatActivity {

    private SessionManager session;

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
        ImageView ivProfileAvatar = findViewById(R.id.ivProfileAvatar);
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileSub = findViewById(R.id.tvProfileSub);
        TextView tvProfileBadge = findViewById(R.id.tvProfileBadge);
        TextView tvCampusValue = findViewById(R.id.tvCampusValue);
        TextView tvProgramValue = findViewById(R.id.tvProgramValue);
        TextView tvEmailValue = findViewById(R.id.tvEmailValue);
        Button btnLogoutAccount = findViewById(R.id.btnLogoutAccount);

        btnBack.setOnClickListener(v -> finish());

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
        }

        btnLogoutAccount.setOnClickListener(v -> {
            session.clearSession();
            Intent intent = new Intent(MyAccountActivity.this, CheckInOutActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}