package com.activity.labtechattendancemonitoringsystem;

public class LoginResponse {
    private String message;
    private String token;
    private StaffData staff;

    public String getMessage() { return message; }
    public String getToken() { return token; }
    public StaffData getStaff() { return staff; }

    public static class StaffData {
        private String staff_id;
        private String full_name;
        private String campus;
        private String program;
        private String email;
        private String profile_picture_url;

        public String getStaffId() { return staff_id; }
        public String getFullName() { return full_name; }
        public String getCampus() { return campus; }
        public String getProgram() { return program; }
        public String getEmail() { return email; }
        public String getProfilePictureUrl() { return profile_picture_url; }
    }
}