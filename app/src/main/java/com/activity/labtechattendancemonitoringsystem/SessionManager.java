package com.activity.labtechattendancemonitoringsystem;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "labtech_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_STAFF_ID = "staff_id";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_CAMPUS = "campus";
    private static final String KEY_PROGRAM = "program";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PROFILE_PICTURE = "profile_picture_url";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String staffId, String fullName, String campus,
                            String program, String email, String profilePictureUrl) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_STAFF_ID, staffId)
                .putString(KEY_FULL_NAME, fullName)
                .putString(KEY_CAMPUS, campus)
                .putString(KEY_PROGRAM, program)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PROFILE_PICTURE, profilePictureUrl)
                .apply();
    }

    public void updateProfile(String fullName, String email, String profilePictureUrl) {
        prefs.edit()
                .putString(KEY_FULL_NAME, fullName)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PROFILE_PICTURE, profilePictureUrl)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getString(KEY_TOKEN, null) != null;
    }

    public String getToken() { return prefs.getString(KEY_TOKEN, null); }
    public String getBearerToken() { return "Bearer " + getToken(); }
    public String getStaffId() { return prefs.getString(KEY_STAFF_ID, null); }
    public String getFullName() { return prefs.getString(KEY_FULL_NAME, null); }
    public String getCampus() { return prefs.getString(KEY_CAMPUS, null); }
    public String getProgram() { return prefs.getString(KEY_PROGRAM, null); }
    public String getEmail() { return prefs.getString(KEY_EMAIL, null); }
    public String getProfilePictureUrl() { return prefs.getString(KEY_PROFILE_PICTURE, null); }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}