package com.activity.labtechattendancemonitoringsystem;

public class ChangePasswordRequest {
    private String current_password;
    private String new_password;
    private String new_password_confirmation;

    public ChangePasswordRequest(String currentPassword, String newPassword, String confirmation) {
        this.current_password = currentPassword;
        this.new_password = newPassword;
        this.new_password_confirmation = confirmation;
    }
}