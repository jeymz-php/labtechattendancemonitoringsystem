package com.activity.labtechattendancemonitoringsystem;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    @Multipart
    @POST("register")
    Call<RegisterResponse> register(
            @Part("full_name") RequestBody fullName,
            @Part("student_number") RequestBody studentNumber,
            @Part("campus") RequestBody campus,
            @Part("program") RequestBody program,
            @Part("email") RequestBody email,
            @Part MultipartBody.Part profilePicture
    );

    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("attendance/kiosk/time-in")
    Call<KioskAttendanceResponse> kioskTimeIn(@Body KioskAttendanceRequest request);

    @POST("attendance/kiosk/time-out")
    Call<KioskAttendanceResponse> kioskTimeOut(@Body KioskAttendanceRequest request);

    @GET("attendance/today-all")
    Call<TodayLogResponse> todayLogAll();
}