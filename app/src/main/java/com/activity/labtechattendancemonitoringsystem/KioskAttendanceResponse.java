package com.activity.labtechattendancemonitoringsystem;

public class KioskAttendanceResponse {
    private String message;
    private String staff_name;
    private String staff_id;
    private String time;
    private String status;

    public String getMessage() {
        return message;
    }

    public String getStaffName() {
        return staff_name;
    }

    public String getStaffId() {
        return staff_id;
    }

    public String getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }
}