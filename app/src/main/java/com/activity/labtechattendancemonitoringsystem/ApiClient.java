package com.activity.labtechattendancemonitoringsystem;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // 10.0.2.2 is the Android emulator's alias for your computer's localhost.
    // If you're testing on a real phone, use your PC's LAN IP instead
    // (e.g. "http://192.168.1.x:8000/api/") with both devices on the same Wi-Fi.
    private static final String BASE_URL = "https://labtech.ucc-caloocan.com/api/";

    private static Retrofit retrofit;

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}