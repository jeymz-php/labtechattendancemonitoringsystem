package com.activity.labtechattendancemonitoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckInOutActivity extends AppCompatActivity {

    private static final TimeZone MANILA_TZ = TimeZone.getTimeZone("Asia/Manila");

    private TextView tvClock, tvDay, tvHeaderName, tvLogEmpty;
    private EditText etStaffNumber;
    private Button btnTimeIn, btnTimeOut, btnSignIn;
    private ImageView ivAvatar;
    private RecyclerView rvTodayLog;

    private SessionManager session;
    private AttendanceLogAdapter logAdapter;

    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private Runnable clockRunnable;

    private final ActivityResultLauncher<Intent> loginLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::onLoginResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkin_out);

        EdgeToEdgeUtils.apply(this, findViewById(R.id.rootCheckInOut), true);

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 200);
            }
        }

        session = new SessionManager(this);

        tvClock = findViewById(R.id.tvClock);
        tvDay = findViewById(R.id.tvDay);
        tvHeaderName = findViewById(R.id.tvHeaderName);
        tvLogEmpty = findViewById(R.id.tvLogEmpty);
        etStaffNumber = findViewById(R.id.etStaffNumber);
        btnTimeIn = findViewById(R.id.btnTimeIn);
        btnTimeOut = findViewById(R.id.btnTimeOut);
        btnSignIn = findViewById(R.id.btnSignIn);
        ivAvatar = findViewById(R.id.ivAvatar);
        rvTodayLog = findViewById(R.id.rvTodayLog);

        logAdapter = new AttendanceLogAdapter();
        rvTodayLog.setLayoutManager(new LinearLayoutManager(this));
        rvTodayLog.setAdapter(logAdapter);

        btnSignIn.setOnClickListener(v ->
                loginLauncher.launch(new Intent(CheckInOutActivity.this, LoginActivity.class)));

        ivAvatar.setOnClickListener(this::showAccountMenu);

        btnTimeIn.setOnClickListener(v -> submitAttendance(true));
        btnTimeOut.setOnClickListener(v -> submitAttendance(false));

        startClock();
        refreshHeaderState();
        loadTodayLog();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshHeaderState();
        loadTodayLog();
    }

    private void onLoginResult(ActivityResult result) {
        refreshHeaderState();
        loadTodayLog();
    }

    private void refreshHeaderState() {
        if (session.isLoggedIn()) {
            tvHeaderName.setText(session.getFullName());
            btnSignIn.setVisibility(View.GONE);
            ivAvatar.setVisibility(View.VISIBLE);

            if (session.getProfilePictureUrl() != null) {
                Glide.with(this)
                        .load(session.getProfilePictureUrl())
                        .circleCrop()
                        .placeholder(R.drawable.ic_camera)
                        .into(ivAvatar);
            } else {
                ivAvatar.setImageResource(R.drawable.ic_camera);
            }

            etStaffNumber.setText(session.getStaffId());
        } else {
            tvHeaderName.setText("Guest");
            btnSignIn.setVisibility(View.VISIBLE);
            ivAvatar.setVisibility(View.GONE);
        }
    }

    private void showAccountMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_account, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_my_account) {
                startActivity(new Intent(CheckInOutActivity.this, MyAccountActivity.class));
                return true;
            } else if (id == R.id.menu_logout) {
                session.clearSession();
                refreshHeaderState();
                etStaffNumber.setText("");
                Toast.makeText(this, "Logged out.", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void startClock() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm:ss a", Locale.US);
        timeFormat.setTimeZone(MANILA_TZ);

        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE, MMMM d", Locale.US);
        dayFormat.setTimeZone(MANILA_TZ);

        clockRunnable = new Runnable() {
            @Override
            public void run() {
                Date now = new Date();
                tvClock.setText(timeFormat.format(now));
                tvDay.setText(dayFormat.format(now) + " · Live");
                clockHandler.postDelayed(this, 1000);
            }
        };

        clockHandler.post(clockRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (clockRunnable != null) {
            clockHandler.removeCallbacks(clockRunnable);
        }
    }

    private void submitAttendance(boolean isTimeIn) {
        String identifier = etStaffNumber.getText().toString().trim();

        if (TextUtils.isEmpty(identifier)) {
            Toast.makeText(this, "Enter your Staff ID or Student Number.", Toast.LENGTH_SHORT).show();
            return;
        }

        setButtonsEnabled(false);

        ApiService api = ApiClient.getClient().create(ApiService.class);
        KioskAttendanceRequest request = new KioskAttendanceRequest(identifier);

        Call<KioskAttendanceResponse> call = isTimeIn ? api.kioskTimeIn(request) : api.kioskTimeOut(request);

        call.enqueue(new Callback<KioskAttendanceResponse>() {
            @Override
            public void onResponse(Call<KioskAttendanceResponse> call, Response<KioskAttendanceResponse> response) {
                setButtonsEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    KioskAttendanceResponse body = response.body();
                    String name = body.getStaffName() != null ? body.getStaffName() : "Staff";
                    String time = body.getTime() != null ? body.getTime() : "";

                    String action = isTimeIn ? "Timed in" : "Timed out";
                    Toast.makeText(CheckInOutActivity.this,
                            name + " — " + action + " at " + time,
                            Toast.LENGTH_LONG).show();

                    if (isTimeIn && "late".equals(body.getStatus())) {
                        NotificationHelper.showLateTimeInAlert(CheckInOutActivity.this, name, time);
                    }

                    if (!session.isLoggedIn()) {
                        etStaffNumber.setText("");
                    }

                    loadTodayLog();

                } else {
                    showErrorFromResponse(response);
                }
            }

            @Override
            public void onFailure(Call<KioskAttendanceResponse> call, Throwable t) {
                setButtonsEnabled(true);
                Toast.makeText(CheckInOutActivity.this,
                        "Couldn't reach the server. Check your connection.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadTodayLog() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.todayLogAll().enqueue(new Callback<TodayLogResponse>() {
            @Override
            public void onResponse(Call<TodayLogResponse> call, Response<TodayLogResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getLogs() != null
                        && !response.body().getLogs().isEmpty()) {
                    tvLogEmpty.setVisibility(View.GONE);
                    rvTodayLog.setVisibility(View.VISIBLE);
                    logAdapter.setItems(response.body().getLogs());
                } else {
                    tvLogEmpty.setVisibility(View.VISIBLE);
                    rvTodayLog.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<TodayLogResponse> call, Throwable t) {
                tvLogEmpty.setVisibility(View.VISIBLE);
                rvTodayLog.setVisibility(View.GONE);
            }
        });
    }

    private void showErrorFromResponse(Response<KioskAttendanceResponse> response) {
        try {
            String errorBody = response.errorBody() != null ? response.errorBody().string() : null;
            if (errorBody != null) {
                KioskAttendanceResponse parsed = new Gson().fromJson(errorBody, KioskAttendanceResponse.class);
                if (parsed != null && parsed.getMessage() != null) {
                    Toast.makeText(this, parsed.getMessage(), Toast.LENGTH_LONG).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        Toast.makeText(this, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnTimeIn.setEnabled(enabled);
        btnTimeOut.setEnabled(enabled);
    }
}