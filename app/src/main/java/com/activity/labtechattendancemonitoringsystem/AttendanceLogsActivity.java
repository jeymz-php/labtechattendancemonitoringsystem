package com.activity.labtechattendancemonitoringsystem;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AttendanceLogsActivity extends AppCompatActivity {

    private static final TimeZone MANILA_TZ = TimeZone.getTimeZone("Asia/Manila");

    private SessionManager session;
    private TextView chipWeek, chipMonth, chipAll, tvEmptyLogs;
    private RecyclerView rvHistory;
    private HistoryLogAdapter adapter;
    private Button btnGeneratePdf;

    private String currentFrom = null;
    private String currentTo = null;

    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_logs);

        EdgeToEdgeUtils.apply(this, findViewById(R.id.rootAttendanceLogs), true);

        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            Toast.makeText(this, "Sign in to view your attendance logs.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView btnBack = findViewById(R.id.btnBack);
        chipWeek = findViewById(R.id.chipWeek);
        chipMonth = findViewById(R.id.chipMonth);
        chipAll = findViewById(R.id.chipAll);
        tvEmptyLogs = findViewById(R.id.tvEmptyLogs);
        rvHistory = findViewById(R.id.rvHistory);
        btnGeneratePdf = findViewById(R.id.btnGeneratePdf);

        adapter = new HistoryLogAdapter();
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        chipWeek.setOnClickListener(v -> selectFilter(chipWeek, 7));
        chipMonth.setOnClickListener(v -> selectFilter(chipMonth, 30));
        chipAll.setOnClickListener(v -> selectFilter(chipAll, -1));

        btnGeneratePdf.setOnClickListener(v -> generatePdf());

        selectFilter(chipWeek, 7);
    }

    private void selectFilter(TextView selectedChip, int daysBack) {
        for (TextView chip : new TextView[]{chipWeek, chipMonth, chipAll}) {
            if (chip == selectedChip) {
                chip.setBackgroundResource(R.drawable.bg_pill_on);
                chip.setTextColor(getColor(R.color.primary_dark));
            } else {
                chip.setBackgroundResource(R.drawable.bg_input_field);
                chip.setTextColor(getColor(R.color.muted));
            }
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        dateFormat.setTimeZone(MANILA_TZ);

        if (daysBack < 0) {
            currentFrom = null;
            currentTo = null;
        } else {
            Calendar cal = Calendar.getInstance(MANILA_TZ);
            currentTo = dateFormat.format(cal.getTime());
            cal.add(Calendar.DAY_OF_YEAR, -daysBack);
            currentFrom = dateFormat.format(cal.getTime());
        }

        loadHistory();
    }

    private void loadHistory() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.history(session.getBearerToken(), currentFrom, currentTo).enqueue(new Callback<HistoryResponse>() {
            @Override
            public void onResponse(Call<HistoryResponse> call, Response<HistoryResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getLogs() != null && !response.body().getLogs().isEmpty()) {
                    tvEmptyLogs.setVisibility(View.GONE);
                    rvHistory.setVisibility(View.VISIBLE);
                    adapter.setItems(response.body().getLogs());
                } else {
                    tvEmptyLogs.setVisibility(View.VISIBLE);
                    rvHistory.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<HistoryResponse> call, Throwable t) {
                Toast.makeText(AttendanceLogsActivity.this, "Couldn't load logs. Check your connection.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generatePdf() {
        btnGeneratePdf.setEnabled(false);
        btnGeneratePdf.setText("Generating...");

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.attendanceReportPdf(session.getBearerToken(), currentFrom, currentTo).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Reading a @Streaming ResponseBody performs real network I/O,
                    // so it must happen off the main thread or it silently fails
                    // (NetworkOnMainThreadException) even though onResponse() itself
                    // runs on the UI thread by default.
                    ResponseBody body = response.body();
                    ioExecutor.execute(() -> saveAndOpenPdf(body));
                } else {
                    resetPdfButton();
                    Toast.makeText(AttendanceLogsActivity.this, "Couldn't generate the report.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                resetPdfButton();
                Toast.makeText(AttendanceLogsActivity.this, "Couldn't reach the server.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveAndOpenPdf(ResponseBody body) {
        try {
            File reportsDir = new File(getExternalFilesDir(null), "reports");
            if (!reportsDir.exists()) reportsDir.mkdirs();

            File file = new File(reportsDir, "attendance-report-" + session.getStaffId() + ".pdf");

            try (FileOutputStream output = new FileOutputStream(file)) {
                output.write(body.bytes());
            }

            mainHandler.post(() -> {
                resetPdfButton();
                openPdf(file);
            });

        } catch (Exception e) {
            mainHandler.post(() -> {
                resetPdfButton();
                Toast.makeText(AttendanceLogsActivity.this, "Couldn't save the PDF.", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void openPdf(File file) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(Intent.createChooser(intent, "Open attendance report"));

        } catch (Exception e) {
            Toast.makeText(this, "Couldn't open the PDF. No PDF viewer app found?", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetPdfButton() {
        btnGeneratePdf.setEnabled(true);
        btnGeneratePdf.setText("Generate PDF report");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ioExecutor.shutdown();
    }
}