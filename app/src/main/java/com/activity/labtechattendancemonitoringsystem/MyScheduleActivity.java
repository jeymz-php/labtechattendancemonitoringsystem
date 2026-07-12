package com.activity.labtechattendancemonitoringsystem;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyScheduleActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvOfficeHours;
    private RecyclerView rvSchedule;
    private ScheduleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_schedule);

        EdgeToEdgeUtils.apply(this, findViewById(R.id.rootMySchedule), true);

        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            Toast.makeText(this, "Sign in to view your schedule.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView btnBack = findViewById(R.id.btnBack);
        tvOfficeHours = findViewById(R.id.tvOfficeHours);
        rvSchedule = findViewById(R.id.rvSchedule);

        btnBack.setOnClickListener(v -> finish());

        adapter = new ScheduleAdapter();
        rvSchedule.setLayoutManager(new LinearLayoutManager(this));
        rvSchedule.setAdapter(adapter);

        loadOfficeHours();
        loadSchedule();
    }

    private void loadOfficeHours() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.officeHours().enqueue(new Callback<OfficeHoursResponse>() {
            @Override
            public void onResponse(Call<OfficeHoursResponse> call, Response<OfficeHoursResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    OfficeHoursResponse body = response.body();
                    if ("force_open".equals(body.getMode())) {
                        tvOfficeHours.setText("Office hours: Open at all times");
                    } else if ("force_closed".equals(body.getMode())) {
                        tvOfficeHours.setText("Office hours: Closed until further notice");
                    } else {
                        tvOfficeHours.setText("Office hours: " + body.getOpenTime() + " – " + body.getCloseTime());
                    }
                }
            }

            @Override
            public void onFailure(Call<OfficeHoursResponse> call, Throwable t) {
                // Non-critical — leave the default text in place.
            }
        });
    }

    private void loadSchedule() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.mySchedule(session.getBearerToken()).enqueue(new Callback<ScheduleResponse>() {
            @Override
            public void onResponse(Call<ScheduleResponse> call, Response<ScheduleResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getSchedule() != null) {
                    adapter.setItems(response.body().getSchedule());
                } else {
                    Toast.makeText(MyScheduleActivity.this, "Couldn't load your schedule.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ScheduleResponse> call, Throwable t) {
                Toast.makeText(MyScheduleActivity.this, "Couldn't reach the server.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}