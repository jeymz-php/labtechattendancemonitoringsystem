package com.activity.labtechattendancemonitoringsystem;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;
import retrofit2.http.Streaming;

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

    @GET("attendance/history")
    Call<HistoryResponse> history(
            @Header("Authorization") String token,
            @Query("from") String from,
            @Query("to") String to
    );

    @Streaming
    @GET("attendance/report-pdf")
    Call<ResponseBody> attendanceReportPdf(
            @Header("Authorization") String token,
            @Query("from") String from,
            @Query("to") String to
    );

    @Multipart
    @POST("profile/update")
    Call<UpdateProfileResponse> updateProfile(
            @Header("Authorization") String token,
            @Part("full_name") RequestBody fullName,
            @Part("remove_picture") RequestBody removePicture,
            @Part MultipartBody.Part profilePicture
    );

    @POST("profile/email/request-change")
    Call<SimpleMessageResponse> requestEmailChange(
            @Header("Authorization") String token,
            @Body RequestEmailChangeRequest request
    );

    @POST("profile/email/confirm-change")
    Call<SimpleMessageResponse> confirmEmailChange(
            @Header("Authorization") String token,
            @Body ConfirmEmailChangeRequest request
    );

    @POST("profile/change-password")
    Call<SimpleMessageResponse> changePassword(
            @Header("Authorization") String token,
            @Body ChangePasswordRequest request
    );

    @GET("schedule")
    Call<ScheduleResponse> mySchedule(@Header("Authorization") String token);

    @GET("office-hours")
    Call<OfficeHoursResponse> officeHours();
}