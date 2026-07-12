package com.activity.labtechattendancemonitoringsystem;

public class LoginRequest {
    private String staff_id;
    private String password;

    public LoginRequest(String staffId, String password) {
        this.staff_id = staffId;
        this.password = password;
    }
}